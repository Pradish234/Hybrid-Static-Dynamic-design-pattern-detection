from typing import List, Dict, Set, Tuple

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


class FactoryMethodDetector(PatternDetector):
    pattern_name = "Factory Method"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        results = []

        # Build indexes for invocations:
        calls_to = {}      # (callee_obj, callee_meth) -> [(caller_obj, caller_meth)]
        calls_from = {}    # (caller_obj, caller_meth) -> [(callee_obj, callee_meth)]

        for c in facts.dyn_calls:
            calls_to.setdefault((c.callee_obj, c.callee_meth), []).append((c.caller_obj, c.caller_meth))
            calls_from.setdefault((c.caller_obj, c.caller_meth), []).append((c.callee_obj, c.callee_meth))

        # Iterate over all creation relations (y.n -* z)
        for ci in facts.creators:
            y = ci.creator_obj
            n = ci.creator_meth
            z = ci.instance_obj

            # skip non-object returns (<void>, primitives)
            if ":" not in z:
                continue

            # --- Rule 1: client invokes factory (x.m → y.n) ---
            clients = []
            for (caller_obj, caller_meth) in calls_to.get((y, n), []):
                if caller_obj != "SYSTEM":
                    clients.append((caller_obj, caller_meth))
            if not clients:
                continue

            # --- Rule 2: factory method creates product y.n -* z ---
            # Already satisfied by ci

            # --- Rule 3: factory method calls product method y.n → z.q ---
            product_calls = []
            for (callee_obj, callee_meth) in calls_from.get((y, n), []):
                if callee_obj == z:  # method called on created object
                    product_calls.append((callee_obj, callee_meth))
            if not product_calls:
                continue

            # Build roles
            creator_class = facts.class_of(y)
            product_class = facts.class_of(z)
            client_classes = sorted({facts.class_of(cobj) for (cobj, _) in clients})

            roles = {
                "creator": [creator_class],
                "factory_method": [n],
                "product": [product_class],
                "clients": client_classes,   # this is already a list
            }


            results.append(
                DetectionResult(pattern_name=self.pattern_name, roles=roles)
            )

        return results
