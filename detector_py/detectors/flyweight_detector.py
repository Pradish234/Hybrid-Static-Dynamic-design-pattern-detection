from typing import Dict, List, Set, Tuple

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


def simple_name(fqcn: str) -> str:
    """Convert 'flyweightpatterns.ShapeFactory' -> 'ShapeFactory'."""
    return fqcn.split(".")[-1]


def method_base_name(m: str) -> str:
    """'getCircle:3' -> 'getCircle'."""
    if ":" in m:
        return m.split(":", 1)[0]
    return m


class FlyweightDetector(PatternDetector):
    """
    Detects the Flyweight pattern.

    Heuristic consistent with your guide formula:

      - A factory method f.getX(...) is called multiple times.
      - That factory (class F) returns instances of some class C.
      - Among the returned instances of C, at least one object id is reused
        (same instance_obj appears multiple times) → shared flyweight.
      - C implements some interface I (e.g., Shape).
      - A client calls F.getX(...) and then uses C (e.g., draw()).

    Roles:
      - flyweight_interfaces
      - flyweight_classes
      - factory_classes
      - factory_methods
      - clients
    """

    pattern_name = "Flyweight"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        results: List[DetectionResult] = []

        # ---------- 1) Group creator instances by (factory_class, method, flyweight_class) ----------
        # key: (factory_simple, method_base, flyweight_simple) -> list of instance_obj ids
        groups: Dict[Tuple[str, str, str], List[str]] = {}

        for ci in facts.creators:
            # Skip void / primitives
            inst_cls_fq = facts.class_of(ci.instance_obj)
            if "." not in inst_cls_fq:
                continue  # likely primitive or <void>

            factory_cls_fq = facts.class_of(ci.creator_obj)
            factory_s = simple_name(factory_cls_fq)
            fly_cls_s = simple_name(inst_cls_fq)
            meth_base = method_base_name(ci.creator_meth)

            key = (factory_s, meth_base, fly_cls_s)
            groups.setdefault(key, []).append(ci.instance_obj)

        # ---------- 2) Find groups that show SHARING (same instance reused) ----------
        flyweight_candidates: List[Tuple[str, str, str, List[str]]] = []
        for (factory_s, meth_base, fly_cls_s), inst_list in groups.items():
            if len(inst_list) < 2:
                continue  # not enough calls to see sharing

            distinct = set(inst_list)
            if len(distinct) < len(inst_list):
                # at least one instance_obj repeated → shared flyweight
                flyweight_candidates.append((factory_s, meth_base, fly_cls_s, inst_list))

        if not flyweight_candidates:
            return results

        # ---------- 3) Build interface mapping for implementations ----------
        impl_to_interfaces: Dict[str, Set[str]] = {}
        for impl in facts.interface_impls:
            impl_s = simple_name(impl.implementation)
            iface = impl.interface
            impl_to_interfaces.setdefault(impl_s, set()).add(iface)

        # ---------- 4) Dynamic calls (to find clients) ----------
        dyn_calls_info: List[Tuple[str, str, str]] = []
        for call in facts.dyn_calls:
            caller_cls_s = simple_name(facts.class_of(call.caller_obj))
            callee_cls_s = simple_name(facts.class_of(call.callee_obj))
            callee_m_base = method_base_name(call.callee_meth)
            dyn_calls_info.append((caller_cls_s, callee_cls_s, callee_m_base))

        # ---------- 5) Build detections ----------
        for factory_s, meth_base, fly_cls_s, inst_list in flyweight_candidates:
            # Interfaces for the flyweight class
            interfaces = sorted(impl_to_interfaces.get(fly_cls_s, []))

            # Find clients: classes that call factory_s.meth_base
            clients: Set[str] = set()
            for caller_s, callee_s, callee_m in dyn_calls_info:
                if callee_s == factory_s and callee_m == meth_base:
                    if caller_s != factory_s:
                        clients.add(caller_s)

            if not clients:
                # Still theoretically possible, but in your example we do have a client
                continue

            roles = {
                "flyweight_interfaces": interfaces,
                "flyweight_classes": [fly_cls_s],
                "factory_classes": [factory_s],
                "factory_methods": [meth_base],
                "clients": sorted(clients),
            }

            results.append(DetectionResult(self.pattern_name, roles))

        return results
