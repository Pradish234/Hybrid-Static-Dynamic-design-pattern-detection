"""
primitive_facts.py

A single place to store primitive relation facts extracted from
static+dynamic analysis (relations.json). This version adds a new
bucket `class_equal` for representing the "interface/class equality"
primitive relation that your guide calls "=".

This file aims to be backward-compatible with the existing code paths
that referenced attributes seen in your traces:
 - parent_child
 - interface_impls
 - interface_extends
 - static_methods
 - dynamic_method_calls
 - dynamic_field_writes
 - dyn_creator_instance

New:
 - class_equal   <-- list of pairs (a, b) or any representation showing equality

Utility:
 - from_relations_json(path): loads a relations.json into PrimitiveFacts
 - to_dict(): convert back to dict (useful for debugging / saving)
"""

import json
from typing import List, Dict, Any, Optional


class PrimitiveFacts:
    """
    Container for primitive relations extracted from relations.json
    and any additional derived/normalized facts.
    """

    def __init__(self):
        # existing buckets (kept names compatible with your repo traces)
        self.parent_child: List[Dict[str, Any]] = []
        # codebase used both 'interface_implementation' and 'interface_impls' in traces --
        # keep canonical name `interface_impls` and accept either key when loading.
        self.interface_impls: List[Dict[str, Any]] = []
        self.interface_extends: List[Dict[str, Any]] = []
        self.static_methods: List[Dict[str, Any]] = []
        self.dynamic_method_calls: List[Dict[str, Any]] = []
        self.dynamic_field_writes: List[Dict[str, Any]] = []
        # called dyn_creator_instance in traces
        self.dyn_creator_instance: List[Dict[str, Any]] = []

        # NEW bucket: class equality relations (the "=" primitive)
        # Represent equality as dicts like {"left": "<class-or-symbol>", "right": "<class-or-symbol>", "reason": optional}
        self.class_equal: List[Dict[str, Any]] = []

        # keep the raw relations.json content for reference if needed
        self._raw: Optional[Dict[str, Any]] = None

    # ---------- Loading helpers ----------
    @staticmethod
    def _get_list_safe(d: Dict[str, Any], key: str) -> List[Any]:
        val = d.get(key)
        if val is None:
            return []
        if isinstance(val, list):
            return val
        # if someone saved a different type, try to coerce
        return [val]

    @classmethod
    def from_relations_json(cls, path: str) -> "PrimitiveFacts":
        """
        Load relations.json produced by your extractors into a PrimitiveFacts object.

        The function is flexible about key names: it will accept either
        "interface_implementation" or "interface_impls" keys and populate
        the canonical attribute `interface_impls`.
        """
        pf = cls()
        try:
            with open(path, "r", encoding="utf-8") as fh:
                data = json.load(fh)
        except Exception as e:
            raise RuntimeError(f"Failed to read relations JSON at {path}: {e}")

        pf._raw = data

        # map known keys (support both versions)
        pf.parent_child = cls._get_list_safe(data, "parent_child")
        # some dumps use "interface_implementation" (singular form) or "interface_impls"
        if "interface_implementation" in data:
            pf.interface_impls = cls._get_list_safe(data, "interface_implementation")
        else:
            pf.interface_impls = cls._get_list_safe(data, "interface_impls")
        pf.interface_extends = cls._get_list_safe(data, "interface_extends")
        pf.static_methods = cls._get_list_safe(data, "static_methods")
        pf.dynamic_method_calls = cls._get_list_safe(data, "dynamic_method_calls")
        pf.dynamic_field_writes = cls._get_list_safe(data, "dynamic_field_writes")
        # dyn creator might appear as "dynamic_creator_instance" or "dyn_creator_instance"
        if "dynamic_creator_instance" in data:
            pf.dyn_creator_instance = cls._get_list_safe(data, "dynamic_creator_instance")
        elif "dyn_creator_instance" in data:
            pf.dyn_creator_instance = cls._get_list_safe(data, "dyn_creator_instance")
        else:
            pf.dyn_creator_instance = []

        # Try to infer class equality relations (if present)
        # Common places it might be found:
        # - explicit key "class_equal" (ideal, new extractor should emit this)
        # - implicit from interface_impls: multiple classes implementing same interface -> equality
        # - implicit from interface_extends / parent_child (rare)
        # We'll populate pf.class_equal from any detected sources.
        pf.class_equal = []

        if "class_equal" in data:
            pf.class_equal = cls._get_list_safe(data, "class_equal")
        else:
            # Derive equals from interface_impls: group implementations by interface
            # interface_impls entries may look like: {"interface": "I", "implementation": "pkg.Class"}
            impls = pf.interface_impls
            # some datasets used dicts, some used tuples; normalize
            # Build mapping: interface -> [implementations]
            iface_to_impls = {}
            for entry in impls:
                if not isinstance(entry, dict):
                    continue
                iface = entry.get("interface") or entry.get("iface") or entry.get("i")
                impl = entry.get("implementation") or entry.get("implementation_class") or entry.get("impl")
                if not iface or not impl:
                    continue
                iface_to_impls.setdefault(iface, []).append(impl)
            # For each interface that has multiple implementations, add pairwise equalities
            for iface, impl_list in iface_to_impls.items():
                if len(impl_list) > 1:
                    # add pairwise equality relations for the implementations (they share the interface)
                    n = len(impl_list)
                    for i in range(n):
                        for j in range(i + 1, n):
                            pf.class_equal.append({
                                "left": impl_list[i],
                                "right": impl_list[j],
                                "reason": f"share_interface:{iface}"
                            })

        # final defensive fallback: if nothing found, keep empty list
        if pf.class_equal is None:
            pf.class_equal = []

        return pf

    # ---------- Utility ----------
    def to_dict(self) -> Dict[str, Any]:
        """
        Convert contents back to a dict (useful for debugging or saving).
        """
        return {
            "parent_child": self.parent_child,
            "interface_impls": self.interface_impls,
            "interface_extends": self.interface_extends,
            "static_methods": self.static_methods,
            "dynamic_method_calls": self.dynamic_method_calls,
            "dynamic_field_writes": self.dynamic_field_writes,
            "dyn_creator_instance": self.dyn_creator_instance,
            "class_equal": self.class_equal,
            "_raw": self._raw,
        }

    def debug_summary(self) -> str:
        """
        Short textual summary for logging/debugging.
        """
        parts = [
            f"parent_child: {len(self.parent_child)}",
            f"interface_impls: {len(self.interface_impls)}",
            f"interface_extends: {len(self.interface_extends)}",
            f"static_methods: {len(self.static_methods)}",
            f"dynamic_method_calls: {len(self.dynamic_method_calls)}",
            f"dynamic_field_writes: {len(self.dynamic_field_writes)}",
            f"dyn_creator_instance: {len(self.dyn_creator_instance)}",
            f"class_equal: {len(self.class_equal)}",
        ]
        return ", ".join(parts)


# Convenience wrapper for other modules that previously instantiated
# a PrimitiveFacts-like object directly from a path.
def load_facts_from_json(path: str) -> PrimitiveFacts:
    """
    Backwards-compatible loader wrapper.
    """
    return PrimitiveFacts.from_relations_json(path)


# If run as script, do a small test / demo load (no side-effects).
if __name__ == "__main__":
    import sys
    if len(sys.argv) < 2:
        print("Usage: python primitive_facts.py <relations.json>")
        sys.exit(1)
    path = sys.argv[1]
    pf = load_facts_from_json(path)
    print("Loaded primitive facts summary:")
    print(pf.debug_summary())
    # print sample of class equality relations
    if pf.class_equal:
        print("\nSample class equality relations (first 10):")
        for e in pf.class_equal[:10]:
            print(" ", e)
    else:
        print("\nNo class equality relations found in input.")
