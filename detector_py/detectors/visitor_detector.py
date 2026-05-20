from typing import List, Dict, Set
from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


class VisitorDetector(PatternDetector):
    """
    Detects Visitor pattern instances.

    Roles:
      - element_interfaces  (e.g., ItemElement)
      - concrete_elements   (e.g., Book, Fruit)
      - visitor_interfaces  (e.g., ShoppingCartVisitor)
      - concrete_visitors   (e.g., PriceCalculatorVisitor, DiscountVisitor)
      - accept_methods      (e.g., Book.accept, Fruit.accept)
      - visit_methods       (e.g., PriceCalculatorVisitor.visit)
      - clients             (e.g., VisitorDemo)
    """

    pattern_name = "Visitor"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        dyn_calls = facts.dyn_calls

        # ---------- helper functions ----------
        def get_class_name(obj_id: str) -> str:
            """
            obj_id looks like 'visitorpatterns.Book:1' -> return 'visitorpatterns.Book'
            or 'visitorpatterns.VisitorDemo' (no colon) -> return as is.
            """
            if not obj_id:
                return ""
            return obj_id.split(":", 1)[0]

        def get_method_name(meth: str) -> str:
            """
            meth looks like 'accept:1', 'visit:2', 'main:1' -> return before ':'.
            """
            if not meth:
                return ""
            return meth.split(":", 1)[0]

        def simple(name: str) -> str:
            """Class or interface simple name (strip package)."""
            if not name:
                return ""
            return name.split(".")[-1]

        # ---------- 1. Collect interfaces & implementations ----------
        element_interfaces: Set[str] = set()
        concrete_elements: Set[str] = set()
        visitor_interfaces: Set[str] = set()
        concrete_visitors: Set[str] = set()

        # facts.interface_impls is the correct attribute
        for impl in facts.interface_impls:
            # Be robust to either tuple/list or small dataclass
            if isinstance(impl, (tuple, list)) and len(impl) >= 2:
                iface, impl_cls = impl[0], impl[1]
            else:
                iface = getattr(impl, "interface", None)
                impl_cls = getattr(impl, "implementation", None)

            if not iface or not impl_cls:
                continue

            s_iface = simple(iface)

            # Heuristics based on your naming: ItemElement, ShoppingCartVisitor
            if s_iface.lower() == "itemelement":
                element_interfaces.add(iface)
                concrete_elements.add(impl_cls)

            if s_iface.lower() == "shoppingcartvisitor":
                visitor_interfaces.add(iface)
                concrete_visitors.add(impl_cls)

        # ---------- 2. Detect accept(...) and visit(...) from dynamic calls ----------
        accept_methods: Set[str] = set()
        visit_methods: Set[str] = set()
        clients: Set[str] = set()

        for call in dyn_calls:
            # support both dataclass and dict
            if hasattr(call, "caller_obj"):
                caller_obj = call.caller_obj
                caller_meth = call.caller_meth
                callee_obj = call.callee_obj
                callee_meth = call.callee_meth
            else:
                # dict-like
                caller_obj = call.get("caller_obj")
                caller_meth = call.get("caller_meth")
                callee_obj = call.get("callee_obj")
                callee_meth = call.get("callee_meth")

            caller_cls = get_class_name(caller_obj)
            callee_cls = get_class_name(callee_obj)
            caller_m = get_method_name(caller_meth)
            callee_m = get_method_name(callee_meth)

            if not caller_cls or not callee_cls:
                continue

            # accept methods live in elements
            if caller_m == "accept":
                accept_methods.add(f"{caller_cls}.accept")

            # visit methods live in visitors
            if callee_m == "visit":
                visit_methods.add(f"{callee_cls}.visit")

            # whoever calls accept(..) is a client (e.g., VisitorDemo)
            if callee_m == "accept":
                clients.add(caller_cls)

        # ---------- 3. Sanity checks ----------
        if not element_interfaces or not concrete_elements:
            return []

        # ---------- 4. Build and return result ----------
        result = DetectionResult(
            pattern_name=self.pattern_name,
            roles={
                "element_interfaces": sorted(element_interfaces),
                "concrete_elements": sorted(concrete_elements),
                "visitor_interfaces": sorted(visitor_interfaces),
                "concrete_visitors": sorted(concrete_visitors),
                "accept_methods": sorted(accept_methods),
                "visit_methods": sorted(visit_methods),
                "clients": sorted(clients),
            },
        )

        return [result]
