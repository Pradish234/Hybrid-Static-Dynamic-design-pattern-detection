from typing import List, Dict, Set
from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


class StateDetector(PatternDetector):
    """
    Detects State pattern instances.

    Roles:
      - state_interfaces  (e.g., DocumentState)
      - state_classes     (e.g., DraftState, ModerationState, PublishedState)
      - context_classes   (e.g., DocumentContext)
      - clients           (e.g., StateDemo)
    """

    pattern_name = "State"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        # Dynamic data
        dyn_calls = facts.dyn_calls
        dyn_field_writes = facts.dyn_field_writes

        # Static interface-implementation pairs
        interface_impls = getattr(
            facts,
            "interface_impls",
            getattr(facts, "interface_implementation", []),
        )

        def simple_name(full: str | None) -> str | None:
            if not full:
                return None
            return full.split(".")[-1]

        # --------------------------------------------------
        # 1. Group implementations by interface (simple name)
        # --------------------------------------------------
        iface_to_impls: Dict[str, Set[str]] = {}
        iface_simple_to_full: Dict[str, str] = {}

        for ii in interface_impls:
            iface_full = ii.interface
            impl_full = ii.implementation

            iface_simple = simple_name(iface_full)
            if not iface_simple:
                continue

            iface_simple_to_full.setdefault(iface_simple, iface_full)
            iface_to_impls.setdefault(iface_simple, set()).add(impl_full)

        results: List[DetectionResult] = []

        # --------------------------------------------------
        # 2. For each interface with multiple implementations,
        #    treat it as a candidate State interface.
        # --------------------------------------------------
        for iface_simple, impls_full in iface_to_impls.items():
            # Need at least 2 states to be interesting as State pattern
            if len(impls_full) < 2:
                continue

            state_interface_full = iface_simple_to_full.get(iface_simple, iface_simple)
            state_classes: Set[str] = set(impls_full)
            state_simple_names: Set[str] = {
                simple_name(c) for c in state_classes if simple_name(c)
            }

            # --------------------------------------------------
            # 3. Find context classes:
            #    - Call methods on state classes (dyn_calls)
            #    - AND contain state objects as fields (dyn_field_writes)
            # --------------------------------------------------
            callers_of_states: Set[str] = set()
            containers_of_states: Set[str] = set()

            # Who calls methods on the state classes?
            for call in dyn_calls:
                callee_cls = facts.class_of(call.callee_obj)
                if not callee_cls:
                    continue

                if simple_name(callee_cls) in state_simple_names:
                    caller_cls = facts.class_of(call.caller_obj)
                    if caller_cls:
                        callers_of_states.add(caller_cls)

            # Who has fields referencing state objects?
            for fw in dyn_field_writes:
                container_cls = facts.class_of(fw.container_obj)
                contained_cls = facts.class_of(fw.contained_obj)
                if not container_cls or not contained_cls:
                    continue

                if simple_name(contained_cls) in state_simple_names:
                    containers_of_states.add(container_cls)

            context_classes: Set[str] = callers_of_states & containers_of_states
            if not context_classes:
                # This interface is not used like a State in this system
                continue

            # --------------------------------------------------
            # 4. Find clients:
            #    Classes that call methods on the context classes
            #    (excluding SYSTEM, context classes, and state classes).
            # --------------------------------------------------
            context_simple_names = {
                simple_name(c) for c in context_classes if simple_name(c)
            }
            clients: Set[str] = set()

            for call in dyn_calls:
                callee_cls = facts.class_of(call.callee_obj)
                caller_cls = facts.class_of(call.caller_obj)
                if not callee_cls or not caller_cls:
                    continue
                if caller_cls == "SYSTEM":
                    continue

                if simple_name(callee_cls) in context_simple_names:
                    # Caller uses the context
                    # Exclude context itself and state classes from clients
                    if (
                        caller_cls not in context_classes
                        and simple_name(caller_cls) not in state_simple_names
                    ):
                        clients.add(caller_cls)

            # --------------------------------------------------
            # 5. Build detection result
            # --------------------------------------------------
            result = DetectionResult(
                pattern_name=self.pattern_name,
                roles={
                    "state_interfaces": [state_interface_full],
                    "state_classes": sorted(state_classes),
                    "context_classes": sorted(context_classes),
                    "clients": sorted(clients),
                },
            )
            results.append(result)

        return results
