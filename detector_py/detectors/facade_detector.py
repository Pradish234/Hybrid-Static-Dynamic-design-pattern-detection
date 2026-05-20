from typing import Dict, List, Set, Tuple

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


def simple_name(fqcn: str) -> str:
    return fqcn.split(".")[-1]


class FacadeDetector(PatternDetector):
    """
    Detects the Facade pattern.

    Intuition (matching your HomeTheater example + paper formula):

      - A candidate facade class:
          * aggregates 2 or more other classes (subsystems)
            (via dynamic_field_writes → class_fields index).
          * has methods that call methods on those subsystems
            (dyn_method_calls → class_calls index).
      - A client class calls the facade, not the subsystems directly.

    Roles:
      - facade_classes
      - subsystem_classes
      - clients
    """

    pattern_name = "Facade"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        results: List[DetectionResult] = []

        # ---------- 1) Build simple-name view of fields (aggregations) ----------
        # class_fields from PrimitiveFacts: class_fqcn -> [field_type_fqcn]
        fields_simple: Dict[str, Set[str]] = {}
        for cls, field_types in facts.class_fields.items():
            cls_s = simple_name(cls)
            for ft in field_types:
                ft_s = simple_name(ft)
                fields_simple.setdefault(cls_s, set()).add(ft_s)

        # ---------- 2) Build simple-name view of calls ----------
        # class_calls from PrimitiveFacts: caller_fqcn -> [(callee_fqcn, method)]
        calls_simple: Dict[str, List[Tuple[str, str]]] = {}
        for caller_cls, callee_list in facts.class_calls.items():
            caller_s = simple_name(caller_cls)
            for callee_cls, meth in callee_list:
                callee_s = simple_name(callee_cls)
                calls_simple.setdefault(caller_s, []).append((callee_s, meth))

        # ---------- 3) Find facade candidates ----------
        facade_candidates: Set[str] = set()
        for cls_s, field_types in fields_simple.items():
            # At least 2 distinct aggregated classes → potential facade
            if len(field_types) >= 2:
                facade_candidates.add(cls_s)

        if not facade_candidates:
            return results

        # ---------- 4) For each facade candidate, verify it *uses* its subsystems ----------
        for facade in facade_candidates:
            aggregated_subsystems = fields_simple.get(facade, set())
            if not aggregated_subsystems:
                continue

            used_subsystems: Set[str] = set()
            for callee_s, meth in calls_simple.get(facade, []):
                if callee_s in aggregated_subsystems:
                    used_subsystems.add(callee_s)

            # Need at least 2 subsystems actually invoked by facade
            if len(used_subsystems) < 2:
                continue

            # ---------- 5) Find clients: classes that call the facade ----------
            clients: Set[str] = set()
            for call in facts.dyn_calls:
                if call.caller_obj == "SYSTEM":
                    continue
                caller_cls_s = simple_name(facts.class_of(call.caller_obj))
                callee_cls_s = simple_name(facts.class_of(call.callee_obj))

                if callee_cls_s == facade and caller_cls_s != facade:
                    # exclude subsystems themselves as clients
                    if caller_cls_s not in aggregated_subsystems:
                        clients.add(caller_cls_s)

            if not clients:
                # still a possible facade, but in your example we have a clear client
                continue

            roles = {
                "facade_classes": [facade],
                "subsystem_classes": sorted(aggregated_subsystems),
                "clients": sorted(clients),
            }

            results.append(
                DetectionResult(
                    pattern_name=self.pattern_name,
                    roles=roles,
                )
            )

        return results
