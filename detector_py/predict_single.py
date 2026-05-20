# detector_py/predict_single.py
import sys
import os
import joblib
import pandas as pd
from detector_py.predict_pattern import extract_features_from_relations

def load_bundle():
    bundle = joblib.load(os.path.join("models", "pattern_classifier.joblib"))
    return bundle

def main(rel_path):
    if not os.path.exists(rel_path):
        print("File not found:", rel_path)
        return 2
    bundle = load_bundle()
    model = bundle["model"]
    label_encoder = bundle["label_encoder"]
    feature_names = bundle["feature_names"]

    feats = extract_features_from_relations(rel_path)
    row = {f: float(feats.get(f, 0)) for f in feature_names}
    X = pd.DataFrame([row])
    probs = model.predict_proba(X)[0]
    order = probs.argsort()[::-1]
    print("Top predictions:")
    for i in order[:5]:
        print(f"  {label_encoder.classes_[i]}  prob={probs[i]:.4f}")
    print("Best:", label_encoder.classes_[int(order[0])], probs[int(order[0])])
    return 0

if __name__ == "__main__":
    if len(sys.argv) != 2:
        print("Usage: python predict_single.py path/to/relations.json")
        sys.exit(2)
    sys.exit(main(sys.argv[1]))
