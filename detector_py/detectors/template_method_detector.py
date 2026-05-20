from typing import List, Dict, Set, Tuple
from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


class TemplateMethodDetector(PatternDetector):
    """
    Detects Template Method pattern instances.

    Roles:
      - template_base_classes  (e.g., templatemethodpatterns.Game)
      - concrete_classes       (e.g., templatemethodpattern.ChessGame, FootballGame)
      - template_methods       (e.g., Game.play)
      - primitive_operations   (e.g., ChessGame.initialize, FootballGame.startPlay, ...)
      - clients                (e.g., templatemethodpatterns.TemplateMethodDemo)
    """

    pattern_name = "Template Method"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        dyn_calls = facts.dyn_calls

        # ---------- helpers ----------

        def simple_name(full: str | None) -> str | None:
            if not full:
                return None
            # strip instance id if present: "pkg.Class:1" -> "pkg.Class"
            full = full.split(":", 1)[0]
            return full.split(".")[-1]

        def base_method_name(meth: str | None) -> str | None:
            # "play:1" -> "play"
            if not meth:
                return None
            return meth.split(":", 1)[0]

        # Normalize parent_child from PrimitiveFacts into plain (parent_simple, child_simple)
        parent_child_pairs: Set[Tuple[str, str]] = set()
        try:
            for rel in getattr(facts, "parent_child", []):
                # rel may be a dataclass or a tuple/dict; handle both
                parent = getattr(rel, "parent", None)
                child = getattr(rel, "child", None)
                if parent is None or child is None and isinstance(rel, (tuple, list)) and len(rel) >= 2:
                    parent, child = rel[0], rel[1]
                if parent is None or child is None:
                    continue
                p_s = simple_name(parent)
                c_s = simple_name(child)
                if not p_s or not c_s:
                    continue
                parent_child_pairs.add((p_s, c_s))
        except Exception:
            # If anything weird happens, just proceed without static inheritance filtering.
            parent_child_pairs = set()

        # ---------- 1. Collect candidate template methods from dynamic calls ----------

        # key: (base_class_full, template_method_name)
        # value: set of (callee_class_full, primitive_method_name)
        tm_to_primitives: Dict[Tuple[str, str], Set[Tuple[str, str]]] = {}

        for call in dyn_calls:
            caller_cls = facts.class_of(call.caller_obj)
            callee_cls = facts.class_of(call.callee_obj)

            if not caller_cls or not callee_cls:
                continue
            if caller_cls == "SYSTEM":
                continue

            caller_simple = simple_name(caller_cls)
            callee_simple = simple_name(callee_cls)
            if not caller_simple or not callee_simple:
                continue

            caller_meth = base_method_name(call.caller_meth)
            callee_meth = base_method_name(call.callee_meth)
            if not caller_meth or not callee_meth:
                continue

            # Template method should be a method that calls *other* methods,
            # usually on subclasses or collaborators.
            if caller_cls == callee_cls:
                # skip self-calls (recursion / helper) for template detection
                continue

            key = (caller_cls, caller_meth)
            tm_to_primitives.setdefault(key, set()).add((callee_cls, callee_meth))

        results: List[DetectionResult] = []

        # ---------- 2. Filter real template methods & build roles ----------

        for (base_cls, tm_name), prim_calls in tm_to_primitives.items():
            # Require at least some richness: multiple primitive calls
            if len(prim_calls) < 2:
                continue

            base_simple = simple_name(base_cls)
            if not base_simple:
                continue

            # Determine which callee classes are "concrete classes".
            concrete_classes: Set[str] = set()
            primitive_ops: Set[str] = set()

            for callee_cls, prim_meth in prim_calls:
                callee_simple = simple_name(callee_cls)
                if not callee_simple:
                    continue

                # If we have parent_child info, prefer subclasses of the base class.
                is_subclass = False
                if parent_child_pairs:
                    if (base_simple, callee_simple) in parent_child_pairs:
                        is_subclass = True
                else:
                    # Fallback: just require different class name
                    is_subclass = (callee_cls != base_cls)

                if not is_subclass:
                    continue

                concrete_classes.add(callee_cls)
                primitive_ops.add(f"{callee_simple}.{prim_meth}")

            if not concrete_classes:
                # Nothing that looks like subclass behavior for this candidate.
                continue

            # ---------- 3. Find clients: classes that call base_cls.tm_name(...) ----------

            clients: Set[str] = set()
            for call in dyn_calls:
                caller_cls2 = facts.class_of(call.caller_obj)
                callee_cls2 = facts.class_of(call.callee_obj)

                if not caller_cls2 or not callee_cls2:
                    continue
                if caller_cls2 == "SYSTEM":
                    continue

                callee_meth2 = base_method_name(call.callee_meth)
                if not callee_meth2:
                    continue

                # Looking for calls like: Client -> base_cls.tm_name(...)
                if callee_cls2 == base_cls and callee_meth2 == tm_name:
                    if caller_cls2 != base_cls:
                        clients.add(caller_cls2)

            # Require at least one client – otherwise it’s not really “used” as a template method.
            if not clients:
                continue

            # Build pretty template method label
            template_methods = [f"{simple_name(base_cls)}.{tm_name}"]

            result = DetectionResult(
                pattern_name=self.pattern_name,
                roles={
                    "template_base_classes": [base_cls],
                    "concrete_classes": sorted(concrete_classes),
                    "template_methods": sorted(template_methods),
                    "primitive_operations": sorted(primitive_ops),
                    "clients": sorted(clients),
                },
            )
            results.append(result)

        return results
