from typing import Dict, List, Set

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


def simple_name(fqcn: str) -> str:
    return fqcn.split(".")[-1]


class BuilderDetector(PatternDetector):
    """
    Detects the Builder pattern.

    Intuition based on the paper's primitive relations:

      - A *builder interface* has >= 2 implementations (concrete builders).
      - Each concrete builder *aggregates* a product object (complex result).
      - Builder methods call methods on that product.
      - A *director* class calls the builder's step methods.

    For your demo:
      - builder interface : MealBuilder
      - concrete builders : VegMealBuilder, NonVegMealBuilder
      - product           : Meal
      - director          : MealDirector
    """

    pattern_name = "Builder"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        results: List[DetectionResult] = []

        # ---------- 1) Find candidate builder interfaces ----------
        # builder_iface -> {builder_simple_names}
        builder_ifaces: Dict[str, Set[str]] = {}

        for iface, impls in facts.interface_to_impls.items():
            if len(impls) < 2:
                continue  # need multiple builders for a meaningful Builder pattern
            impl_simplenames = {simple_name(impl) for impl in impls}
            builder_ifaces[iface] = impl_simplenames

        if not builder_ifaces:
            return results

        # ---------- 2) Build simple-name maps for fields and calls ----------
        # class_fields: container_cls -> [contained_cls]
        fields_simple: Dict[str, Set[str]] = {}
        for container_cls, field_types in facts.class_fields.items():
            c_s = simple_name(container_cls)
            for ft in field_types:
                f_s = simple_name(ft)
                fields_simple.setdefault(c_s, set()).add(f_s)

        # class_calls: caller_cls -> [(callee_cls, method)]
        calls_simple: Dict[str, Set[str]] = {}
        for caller_cls, callee_list in facts.class_calls.items():
            caller_s = simple_name(caller_cls)
            for callee_cls, _meth in callee_list:
                callee_s = simple_name(callee_cls)
                calls_simple.setdefault(caller_s, set()).add(callee_s)

        # ---------- 3) For each builder interface, detect product & director ----------
        for builder_iface, builder_simplenames in builder_ifaces.items():
            # 3a) Product: class aggregated by builders
            product_counts: Dict[str, int] = {}

            for b_s in builder_simplenames:
                for contained_s in fields_simple.get(b_s, set()):
                    # ignore obvious collection/primitive names
                    if contained_s.lower() in {"arraylist", "list", "int", "float", "double", "boolean", "string"}:
                        continue
                    product_counts[contained_s] = product_counts.get(contained_s, 0) + 1

            # pick product candidates aggregated by at least one or preferably multiple builders
            product_candidates = {p for p, cnt in product_counts.items() if cnt >= 1}
            if not product_candidates:
                continue

            # In many examples there is exactly one main product type (Meal)
            # We'll just keep them all; it's fine to report multiple.
            product_simplenames = product_candidates

            # 3b) Ensure builders call the product (y.n -> ^z.r)
            # at least one builder must call at least one product type
            builders_with_product_calls: Set[str] = set()
            for b_s in builder_simplenames:
                callees = calls_simple.get(b_s, set())
                if any(p_s in callees for p_s in product_simplenames):
                    builders_with_product_calls.add(b_s)

            if not builders_with_product_calls:
                continue  # no delegation to product, unlikely to be a Builder

            # 3c) Director: class that calls builders (x.m -> y.n)
            director_simplenames: Set[str] = set()
            for caller_s, callees in calls_simple.items():
                if caller_s in builder_simplenames:
                    continue
                if any(b_s in callees for b_s in builder_simplenames):
                    director_simplenames.add(caller_s)

            # Another possibility: director aggregates builders
            for c_s, contained in fields_simple.items():
                if any(b_s in contained for b_s in builder_simplenames):
                    director_simplenames.add(c_s)

            if not director_simplenames:
                continue

            roles = {
                "builder_interface": [builder_iface],
                "concrete_builders": sorted(builder_simplenames),
                "product_classes": sorted(product_simplenames),
                "director_classes": sorted(director_simplenames),
            }

            results.append(
                DetectionResult(
                    pattern_name=self.pattern_name,
                    roles=roles,
                )
            )

        return results
