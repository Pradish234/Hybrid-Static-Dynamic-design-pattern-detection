# evaluate_cv.py
"""
Stratified CV evaluation for design-pattern detection.

Defaults to features/all_pattern_features.csv (you said you have all features there).
Produces per-class metrics and confusion matrices in models/eval_cv/cv_<timestamp>/.

Usage examples:
  # use default features file:
  python detector_py/evaluate_cv.py

  # or point to a custom features file:
  python detector_py/evaluate_cv.py --features features/all_pattern_features.csv --label_col pattern_name

Requirements:
  pip install scikit-learn pandas matplotlib seaborn joblib
"""
import argparse
import json
import os
import time
from pathlib import Path

import joblib
import numpy as np
import pandas as pd
from sklearn.ensemble import RandomForestClassifier, AdaBoostClassifier, VotingClassifier
from sklearn.tree import DecisionTreeClassifier
from sklearn.model_selection import StratifiedKFold
from sklearn.preprocessing import LabelEncoder, StandardScaler
from sklearn.metrics import (precision_recall_fscore_support, accuracy_score,
                             confusion_matrix, classification_report)
import matplotlib.pyplot as plt

# try to import seaborn for nicer plots; fallback is fine
try:
    import seaborn as sns
    sns.set()
except Exception:
    sns = None


def build_classifier(random_state=42):
    """
    Build the ensemble classifier (RandomForest + AdaBoost SAMME.R).
    Compatible with modern scikit-learn.
    """
    base_rf = RandomForestClassifier(
        n_estimators=120,
        max_depth=None,
        random_state=random_state
    )

    clf = AdaBoostClassifier(
        estimator=base_rf,   # <-- NEW PARAM (replaces base_estimator)
        n_estimators=50,
        learning_rate=1.0,
        algorithm="SAMME.R",
        random_state=random_state
    )
    return clf



def plot_confusion(cm, classes, outpath, title="Confusion matrix", normalize=False):
    plt.figure(figsize=(max(6, len(classes) * 0.3), max(5, len(classes) * 0.2)))
    if sns is not None:
        ax = sns.heatmap(cm, annot=True, fmt='d' if not normalize else '.2f',
                         xticklabels=classes, yticklabels=classes, cmap='Blues', cbar=True)
        ax.set_xlabel('Predicted')
        ax.set_ylabel('True')
        ax.set_title(title)
    else:
        plt.imshow(cm, interpolation='nearest', cmap=plt.cm.Blues)
        plt.title(title)
        plt.colorbar()
        tick_marks = np.arange(len(classes))
        plt.xticks(tick_marks, classes, rotation=45, ha='right')
        plt.yticks(tick_marks, classes)
        thresh = cm.max() / 2.
        for i, j in np.ndindex(cm.shape):
            plt.text(j, i, format(int(cm[i, j]), 'd'),
                     horizontalalignment="center",
                     color="white" if cm[i, j] > thresh else "black")
        plt.tight_layout()
        plt.ylabel('True label')
        plt.xlabel('Predicted label')
    plt.savefig(outpath, bbox_inches='tight')
    plt.close()


def main():
    p = argparse.ArgumentParser()
    p.add_argument('--features', default='features/all_pattern_features.csv',
                   help='CSV with one sample per row and a label column (default: features/all_pattern_features.csv)')
    p.add_argument('--label_col', default='pattern_name', help='Name of label column in the CSV')
    p.add_argument('--out_dir', default='models/eval_cv', help='Directory where evaluation outputs are saved')
    p.add_argument('--n_splits', type=int, default=10, help='Stratified K folds')
    p.add_argument('--random_state', type=int, default=42)
    p.add_argument('--scale', action='store_true', help='Apply StandardScaler to numeric features before training')
    args = p.parse_args()

    features_path = Path(args.features)
    if not features_path.exists():
        raise SystemExit(f"Features CSV not found: {features_path}")

    df = pd.read_csv(str(features_path))
    if args.label_col not in df.columns:
        raise SystemExit(f"Label column '{args.label_col}' not found in CSV. Columns: {df.columns.tolist()}")

    # prepare X, y
    y = df[args.label_col].astype(str).values
    X = df.drop(columns=[args.label_col])

    # drop obvious index columns if present
    drop_cols = [c for c in X.columns if c.startswith('Unnamed') or c.lower() == 'index']
    if drop_cols:
        X = X.drop(columns=drop_cols)

    # ensure numeric features only
    # try to coerce columns to numeric (if any str fields accidentally present)
    X = X.apply(pd.to_numeric, errors='coerce').fillna(0.0)

    le = LabelEncoder()
    y_enc = le.fit_transform(y)
    class_names = list(le.classes_)

    if args.scale:
        scaler = StandardScaler()
        X_vals = scaler.fit_transform(X.values)
    else:
        X_vals = X.values

    skf = StratifiedKFold(n_splits=args.n_splits, shuffle=True, random_state=args.random_state)

    all_true = []
    all_pred = []
    fold_stats = []

    clf = build_classifier(random_state=args.random_state)

    fold_no = 0
    for train_idx, test_idx in skf.split(X_vals, y_enc):
        fold_no += 1
        X_train, X_test = X_vals[train_idx], X_vals[test_idx]
        y_train, y_test = y_enc[train_idx], y_enc[test_idx]

        # Fit on training fold (this is normal - CV re-trains per fold)
        clf.fit(X_train, y_train)
        y_pred = clf.predict(X_test)

        all_true.extend(y_test.tolist())
        all_pred.extend(y_pred.tolist())

        acc = accuracy_score(y_test, y_pred)
        p_r_f1 = precision_recall_fscore_support(y_test, y_pred, labels=np.arange(len(class_names)), zero_division=0)

        fold_stats.append({
            'fold': fold_no,
            'accuracy': float(acc)
        })
        print(f"[fold {fold_no}] acc={acc:.4f}")

    # aggregate metrics
    all_true = np.array(all_true)
    all_pred = np.array(all_pred)

    acc = accuracy_score(all_true, all_pred)
    p, r, f1, sup = precision_recall_fscore_support(all_true, all_pred, labels=np.arange(len(class_names)), zero_division=0)

    rows = []
    for i, cname in enumerate(class_names):
        rows.append({
            'class': cname,
            'precision': float(p[i]),
            'recall': float(r[i]),
            'f1': float(f1[i]),
            'support': int(sup[i]),
        })
    df_report = pd.DataFrame(rows).sort_values('class')

    timestamp = time.strftime('%Y%m%d_%H%M%S')
    outdir = Path(args.out_dir) / f"cv_{timestamp}"
    outdir.mkdir(parents=True, exist_ok=True)

    df_report.to_csv(outdir / 'cv_report.csv', index=False)

    # detailed classification report
    with open(outdir / 'cv_summary.txt', 'w') as fh:
        fh.write(f"Overall accuracy: {acc:.6f}\n\n")
        fh.write(classification_report(all_true, all_pred, target_names=class_names, zero_division=0))
    print("Saved cv_report.csv and cv_summary.txt ->", outdir)

    # save fold stats
    with open(outdir / 'fold_stats.json', 'w') as fh:
        json.dump(fold_stats, fh, indent=2)

    # confusion matrix (counts) and normalized percent
    cm = confusion_matrix(all_true, all_pred, labels=np.arange(len(class_names)))
    plot_confusion(cm, class_names, outdir / 'confusion_matrix_counts.png', title='Confusion matrix (counts)', normalize=False)

    # normalized rows -> percent
    cm_norm = cm.astype(float) / (cm.sum(axis=1)[:, None] + 1e-12)
    cm_percent = (cm_norm * 100).round(2)
    plot_confusion(cm_percent, class_names, outdir / 'confusion_matrix_percent.png', title='Confusion matrix (%)', normalize=False)

    # save raw arrays for further analysis
    np.save(outdir / 'y_true.npy', all_true)
    np.save(outdir / 'y_pred.npy', all_pred)
    df_report.to_csv(outdir / 'cv_report.csv', index=False)

    print("Done. Overall accuracy:", acc)
    print("Outputs saved to:", outdir)


if __name__ == '__main__':
    main()
