# Hybrid-Static-Dynamic-design-pattern-detection

# Hybrid Static-Dynamic Design Pattern Detection using Machine Learning

A hybrid software analysis framework for detecting **Gang of Four (GoF) Design Patterns** by combining **static source code analysis**, **dynamic execution trace analysis**, **feature fusion**, **machine learning classification**, and **rule-based validation**.

This project was developed as part of an **M.Tech research project** in Artificial Intelligence.

---

## Overview

Traditional design pattern detection techniques rely on either static or dynamic analysis individually, which often leads to incomplete structural or behavioral information.

This project proposes a **hybrid approach** that combines both analyses to improve detection accuracy. Static features are extracted from Java source code using Abstract Syntax Tree (AST) parsing, while dynamic features are extracted from execution traces generated during program execution. These features are fused into a unified representation and classified using a Random Forest model. Finally, a rule engine validates the detected pattern instances to reduce false positives.

---

## Features

- Static source code analysis
- Dynamic execution trace analysis
- Feature fusion
- Machine Learning based classification
- Rule-based pattern validation
- Detection of GoF Design Patterns
- Interactive Flask web interface
- Instance-level pattern visualization

---

## System Architecture

```
Java Source Code (.zip)
          │
          ▼
Static Feature Extraction (AST)
          │
          ▼
Static Relations
          │
          │
Execution Trace (.csv)
          │
          ▼
Dynamic Feature Extraction
          │
          ▼
Dynamic Relations
          │
          ▼
Feature Fusion
          │
          ▼
Unified Feature Vector
          │
          ▼
Random Forest Classifier
          │
          ▼
Rule Engine Validation
          │
          ▼
Detected Design Patterns
          │
          ▼
Flask Web Interface
```

---

## Supported Design Patterns

The framework supports detection of the Gang of Four (GoF) design patterns, including:

- Abstract Factory
- Adapter
- Bridge
- Builder
- Chain of Responsibility
- Command
- Composite
- Decorator
- Facade
- Factory Method
- Flyweight
- Interpreter
- Iterator
- Mediator
- Memento
- Observer
- Prototype
- Proxy
- Singleton
- State
- Strategy
- Template Method
- Visitor

---

## Technologies Used

### Programming Languages

- Python
- Java
- HTML
- CSS
- JavaScript

### Frameworks & Libraries

- Flask
- Scikit-learn
- Pandas
- NumPy
- Joblib
- Matplotlib

### Java Tools

- JavaParser
- JDK 8
- JIVE Execution Traces

---

## Project Structure

```
Hybrid-Static-Dynamic-design-pattern-detection/

├── detector_py/
│   ├── feature_extractor.py
│   ├── predict_pattern.py
│   ├── rule_engine.py
│   ├── train_model.py
│   └── ...
│
├── detector_ui/
│   ├── app.py
│   ├── templates/
│   └── static/
│
├── features/
├── models/
├── src/
├── src_to_parse/
├── lib/
│
├── static_extractor.jar
├── dynamic_extractor.jar
├── run_extractors.bat
│
├── pattern_features.csv
├── README.md
└── requirements.txt
```

---

## Machine Learning Pipeline

1. Parse Java source code.
2. Extract structural relationships using AST.
3. Parse execution traces generated from program execution.
4. Extract runtime behavioral relationships.
5. Fuse static and dynamic features.
6. Generate feature vectors.
7. Classify using a Random Forest model.
8. Validate predictions using a rule engine.
9. Display detected design pattern instances in the web interface.

---

## Running the Project

### Clone Repository

```bash
git clone https://github.com/Pradish234/Hybrid-Static-Dynamic-design-pattern-detection.git

cd Hybrid-Static-Dynamic-design-pattern-detection
```

### Install Dependencies

```bash
pip install -r requirements.txt
```

### Launch Application

```bash
python detector_ui/app.py
```

Open your browser and visit:

```
http://127.0.0.1:5000
```

---

## Input

The application requires:

- Java Source Code (.zip)
- Execution Trace (.csv)

---

## Output

The system displays:

- Detected Design Patterns
- Confidence Score
- Number of Instances
- Pattern-specific Instance Details

---

## Experimental Results

The proposed hybrid framework achieved strong performance during evaluation:

| Metric | Value |
|---------|-------|
| Accuracy | 97.0% |
| Precision | 89.75% |
| Recall | 92.70% |
| F1-score | 90.64% |

---

## Research Contributions

- Hybrid static and dynamic feature extraction framework
- Unified feature representation for design pattern detection
- Machine learning-based pattern classification
- Rule-based validation for instance verification
- Interactive visualization of detected pattern instances

---

## Future Improvements

- Graph Neural Network (GNN) based detection
- Transformer-based source code embeddings
- Multi-language support
- Real-time IDE plugin
- Automated execution trace generation

---

## Screenshots

*Screenshots of the web interface, architecture, and detection results will be added.*

---

## Author

**Pradish V**

M.Tech in Computer Science and Engineering (Artificial Intelligence)

Amrita Vishwa Vidyapeetham

---

## License

This project is intended for academic and research purposes.

