from typing import Dict, List, Set, Tuple

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


def simple_name(fqcn: str) -> str:
    return fqcn.split(".")[-1]


def method_base_name(m: str) -> str:
    if ":" in m:
        return m.split(":", 1)[0]
    return m


class MediatorDetector(PatternDetector):
    """
    Detects the Mediator pattern.

    Heuristic (matches your ChatRoom example):

      - A mediator interface IM (e.g., ChatMediator) with an implementation M
        (e.g., ChatRoomMediator).
      - 'Colleague' classes (e.g., ConcreteUser) that hold a field of type M
        or IM (field writes container -> mediator).
      - Dynamic calls:
          * colleague . send(...)  -> mediator . sendMessage(...)
          * mediator . sendMessage -> colleague . receive(...)
      - Optional base class for colleagues (e.g., User -> ConcreteUser).

    Roles:
      - mediator_interface
      - mediator_classes
      - colleague_base_classes
      - colleague_classes
      - clients
    """

    pattern_name = "Mediator"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        results: List[DetectionResult] = []

        # ---------- 1) Build parent -> children map (for colleague base classes) ----------
        parent_to_children: Dict[str, Set[str]] = {}
        for pc in facts.parent_children:
            parent_to_children.setdefault(simple_name(pc.parent), set()).add(
                simple_name(pc.child)
            )

        # ---------- 2) Build class_fields with simple names ----------
        class_fields_simple: Dict[str, List[str]] = {}
        for cls_fq, field_types in facts.class_fields.items():
            cls_s = simple_name(cls_fq)
            class_fields_simple.setdefault(cls_s, [])
            for ft in field_types:
                class_fields_simple[cls_s].append(simple_name(ft))

        # ---------- 3) Dynamic calls in simple-name form ----------
        dyn_calls: List[Tuple[str, str, str]] = []
        for call in facts.dyn_calls:
            caller_s = simple_name(facts.class_of(call.caller_obj))
            callee_s = simple_name(facts.class_of(call.callee_obj))
            callee_m = method_base_name(call.callee_meth)
            dyn_calls.append((caller_s, callee_s, callee_m))

        # ---------- 4) For each interface-implementation pair, try to see if it behaves as Mediator ----------
        for ii in facts.interface_impls:
            mediator_iface_fq = ii.interface              # e.g. ChatMediator
            mediator_impl_fq = ii.implementation          # e.g. mediatorpattern.ChatRoomMediator
            mediator_iface_s = simple_name(mediator_iface_fq)
            mediator_impl_s = simple_name(mediator_impl_fq)

            # 4a) Find colleague classes: classes that hold a field of type mediator_impl or mediator_iface
            colleague_classes: Set[str] = set()
            for cls_s, field_types in class_fields_simple.items():
                if mediator_impl_s in field_types or mediator_iface_s in field_types:
                    # This class is a colleague (e.g., User)
                    colleague_classes.add(cls_s)

            if not colleague_classes:
                # No one holds mediator – unlikely to be Mediator pattern
                continue

            # 4b) Expand colleagues to include subclasses (ConcreteUser extends User)
            #     If a base class is in colleague_classes, add its children too.
            expanded_colleagues: Set[str] = set(colleague_classes)
            for parent_s, children_s in parent_to_children.items():
                if parent_s in colleague_classes:
                    expanded_colleagues.update(children_s)

            # ---------- 5) Look for dynamic call pattern ----------
            #   colleague.send -> mediator.someMethod
            #   mediator.someMethod -> colleague.receive
            colleague_to_mediator = False
            mediator_to_colleague = False
            clients: Set[str] = set()

            for caller_s, callee_s, callee_m in dyn_calls:
                # colleague -> mediator
                if caller_s in expanded_colleagues and callee_s == mediator_impl_s:
                    colleague_to_mediator = True
                    # the caller could also be considered a client, but usually client is external
                    continue

                # mediator -> colleague (e.g., receive)
                if caller_s == mediator_impl_s and callee_s in expanded_colleagues:
                    mediator_to_colleague = True
                    continue

            if not (colleague_to_mediator and mediator_to_colleague):
                # Behaviour doesn’t look like Mediator
                continue

            # ---------- 6) Identify clients ----------
            # Clients: classes that call colleague methods like send(...)
            for caller_s, callee_s, callee_m in dyn_calls:
                # If caller isn't mediator and isn't one of the colleagues,
                # but it calls a colleague class, treat it as client.
                if callee_s in expanded_colleagues and caller_s not in expanded_colleagues and caller_s != mediator_impl_s:
                    clients.add(caller_s)

            # If no external client found, we still accept the pattern,
            # but roles will just omit clients or be empty list.
            roles = {
                "mediator_interface": [mediator_iface_s],
                "mediator_classes": [mediator_impl_s],
                "colleague_base_classes": [],
                "colleague_classes": sorted(expanded_colleagues),
                "clients": sorted(clients),
            }

            # Fill colleague_base_classes: any parent whose children intersect with expanded_colleagues
            base_classes: Set[str] = set()
            for parent_s, children_s in parent_to_children.items():
                if children_s & expanded_colleagues:
                    base_classes.add(parent_s)

            roles["colleague_base_classes"] = sorted(base_classes)

            results.append(DetectionResult(self.pattern_name, roles))

        return results
