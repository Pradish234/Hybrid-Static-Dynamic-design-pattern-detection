from typing import Dict, List, Set, Tuple

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


def simple_name(fqcn: str) -> str:
    return fqcn.split(".")[-1]


def method_base_name(m: str) -> str:
    if ":" in m:
        return m.split(":", 1)[0]
    return m


class InterpreterDetector(PatternDetector):
    """
    Detects the Interpreter pattern.

    Heuristic (matching your Expression example):

      - An interface I (e.g., Expression) has multiple implementations.
      - Some implementations are *composites*:
          * they aggregate other implementations of I (fields)
          * and call interpret(...) on them.
      - Some implementations are *terminals*:
          * implementations of I that are not composite.
      - A client class calls interpret(...) on an expression object.

    Roles:
      - expression_interface
      - nonterminal_expressions  (composite expressions)
      - terminal_expressions     (leaf expressions)
      - clients
    """

    pattern_name = "Interpreter"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        results: List[DetectionResult] = []

        # ---------- 1) Build simple field map: class_simple -> {field_class_simple} ----------
        fields_simple: Dict[str, Set[str]] = {}
        for cls_fq, field_types in facts.class_fields.items():
            cls_s = simple_name(cls_fq)
            for ft in field_types:
                ft_s = simple_name(ft)
                fields_simple.setdefault(cls_s, set()).add(ft_s)

        # ---------- 2) Build simple dynamic-call info ----------
        # (caller_class_simple, callee_class_simple, callee_method_base)
        dyn_calls_info: List[Tuple[str, str, str]] = []
        for call in facts.dyn_calls:
            caller_s = simple_name(facts.class_of(call.caller_obj))
            callee_s = simple_name(facts.class_of(call.callee_obj))
            callee_m = method_base_name(call.callee_meth)
            dyn_calls_info.append((caller_s, callee_s, callee_m))

        # ---------- 3) For each interface, check for interpreter structure ----------
        for iface, impls in facts.interface_to_impls.items():
            if len(impls) < 2:
                continue

            impl_simplenames: Set[str] = {simple_name(i) for i in impls}

            # ---- 3a) Identify composite (non-terminal) implementations ----
            composite_impls: Set[str] = set()

            for impl_fq in impls:
                impl_s = simple_name(impl_fq)

                # Condition A: aggregates other implementations of the interface
                has_expr_fields = False
                for fld in fields_simple.get(impl_s, set()):
                    if fld in impl_simplenames:
                        has_expr_fields = True
                        break

                if not has_expr_fields:
                    continue

                # Condition B: calls interpret(...) on other Expression impls
                calls_interpret_on_expr = False
                for caller_s, callee_s, callee_m in dyn_calls_info:
                    if caller_s == impl_s and callee_s in impl_simplenames and callee_m == "interpret":
                        calls_interpret_on_expr = True
                        break

                if has_expr_fields and calls_interpret_on_expr:
                    composite_impls.add(impl_s)

            if not composite_impls:
                continue

            # ---- 3b) Terminal implementations = other impls of the same interface ----
            terminal_impls = impl_simplenames - composite_impls
            if not terminal_impls:
                continue

            # ---- 3c) Clients: classes that call interpret(...) on Expression impls ----
            clients: Set[str] = set()
            for caller_s, callee_s, callee_m in dyn_calls_info:
                if callee_s in impl_simplenames and callee_m == "interpret":
                    if caller_s not in impl_simplenames:
                        clients.add(caller_s)

            if not clients:
                # In your example we do have InterpreterDemo as client
                continue

            roles = {
                "expression_interface": [iface],
                "nonterminal_expressions": sorted(composite_impls),
                "terminal_expressions": sorted(terminal_impls),
                "clients": sorted(clients),
            }

            results.append(DetectionResult(self.pattern_name, roles))

        return results
