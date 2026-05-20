from typing import Dict, List, Set, Tuple

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


def simple_name(fqcn: str) -> str:
    return fqcn.split(".")[-1]


def method_base_name(m: str) -> str:
    # "send:1" -> "send"
    if ":" in m:
        return m.split(":", 1)[0]
    return m


class DecoratorDetector(PatternDetector):
    """
    Detects the Decorator pattern.

    Intuition (aligned with your paper + notifier example):

      - A component interface (INotifier) has:
          * at least one plain implementation (BasicNotifier)
          * at least one decorator implementation (NotifierDecorator).
      - A decorator *base* class (e.g., NotifierDecorator) has subclasses
        (EmailNotifierDecorator, SmsNotifierDecorator).
      - Decorators aggregate another component or decorator (field writes).
      - Decorators forward the same method name (e.g., send) to the wrapped object.
      - A client calls the outermost decorator.

    Roles:
      - component_interface
      - concrete_component_classes
      - decorator_base_classes
      - concrete_decorators
      - clients
    """

    pattern_name = "Decorator"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        results: List[DetectionResult] = []

        # ---------- 1) Parent-child mapping (simple names) ----------
        parent_to_children_simple: Dict[str, Set[str]] = {}
        for pc in facts.parent_children:
            p = simple_name(pc.parent)
            c = simple_name(pc.child)
            parent_to_children_simple.setdefault(p, set()).add(c)

        # ---------- 2) Precompute field writes (simple names) ----------
        fields_simple: Dict[str, Set[str]] = {}
        for fw in facts.dyn_field_writes:
            cont_s = simple_name(facts.class_of(fw.container_obj))
            contd_s = simple_name(facts.class_of(fw.contained_obj))
            fields_simple.setdefault(cont_s, set()).add(contd_s)

        # ---------- 3) Precompute dynamic calls (simple names + base method names) ----------
        dyn_calls_info: List[Tuple[str, str, str, str]] = []
        for call in facts.dyn_calls:
            caller_cls_s = simple_name(facts.class_of(call.caller_obj))
            callee_cls_s = simple_name(facts.class_of(call.callee_obj))
            caller_m_base = method_base_name(call.caller_meth)
            callee_m_base = method_base_name(call.callee_meth)
            dyn_calls_info.append(
                (caller_cls_s, callee_cls_s, caller_m_base, callee_m_base)
            )

        # ---------- 4) For each interface with >= 2 implementations ----------
        for iface, impls in facts.interface_to_impls.items():
            if len(impls) < 2:
                continue

            impl_simplenames: Set[str] = {simple_name(i) for i in impls}

            # 4a) Decorator base candidates:
            # any implementation that also has subclasses (does NOT require children to be interface impls)
            decorator_base_candidates: Set[str] = set()
            for impl_s in impl_simplenames:
                if impl_s in parent_to_children_simple and parent_to_children_simple[impl_s]:
                    decorator_base_candidates.add(impl_s)

            if not decorator_base_candidates:
                continue

            # ---------- 5) Process each decorator base ----------
            for dec_base in decorator_base_candidates:
                # 5a) decorator_classes = base + all subclasses reachable from it
                decorator_classes: Set[str] = set()
                decorator_classes.add(dec_base)

                changed = True
                while changed:
                    changed = False
                    for p, children in parent_to_children_simple.items():
                        if p in decorator_classes:
                            for ch in children:
                                if ch not in decorator_classes:
                                    decorator_classes.add(ch)
                                    changed = True

                if len(decorator_classes) <= 1:
                    # only base, no real decorators
                    continue

                # 5b) component classes = interface impls that are NOT decorators
                concrete_components: Set[str] = impl_simplenames - decorator_classes
                if not concrete_components:
                    continue

                # 5c) Check decorators aggregate a component or another decorator
                has_aggregation = False
                for dec_cls in decorator_classes:
                    for contd in fields_simple.get(dec_cls, set()):
                        if contd in impl_simplenames or contd in decorator_classes:
                            has_aggregation = True
                            break
                    if has_aggregation:
                        break

                if not has_aggregation:
                    continue

                # 5d) Check decorators forward same method name to wrapped object
                has_forwarding = False
                for caller_s, callee_s, caller_m, callee_m in dyn_calls_info:
                    if caller_s in decorator_classes and callee_s in impl_simplenames.union(decorator_classes):
                        if caller_m and caller_m == callee_m:
                            has_forwarding = True
                            break

                if not has_forwarding:
                    continue

                # 5e) Find clients: classes that call decorators (but are not decorators/components)
                clients: Set[str] = set()
                for call in facts.dyn_calls:
                    if call.caller_obj == "SYSTEM":
                        continue
                    caller_cls_s = simple_name(facts.class_of(call.caller_obj))
                    callee_cls_s = simple_name(facts.class_of(call.callee_obj))

                    if callee_cls_s in decorator_classes and caller_cls_s not in decorator_classes:
                        if caller_cls_s not in impl_simplenames:
                            clients.add(caller_cls_s)

                # having no client is theoretically possible, but in your example we *do* have one
                if not clients:
                    continue

                roles = {
                    "component_interface": [iface],
                    "concrete_component_classes": sorted(concrete_components),
                    "decorator_base_classes": [dec_base],
                    "concrete_decorators": sorted(decorator_classes - {dec_base}),
                    "clients": sorted(clients),
                }

                results.append(
                    DetectionResult(
                        pattern_name=self.pattern_name,
                        roles=roles,
                    )
                )

        return results
