from typing import List, Set, Dict
from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


class SingletonDetector(PatternDetector):
    """
    Detects Singleton pattern instances.

    Roles reported:
      - singleton_classes  (e.g., LoggerSingleton)
      - accessor_methods   (e.g., getInstance)
      - clients            (e.g., SingletonDemo)
    """

    pattern_name = "Singleton"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        dyn_calls = facts.dyn_calls
        dyn_field_writes = facts.dyn_field_writes

        # --------------------------------------------------
        # Helper: "a.b.C" -> "a.b.C" (full) and "C" (simple)
        # --------------------------------------------------
        def simple_name(full: str | None) -> str | None:
            if not full:
                return None
            return full.split(".")[-1]

        # --------------------------------------------------
        # 1. Find candidate singleton classes:
        #    static field of class C holds instance of C
        # --------------------------------------------------
        singleton_classes: Set[str] = set()

        for fw in dyn_field_writes:
            container_cls = facts.class_of(fw.container_obj)
            contained_cls = facts.class_of(fw.contained_obj)

            if not container_cls or not contained_cls:
                continue

            # For eager singleton:
            #   container_obj is the class (static field),
            #   contained_obj is an instance of that class
            if container_cls == contained_cls:
                singleton_classes.add(container_cls)

        if not singleton_classes:
            return []

        # --------------------------------------------------
        # 2. For each singleton class, find accessor methods
        #    We look for methods like "getInstance" on that class.
        # --------------------------------------------------
        results: List[DetectionResult] = []

        for singleton_cls in singleton_classes:
            accessor_methods: Set[str] = set()
            clients: Set[str] = set()

            # First pass: identify accessor method names
            for call in dyn_calls:
                callee_cls = facts.class_of(call.callee_obj)
                if callee_cls != singleton_cls:
                    continue

                # callee_meth format: "getInstance:1", "<clinit>:1", "log:1", etc.
                raw = call.callee_meth or ""
                meth_name = raw.split(":")[0]

                # Focus on "getInstance" style accessors.
                # (lowercase comparison for safety)
                if meth_name.lower() == "getinstance":
                    accessor_methods.add(meth_name)

            if not accessor_methods:
                # No accessor usage seen for this singleton candidate
                continue

            # Second pass: find clients that call those accessor methods
            accessor_lower = {m.lower() for m in accessor_methods}

            for call in dyn_calls:
                callee_cls = facts.class_of(call.callee_obj)
                if callee_cls != singleton_cls:
                    continue

                raw = call.callee_meth or ""
                meth_name = raw.split(":")[0]
                if meth_name.lower() not in accessor_lower:
                    continue

                caller_cls = facts.class_of(call.caller_obj)
                if not caller_cls:
                    continue
                if caller_cls == "SYSTEM":
                    continue
                if caller_cls == singleton_cls:
                    # Ignore self-calls if any
                    continue

                clients.add(caller_cls)

            # Build result for this singleton
            result = DetectionResult(
                pattern_name=self.pattern_name,
                roles={
                    "singleton_classes": [singleton_cls],
                    "accessor_methods": sorted(accessor_methods),
                    "clients": sorted(clients),
                },
            )
            results.append(result)

        return results
