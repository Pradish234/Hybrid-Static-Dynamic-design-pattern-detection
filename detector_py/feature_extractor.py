# detector_py/feature_extractor.py

import json
import argparse


def extract_features_from_relations(relations_path):
    with open(relations_path, "r", encoding="utf-8") as f:
        data = json.load(f)

    parent_child = data.get("parent_child", [])
    interface_impl = data.get("interface_implementation", [])
    interface_ext = data.get("interface_extends", [])
    static_methods = data.get("static_methods", [])

    dyn_calls = data.get("dynamic_method_calls", [])
    dyn_fields = data.get("dynamic_field_writes", [])
    dyn_creator = data.get("dynamic_creator_instance", [])

    class_equal = data.get("class_equal", [])

    classes = set()
    interfaces = set()
    callers = set()
    callees = set()

    for r in parent_child:
        classes.add(r["parent"])
        classes.add(r["child"])

    for r in interface_impl:
        interfaces.add(r["interface"])
        classes.add(r["implementation"])

    for r in dyn_calls:
        callers.add(r["caller_obj"])
        callees.add(r["callee_obj"])

    features = {
        "n_parent_child": len(parent_child),
        "n_interface_impl": len(interface_impl),
        "n_interface_extends": len(interface_ext),
        "n_static_methods": len(static_methods),

        "n_dyn_calls": len(dyn_calls),
        "n_dyn_field_writes": len(dyn_fields),
        "n_dyn_creator": len(dyn_creator),

        "n_creator_instance_count": sum(
            1 for r in dyn_creator if r.get("returned_flag") == "1"
        ),

        "n_unique_classes": len(classes),
        "n_unique_interfaces": len(interfaces),
        "n_unique_callers": len(callers),
        "n_unique_callees": len(callees),
    }

    features["calls_per_class"] = (
        features["n_dyn_calls"] / features["n_unique_classes"]
        if features["n_unique_classes"] else 0.0
    )

    features["composition_ratio"] = (
        features["n_dyn_field_writes"] / features["n_dyn_calls"]
        if features["n_dyn_calls"] else 0.0
    )

    return features


# -------------------------------------------------
# CLI SUPPORT (THIS IS THE FIX)
# -------------------------------------------------
if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--relations", required=True)
    args = parser.parse_args()

    feats = extract_features_from_relations(args.relations)

    # IMPORTANT: print in CSV format
    for k, v in feats.items():
        print(f"{k},{v}")
