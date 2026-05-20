from typing import Dict, List, Set, Tuple

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


class AdapterDetector(PatternDetector):
    """
    Detects Adapter pattern using the paper-style spec:

      x.m -> ^y.n       (client calls adapter's target method)
      ^w ◊- z           (adapter aggregates/contains adaptee)
      ^w.n -> ^z.p      (adapter method forwards call to adaptee)

    We work mainly at object level:
      - adapter_obj contains adaptee_obj               (field write)
      - adapter_obj.n calls adaptee_obj.p             (dyn call)
      - some client_obj.m calls adapter_obj.n         (dyn call)

    Then we lift to class level:
      - adapter_class, adaptee_class, client_classes
      - target_interfaces (from static, using simple class names)
    """

    pattern_name = "Adapter"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        results: List[DetectionResult] = []

        # --- 0) Build helper: simple class name -> interfaces (ITarget, etc.) ---
        simple_to_ifaces: Dict[str, Set[str]] = {}
        for impl in facts.interface_impls:
            impl_cls = impl.implementation  # e.g. "adapterpattern.RectangleAdapter"
            simple = impl_cls.split(".")[-1]
            simple_to_ifaces.setdefault(simple, set()).add(impl.interface)

        # --- 1) For each aggregation (adapter_obj ◊- adaptee_obj) ---
        # container_obj = adapter instance, contained_obj = adaptee instance
        # We'll collect per (adapter_cls, adaptee_cls).
        key_to_clients: Dict[Tuple[str, str], Set[str]] = {}
        key_to_methods: Dict[Tuple[str, str], Set[str]] = {}

        for fw in facts.dyn_field_writes:
            adapter_obj = fw.container_obj
            adaptee_obj = fw.contained_obj

            adapter_cls = facts.class_of(adapter_obj)
            adaptee_cls = facts.class_of(adaptee_obj)

            key = (adapter_cls, adaptee_cls)

            # --- 2) Find adapter->adaptee calls: adapter_obj.n -> adaptee_obj.p ---
            # i.e., same adapter_obj as caller, same adaptee_obj as callee
            adapter_methods: Set[str] = set()

            for call in facts.dyn_calls:
                if call.caller_obj == adapter_obj and call.callee_obj == adaptee_obj:
                    adapter_methods.add(call.caller_meth)  # n

            if not adapter_methods:
                # aggregation exists but no forwarding calls → not an Adapter
                continue

            # --- 3) For each such method n, find client calls x.m -> adapter_obj.n ---
            client_classes: Set[str] = set()
            used_methods: Set[str] = set()

            for call in facts.dyn_calls:
                if call.callee_obj == adapter_obj and call.callee_meth in adapter_methods:
                    if call.caller_obj == adapter_obj or call.caller_obj == "SYSTEM":
                        continue  # ignore self/SYSTEM
                    client_cls = facts.class_of(call.caller_obj)
                    client_classes.add(client_cls)
                    used_methods.add(call.callee_meth)

            if not client_classes:
                # no client calling the adapter method(s)
                continue

            key_to_clients.setdefault(key, set()).update(client_classes)
            key_to_methods.setdefault(key, set()).update(used_methods)

        # --- 4) Build DetectionResult per (adapter_cls, adaptee_cls) ---
        for (adapter_cls, adaptee_cls), clients in key_to_clients.items():
            # attempt to find target interface from static mapping
            simple_adapter = adapter_cls.split(".")[-1]
            target_ifaces = simple_to_ifaces.get(simple_adapter, set())

            roles = {
                "adapter_classes": [adapter_cls],
                "adaptee_classes": [adaptee_cls],
                "clients": sorted(clients),
            }
            if target_ifaces:
                roles["target_interfaces"] = sorted(target_ifaces)

            results.append(
                DetectionResult(
                    pattern_name=self.pattern_name,
                    roles=roles,
                )
            )

        return results
