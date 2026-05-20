# flask_app.py
from flask import Flask, request, render_template_string, jsonify, send_file
from pathlib import Path
import json
import joblib
import tempfile
import os
import csv

# Minimal embedded feature extractor (same features used earlier)
def count_if_key(d, key):
    v = d.get(key)
    if v is None:
        return 0
    if isinstance(v, list):
        return len(v)
    if isinstance(v, dict):
        return len(v)
    return 1

def compute_unique_entities(rel):
    interfaces = set()
    classes = set()
    callers = set()
    callees = set()

    for k in ("interface_implementation", "interface_impl", "interface_impls"):
        if k in rel:
            for item in rel.get(k, []):
                if isinstance(item, dict):
                    interfaces.add(item.get("interface") or "")
                    classes.add(item.get("implementation") or "")
                elif isinstance(item, (list, tuple)):
                    if len(item) >= 2:
                        interfaces.add(item[0]); classes.add(item[1])
    for k in ("parent_child",):
        for item in rel.get(k, []):
            if isinstance(item, dict):
                classes.add(item.get("parent") or ""); classes.add(item.get("child") or "")
            elif isinstance(item, (list, tuple)):
                classes.update(item)
    for item in rel.get("static_methods", []):
        if isinstance(item, dict):
            classes.add(item.get("class") or "")
        elif isinstance(item, (list, tuple)):
            classes.add(item[0] if item else "")
    for item in rel.get("dynamic_method_calls", []):
        if isinstance(item, dict):
            callers.add(item.get("caller_obj") or ""); callees.add(item.get("callee_obj") or "")
            classes.add(item.get("caller_obj") or ""); classes.add(item.get("callee_obj") or "")
        elif isinstance(item, (list, tuple)):
            if len(item) >= 3:
                callers.add(item[0]); callees.add(item[2]); classes.add(item[0]); classes.add(item[2])
    for item in rel.get("dynamic_field_writes", []):
        if isinstance(item, dict):
            classes.add(item.get("container_obj") or ""); classes.add(item.get("contained_obj") or "")
        elif isinstance(item, (list, tuple)):
            if len(item) >= 2:
                classes.add(item[0]); classes.add(item[1])
    for item in rel.get("dynamic_creator_instance", []) + rel.get("dyn_creator_instance", []):
        if isinstance(item, dict):
            classes.add(item.get("creator_obj") or ""); classes.add(item.get("instance_obj") or "")
        elif isinstance(item, (list, tuple)):
            if len(item) >= 1:
                classes.add(item[0])
    interfaces = {x for x in interfaces if x}
    classes = {x for x in classes if x}
    callers = {x for x in callers if x}
    callees = {x for x in callees if x}
    return len(interfaces), len(classes), len(callers), len(callees)

def extract_features_from_rel(rel):
    n_parent_child = count_if_key(rel, "parent_child")
    n_interface_impl = count_if_key(rel, "interface_implementation") or count_if_key(rel, "interface_impl") or count_if_key(rel, "interface_impls")
    n_interface_extends = count_if_key(rel, "interface_extends") or count_if_key(rel, "interface_ext")
    n_static_methods = count_if_key(rel, "static_methods")
    n_dyn_calls = count_if_key(rel, "dynamic_method_calls") or count_if_key(rel, "dyn_calls")
    n_dyn_field_writes = count_if_key(rel, "dynamic_field_writes") or count_if_key(rel, "dyn_field_writes")
    n_dyn_creator = count_if_key(rel, "dynamic_creator_instance") or count_if_key(rel, "dyn_creator_instance")
    class_equal_count = count_if_key(rel, "class_equal") or count_if_key(rel, "class_equals")
    n_unique_interfaces, n_unique_classes, n_unique_callers, n_unique_callees = compute_unique_entities(rel)

    feats = {
        "n_parent_child": int(n_parent_child),
        "n_interface_impl": int(n_interface_impl),
        "n_interface_extends": int(n_interface_extends),
        "n_static_methods": int(n_static_methods),
        "n_dyn_calls": int(n_dyn_calls),
        "n_dyn_field_writes": int(n_dyn_field_writes),
        "n_dyn_creator": int(n_dyn_creator),
        "n_unique_interfaces": int(n_unique_interfaces),
        "n_unique_classes": int(n_unique_classes),
        "n_unique_callers": int(n_unique_callers),
        "n_unique_callees": int(n_unique_callees),
        "class_equal_count": int(class_equal_count)
    }
    return feats

# Flask app
from flask import Flask, request, jsonify, render_template_string
app = Flask(__name__)

MODEL_PATH = Path("models/pattern_classifier.joblib")
if MODEL_PATH.exists():
    bundle = joblib.load(str(MODEL_PATH))
    MODEL = bundle["model"]
    LABEL_ENCODER = bundle["label_encoder"]
    FEATURE_NAMES = bundle["feature_names"]
else:
    MODEL = None
    LABEL_ENCODER = None
    FEATURE_NAMES = None

INDEX_HTML = """
<!doctype html>
<title>Pattern Detector UI</title>
<h2>Upload relations.json to predict design pattern</h2>
<form action="/predict" method=post enctype=multipart/form-data>
  <input type=file name=relations>
  <input type=submit value=Predict>
</form>
<hr/>
<p>Model loaded: {{model_loaded}}</p>
"""

@app.route("/", methods=["GET"])
def index():
    return render_template_string(INDEX_HTML, model_loaded=(MODEL is not None))

@app.route("/predict", methods=["POST"])
def predict():
    if 'relations' not in request.files:
        return jsonify({"error":"no file uploaded"}), 400
    f = request.files['relations']
    data = f.read()
    try:
        rel = json.loads(data)
    except Exception as e:
        return jsonify({"error":"invalid json", "detail": str(e)}), 400

    feats = extract_features_from_rel(rel)
    # make ordered vector
    feature_list = ["n_parent_child","n_interface_impl","n_interface_extends","n_static_methods",
                    "n_dyn_calls","n_dyn_field_writes","n_dyn_creator",
                    "n_unique_interfaces","n_unique_classes","n_unique_callers","n_unique_callees","class_equal_count"]
    x = [feats.get(k,0) for k in feature_list]

    if MODEL is None:
        return jsonify({"features": feats, "warning":"No ML model found on server. Place models/pattern_classifier.joblib."})

    import numpy as np
    probs = MODEL.predict_proba([x])[0]
    top_idx = probs.argsort()[::-1][:5]
    preds = []
    for i in top_idx:
        label = LABEL_ENCODER.classes_[i]
        preds.append({"label": label, "prob": float(probs[i])})

    return jsonify({"features": feats, "predictions_top5": preds})

if __name__ == "__main__":
    app.run(port=5002, debug=True)
