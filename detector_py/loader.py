import json
from pathlib import Path
from typing import Union

from .models import (
    ParentChild,
    InterfaceImplementation,
    StaticMethod,
    DynamicMethodCall,
    DynamicFieldWrite,
    DynamicCreatorInstance,
    PrimitiveFacts,
)


def load_primitive_facts(json_path: Union[str, Path]) -> PrimitiveFacts:
    json_path = Path(json_path)
    with json_path.open("r", encoding="utf-8") as f:
        data = json.load(f)

    facts = PrimitiveFacts()

    for pc in data.get("parent_child", []):
        facts.parent_children.append(ParentChild(pc["parent"], pc["child"]))

    for ii in data.get("interface_implementation", []):
        facts.interface_impls.append(InterfaceImplementation(ii["interface"], ii["implementation"]))

    for sm in data.get("static_methods", []):
        facts.static_methods.append(StaticMethod(sm["class"], sm["method"]))

    for dc in data.get("dynamic_method_calls", []):
        facts.dyn_calls.append(
            DynamicMethodCall(
                dc["caller_obj"],
                dc["caller_meth"],
                dc["callee_obj"],
                dc["callee_meth"],
            )
        )

    for dfw in data.get("dynamic_field_writes", []):
        facts.dyn_field_writes.append(
            DynamicFieldWrite(
                dfw["container_obj"],
                dfw["contained_obj"],
            )
        )

    for dci in data.get("dynamic_creator_instance", []):
        facts.creators.append(
            DynamicCreatorInstance(
                dci["creator_obj"],
                dci["creator_meth"],
                dci["instance_obj"],
                dci["returned_flag"],
            )
        )

    facts.build_indexes()
    return facts
