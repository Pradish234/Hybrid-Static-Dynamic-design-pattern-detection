from typing import List, Dict, Set

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


class StrategyDetector(PatternDetector):
    pattern_name = "Strategy"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        results: List[DetectionResult] = []

        # 1. Find interfaces that look like strategy interfaces:
        #    (they have >= 2 implementations)
        for interface, impls in facts.interface_to_impls.items():
            if len(impls) < 2:
                continue

            # 2. Find potential Context classes:
            #    class has a field whose type is one of the concrete strategies
            #    OR the interface itself.
            context_candidates: Set[str] = set()

            for cls, field_types in facts.class_fields.items():
                if any(ft in impls or ft == interface for ft in field_types):
                    context_candidates.add(cls)

            if not context_candidates:
                continue

            # 3. Filter contexts to those that actually call strategy methods
            #    (dyn_method_calls where caller is context and callee is an impl)
            real_contexts: Set[str] = set()
            for ctx in context_candidates:
                for callee_cls, callee_meth in facts.class_calls.get(ctx, []):
                    # only care about calls to strategy implementations
                    if callee_cls in impls:
                        real_contexts.add(ctx)
                        break

            if not real_contexts:
                continue

            # 4. Record detection result
            result = DetectionResult(
                pattern_name=self.pattern_name,
                roles={
                    "strategy_interface": [interface],
                    "concrete_strategies": list(impls),
                    "contexts": list(real_contexts),
                },
            )
            results.append(result)

        return results
