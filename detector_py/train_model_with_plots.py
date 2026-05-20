#!/usr/bin/env python3
"""
train_model_with_plots.py

Train a pattern classifier with stratified CV, save model bundle, and
produce images for a report:
 - confusion_matrix.png
 - class_metrics_bar.png (precision/recall/f1 per class)
 - cv_fold_accuracy.png (accuracy per fold)

Usage:
    python train_model_with_plots.py --features features/all_pattern_features.csv --label_col label --n_splits 10
"""

import os
import json
import argparse
from collections import defaultdict

import numpy as np
import pandas as pd
import joblib
import matplotlib.pyplot as plt

from sklearn.model_selection import StratifiedKFold
from sklearn.ensemble import AdaBoostClassifier, RandomForestClassifier
from sklearn.metrics import (
    accuracy_score,
    precision_recall_fscore_support,
    confusion_matrix,
    classification_report
)
from sklearn.preprocessing import LabelEncoder
from sklearn.pipeline import Pipeline
from sklearn.impute import SimpleImputer
from sklearn.preprocessing import StandardScaler

# -------------------------
# Helper: build classifier
# -------------------------
def build_classifier(random_state=None):
    """
    Build the classifier used in the original pipeline.
    If AdaBoost API mismatch exists on your sklearn version, this uses a safe fallback:
    RandomForest inside AdaBoost is sometimes problematic depending on sklearn version.
    We'll try AdaBoost with a simple tree estimator; fallback to RandomForest if needed.
    """
    # Use a small decision tree as the base estimator for AdaBoost (more portable)
    from sklearn.tree import DecisionTreeClassifier

    base = DecisionTreeClassifier(max_depth=3, random_state=random_state)
    clf = AdaBoostClassifier(
        estimator=base,
        n_estimators=100,
        algorithm="SAMME",  # SAMME is safer for multiclass on several sklearn versions
        random_state=random_state
    )
    return clf

# -------------------------
# Feature / data helpers
# -------------------------
def load_features(features_csv, label_col):
    df = pd.read_csv(features_csv)
    if label_col not in df.columns:
        raise ValueError(f"Label column '{label_col}' not found in CSV. Columns: {list(df.columns)}")
    # Basic cleaning: drop rows with no label
    df = df.dropna(subset=[label_col])
    # Keep numeric features only (except label / source_path)
    exclude = {label_col, "source_path", "label"}  # some files use 'label' column name
    feat_cols = [c for c in df.columns if c not in exclude and df[c].dtype in [np.int64, np.float64, "int64", "float64"]]
    # if there are columns that are numeric but as object - try to coerce
    for c in df.columns:
        if c not in exclude and c not in feat_cols:
            try:
                df[c] = pd.to_numeric(df[c], errors="coerce")
                if pd.api.types.is_numeric_dtype(df[c]):
                    feat_cols.append(c)
            except Exception:
                pass
    X = df[feat_cols].fillna(0.0)
    y = df[label_col].astype(str).values
    return X, y, feat_cols, df

# -------------------------
# Plot helpers (matplotlib)
# -------------------------
def plot_confusion_matrix(cm, labels, out_path):
    plt.figure(figsize=(10, 8))
    plt.imshow(cm, interpolation='nearest', aspect='auto')
    plt.title("Confusion matrix")
    plt.ylabel('True label')
    plt.xlabel('Predicted label')
    plt.colorbar()
    # ticks
    n = len(labels)
    plt.xticks(np.arange(n), labels, rotation=90)
    plt.yticks(np.arange(n), labels)
    # annotate
    thresh = cm.max() / 2.0 if cm.max() > 0 else 0
    for i in range(cm.shape[0]):
        for j in range(cm.shape[1]):
            plt.text(j, i, format(cm[i, j], 'd'),
                     ha="center", va="center",
                     fontsize=8,
                     color="white" if cm[i, j] > thresh else "black")
    plt.tight_layout()
    plt.savefig(out_path, bbox_inches="tight", dpi=200)
    plt.close()

def plot_class_metrics_bar(per_class_metrics, labels, out_path):
    """
    per_class_metrics: dict -> {label: (precision, recall, f1)}
    """
    labels_sorted = labels
    prec = [per_class_metrics[l][0] for l in labels_sorted]
    rec  = [per_class_metrics[l][1] for l in labels_sorted]
    f1   = [per_class_metrics[l][2] for l in labels_sorted]

    x = np.arange(len(labels_sorted))
    width = 0.25

    plt.figure(figsize=(12, 6))
    plt.bar(x - width, prec, width)
    plt.bar(x, rec, width)
    plt.bar(x + width, f1, width)
    plt.xticks(x, labels_sorted, rotation=90)
    plt.legend(["precision", "recall", "f1"])
    plt.title("Per-class metrics")
    plt.tight_layout()
    plt.savefig(out_path, bbox_inches="tight", dpi=200)
    plt.close()

def plot_cv_fold_accuracy(fold_accs, out_path):
    plt.figure(figsize=(8, 4))
    plt.plot(range(1, len(fold_accs) + 1), fold_accs, marker='o')
    plt.xlabel("CV Fold")
    plt.ylabel("Accuracy")
    plt.title("Stratified CV fold accuracy")
    plt.grid(True)
    plt.tight_layout()
    plt.savefig(out_path, bbox_inches="tight", dpi=200)
    plt.close()

# -------------------------
# Main
# -------------------------
def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--features", required=True, help="CSV with features (one row per example)")
    ap.add_argument("--label_col", default="label", help="column name for label")
    ap.add_argument("--n_splits", type=int, default=10, help="stratified CV folds")
    ap.add_argument("--random_state", type=int, default=42)
    ap.add_argument("--out_dir", default="models")
    args = ap.parse_args()

    os.makedirs(args.out_dir, exist_ok=True)
    plots_dir = os.path.join(args.out_dir, "plots")
    os.makedirs(plots_dir, exist_ok=True)

    print(f"Loaded features CSV: {args.features}")
    X, y, feat_cols, original_df = load_features(args.features, args.label_col)
    print(f"Rows: {len(y)}  Features: {len(feat_cols)}  Labels: {len(np.unique(y))}")

    le = LabelEncoder()
    y_enc = le.fit_transform(y)
    classes = le.classes_.tolist()

    # pipeline: imputer + scaler + classifier
    # we won't scale count features always, but keep pipeline for safety
    pipeline_steps = [
        ("imputer", SimpleImputer(strategy="constant", fill_value=0.0)),
        ("scaler", StandardScaler()),
    ]

    # Cross-Validation
    skf = StratifiedKFold(n_splits=args.n_splits, shuffle=True, random_state=args.random_state)
    fold_accs = []
    all_y_true = []
    all_y_pred = []
    all_y_prob = []

    fold_idx = 0
    for train_idx, test_idx in skf.split(X, y_enc):
        fold_idx += 1
        X_train, X_test = X.iloc[train_idx], X.iloc[test_idx]
        y_train, y_test = y_enc[train_idx], y_enc[test_idx]

        clf = build_classifier(random_state=args.random_state)
        # build pipeline with classifier
        from sklearn.base import clone
        from sklearn.pipeline import make_pipeline
        clf_pipe = Pipeline(pipeline_steps + [("clf", clf)])

        clf_pipe.fit(X_train, y_train)
        y_pred = clf_pipe.predict(X_test)
        try:
            y_prob = clf_pipe.predict_proba(X_test)
        except Exception:
            # some classifiers may not implement predict_proba
            y_prob = None

        acc = accuracy_score(y_test, y_pred)
        fold_accs.append(acc)

        all_y_true.extend(y_test.tolist())
        all_y_pred.extend(y_pred.tolist())
        if y_prob is not None:
            all_y_prob.extend(list(y_prob))
        else:
            # store zeros
            all_y_prob.extend([np.zeros(len(classes))] * len(y_pred))

        print(f"[CV] Fold {fold_idx} - acc={acc:.3f}")

    # Cross-val summary
    y_true = np.array(all_y_true)
    y_pred = np.array(all_y_pred)
    acc_overall = accuracy_score(y_true, y_pred)
    prec, rec, f1, sup = precision_recall_fscore_support(y_true, y_pred, average='macro', zero_division=0)
    print("\n=== Cross-val summary ===")
    print(f"Accuracy: {acc_overall:.4f}")
    print(f"Precision (macro): {prec:.4f}")
    print(f"Recall (macro): {rec:.4f}")
    print(f"F1 (macro): {f1:.4f}")

    # Train final model on full dataset
    clf_final = build_classifier(random_state=args.random_state)
    clf_pipe_final = Pipeline(pipeline_steps + [("clf", clf_final)])
    clf_pipe_final.fit(X, y_enc)

    # Save model bundle
    bundle = {
        "model": clf_pipe_final,
        "label_encoder": le,
        "feature_names": feat_cols
    }
    model_path = os.path.join(args.out_dir, "pattern_classifier.joblib")
    joblib.dump(bundle, model_path)
    print(f"Saved model bundle to: {model_path}")

    # Train predictions (on full dataset)
    y_train_pred = clf_pipe_final.predict(X)
    try:
        y_train_prob = clf_pipe_final.predict_proba(X)
    except Exception:
        y_train_prob = None

    # decode labels
    y_train_true = le.inverse_transform(y_enc)
    y_train_pred_label = le.inverse_transform(y_train_pred)

    df_preds = original_df.copy()
    df_preds["pred_label"] = y_train_pred_label
    if y_train_prob is not None:
        # store top probability
        top_probs = np.max(y_train_prob, axis=1)
        df_preds["pred_prob"] = top_probs
    else:
        df_preds["pred_prob"] = 0.0
    preds_csv = os.path.join(args.out_dir, "train_predictions.csv")
    df_preds.to_csv(preds_csv, index=False)
    print(f"Saved train predictions to: {preds_csv}")

    # Confusion matrix on full dataset
    cm = confusion_matrix(y_enc, y_train_pred, labels=np.arange(len(classes)))
    cm_path = os.path.join(plots_dir, "confusion_matrix.png")
    plot_confusion_matrix(cm, classes, cm_path)
    print(f"Saved confusion matrix to: {cm_path}")

    # Per-class metrics
    precs, recs, f1s, support = precision_recall_fscore_support(y_enc, y_train_pred, average=None, labels=np.arange(len(classes)), zero_division=0)
    per_class_metrics = {}
    for i, cls in enumerate(classes):
        per_class_metrics[cls] = (float(precs[i]), float(recs[i]), float(f1s[i]), int(support[i]))
    metrics_path = os.path.join(plots_dir, "class_metrics_bar.png")
    plot_class_metrics_bar({k: (v[0], v[1], v[2]) for k, v in per_class_metrics.items()}, classes, metrics_path)
    print(f"Saved per-class metrics bar chart to: {metrics_path}")

    # CV fold accuracy plot
    fold_plot_path = os.path.join(plots_dir, "cv_fold_accuracy.png")
    plot_cv_fold_accuracy(fold_accs, fold_plot_path)
    print(f"Saved CV fold accuracy plot to: {fold_plot_path}")

    # Save training report JSON
    report = {
        "cv": {
            "fold_accuracies": [float(x) for x in fold_accs],
            "accuracy_overall": float(acc_overall),
            "precision_macro": float(prec),
            "recall_macro": float(rec),
            "f1_macro": float(f1)
        },
        "per_class": {
            cls: {"precision": float(per_class_metrics[cls][0]),
                  "recall": float(per_class_metrics[cls][1]),
                  "f1": float(per_class_metrics[cls][2]),
                  "support": int(per_class_metrics[cls][3])}
            for cls in classes
        },
        "model_path": model_path,
        "plots": {
            "confusion_matrix": cm_path,
            "class_metrics_bar": metrics_path,
            "cv_fold_accuracy": fold_plot_path
        }
    }

    with open(os.path.join(args.out_dir, "train_report.json"), "w") as f:
        json.dump(report, f, indent=2)
    print(f"Saved train report: {os.path.join(args.out_dir, 'train_report.json')}")

    # also save a CSV classification report
    cls_report = classification_report(y_enc, y_train_pred, labels=np.arange(len(classes)), target_names=classes, output_dict=True, zero_division=0)
    pd.DataFrame(cls_report).T.to_csv(os.path.join(args.out_dir, "classification_report.csv"))
    print("Saved classification_report.csv")

    print("\nAll done. Outputs in:", args.out_dir)


if __name__ == "__main__":
    main()
