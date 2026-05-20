from typing import List, Set, Dict

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


class ObserverDetector(PatternDetector):
    pattern_name = "Observer"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        # -----------------------------------------
        # 1. Gather subject & observer interfaces
        # -----------------------------------------
        # We assume PrimitiveFacts gives us a list like:
        #   facts.interface_impls -> objects with .interface, .implementation
        subject_ifaces: Set[str] = set()
        observer_ifaces: Set[str] = set()

        for impl in facts.interface_impls:
            iface = impl.interface
            impl_cls = impl.implementation

            low = iface.lower()
            if "subject" in low:
                subject_ifaces.add(iface)
            if "observer" in low:
                observer_ifaces.add(iface)

        if not subject_ifaces or not observer_ifaces:
            return []

        # Map interface -> implementations
        subject_impls: Set[str] = set()
        observer_impls: Set[str] = set()

        for impl in facts.interface_impls:
            iface = impl.interface
            impl_cls = impl.implementation

            if iface in subject_ifaces:
                subject_impls.add(impl_cls)
            if iface in observer_ifaces:
                observer_impls.add(impl_cls)

        if not subject_impls or not observer_impls:
            return []

        # -----------------------------------------
        # 2. Find dynamic relations:
        #    - Subject.notify... -> Observer.update
        #    - Client -> Subject.register / notify
        # -----------------------------------------
        subject_classes = set(subject_impls)
        observer_classes = set(observer_impls)

        # For convenience, group method calls per (caller_cls, callee_cls)
        calls = facts.dyn_calls

        # Observed map: subject_class -> set(observer_classes actually notified)
        notified_observers: Dict[str, Set[str]] = {s: set() for s in subject_classes}

        # Which classes call subject.register*/attach* or notify*?
        client_candidates: Set[str] = set()

        for call in calls:
            caller_cls = facts.class_of(call.caller_obj)
            callee_cls = facts.class_of(call.callee_obj)
            if not caller_cls or not callee_cls:
                continue

            callee_meth = call.callee_meth.split(":", 1)[0]

            # Subject notifies observer: subject.notify* -> observer.update*
            if callee_cls in observer_classes:
                # Who is calling this observer?
                notifying_subject_cls = facts.class_of(call.caller_obj)
                if notifying_subject_cls in subject_classes and callee_meth.startswith("update"):
                    notified_observers[notifying_subject_cls].add(callee_cls)

            # Client calling subject.register*/attach*/addObserver or notify*
            if callee_cls in subject_classes:
                # methods like registerObserver, addObserver, attach, notifyObservers, etc.
                name = callee_meth.lower()
                if (
                    name.startswith("register")
                    or name.startswith("add")
                    or "observer" in name
                    or name.startswith("attach")
                    or name.startswith("notify")
                ):
                    if caller_cls != callee_cls:  # avoid treating subject as its own client
                        client_candidates.add(caller_cls)

        # Filter subjects that actually notify at least one observer
        real_subjects = {s for s, obs in notified_observers.items() if obs}

        if not real_subjects:
            return []

        # Restrict observers to the ones really notified
        real_observers: Set[str] = set()
        for s in real_subjects:
            real_observers |= notified_observers[s]

        # -----------------------------------------
        # 3. Final roles
        # -----------------------------------------
        subject_ifaces_sorted = sorted(subject_ifaces)
        observer_ifaces_sorted = sorted(observer_ifaces)

        subject_classes_sorted = sorted(real_subjects)
        observer_classes_sorted = sorted(real_observers)

        # Clients: callers of subject.register/notify that are not themselves subject or observer classes
        clients: Set[str] = set()
        for cls in client_candidates:
            if cls not in real_subjects and cls not in real_observers:
                clients.add(cls)

        clients_sorted = sorted(clients)

        result = DetectionResult(
            pattern_name=self.pattern_name,
            roles={
                "subject_interfaces": subject_ifaces_sorted,
                "subject_classes": subject_classes_sorted,
                "observer_interfaces": observer_ifaces_sorted,
                "observer_classes": observer_classes_sorted,
                "clients": clients_sorted,
            },
        )
        return [result]
