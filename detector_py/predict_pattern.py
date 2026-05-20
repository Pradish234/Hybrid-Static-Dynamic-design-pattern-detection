from detector_py.feature_extractor import extract_features_from_relations
from detector_py.rule_engine import RuleEngine


def predict_from_relations(relations_json_path, top_k=3):
    """
    Entry point used by Flask UI.
    Rule-based prediction (deterministic).
    """

    # -------------------------------
    # Feature extraction (DEBUG ONLY)
    # -------------------------------
    features = extract_features_from_relations(relations_json_path)

    print("\n🔍 DEBUG FEATURE VECTOR")
    for k, v in features.items():
        print(f"{k}: {v}")
    print("-" * 40)

    # -------------------------------
    # Rule Engine
    # -------------------------------
    engine = RuleEngine(relations_json_path)
    results = engine.predict_top_k(top_k)

    return results
