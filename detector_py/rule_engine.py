import json
from collections import defaultdict


class RuleEngine:
    """
    Deterministic, role-aware rule engine for GoF design patterns.
    Operates directly on relations.json.
    Produces probability-like scores (0.0–1.0) AND instance counts.
    """

    def __init__(self, relations_json_path):
        # Expect FILE PATH
        with open(relations_json_path, "r", encoding="utf-8") as f:
            self.R = json.load(f)

        # Normalize missing keys
        for k in [
            "parent_child",
            "interface_implementation",
            "interface_extends",
            "static_methods",
            "dynamic_method_calls",
            "dynamic_field_writes",
            "dynamic_creator_instance",
            "class_equal",
        ]:
            self.R.setdefault(k, [])

        self.scores = defaultdict(float)
        self.instances = defaultdict(int)

        self._index_relations()

    # ---------------------------------------------------------
    # Preprocessing
    # ---------------------------------------------------------
    def _index_relations(self):
        self.parents = defaultdict(set)
        self.children = defaultdict(set)
        self.interface_impl = defaultdict(set)

        for r in self.R["parent_child"]:
            self.parents[r["child"]].add(r["parent"])
            self.children[r["parent"]].add(r["child"])

        for r in self.R["interface_implementation"]:
            self.interface_impl[r["interface"]].add(r["implementation"])

        self.calls = self.R["dynamic_method_calls"]
        self.fields = self.R["dynamic_field_writes"]
        self.creations = self.R["dynamic_creator_instance"]

    # ---------------------------------------------------------
    # Public API
    # ---------------------------------------------------------
    def predict_top_k(self, k=3):
        self.scores.clear()
        self.instances.clear()
        self._apply_all_rules()
        return self._normalize_and_rank(k)

    # ---------------------------------------------------------
    # Rule Dispatcher
    # ---------------------------------------------------------
    def _apply_all_rules(self):
        self._rule_singleton()
        self._rule_factory_method()
        self._rule_abstract_factory()
        self._rule_builder()
        self._rule_adapter()
        self._rule_bridge()
        self._rule_composite()
        self._rule_decorator()
        self._rule_facade()
        self._rule_flyweight()
        self._rule_proxy()
        self._rule_chain()
        self._rule_command()
        self._rule_iterator()
        self._rule_mediator()
        self._rule_memento()
        self._rule_observer()
        self._rule_state()
        self._rule_strategy()
        self._rule_template_method()
        self._rule_visitor()
        self._rule_interpreter()

    # ---------------------------------------------------------
    # Pattern Rules + Instance Counting
    # ---------------------------------------------------------
    def _rule_singleton(self):
        if len(self.creations) == 1:
            self.scores["singletonpatterns"] += 1.0
            self.instances["singletonpatterns"] = 1

    def _rule_factory_method(self):
        if self.interface_impl and self.creations:
            self.scores["factorymethodpatterns"] += 0.8
            self.instances["factorymethodpatterns"] = len(self.creations)

    def _rule_abstract_factory(self):
        if len(self.interface_impl) >= 2 and len(self.creations) >= 2:
            self.scores["abstractfactorypatterns"] += 1.0
            self.instances["abstractfactorypatterns"] = len(self.interface_impl)

    def _rule_builder(self):
        if len(self.calls) > 5 and len(self.creations) > 1:
            self.scores["builderpatterns"] += 0.7
            self.instances["builderpatterns"] = 1

    def _rule_adapter(self):
        if self.interface_impl and self.fields:
            self.scores["adapterpatterns"] += 0.75
            self.instances["adapterpatterns"] = len(self.interface_impl)

    def _rule_bridge(self):
        if self.children and self.interface_impl:
            self.scores["bridgepatterns"] += 1.0
            self.instances["bridgepatterns"] = len(self.children)

    def _rule_composite(self):
        count = sum(1 for v in self.children.values() if len(v) > 1)
        if count > 0:
            self.scores["compositepatterns"] += 0.8
            self.instances["compositepatterns"] = count

    def _rule_decorator(self):
        if self.interface_impl and self.parents:
            self.scores["decoratorpatterns"] += 0.7
            self.instances["decoratorpatterns"] = len(self.interface_impl)

    def _rule_facade(self):
        if len(self.calls) > 5 and not self.parents:
            self.scores["facadepatterns"] += 0.6
            self.instances["facadepatterns"] = 1

    def _rule_flyweight(self):
        if len(self.creations) < 3 and self.interface_impl:
            self.scores["flyweightpatterns"] += 0.6
            self.instances["flyweightpatterns"] = len(self.interface_impl)

    def _rule_proxy(self):
        if self.interface_impl and self.calls:
            self.scores["proxypatterns"] += 0.6
            self.instances["proxypatterns"] = len(self.interface_impl)

    def _rule_chain(self):
        count = sum(1 for v in self.children.values() if len(v) == 1)
        if count:
            self.scores["chainpatterns"] += 0.6
            self.instances["chainpatterns"] = count

    def _rule_command(self):
        if self.interface_impl and len(self.calls) > 3:
            self.scores["commandpatterns"] += 0.7
            self.instances["commandpatterns"] = len(self.interface_impl)

    def _rule_iterator(self):
        if any("next" in c["callee_meth"].lower() for c in self.calls):
            self.scores["iteratorpatterns"] += 0.8
            self.instances["iteratorpatterns"] = 1

    def _rule_mediator(self):
        if len(self.calls) > 5 and len(self.interface_impl) >= 2:
            self.scores["mediatorpatterns"] += 0.6
            self.instances["mediatorpatterns"] = 1

    def _rule_memento(self):
        if any("state" in f["contained_obj"].lower() for f in self.fields):
            self.scores["mementopatterns"] += 0.7
            self.instances["mementopatterns"] = 1

    def _rule_observer(self):
        if self.interface_impl and len(self.calls) > 5:
            self.scores["observerpatterns"] += 0.9
            self.instances["observerpatterns"] = len(self.interface_impl)

    def _rule_state(self):
        if any("state" in c["callee_meth"].lower() for c in self.calls):
            self.scores["statepatterns"] += 0.8
            self.instances["statepatterns"] = 1

    def _rule_strategy(self):
        if self.interface_impl and not self.parents:
            self.scores["strategypatterns"] += 0.85
            self.instances["strategypatterns"] = len(self.interface_impl)

    def _rule_template_method(self):
        if self.parents and self.calls:
            self.scores["templatemethodpatterns"] += 0.7
            self.instances["templatemethodpatterns"] = len(self.parents)

    def _rule_visitor(self):
        if any("accept" in c["callee_meth"].lower() for c in self.calls):
            self.scores["visitorpatterns"] += 0.8
            self.instances["visitorpatterns"] = 1

    def _rule_interpreter(self):
        if self.interface_impl and len(self.calls) > 2:
            self.scores["interpreterpatterns"] += 0.6
            self.instances["interpreterpatterns"] = 1

    # ---------------------------------------------------------
    # Normalization
    # ---------------------------------------------------------
    def _normalize_and_rank(self, k):
        cleaned = {p: s for p, s in self.scores.items() if s > 0}
        total = sum(cleaned.values())

        if total == 0:
            return []

        ranked = sorted(
            cleaned.items(),
            key=lambda x: x[1],
            reverse=True,
        )

        results = []
        for p, s in ranked[:k]:
            results.append({
                "pattern": p,
                "probability": round(s / total, 3),
                "instances": self.instances.get(p, 1)
            })

        return results
