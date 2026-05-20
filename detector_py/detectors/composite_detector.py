from typing import Dict, List, Set, Tuple

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


def simple_name(fqcn: str) -> str:
    return fqcn.split(".")[-1]


class CompositeDetector(PatternDetector):
    pattern_name = "Composite"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        results: List[DetectionResult] = []

        # Map calls using simple class names
        class_calls_simple: Dict[str, List[Tuple[str, str]]] = {}
        for caller_cls, callee_list in facts.class_calls.items():
            caller_s = simple_name(caller_cls)
            for callee_cls, meth in callee_list:
                callee_s = simple_name(callee_cls)
                class_calls_simple.setdefault(caller_s, []).append((callee_s, meth))

        # Look for any interface with Component-like usage
        for iface, impls in facts.interface_to_impls.items():
            if len(impls) < 2:
                continue

            impl_simplenames = {simple_name(i) for i in impls}

            composite_classes: Set[str] = set()
            leaf_classes: Set[str] = set()

            # detect composites: they call operation() on *other* components
            for impl_s in impl_simplenames:
                for callee_s, meth in class_calls_simple.get(impl_s, []):
                    if callee_s in impl_simplenames and "operation" in meth.lower():
                        composite_classes.add(impl_s)
                        break

            if not composite_classes:
                continue

            leaf_classes = impl_simplenames - composite_classes

            # detect clients: classes that call operation() on a component
            clients: Set[str] = set()
            for call in facts.dyn_calls:
                if call.caller_obj == "SYSTEM":
                    continue

                caller_cls_s = simple_name(facts.class_of(call.caller_obj))
                callee_cls_s = simple_name(facts.class_of(call.callee_obj))

                if callee_cls_s in impl_simplenames and "operation" in call.callee_meth.lower():
                    if caller_cls_s not in impl_simplenames:
                        clients.add(caller_cls_s)

            roles = {
                "component_interface": [iface],
                "composite_classes": sorted(composite_classes),
                "leaf_classes": sorted(leaf_classes),
                "clients": sorted(clients),
            }

            results.append(DetectionResult(self.pattern_name, roles))

        return results
