# detector_py/relation_matcher.py

def match_abstract_factory(f):
    return (
        f["n_interface_impl"] >= 2 and
        f["n_dyn_creator"] >= 2 and
        f["n_parent_child"] >= 1
    )


def match_factory_method(f):
    return (
        f["n_dyn_creator"] > 0 and
        f["n_parent_child"] >= 1 and
        f["n_interface_impl"] <= 1
    )


def match_builder(f):
    return (
        f["n_parent_child"] >= 1 and
        f["n_dyn_creator"] >= 2 and
        f["calls_per_class"] > 0
    )


def match_prototype(f):
    return (
        f["n_class_equal"] > 0 and
        f["n_dyn_creator"] > 0
    )


def match_singleton(f):
    return (
        f["n_dyn_creator"] == 1 and
        f["n_static_methods"] >= 1
    )


def match_adapter(f):
    return (
        f["n_interface_impl"] >= 1 and
        f["composition_ratio"] > 0 and
        f["n_parent_child"] == 0
    )


def match_bridge(f):
    return (
        f["n_interface_impl"] >= 2 and
        f["n_parent_child"] >= 1 and
        f["composition_ratio"] > 0 and
        f["abstraction_impl_ratio"] > 0
    )


def match_composite(f):
    return (
        f["n_parent_child"] >= 2 and
        f["composition_ratio"] > 0
    )


def match_decorator(f):
    return (
        f["n_interface_impl"] >= 1 and
        f["composition_ratio"] > 0 and
        f["n_parent_child"] >= 1
    )


def match_facade(f):
    return (
        f["n_dyn_calls"] > 0 and
        f["n_unique_classes"] >= 3 and
        f["n_interface_impl"] == 0
    )


def match_proxy(f):
    return (
        f["n_interface_impl"] >= 1 and
        f["n_dyn_calls"] > 0 and
        f["composition_ratio"] > 0
    )


def match_flyweight(f):
    return (
        f["n_class_equal"] > 0 and
        f["n_dyn_creator"] < 3
    )


def match_strategy(f):
    return (
        f["n_interface_impl"] >= 2 and
        f["calls_per_class"] > 0 and
        f["composition_ratio"] > 0
    )


def match_state(f):
    return (
        f["n_interface_impl"] >= 1 and
        f["state_write_ratio"] > 0
    )


def match_command(f):
    return (
        f["n_interface_impl"] >= 1 and
        f["n_dyn_calls"] > 0
    )


def match_observer(f):
    return (
        f["n_interface_impl"] >= 2 and
        f["n_dyn_calls"] > 0 and
        f["n_unique_callers"] > 1
    )


def match_iterator(f):
    return (
        f["n_parent_child"] >= 1 and
        f["n_dyn_calls"] > 0
    )


def match_mediator(f):
    return (
        f["n_dyn_calls"] > 0 and
        f["n_unique_callers"] >= 2 and
        f["composition_ratio"] > 0
    )


def match_memento(f):
    return (
        f["n_dyn_creator"] > 0 and
        f["n_field_writes"] > 0
    )


def match_template_method(f):
    return (
        f["n_parent_child"] >= 1 and
        f["n_static_methods"] >= 1
    )


def match_visitor(f):
    return (
        f["n_interface_impl"] >= 2 and
        f["n_dyn_calls"] > 0
    )


# 🔑 RULE ORDER = PRIORITY
RULES = [
    ("abstractfactorypatterns", match_abstract_factory),
    ("factorymethodpatterns", match_factory_method),
    ("builderpatterns", match_builder),
    ("prototypepatterns", match_prototype),
    ("singletonpatterns", match_singleton),
    ("adapterpatterns", match_adapter),
    ("bridgepatterns", match_bridge),
    ("compositepatterns", match_composite),
    ("decoratorpatterns", match_decorator),
    ("facadepatterns", match_facade),
    ("proxypatterns", match_proxy),
    ("flyweightpatterns", match_flyweight),
    ("strategypatterns", match_strategy),
    ("statepatterns", match_state),
    ("commandpatterns", match_command),
    ("observerpatterns", match_observer),
    ("iteratorpatterns", match_iterator),
    ("mediatorpatterns", match_mediator),
    ("mementopatterns", match_memento),
    ("templatemethodpatterns", match_template_method),
    ("visitorpatterns", match_visitor),
]


def rule_based_detect(features):
    for pattern, rule_fn in RULES:
        if rule_fn(features):
            return pattern
    return None
