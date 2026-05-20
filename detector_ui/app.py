import os
import sys
import uuid
import zipfile
import subprocess
import shutil
from flask import Flask, render_template, request, jsonify

# -------------------------------
# Fix Python path
# -------------------------------
BASE_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
sys.path.insert(0, BASE_DIR)

from detector_py.predict_pattern import predict_from_relations

# -------------------------------
# Flask app
# -------------------------------
app = Flask(__name__)

ROOT_DIR = BASE_DIR
STATIC_JAR = os.path.join(ROOT_DIR, "static_extractor.jar")
DYNAMIC_JAR = os.path.join(ROOT_DIR, "dynamic_extractor.jar")
LIB_DIR = os.path.join(ROOT_DIR, "lib")

TEMP_ROOT = os.path.join(ROOT_DIR, "temp")
os.makedirs(TEMP_ROOT, exist_ok=True)

# -------------------------------
# Home
# -------------------------------
@app.route("/")
def index():
    return render_template("index.html")

# -------------------------------
# Predict
# -------------------------------
@app.route("/predict", methods=["POST"])
def predict():
    try:
        java_zip = request.files["java_zip"]
        trace_csv = request.files["trace_csv"]

        uid = str(uuid.uuid4())
        work_dir = os.path.join(TEMP_ROOT, uid)
        src_dir = os.path.join(work_dir, "src")
        out_dir = os.path.join(work_dir, "output")

        os.makedirs(src_dir)
        os.makedirs(out_dir)

        # unzip source
        zip_path = os.path.join(work_dir, "src.zip")
        java_zip.save(zip_path)
        with zipfile.ZipFile(zip_path, "r") as z:
            z.extractall(src_dir)

        # save trace
        trace_path = os.path.join(work_dir, trace_csv.filename)
        trace_csv.save(trace_path)

        # static extraction
        subprocess.run(
            ["java", "-jar", STATIC_JAR, src_dir, out_dir],
            check=True
        )

        # dynamic extraction
        subprocess.run(
            [
                "java",
                "-cp",
                f"{DYNAMIC_JAR};{LIB_DIR}/*",
                "DynamicRelationsExtractor",
                "ui_unknownpatterns",
                os.path.basename(trace_path),
                work_dir,
                work_dir,
            ],
            cwd=work_dir,
            check=True
        )

        relations_json = os.path.join(
            work_dir,
            "ui_unknownpatterns",
            "trace",
            "relations.json"
        )

        if not os.path.exists(relations_json):
            raise RuntimeError("relations.json not generated")

        # prediction
        results = predict_from_relations(relations_json)

        return jsonify(results)

    except Exception as e:
        return jsonify({"error": str(e)}), 500


if __name__ == "__main__":
    app.run(debug=True)
