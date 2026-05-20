#!/usr/bin/env python3
"""
run_all_with_pmart.py

- Find relations.json under:
    - output/*/relations.json
    - output_pmart/**/relations.json  (recursive)
- Uses detector_py/feature_extractor.py to extract features and append to a combined CSV.
- Optionally uses detector_py/pmart_label_map.json to map pmart project -> true_label.
"""

import glob
import os
import subprocess
import json

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..'))
FE_PATH = os.path.join(ROOT, 'detector_py', 'feature_extractor.py')
OUT_CSV = os.path.join(ROOT, 'pattern_features.csv')
PMART_MAP = os.path.join(ROOT, 'detector_py', 'pmart_label_map.json')  # optional mapping file

def find_relations():
    patterns = []
    # regular output/*/relations.json
    patterns += glob.glob(os.path.join(ROOT, 'output', '*', 'relations.json'))
    # recursive output_pmart/**/relations.json
    patterns += glob.glob(os.path.join(ROOT, 'output_pmart', '**', 'relations.json'), recursive=True)
    # also include output_pmart/*/relations.json (non-recursive) in case
    patterns += glob.glob(os.path.join(ROOT, 'output_pmart', '*', 'relations.json'))
    # deduplicate and sort
    return sorted(list(dict.fromkeys(patterns)))

def load_pmart_map():
    if os.path.exists(PMART_MAP):
        with open(PMART_MAP, 'r', encoding='utf-8') as fh:
            return json.load(fh)
    return {}

def guess_pattern_name_from_folder(rel_path, pmart_map):
    folder = os.path.basename(os.path.dirname(rel_path))  # immediate parent folder name
    parent_of_parent = os.path.basename(os.path.dirname(os.path.dirname(rel_path)))
    # If this relation came from output_pmart/<project>/relations.json, parent_of_parent == output_pmart
    # Use mapping if present
    # Try keys: "output_pmart/<project>" or just "<project>"
    rel_key1 = os.path.join(parent_of_parent, folder)  # e.g. output_pmart/MyProj
    rel_key2 = folder
    if rel_key1 in pmart_map:
        return pmart_map[rel_key1]
    if rel_key2 in pmart_map:
        return pmart_map[rel_key2]

    # Otherwise: if folder ends with "patterns" -> derive label from it (observerpatterns -> Observer)
    if folder.lower().endswith('patterns'):
        label = folder[:-8]
    else:
        label = folder

    # prettify: snake/camel -> TitleCase-ish
    # Replace non-alphanumeric with underscore then Title-case parts
    safe = ''.join([c if c.isalnum() else '_' for c in label])
    parts = [p for p in safe.split('_') if p]
    pretty = ''.join([p.capitalize() for p in parts]) if parts else label
    return pretty

def run_feature_extractor(rel, pattern_name):
    cmd = ['python', FE_PATH, '--relations', rel, '--pattern_name', pattern_name, '--output_csv', OUT_CSV]
    print("RUN:", ' '.join(cmd))
    res = subprocess.run(cmd, cwd=ROOT)
    return res.returncode == 0

def main():
    if not os.path.exists(FE_PATH):
        print("[ERROR] feature_extractor.py not found at:", FE_PATH)
        return

    rels = find_relations()
    if not rels:
        print("[WARN] No relations.json files found under output/ or output_pmart/")
        return

    # start fresh combined CSV
    if os.path.exists(OUT_CSV):
        print("[INFO] Removing existing combined csv:", OUT_CSV)
        os.remove(OUT_CSV)

    pmart_map = load_pmart_map()
    if pmart_map:
        print("[INFO] Loaded pmart label mapping (detector_py/pmart_label_map.json)")

    failures = []
    for rel in rels:
        pattern_name = guess_pattern_name_from_folder(rel, pmart_map)
        ok = run_feature_extractor(rel, pattern_name)
        if not ok:
            failures.append(rel)

    print("\nDone. Combined features at:", OUT_CSV)
    if failures:
        print("[WARN] Some relations failed:", failures)
    else:
        print("All relations processed successfully.")
    print("Per-pattern CSVs in: features/")

if __name__ == '__main__':
    main()
