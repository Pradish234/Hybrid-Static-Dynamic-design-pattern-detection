from typing import List, Set

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


class MementoDetector(PatternDetector):
    pattern_name = "Memento"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        # -------------------------
        # 1. Find Memento classes
        #    - from instance_obj types that look like a Memento
        # -------------------------
        memento_classes: Set[str] = set()

        for dci in facts.creators:
            inst_cls = facts.class_of(dci.instance_obj)

            # Skip non-class things like "<void>", "3", etc.
            if not inst_cls or "." not in inst_cls:
                continue

            simple = inst_cls.split(".")[-1].lower()

            # must look like "Memento", but NOT "MementoDemo", "MementoTest", etc (you can relax later)
            if simple.startswith("memento") and not simple.endswith("demo"):
                memento_classes.add(inst_cls)

        # Also look at dynamic calls: any constructor / method on a Memento-like class
        for call in facts.dyn_calls:
            callee_cls = facts.class_of(call.callee_obj)
            if not callee_cls or "." not in callee_cls:
                continue

            simple = callee_cls.split(".")[-1].lower()
            if simple.startswith("memento") and not simple.endswith("demo"):
                memento_classes.add(callee_cls)

        if not memento_classes:
            return []

        # -------------------------
        # 2. Find Originator classes
        #    - classes that create or use Mementos directly
        # -------------------------
        originator_classes: Set[str] = set()

        # (a) creator of a Memento instance
        for dci in facts.creators:
            inst_cls = facts.class_of(dci.instance_obj)
            if inst_cls in memento_classes:
                creator_cls = facts.class_of(dci.creator_obj)
                if creator_cls and creator_cls not in memento_classes:
                    originator_classes.add(creator_cls)

        # (b) any class that calls Memento methods (e.g., constructor, getters)
        for call in facts.dyn_calls:
            callee_cls = facts.class_of(call.callee_obj)
            if callee_cls in memento_classes:
                caller_cls = facts.class_of(call.caller_obj)
                if caller_cls and caller_cls not in memento_classes:
                    originator_classes.add(caller_cls)

        if not originator_classes:
            return []

        # -------------------------
        # 3. Find Caretaker classes
        #    - classes that call originator.save(...) or originator.restore(...)
        # -------------------------
        caretaker_classes: Set[str] = set()
        originator_set = set(originator_classes)

        for call in facts.dyn_calls:
            callee_cls = facts.class_of(call.callee_obj)
            if callee_cls not in originator_set:
                continue

            # method name without the :index
            callee_meth_name = call.callee_meth.split(":", 1)[0]

            if callee_meth_name.startswith("save") or callee_meth_name.startswith("restore"):
                caller_cls = facts.class_of(call.caller_obj)
                if (
                    caller_cls
                    and caller_cls not in originator_set
                    and caller_cls not in memento_classes
                ):
                    caretaker_classes.add(caller_cls)

        # -------------------------
        # 4. Find Client classes
        #    - classes that call caretaker methods, but are not
        #      originator / caretaker / memento themselves
        # -------------------------
        clients: Set[str] = set()

        for call in facts.dyn_calls:
            callee_cls = facts.class_of(call.callee_obj)
            if callee_cls not in caretaker_classes:
                continue

            caller_cls = facts.class_of(call.caller_obj)
            if not caller_cls:
                continue

            if (
                caller_cls not in caretaker_classes
                and caller_cls not in originator_classes
                and caller_cls not in memento_classes
            ):
                clients.add(caller_cls)

        # -------------------------
        # 5. Build result
        # -------------------------
        if not originator_classes:
            return []

        result = DetectionResult(
            pattern_name=self.pattern_name,
            roles={
                "memento_classes": sorted(memento_classes),
                "originator_classes": sorted(originator_classes),
                "caretaker_classes": sorted(caretaker_classes),
                "clients": sorted(clients),
            },
        )
        return [result]
