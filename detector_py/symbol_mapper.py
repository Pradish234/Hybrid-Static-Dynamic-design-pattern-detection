#!/usr/bin/env python3
"""
symbol_mapper.py

Usage examples:
  # Map everything under output/ (all patterns / all samples)
  python symbol_mapper.py --root output --all

  # Map a single pattern folder (contains one or many sample subfolders)
  python symbol_mapper.py --root output --pattern abstractfactorypatterns

  # Map a specific sample relations.json (folder+sample folder name)
  python symbol_mapper.py --root output --pattern abstractfactorypatterns --sample AbstractFactory_03

Outputs:
  - For each <root>/<pattern>/<sample>/relations.json you get:
      mapped_relations.json   (symbolic relations)
      legend.json             (mapping legend: classes -> U/V..., objects -> u/v..., interfaces -> ∧U...)
"""
import argparse
import json
import os
import re
from pathlib import Path
from collections import OrderedDict

# --- Helper symbol generators ---
UPPER_LETTERS = [chr(i) for i in range(ord('U'), ord('Z')+1)] + \
                [chr(i) for i in range(ord('A'), ord('T')+1)]  # fallback after Z
LOWER_LETTERS = [chr(i) for i in range(ord('u'), ord('z')+1)] + \
                [chr(i) for i in range(ord('a'), ord('t')+1)]

def gen_upper_symbol(i):
    # returns U, V, W, X, Y, Z, A, B ... fallback
    if i < len(UPPER_LETTERS):
        return UPPER_LETTERS[i]
    return f"U{i}"

def gen_lower_symbol(i):
    if i < len(LOWER_LETTERS):
        return LOWER_LETTERS[i]
    return f"u{i}"

# --- Extraction helpers ---
OBJ_METHOD_RE = re.compile(r"^(.+?)(?::\d+)?#?(.*)$")
# This will handle forms like:
#   package.ClassName:1#method:1  -> groups: (package.ClassName:1, method:1) but we want before '#' split
# We'll apply logic: prefer colon-splitting for object id; then '#' for method.

def split_obj_method(token: str):
    # returns (obj_or_class_token, method_token_or_empty)
    # token could be:
    #   ClassName
    #   package.ClassName
    #   package.ClassName:1
    #   package.ClassName:1#method:1
    #   package.ClassName#<init>
    if token is None:
        return ("", "")
    # if contains '#', split on first '#'
    if '#' in token:
        left, right = token.split('#', 1)
        return (left, right)
    # else maybe method absent:
    return (token, "")

def normalize_class_key(tok: str):
    # convert object token like "pkg.ClassName:1" => "pkg.ClassName"
    if tok is None:
        return ""
    if ':' in tok:
        return tok.split(':', 1)[0]
    return tok

def is_system(tok: str):
    return tok == "SYSTEM" or tok == "System" or tok == "<SYSTEM>"

# --- Mapping function for a single relations.json file ---
def map_relations_file(rel_json_path: Path, out_mapped_name="mapped_relations.json"):
    rel_json_path = Path(rel_json_path)
    if not rel_json_path.exists():
        raise FileNotFoundError(rel_json_path)

    base_dir = rel_json_path.parent

    with rel_json_path.open('r', encoding='utf-8') as f:
        data = json.load(f)

    # gather unique class names:
    class_names = set()
    interface_names = set()
    object_instances = OrderedDict()  # preserve order seen

    # helper to collect class names from various sections
    def collect_from_string(s):
        if not s:
            return
        # remove trivial tokens
        if is_system(s):
            return
        # remove numeric instance suffix if present
        c = normalize_class_key(s)
        class_names.add(c)

    # parent_child
    for pc in data.get("parent_child", []):
        collect_from_string(pc.get("parent"))
        collect_from_string(pc.get("child"))

    # interface_implementation
    for iface in data.get("interface_implementation", []):
        iface_name = iface.get("interface")
        impl_name = iface.get("implementation")
        if iface_name:
            interface_names.add(iface_name)
        collect_from_string(impl_name)

    # interface_extends
    for ie in data.get("interface_extends", []):
        collect_from_string(ie.get("parent_interface"))
        collect_from_string(ie.get("child_interface"))

    # static_methods
    for sm in data.get("static_methods", []):
        collect_from_string(sm.get("class"))

    # class equality entries if present (custom field name 'class_equal' or 'class_equal_relations')
    for ce in data.get("class_equal", []) if "class_equal" in data else []:
        left = ce.get("left") if isinstance(ce, dict) else None
        right = ce.get("right") if isinstance(ce, dict) else None
        collect_from_string(left)
        collect_from_string(right)

    # dynamic calls
    for call in data.get("dynamic_method_calls", []):
        cobj = call.get("caller_obj")
        callee = call.get("callee_obj")
        collect_from_string(cobj)
        collect_from_string(callee)

        # also collect contained object in creator entries as object tokens
        # (we will also collect instance-level tokens below)

    # field writes
    for fw in data.get("dynamic_field_writes", []):
        collect_from_string(fw.get("container_obj"))
        collect_from_string(fw.get("contained_obj"))

    # creator instances
    for cr in data.get("dynamic_creator_instance", []):
        collect_from_string(cr.get("creator_obj"))
        # instance may be class style or id; collect underlying class
        inst = cr.get("instance_obj")
        collect_from_string(inst)

    # Now collect object instances explicitly from dynamic entries (things with :number)
    def maybe_add_object(tok):
        if not tok:
            return
        if is_system(tok):
            return
        # if tok contains colon like 'pkg.ClassName:1' it's an object instance
        if ':' in tok:
            cls = tok.split(':', 1)[0]
            # add the instance string as-seen (include suffix) mapped to class
            if tok not in object_instances:
                object_instances[tok] = cls

    for call in data.get("dynamic_method_calls", []):
        maybe_add_object(call.get("caller_obj"))
        maybe_add_object(call.get("callee_obj"))

    for fw in data.get("dynamic_field_writes", []):
        maybe_add_object(fw.get("container_obj"))
        maybe_add_object(fw.get("contained_obj"))

    for cr in data.get("dynamic_creator_instance", []):
        maybe_add_object(cr.get("creator_obj"))
        maybe_add_object(cr.get("instance_obj"))

    # remove any empty / SYSTEM keys from class_names
    class_names = {c for c in class_names if c and not is_system(c)}

    # create deterministic sorted list for reproducible symbols
    sorted_classes = sorted(class_names)
    class_map = OrderedDict()
    for i, cname in enumerate(sorted_classes):
        class_map[cname] = gen_upper_symbol(i)

    # interfaces -> map to ∧ + letter (use separate counters appended to class list)
    sorted_ifaces = sorted(interface_names)
    iface_map = OrderedDict()
    for i, iname in enumerate(sorted_ifaces):
        # use ∧ + symbol from same generator (so not conflicting)
        sym = "∧" + gen_upper_symbol(i + len(sorted_classes))
        iface_map[iname] = sym

    # object instance mapping: lowercase symbols
    object_map = OrderedDict()
    for i, (inst_token, cls) in enumerate(object_instances.items()):
        object_map[inst_token] = gen_lower_symbol(i)

    # Now produce mapped structure
    mapped = {}

    # Small helper to map class token to symbol (class-level)
    def map_class_token(tok):
        if not tok:
            return ""
        if is_system(tok):
            return "SYSTEM"
        key = normalize_class_key(tok)
        if key in class_map:
            return class_map[key]
        if key in iface_map:
            return iface_map[key]
        # if unknown, add to class_map dynamically
        idx = len(class_map)
        sym = gen_upper_symbol(idx)
        class_map[key] = sym
        return sym

    # map object token (with colon) to lowercase symbol; if it's a class without colon, fallback to map_class_token
    def map_obj_token(tok):
        if not tok:
            return ""
        if is_system(tok):
            return "SYSTEM"
        if ':' in tok:
            if tok in object_map:
                return object_map[tok]
            # unknown instance seen: create a new object symbol
            idx = len(object_map)
            sym = gen_lower_symbol(idx)
            object_map[tok] = sym
            return sym
        # no colon -> treat as class-level reference
        return map_class_token(tok)

    # helper to combine obj/class mapping with method
    def attach_method(tok_obj, method_tok):
        # tok_obj may be 'pkg.Class' or 'pkg.Class:1' or 'SYSTEM'
        base_sym = map_obj_token(tok_obj) if ':' in tok_obj or not is_system(tok_obj) else "SYSTEM"
        # Decide whether to use class symbol (uppercase) or object symbol (lowercase)
        if ':' in tok_obj:
            # object instance
            sym = map_obj_token(tok_obj)
        else:
            sym = map_class_token(tok_obj)
        if not method_tok:
            return sym
        # method_tok might include colon suffix like 'main:1' or 'draw:3'
        return f"{sym}.{method_tok}"

    # Map each section
    # parent_child -> class symbols
    mapped["parent_child"] = []
    for pc in data.get("parent_child", []):
        p = map_class_token(pc.get("parent"))
        c = map_class_token(pc.get("child"))
        mapped["parent_child"].append({"parent": p, "child": c})

    # interface_implementation -> interface symbol (∧X) and class symbol
    mapped["interface_implementation"] = []
    for impl in data.get("interface_implementation", []):
        iface = impl.get("interface")
        implc = impl.get("implementation")
        iface_sym = iface_map.get(iface, "∧" + map_class_token(iface) if iface else "")
        impl_sym = map_class_token(implc)
        mapped["interface_implementation"].append({"interface": iface_sym, "implementation": impl_sym})

    # interface_extends
    mapped["interface_extends"] = []
    for ie in data.get("interface_extends", []):
        parent_iface = iface_map.get(ie.get("parent_interface"), "∧" + map_class_token(ie.get("parent_interface")))
        child_iface = iface_map.get(ie.get("child_interface"), "∧" + map_class_token(ie.get("child_interface")))
        mapped["interface_extends"].append({"parent_interface": parent_iface, "child_interface": child_iface})

    # static methods
    mapped["static_methods"] = []
    for sm in data.get("static_methods", []):
        cls = sm.get("class")
        meth = sm.get("method")
        mapped["static_methods"].append({"class": map_class_token(cls), "method": meth})

    # dynamic_method_calls
    mapped["dynamic_method_calls"] = []
    for call in data.get("dynamic_method_calls", []):
        caller_obj = call.get("caller_obj")
        caller_meth = call.get("caller_meth", "")
        callee_obj = call.get("callee_obj")
        callee_meth = call.get("callee_meth", "")

        # Represent as symbol.method (u.m or U.m depending on instance or class)
        caller = attach_method(caller_obj or "", caller_meth or "")
        callee = attach_method(callee_obj or "", callee_meth or "")

        # Also keep raw tokens as extra field for debugging
        mapped["dynamic_method_calls"].append({
            "caller_obj": caller,
            "caller_meth": caller_meth,
            "callee_obj": callee,
            "callee_meth": callee_meth,
            "_raw": {"caller_obj_raw": caller_obj, "callee_obj_raw": callee_obj}
        })

    # dynamic_field_writes
    mapped["dynamic_field_writes"] = []
    for fw in data.get("dynamic_field_writes", []):
        cont = fw.get("container_obj")
        cont_sym = map_obj_token(cont)
        contained = fw.get("contained_obj")
        contained_sym = map_obj_token(contained)
        mapped["dynamic_field_writes"].append({
            "container_obj": cont_sym,
            "contained_obj": contained_sym,
            "_raw": {"container_raw": cont, "contained_raw": contained}
        })

    # dynamic_creator_instance
    mapped["dynamic_creator_instance"] = []
    for cr in data.get("dynamic_creator_instance", []):
        creator = cr.get("creator_obj")
        creator_m = cr.get("creator_meth", "")
        instance = cr.get("instance_obj")
        returned = cr.get("returned_flag", "")

        creator_sym = attach_method(creator or "", creator_m or "")
        instance_sym = map_obj_token(instance) if instance else ""
        mapped["dynamic_creator_instance"].append({
            "creator_obj": creator_sym,
            "creator_meth": creator_m,
            "instance_obj": instance_sym,
            "returned_flag": returned,
            "_raw": {"creator_raw": creator, "instance_raw": instance}
        })

    # class_equal (if present)
    if "class_equal" in data:
        mapped["class_equal"] = []
        for ce in data.get("class_equal", []):
            left = ce.get("left")
            right = ce.get("right")
            reason = ce.get("reason", "")
            mapped["class_equal"].append({
                "left": map_class_token(left),
                "right": map_class_token(right),
                "reason": reason
            })

    # also keep original file name reference
    mapped["_source_file"] = str(rel_json_path)

    # create legend
    legend = {
        "classes": {cls: sym for cls, sym in class_map.items()},
        "interfaces": {iname: sym for iname, sym in iface_map.items()},
        "objects": {inst: sym for inst, sym in object_map.items()},
        "notes": "class symbols are uppercase (U,V,...). interface symbols prefixed with ∧. object symbols lowercase (u,v,...)."
    }

    # Save mapped_relations.json and legend.json
    out_mapped_path = base_dir / out_mapped_name
    legend_path = base_dir / "legend.json"

    with out_mapped_path.open('w', encoding='utf-8') as f:
        json.dump(mapped, f, indent=2, ensure_ascii=False)

    with legend_path.open('w', encoding='utf-8') as f:
        json.dump(legend, f, indent=2, ensure_ascii=False)

    return out_mapped_path, legend_path, legend

# --- Walk directories and apply mapping according to CLI args ---
def find_relations_files(root: Path, pattern: str=None, sample: str=None):
    """
    Search under root for relations.json paths.

    Folder layout expected:
      root/<pattern>/<sample>/relations.json
    or root/<pattern>/relations.json (if single sample)
    """
    out = []
    if pattern:
        pattern_dir = root / pattern
        if not pattern_dir.exists():
            return out
        # if sample provided, look for that specific subfolder
        if sample:
            candidate = pattern_dir / sample / "relations.json"
            if candidate.exists():
                out.append(candidate)
            else:
                # also support sample directly as relations.json file name under pattern dir
                candidate2 = pattern_dir / f"{sample}.json"
                if candidate2.exists():
                    out.append(candidate2)
            return out
        # no sample -> gather all relations.json under this pattern dir and its immediate children
        # search pattern_dir for relations.json files at depth 1 or 2
        for child in pattern_dir.iterdir():
            if child.is_dir():
                p = child / "relations.json"
                if p.exists():
                    out.append(p)
            elif child.is_file() and child.name == "relations.json":
                out.append(child)
        return out

    # no pattern => traverse all pattern folders under root
    for pattern_folder in root.iterdir():
        if not pattern_folder.is_dir():
            continue
        # gather relations.json in child folders OR direct file
        for child in pattern_folder.iterdir():
            if child.is_dir():
                p = child / "relations.json"
                if p.exists():
                    out.append(p)
            elif child.is_file() and child.name == "relations.json":
                out.append(child)

    # also handle case root/<pattern>/relations.json
    # (already covered by iterating files)
    return out

def main_cli():
    p = argparse.ArgumentParser(description="Symbol mapper for relations.json files")
    p.add_argument("--root", type=str, default="output", help="root output folder that contains pattern folders (default: output)")
    grp = p.add_mutually_exclusive_group(required=True)
    grp.add_argument("--all", action="store_true", help="process all patterns and all samples under root")
    grp.add_argument("--pattern", type=str, help="process only this pattern folder (e.g. abstractfactorypatterns)")
    p.add_argument("--sample", type=str, help="if provided, process only this sample subfolder under the pattern (e.g. AbstractFactory_03)")
    p.add_argument("--dry", action="store_true", help="dry run (list files that would be processed)")
    args = p.parse_args()

    root = Path(args.root)
    if not root.exists() or not root.is_dir():
        print(f"[ERR] root folder not found: {root}")
        return

    files = []
    if args.all:
        files = find_relations_files(root)
    else:
        files = find_relations_files(root, pattern=args.pattern, sample=args.sample)

    if not files:
        print("[WARN] No relations.json files found for given inputs.")
        return

    print(f"[INFO] Found {len(files)} relations.json files to process.")
    for fpath in files:
        print(f"\n--- Processing: {fpath} ---")
        try:
            mapped_path, legend_path, legend = map_relations_file(fpath)
            print(f"  -> wrote {mapped_path}")
            print(f"  -> wrote {legend_path}")
            # quick summary
            print(f"  Legend preview (first 5 classes): {list(legend['classes'].items())[:5]}")
        except Exception as e:
            print(f"  [ERROR] Failed to map {fpath}: {e}")

if __name__ == "__main__":
    main_cli()
