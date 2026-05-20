from typing import Dict, List, Set, Tuple

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


def simple_name(fqcn: str) -> str:
    return fqcn.split(".")[-1]


class ChainOfResponsibilityDetector(PatternDetector):
    """
    Detects Chain of Responsibility.

    Intuition from the paper + your example:

      - There is a *handler base class* with multiple concrete handlers.
      - Handler objects are *linked*: a handler aggregates another handler
        (field writes where container and contained are in the handler hierarchy).
      - Handlers *forward* the request by calling another handler's handle()
        (dynamic calls between handlers).
      - A *client* sends requests to the first handler in the chain.

    For your demo:
      - base handler       : Handler
      - concrete handlers  : Level1Support, Level2Support, ManagerSupport
      - chain links        : Handler -> Level2Support -> ManagerSupport
      - client             : ChainDemo
    """

    pattern_name = "Chain of Responsibility"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        results: List[DetectionResult] = []

        # ---------- 1) Find potential handler base classes ----------
        # parent_child rows where parent has >=2 children
        parent_to_children_simple: Dict[str, Set[str]] = {}
        for pc in facts.parent_children:
            parent_s = simple_name(pc.parent)
            child_s = simple_name(pc.child)
            parent_to_children_simple.setdefault(parent_s, set()).add(child_s)

        # A base handler must have at least 2 concrete handlers
        handler_bases = {p for p, ch in parent_to_children_simple.items() if len(ch) >= 2}
        if not handler_bases:
            return results

        # ---------- 2) For each handler base, build its handler hierarchy ----------
        for handler_base in handler_bases:
            handler_classes: Set[str] = set()
            handler_classes.add(handler_base)

            # include direct children (and potentially grandchildren) using BFS
            changed = True
            while changed:
                changed = False
                for parent_s, children_s in parent_to_children_simple.items():
                    if parent_s in handler_classes:
                        for ch in children_s:
                            if ch not in handler_classes:
                                handler_classes.add(ch)
                                changed = True

            if len(handler_classes) < 2:
                continue  # need more than just the base itself

            # ---------- 3) Find aggregation links between handlers ----------
            # container_obj and contained_obj both in handler hierarchy
            links: Set[Tuple[str, str]] = set()  # (from_handler_simple, to_handler_simple)

            for fw in facts.dyn_field_writes:
                cont_cls = simple_name(facts.class_of(fw.container_obj))
                contd_cls = simple_name(facts.class_of(fw.contained_obj))
                if cont_cls in handler_classes and contd_cls in handler_classes:
                    links.add((cont_cls, contd_cls))

            if not links:
                # no linking of handlers, unlikely to be a proper chain
                continue

            # ---------- 4) Find dynamic forwarding between handlers ----------
            # calls where caller and callee are handler classes, and method name looks like "handle"
            handler_forward_calls: Set[Tuple[str, str]] = set()  # (from_handler_simple, to_handler_simple)

            for call in facts.dyn_calls:
                caller_cls = simple_name(facts.class_of(call.caller_obj))
                callee_cls = simple_name(facts.class_of(call.callee_obj))

                if caller_cls in handler_classes and callee_cls in handler_classes:
                    # heuristic: methods containing "handle" are chain-forwarding operations
                    if "handle" in call.caller_meth.lower() and "handle" in call.callee_meth.lower():
                        handler_forward_calls.add((caller_cls, callee_cls))

            if not handler_forward_calls:
                continue  # no forwarding calls, not a chain

            # ---------- 5) Find clients that use the chain ----------
            client_classes: Set[str] = set()

            for call in facts.dyn_calls:
                caller_cls = simple_name(facts.class_of(call.caller_obj))
                callee_cls = simple_name(facts.class_of(call.callee_obj))

                if call.caller_obj == "SYSTEM":
                    continue

                if callee_cls in handler_classes and caller_cls not in handler_classes:
                    # Again, look for "handle" entry methods
                    if "handle" in call.callee_meth.lower():
                        client_classes.add(caller_cls)

            if not client_classes:
                continue

            # ---------- 6) Build roles ----------
            concrete_handlers = sorted(h for h in handler_classes if h != handler_base)

            # represent chain links as "A->B" strings for readability
            chain_links_str = sorted({f"{src}->{dst}" for (src, dst) in links})

            roles = {
                "handler_base_class": [handler_base],
                "concrete_handlers": concrete_handlers,
                "chain_links": chain_links_str,
                "clients": sorted(client_classes),
            }

            results.append(
                DetectionResult(
                    pattern_name=self.pattern_name,
                    roles=roles,
                )
            )

        return results
