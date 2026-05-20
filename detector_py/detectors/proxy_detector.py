from typing import List, Set, Dict
from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


class ProxyDetector(PatternDetector):
    """
    Detects Proxy pattern instances.

    Roles reported:
      - subject_interfaces   (e.g., Image)
      - subject_classes      (real subjects, e.g., RealImage)
      - proxy_classes        (e.g., ProxyImage)
      - clients              (e.g., ProxyDemo)
    """

    pattern_name = "Proxy"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        dyn_calls = facts.dyn_calls
        interface_impls = getattr(facts, "interface_impls", [])

        # ---------------------------------------------
        # Helper: "a.b.C" -> "C"
        # ---------------------------------------------
        def simple_name(full: str | None) -> str | None:
            if not full:
                return None
            return full.split(".")[-1]

        # ---------------------------------------------
        # 1. Find Image-like subject interface + impls
        #    Using interface_implementation primitives
        # ---------------------------------------------
        subject_interfaces: Set[str] = set()
        # map simple class name -> set of full names that implement Image
        impls_by_simple: Dict[str, Set[str]] = {}

        for impl in interface_impls:
            iface_simple = simple_name(impl.interface)
            # We key off the classic "Image" name here, but this
            # will also work for other code that uses that name.
            if iface_simple == "Image":
                subject_interfaces.add(impl.interface)
                impl_full = impl.implementation
                impl_simple = simple_name(impl_full)
                if impl_simple is None:
                    continue
                impls_by_simple.setdefault(impl_simple, set()).add(impl_full)

        # If we never saw an Image-like interface, nothing to do
        if not subject_interfaces or not impls_by_simple:
            return []

        all_impl_full_names: Set[str] = set()
        for fulls in impls_by_simple.values():
            all_impl_full_names.update(fulls)

        # ---------------------------------------------
        # 2. Use dynamic calls to find delegation:
        #    Proxy (caller) -> RealSubject (callee)
        # ---------------------------------------------
        proxy_simple: Set[str] = set()
        real_simple: Set[str] = set()

        for call in dyn_calls:
            callee_cls_full = facts.class_of(call.callee_obj)
            caller_cls_full = facts.class_of(call.caller_obj)
            if not callee_cls_full or not caller_cls_full:
                continue

            caller_s = simple_name(caller_cls_full)
            callee_s = simple_name(callee_cls_full)
            if not caller_s or not callee_s:
                continue

            # We only care about delegation between two implementations
            # of the same subject interface (Image).
            if caller_s in impls_by_simple and callee_s in impls_by_simple and caller_s != callee_s:
                # Interpret caller as Proxy, callee as RealSubject
                proxy_simple.add(caller_s)
                real_simple.add(callee_s)

        if not proxy_simple:
            # No delegation between impls -> no proxy detected
            return []

        # ---------------------------------------------
        # 3. Map simple names back to full class names
        # ---------------------------------------------
        proxy_classes: Set[str] = set()
        subject_classes: Set[str] = set()

        for s in proxy_simple:
            proxy_classes.update(impls_by_simple.get(s, set()))
        for s in real_simple:
            subject_classes.update(impls_by_simple.get(s, set()))

        # ---------------------------------------------
        # 4. Find clients:
        #    Classes that call methods on proxy classes
        # ---------------------------------------------
        proxy_simples = set(proxy_simple)
        clients: Set[str] = set()

        for call in dyn_calls:
            callee_cls_full = facts.class_of(call.callee_obj)
            if not callee_cls_full:
                continue

            callee_s = simple_name(callee_cls_full)
            if callee_s not in proxy_simples:
                continue

            caller_cls_full = facts.class_of(call.caller_obj)
            if not caller_cls_full:
                continue
            if caller_cls_full == "SYSTEM":
                continue
            # Ignore internal calls from the proxy / real themselves
            if caller_cls_full in all_impl_full_names:
                continue

            clients.add(caller_cls_full)

        result = DetectionResult(
            pattern_name=self.pattern_name,
            roles={
                "subject_interfaces": sorted(subject_interfaces),
                "subject_classes": sorted(subject_classes),
                "proxy_classes": sorted(proxy_classes),
                "clients": sorted(clients),
            },
        )

        return [result]
