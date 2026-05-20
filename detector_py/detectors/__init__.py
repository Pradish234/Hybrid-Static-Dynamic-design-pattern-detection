from .strategy_detector import StrategyDetector
from .factory_method_detector import FactoryMethodDetector
from .abstract_factory_detector import AbstractFactoryDetector
from .adapter_detector import AdapterDetector
from .bridge_detector import BridgeDetector
from .builder_detector import BuilderDetector
from .chain_detector import ChainOfResponsibilityDetector
from .command_detector import CommandDetector
from .composite_detector import CompositeDetector
from .decorator_detector import DecoratorDetector
from .facade_detector import FacadeDetector
from .flyweight_detector import FlyweightDetector
from .interpreter_detector import InterpreterDetector
from .iterator_detector import IteratorDetector
from .mediator_detector import MediatorDetector
from .memento_detector import MementoDetector
from .observer_detector import ObserverDetector
from .prototype_detector import PrototypeDetector
from .proxy_detector import ProxyDetector
from .singleton_detector import SingletonDetector
from .state_detector import StateDetector
from .template_method_detector import TemplateMethodDetector
from .visitor_detector import VisitorDetector

ALL_DETECTORS = [
    StrategyDetector(),
    FactoryMethodDetector(),
    AbstractFactoryDetector(),
    AdapterDetector(),
    BridgeDetector(),
    BuilderDetector(),
    ChainOfResponsibilityDetector(),
    CommandDetector(),
    CompositeDetector(),
    DecoratorDetector(),
    FacadeDetector(),
    FlyweightDetector(),
    InterpreterDetector(),
    IteratorDetector(),
    MediatorDetector(),
    MementoDetector(),
    ObserverDetector(),
    PrototypeDetector(),
    ProxyDetector(),
    SingletonDetector(),
    StateDetector(),
    TemplateMethodDetector(),
    VisitorDetector(),


]



