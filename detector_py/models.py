from dataclasses import dataclass, field
from typing import List, Dict, Tuple, Optional


@dataclass
class ParentChild:
    parent: str
    child: str


@dataclass
class InterfaceImplementation:
    interface: str
    implementation: str


@dataclass
class StaticMethod:
    cls: str
    method: str


@dataclass
class DynamicMethodCall:
    caller_obj: str
    caller_meth: str
    callee_obj: str
    callee_meth: str


@dataclass
class DynamicFieldWrite:
    container_obj: str
    contained_obj: str


@dataclass
class DynamicCreatorInstance:
    creator_obj: str
    creator_meth: str
    instance_obj: str
    returned_flag: str


def _class_of(obj: str) -> str:
    """
    Convert 'sortingstrategy.SortContext:1' -> 'sortingstrategy.SortContext'
    or just return obj if there is no ':'.
    """
    if ':' in obj:
        return obj.split(':', 1)[0]
    # for primitives like '3' we just return as-is
    return obj


@dataclass
class PrimitiveFacts:
    parent_children: List[ParentChild] = field(default_factory=list)
    interface_impls: List[InterfaceImplementation] = field(default_factory=list)
    static_methods: List[StaticMethod] = field(default_factory=list)
    dyn_calls: List[DynamicMethodCall] = field(default_factory=list)
    dyn_field_writes: List[DynamicFieldWrite] = field(default_factory=list)
    creators: List[DynamicCreatorInstance] = field(default_factory=list)

    # Convenience indexes (filled by build_indexes)
    interface_to_impls: Dict[str, List[str]] = field(default_factory=dict)
    class_to_interfaces: Dict[str, List[str]] = field(default_factory=dict)
    class_fields: Dict[str, List[str]] = field(default_factory=dict)  # class -> field types
    class_calls: Dict[str, List[Tuple[str, str]]] = field(default_factory=dict)  # class -> [(callee_class, method)]
    obj_to_class: Dict[str, str] = field(default_factory=dict)

    def build_indexes(self) -> None:
        # interface <-> implementation
        for impl in self.interface_impls:
            self.interface_to_impls.setdefault(impl.interface, []).append(impl.implementation)
            self.class_to_interfaces.setdefault(impl.implementation, []).append(impl.interface)

        # object -> class map from creator instances
        for c in self.creators:
            # instance_obj is usually 'sortingstrategy.SortContext:1'
            cls = _class_of(c.instance_obj)
            if cls != c.instance_obj:  # looks like a real object id
                self.obj_to_class[c.instance_obj] = cls

        # field writes: container class has field of type contained class
        for fw in self.dyn_field_writes:
            container_cls = _class_of(fw.container_obj)
            contained_cls = _class_of(fw.contained_obj)
            self.class_fields.setdefault(container_cls, []).append(contained_cls)

        # dynamic calls: record per caller class which classes/methods it calls
        for call in self.dyn_calls:
            caller_cls = _class_of(call.caller_obj)
            callee_cls = _class_of(call.callee_obj)
            self.class_calls.setdefault(caller_cls, []).append((callee_cls, call.callee_meth))

    @staticmethod
    def class_of(obj: str) -> str:
        return _class_of(obj)
