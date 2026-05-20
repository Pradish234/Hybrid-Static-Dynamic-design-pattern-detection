from typing import Dict, List, Set, Tuple

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


def simple_name(fqcn: str) -> str:
    """Return simple class name from fully-qualified or plain name."""
    return fqcn.split(".")[-1]


class BridgeDetector(PatternDetector):
    """
    Detects Bridge pattern.

    Rough interpretation of the spec:

      x.m -> ^y.n          : client calls abstraction method
      ^y ◊- ^z             : abstraction aggregates implementor
      ^y.n -> ^z.q         : abstraction method delegates to implementor
      ^y.n = ^u.n          : refined abstractions share the same operations
      ^z.q = ^w.q          : different implementors share the same operations

    We approximate this by:

      - implementor interface has >= 2 implementations (e.g. Device -> Tv, Radio)
      - abstraction classes hold fields of those implementors (from field writes)
      - refined abstractions are subclasses of the abstraction root (from parent_child)
      - clients call methods on the abstraction/refined classes
      - abstraction/refined classes make dynamic calls to implementor classes
    """

    pattern_name = "Bridge"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        results: List[DetectionResult] = []

        # ---------- 1) Find implementor interfaces & classes (by simple name) ----------
        implementor_ifaces: Set[str] = set()
        implementor_impls_by_simple: Dict[str, Set[str]] = {}  # simple_impl -> {iface}

        # interface_to_impls: iface -> [implementation_fqcn]
        for iface, impls in facts.interface_to_impls.items():
            if len(impls) < 2:
                continue  # need multiple implementations for a "bridge" implementor

            implementor_ifaces.add(iface)
            for impl in impls:
                simp = simple_name(impl)
                implementor_impls_by_simple.setdefault(simp, set()).add(iface)

        if not implementor_ifaces:
            return results

        implementor_classes_simple: Set[str] = set(implementor_impls_by_simple.keys())

        # ---------- 2) Abstraction roots: classes that have fields of implementor type ----------
        # class_fields: container_cls -> [contained_cls]
        abstraction_roots_simple: Set[str] = set()

        for container_cls, field_types in facts.class_fields.items():
            cont_simple = simple_name(container_cls)
            for ftype in field_types:
                f_simple = simple_name(ftype)
                if f_simple in implementor_classes_simple:
                    abstraction_roots_simple.add(cont_simple)
                    break

        if not abstraction_roots_simple:
            return results

        # ---------- 3) Expand abstraction hierarchy using parent_child ----------
        # parent_child rows may have plain or fqcn; we match by simple names
        abstraction_all_simple: Set[str] = set(abstraction_roots_simple)
        changed = True
        while changed:
            changed = False
            for pc in facts.parent_children:
                parent_simple = simple_name(pc.parent)
                child_simple = simple_name(pc.child)
                if parent_simple in abstraction_all_simple and child_simple not in abstraction_all_simple:
                    abstraction_all_simple.add(child_simple)
                    changed = True

        # ---------- 4) Find dynamic delegation: abstraction -> implementor ----------
        # dyn_calls: caller_obj, caller_meth, callee_obj, callee_meth
        # We'll record which abstraction simples actually call which implementor simples.
        abstraction_to_impl_used: Dict[str, Set[str]] = {}

        for call in facts.dyn_calls:
            caller_cls = facts.class_of(call.caller_obj)
            callee_cls = facts.class_of(call.callee_obj)
            caller_simple = simple_name(caller_cls)
            callee_simple = simple_name(callee_cls)

            if caller_simple in abstraction_all_simple and callee_simple in implementor_classes_simple:
                abstraction_to_impl_used.setdefault(caller_simple, set()).add(callee_simple)

        if not abstraction_to_impl_used:
            # no actual delegation to implementors
            return results

        # ---------- 5) Find clients: classes that call abstraction classes ----------
        client_classes_simple: Set[str] = set()

        for call in facts.dyn_calls:
            caller_cls = facts.class_of(call.caller_obj)
            callee_cls = facts.class_of(call.callee_obj)
            caller_simple = simple_name(caller_cls)
            callee_simple = simple_name(callee_cls)

            if call.caller_obj == "SYSTEM":
                continue

            if callee_simple in abstraction_all_simple and caller_simple not in abstraction_all_simple:
                client_classes_simple.add(caller_simple)

        if not client_classes_simple:
            return results

        # ---------- 6) Collect product interfaces & implementor simple classes ----------
        used_impl_simplenames: Set[str] = set()
        for impls in abstraction_to_impl_used.values():
            used_impl_simplenames.update(impls)

        # All implementor interfaces for those simples
        used_impl_ifaces: Set[str] = set()
        for simp in used_impl_simplenames:
            used_impl_ifaces.update(implementor_impls_by_simple.get(simp, set()))

        roles = {
            "abstraction_classes": sorted(abstraction_all_simple),
            "implementor_interfaces": sorted(used_impl_ifaces),
            "implementor_classes": sorted(used_impl_simplenames),
            "clients": sorted(client_classes_simple),
        }

        results.append(
            DetectionResult(
                pattern_name=self.pattern_name,
                roles=roles,
            )
        )

        return results
