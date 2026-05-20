#!/usr/bin/env python3
"""
run_all_feature_extractor.py

Finds all relations.json under output/* and calls feature_extractor.py for each.
Collects features and writes a single CSV features/all_pattern_features.csv
"""

import subprocess, sys, json, csv
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent / "output_pmart"
OUT_DIR = HERE.parent / "features"
OUT_FILE = OUT_DIR / "all_pattern_features.csv"
EXTRACTOR = HERE / "feature_extractor.py"

if not EXTRACTOR.exists():
    print(f"[ERROR] feature_extractor.py not found at: {EXTRACTOR}")
    print("Please save feature_extractor.py in detector_py/ (see instructions).")
    sys.exit(2)

files = []
for pat in sorted(ROOT.iterdir()):
    if not pat.is_dir():
        continue
    # two possibilities:
    # 1) output/pattern/relations.json
    # 2) output/pattern/SAMPLE/relations.json  (multiple samples)
    direct = pat / "relations.json"
    if direct.exists():
        files.append(direct)
    # sample subfolders
    for sub in sorted(pat.iterdir()):
        if sub.is_dir():
            cand = sub / "relations.json"
            if cand.exists():
                files.append(cand)

files = sorted(files)
print(f"Found {len(files)} relations.json files to process.")

OUT_DIR.mkdir(parents=True, exist_ok=True)

rows = []
all_keys = set()

for f in files:
    print("Processing:", f)
    proc = subprocess.run([sys.executable, str(EXTRACTOR), "--relations", str(f)],
                           capture_output=True, text=True)
    if proc.returncode != 0:
        print("[ERROR] extractor failed for:", f)
        print("  stdout:", proc.stdout)
        print("  stderr:", proc.stderr)
        continue
    feat = {}
    for line in proc.stdout.splitlines():
        if not line.strip():
            continue
        if "," not in line:
            continue
        k, v = line.split(",", 1)
        try:
            feat[k] = float(v)
        except:
            try:
                feat[k] = int(v)
            except:
                feat[k] = v
    feat["source_path"] = str(f)
    # derive label (pattern name) from path: output/<pattern>/<sample>/relations.json
    parts = Path(f).parts
    # find "output" index
    try:
        out_idx = parts.index("output")
        # pattern folder is next element
        label = parts[out_idx + 1]
    except ValueError:
        label = parts[-3] if len(parts) >= 3 else "unknown"
    feat["label"] = label
    rows.append(feat)
    all_keys.update(feat.keys())

if not rows:
    print("[WARN] No successful feature rows collected. Exiting.")
    sys.exit(0)

# ensure deterministic header order:
header = sorted(k for k in all_keys if k != "source_path")
# put 'source_path' and 'label' at front
front = ["label", "source_path"]
final_header = front + [k for k in header if k not in front]

with OUT_FILE.open("w", newline="", encoding="utf-8") as fh:
    writer = csv.DictWriter(fh, fieldnames=final_header)
    writer.writeheader()
    for r in rows:
        # ensure all keys present
        row = {k: r.get(k, 0) for k in final_header}
        writer.writerow(row)

print("Wrote features to:", OUT_FILE)
print("Rows:", len(rows))
