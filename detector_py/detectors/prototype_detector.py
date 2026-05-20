from typing import List, Set, Dict
from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


class PrototypeDetector(PatternDetector):
    """
    Detects Prototype pattern instances.

    Roles reported:
      - prototype_interfaces
      - concrete_prototypes
      - factory_classes
      - clone_methods
      - clients
    """

    pattern_name = "Prototype"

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
        # 1. Find Prototype interface + its implementations
        #    Using interface_implementation
        # ---------------------------------------------
        prototype_interfaces: Set[str] = set()
        # map simple-name -> set(full names)
        proto_by_simple: Dict[str, Set[str]] = {}

        for impl in interface_impls:
            iface_simple = simple_name(impl.interface)
            if iface_simple == "Prototype":
                prototype_interfaces.add(impl.interface)
                impl_full = impl.implementation
                impl_simple = simple_name(impl_full)
                if impl_simple is None:
                    continue
                proto_by_simple.setdefault(impl_simple, set()).add(impl_full)

        # Collect all concrete prototypes (full names)
        concrete_prototypes: Set[str] = set()
        for fulls in proto_by_simple.values():
            concrete_prototypes.update(fulls)

        # If no prototypes found, nothing to do
        if not concrete_prototypes:
            return []

        # ---------------------------------------------
        # 2. Use dynamic calls to find:
        #    - clone methods on prototype classes
        #    - factory classes that call those clone methods
        # ---------------------------------------------
        factory_classes: Set[str] = set()
        clone_methods: Set[str] = set()

        for call in dyn_calls:
            callee_cls_full = facts.class_of(call.callee_obj)
            if not callee_cls_full:
                continue

            callee_simple = simple_name(callee_cls_full)
            if not callee_simple or callee_simple not in proto_by_simple:
                continue

            # Method name like "clonePrototype:1" -> "clonePrototype"
            meth_name = call.callee_meth.split(":", 1)[0]
            lower_meth = meth_name.lower()

            if not lower_meth.startswith("clone"):
                continue

            clone_methods.add(meth_name)

            caller_cls = facts.class_of(call.caller_obj)
            if caller_cls and caller_cls not in concrete_prototypes:
                factory_classes.add(caller_cls)

        # ---------------------------------------------
        # 3. Find clients:
        #    Classes that call get*/create*/clone* on factory classes
        # ---------------------------------------------
        clients: Set[str] = set()

        for call in dyn_calls:
            callee_cls_full = facts.class_of(call.callee_obj)
            if callee_cls_full not in factory_classes:
                continue

            meth_name = call.callee_meth.split(":", 1)[0].lower()
            if not (
                meth_name.startswith("get")
                or meth_name.startswith("create")
                or meth_name.startswith("clone")
            ):
                continue

            caller_cls = facts.class_of(call.caller_obj)
            if not caller_cls or caller_cls == "SYSTEM":
                continue
            if caller_cls in factory_classes or caller_cls in concrete_prototypes:
                continue

            clients.add(caller_cls)

        result = DetectionResult(
            pattern_name=self.pattern_name,
            roles={
                "prototype_interfaces": sorted(prototype_interfaces),
                "concrete_prototypes": sorted(concrete_prototypes),
                "factory_classes": sorted(factory_classes),
                "clone_methods": sorted(clone_methods),
                "clients": sorted(clients),
            },
        )

        return [result]
