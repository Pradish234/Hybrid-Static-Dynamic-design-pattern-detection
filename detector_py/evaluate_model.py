import os
import json
import joblib
import pandas as pd

from sklearn.metrics import (
    accuracy_score,
    precision_recall_fscore_support,
    classification_report,
    confusion_matrix,
)

from detector_py.predict_pattern import extract_features_from_relations


def main():
    # 🔹 1. Map: true_label -> relations.json path
    pattern_map = {
        "AbstractFactory": "output/abstractfactorypatterns/relations.json",
        "Adapter": "output/adapterpatterns/relations.json",
        "Bridge": "output/bridgepatterns/relations.json",
        "Builder": "output/builderpatterns/relations.json",
        "ChainOfResponsibility": "output/chainpatterns/relations.json",
        "Command": "output/commandpatterns/relations.json",
        "Composite": "output/compositepatterns/relations.json",
        "Decorator": "output/decoratorpatterns/relations.json",
        "Facade": "output/facadepatterns/relations.json",
        "FactoryMethod": "output/factorymethodpatterns/relations.json",
        "Flyweight": "output/flyweightpatterns/relations.json",
        "Interpreter": "output/interpreterpatterns/relations.json",
        "Iterator": "output/iteratorpatterns/relations.json",
        "Mediator": "output/mediatorpatterns/relations.json",
        "Memento": "output/mementopatterns/relations.json",
        "Observer": "output/observerpatterns/relations.json",
        "Prototype": "output/prototypepatterns/relations.json",
        "Proxy": "output/proxypatterns/relations.json",
        "Singleton": "output/singletonpatterns/relations.json",
        "State": "output/statepatterns/relations.json",
        "Strategy": "output/strategypatterns/relations.json",
        "TemplateMethod": "output/templatemethodpatterns/relations.json",
        "Visitor": "output/visitorpatterns/relations.json",
    }

    model_path = "models/pattern_classifier.joblib"
    bundle = joblib.load(model_path)
    model = bundle["model"]
    label_encoder = bundle["label_encoder"]
    feature_names = bundle["feature_names"]

    rows = []
    true_labels = []
    pred_labels = []

    print("=== Per-pattern predictions ===")
    for true_label, rel_path in pattern_map.items():
        if not os.path.exists(rel_path):
            print(f"[WARN] Missing relations file: {rel_path}")
            continue

        # 🔹 Extract features for this relations.json
        feats = extract_features_from_relations(rel_path)
        row = {f: float(feats.get(f, 0)) for f in feature_names}
        X = pd.DataFrame([row])

        # 🔹 Predict
        probs = model.predict_proba(X)[0]
        pred_idx = probs.argmax()
        pred_label = label_encoder.classes_[pred_idx]
        pred_prob = float(probs[pred_idx])

        correct = (pred_label == true_label)

        rows.append({
            "true_label": true_label,
            "pred_label": pred_label,
            "pred_prob": pred_prob,
            "correct": int(correct),
        })

        true_labels.append(true_label)
        pred_labels.append(pred_label)

        print(f"{true_label:25s} -> {pred_label:25s}  (prob={pred_prob:.4f})  "
              f"{'✅' if correct else '❌'}")

    # 🔹 2. Save detailed CSV like before
    os.makedirs("models", exist_ok=True)
    df = pd.DataFrame(rows)
    df.to_csv("models/eval_results.csv", index=False)
    print("\nSaved detailed results to models/eval_results.csv")

    if not rows:
        print("No samples evaluated – check your paths.")
        return

    # 🔹 3. Overall accuracy
    acc = accuracy_score(true_labels, pred_labels)
    print("\n=== Overall metrics ===")
    print("Top-1 accuracy: {:.3f}".format(acc))

    # 🔹 4. Precision / Recall / F1 (macro & weighted)
    prec_macro, rec_macro, f1_macro, _ = precision_recall_fscore_support(
        true_labels, pred_labels, average="macro", zero_division=0
    )
    prec_weighted, rec_weighted, f1_weighted, _ = precision_recall_fscore_support(
        true_labels, pred_labels, average="weighted", zero_division=0
    )

    print("Macro   – Precision: {:.3f}, Recall: {:.3f}, F1: {:.3f}"
          .format(prec_macro, rec_macro, f1_macro))
    print("Weighted – Precision: {:.3f}, Recall: {:.3f}, F1: {:.3f}"
          .format(prec_weighted, rec_weighted, f1_weighted))

    # 🔹 5. Full classification report (per-class P/R/F1)
    print("\n=== Classification report (per pattern) ===")
    # Use fixed label order from label encoder for consistency
    all_labels = list(label_encoder.classes_)
    # But restrict to labels actually present in true_labels to avoid empty rows
    used_labels = [lab for lab in all_labels if lab in set(true_labels)]

    print(classification_report(
        true_labels,
        pred_labels,
        labels=used_labels,
        target_names=used_labels,
        zero_division=0,
    ))

    # 🔹 6. Confusion matrix
    cm = confusion_matrix(true_labels, pred_labels, labels=used_labels)
    cm_df = pd.DataFrame(cm, index=[f"true_{l}" for l in used_labels],
                            columns=[f"pred_{l}" for l in used_labels])
    cm_path = "models/confusion_matrix.csv"
    cm_df.to_csv(cm_path)
    print(f"Confusion matrix saved to {cm_path}")


if __name__ == "__main__":
    main()
