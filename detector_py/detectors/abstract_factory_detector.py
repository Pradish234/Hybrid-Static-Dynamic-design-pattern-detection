from typing import Dict, List, Set, Tuple

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


class AbstractFactoryDetector(PatternDetector):
    """
    Detects Abstract Factory using the paper's spec:

      x.m -> ^y.n,   ^y.n -* ^z,   ^y.n -> ^z.q,
      x.m -> ^y.p,   ^y.p -* ^w,   ^y.p -> ^w.r

    We work at CLASS level:

      ^y  = abstract factory interface (UIFactory)
      ^z  = product interface 1 (Button)
      ^w  = product interface 2 (Checkbox)
      x   = client (Application)
    """

    pattern_name = "Abstract Factory"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        results: List[DetectionResult] = []

        # ---------- 1) Index dynamic calls ----------
        # to:   (callee_cls, callee_meth) -> list of caller_cls
        # from: (caller_cls, caller_meth) -> list of callee_cls
        calls_to: Dict[Tuple[str, str], Set[str]] = {}
        calls_from: Dict[Tuple[str, str], Set[str]] = {}

        for c in facts.dyn_calls:
            caller_cls = facts.class_of(c.caller_obj)
            callee_cls = facts.class_of(c.callee_obj)

            calls_to.setdefault((callee_cls, c.callee_meth), set()).add(caller_cls)
            calls_from.setdefault((caller_cls, c.caller_meth), set()).add(callee_cls)

        # ---------- 2) For each creator method, see which product interfaces it creates ----------
        # (factory_cls, factory_meth) -> set(product_ifaces)
        fm_to_prod_ifaces: Dict[Tuple[str, str], Set[str]] = {}

        for ci in facts.creators:
            # skip <void> etc.
            if ":" not in ci.instance_obj:
                continue

            factory_cls = facts.class_of(ci.creator_obj)
            product_cls = facts.class_of(ci.instance_obj)

            prod_ifaces = facts.class_to_interfaces.get(product_cls, [])
            if not prod_ifaces:
                continue  # product not tied to any interface (we only care about Button/Checkbox-style)

            key = (factory_cls, ci.creator_meth)
            s = fm_to_prod_ifaces.setdefault(key, set())
            s.update(prod_ifaces)

        if not fm_to_prod_ifaces:
            return results

        # ---------- 3) For each factory method, ensure it also calls product methods (y.n -> z.q) ----------
        # Keep only those (factory_cls, factory_meth) where:
        #   - creator creates a product interface
        #   - that same method calls some concrete product class of that interface
        filtered_fm_to_ifaces: Dict[Tuple[str, str], Set[str]] = {}

        for (factory_cls, factory_meth), prod_ifaces in fm_to_prod_ifaces.items():
            caller_key = (factory_cls, factory_meth)  # class-level key

            # which classes are called by this method?
            callees = calls_from.get(caller_key, set())
            if not callees:
                continue

            # for each product interface, check if this method calls a concrete product of that iface
            valid_ifaces: Set[str] = set()
            for iface in prod_ifaces:
                impls = facts.interface_to_impls.get(iface, [])
                if any(callee in impls for callee in callees):
                    valid_ifaces.add(iface)

            if valid_ifaces:
                filtered_fm_to_ifaces[(factory_cls, factory_meth)] = valid_ifaces

        if not filtered_fm_to_ifaces:
            return results

        # ---------- 4) Group by abstract factory interface ----------
        # abstract_iface -> factory_class -> set(product_ifaces)
        af_groups: Dict[str, Dict[str, Set[str]]] = {}

        for (factory_cls, factory_meth), prod_ifaces in filtered_fm_to_ifaces.items():
            # which factory interfaces does this class implement? (e.g., UIFactory)
            factory_ifaces = facts.class_to_interfaces.get(factory_cls, [])
            for af_iface in factory_ifaces:
                group = af_groups.setdefault(af_iface, {})
                group.setdefault(factory_cls, set()).update(prod_ifaces)

        # ---------- 5) For each abstract factory, require >= 2 factories each creating >=2 product interfaces ----------
        for af_iface, factory_map in af_groups.items():
            # strong factories: produce at least 2 distinct product interfaces
            strong_factories = {
                f_cls: ifaces for f_cls, ifaces in factory_map.items() if len(ifaces) >= 2
            }
            if len(strong_factories) < 2:
                continue  # need at least 2 concrete factories

            # ---------- 6) Find client classes: x.m -> factory_cls.meth ----------
            client_classes: Set[str] = set()
            for (factory_cls, factory_meth), prod_ifaces in filtered_fm_to_ifaces.items():
                if factory_cls not in strong_factories:
                    continue
                for caller_cls in calls_to.get((factory_cls, factory_meth), set()):
                    if caller_cls == "SYSTEM":
                        continue
                    client_classes.add(caller_cls)

            if not client_classes:
                continue

            # ---------- 7) Collect product interfaces and concrete products ----------
            all_product_ifaces: Set[str] = set()
            all_concrete_products: Set[str] = set()
            for f_cls, ifaces in strong_factories.items():
                all_product_ifaces.update(ifaces)
                for iface in ifaces:
                    for impl in facts.interface_to_impls.get(iface, []):
                        all_concrete_products.add(impl)

            roles = {
                "abstract_factory_interface": [af_iface],
                "concrete_factories": sorted(strong_factories.keys()),
                "product_interfaces": sorted(all_product_ifaces),
                "concrete_products": sorted(all_concrete_products),
                "clients": sorted(client_classes),
            }

            results.append(DetectionResult(pattern_name=self.pattern_name, roles=roles))

        return results
