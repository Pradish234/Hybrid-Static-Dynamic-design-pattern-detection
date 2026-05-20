from typing import Dict, List, Set, Tuple

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


def simple_name(fqcn: str) -> str:
    return fqcn.split(".")[-1]


def method_base_name(m: str) -> str:
    if ":" in m:
        return m.split(":", 1)[0]
    return m


class IteratorDetector(PatternDetector):
    """
    Detects the Iterator pattern.

    Heuristic (matching your MyCollection / MyIterator example):

      - An "aggregate" interface IA with implementation A (e.g., MyCollection -> NameCollection)
      - An "iterator" interface II with implementation I (e.g., MyIterator -> NameIterator)
      - A method on A (e.g., createIterator) returns an instance of I (dynamic_creator_instance)
      - A client class calls iterator methods on I (hasNext / next)

    Roles:
      - aggregate_interface
      - aggregate_classes
      - iterator_interface
      - iterator_classes
      - clients
    """

    pattern_name = "Iterator"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        results: List[DetectionResult] = []

        # ---------- 1) Build impl -> interfaces map ----------
        impl_to_ifaces: Dict[str, Set[str]] = {}
        for ii in facts.interface_impls:
            impl_s = simple_name(ii.implementation)
            impl_to_ifaces.setdefault(impl_s, set()).add(ii.interface)

        # ---------- 2) Dynamic creator instances: A.createX() -> I ----------
        # key: (aggregate_class_simple, iterator_class_simple) -> list of creator methods
        agg_iter_pairs: Dict[Tuple[str, str], Set[str]] = {}

        for ci in facts.creators:
            agg_cls_fq = facts.class_of(ci.creator_obj)
            it_cls_fq = facts.class_of(ci.instance_obj)

            # skip primitives / void
            if "." not in it_cls_fq:
                continue

            agg_s = simple_name(agg_cls_fq)
            it_s = simple_name(it_cls_fq)
            meth_base = method_base_name(ci.creator_meth)

            key = (agg_s, it_s)
            agg_iter_pairs.setdefault(key, set()).add(meth_base)

        if not agg_iter_pairs:
            return results

        # ---------- 3) Dynamic calls to iterator methods (hasNext / next) ----------
        dyn_calls: List[Tuple[str, str, str]] = []  # (caller, callee, method)
        for call in facts.dyn_calls:
            caller_s = simple_name(facts.class_of(call.caller_obj))
            callee_s = simple_name(facts.class_of(call.callee_obj))
            callee_m = method_base_name(call.callee_meth)
            dyn_calls.append((caller_s, callee_s, callee_m))

        # ---------- 4) Build detections ----------
        for (agg_s, it_s), factory_methods in agg_iter_pairs.items():
            # Aggregate must implement some interface IA
            agg_ifaces = impl_to_ifaces.get(agg_s, set())
            # Iterator must implement some interface II
            it_ifaces = impl_to_ifaces.get(it_s, set())

            if not agg_ifaces or not it_ifaces:
                continue

            # Pick one interface each (most examples only have one)
            agg_iface = sorted(agg_ifaces)[0]
            it_iface = sorted(it_ifaces)[0]

            # ---------- 5) Find clients: classes that call hasNext/next on iterator class ----------
            clients: Set[str] = set()
            iterator_methods_used: Set[str] = set()

            for caller_s, callee_s, callee_m in dyn_calls:
                if callee_s == it_s and callee_m in {"hasNext", "next"}:
                    iterator_methods_used.add(callee_m)
                    if caller_s not in {agg_s, it_s}:
                        clients.add(caller_s)

            if not clients or not iterator_methods_used:
                continue

            roles = {
                "aggregate_interface": [agg_iface],
                "aggregate_classes": [agg_s],
                "iterator_interface": [it_iface],
                "iterator_classes": [it_s],
                "clients": sorted(clients),
            }

            results.append(DetectionResult(self.pattern_name, roles))

        return results
