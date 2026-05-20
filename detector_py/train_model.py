#!/usr/bin/env python3
"""
train_model.py — Option B (Hold-out Test Set)

Evaluates on unseen test data to avoid overfitting.
"""

import argparse
import joblib
import pandas as pd
import numpy as np
from pathlib import Path
import matplotlib.pyplot as plt

from sklearn.preprocessing import LabelEncoder
from sklearn.ensemble import RandomForestClassifier
from sklearn.model_selection import train_test_split, StratifiedKFold
from sklearn.metrics import (
    accuracy_score,
    precision_recall_fscore_support,
    confusion_matrix
)

# -------------------------------------------------
def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--features", required=True)
    parser.add_argument("--label_col", default="label")
    parser.add_argument("--out_dir", default="models")
    parser.add_argument("--results_dir", default="results")
    args = parser.parse_args()

    # ---------------- Load data ----------------
    df = pd.read_csv(args.features)

    y_raw = df[args.label_col]
    X = df.drop(columns=[args.label_col, "source_path"], errors="ignore")
    X = X.select_dtypes(include=[np.number])

    le = LabelEncoder()
    y = le.fit_transform(y_raw)
    class_names = le.classes_

    # ---------------- Train / Test Split ----------------
    X_train, X_test, y_train, y_test = train_test_split(
        X, y,
        test_size=0.30,
        stratify=y,
        random_state=42
    )

    # ---------------- Model ----------------
    clf = RandomForestClassifier(
        n_estimators=300,
        random_state=42,
        n_jobs=-1
    )

    clf.fit(X_train, y_train)

    # ---------------- Test Evaluation ----------------
    preds = clf.predict(X_test)

    results_dir = Path(args.results_dir)
    results_dir.mkdir(exist_ok=True)

    # ---------------- Confusion Matrix ----------------
    cm = confusion_matrix(y_test, preds)

    plt.figure(figsize=(10, 8))
    plt.imshow(cm, cmap="Blues")
    plt.title("Confusion Matrix (Test Set)")
    plt.colorbar()
    plt.xticks(range(len(class_names)), class_names, rotation=90)
    plt.yticks(range(len(class_names)), class_names)

    for i in range(cm.shape[0]):
        for j in range(cm.shape[1]):
            plt.text(j, i, cm[i, j], ha="center", va="center")

    plt.tight_layout()
    plt.savefig(results_dir / "confusion_matrix.png", dpi=300)
    plt.close()

    # ---------------- Per-class metrics ----------------
    precision, recall, f1, support = precision_recall_fscore_support(
        y_test, preds, zero_division=0
    )

    print("\n=== Class-wise Performance Metrics (TEST SET) ===")
    for i, cls in enumerate(class_names):
        cls_acc = cm[i, i] / support[i] if support[i] > 0 else 0
        print(f"Pattern: {cls}")
        print(f"  Accuracy : {cls_acc:.3f}")
        print(f"  Precision: {precision[i]:.3f}")
        print(f"  Recall   : {recall[i]:.3f}")
        print(f"  F1-score : {f1[i]:.3f}")
        print(f"  Support  : {support[i]}")
        print("-" * 35)

    # ---------------- Bar Chart ----------------
    x = np.arange(len(class_names))
    width = 0.25

    plt.figure(figsize=(14, 6))
    plt.bar(x - width, precision, width, label="Precision")
    plt.bar(x, recall, width, label="Recall")
    plt.bar(x + width, f1, width, label="F1-score")

    plt.xticks(x, class_names, rotation=45, ha="right")
    plt.ylabel("Score")
    plt.title("Class-wise Metrics (Test Set)")
    plt.legend()
    plt.tight_layout()
    plt.savefig(results_dir / "class_metrics_bar.png", dpi=300)
    plt.close()

    # ---------------- Save model ----------------
    out_dir = Path(args.out_dir)
    out_dir.mkdir(exist_ok=True)

    joblib.dump(
        {
            "model": clf,
            "label_encoder": le,
            "feature_names": list(X.columns)
        },
        out_dir / "pattern_classifier.joblib"
    )

    print("\n✅ Training & evaluation completed (Option B)")
    print("Metrics computed on unseen test data.")

if __name__ == "__main__":
    main()
