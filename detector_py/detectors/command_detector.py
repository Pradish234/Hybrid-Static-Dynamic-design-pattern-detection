from typing import Dict, List, Set

from .base import PatternDetector, DetectionResult
from ..models import PrimitiveFacts


def simple_name(fqcn: str) -> str:
    return fqcn.split(".")[-1]


class CommandDetector(PatternDetector):
    """
    Detects the Command pattern.

    Intuition (matches your example):

      - A Command interface has multiple implementations (LightOnCommand, LightOffCommand).
      - Each concrete command aggregates a receiver (Light).
      - An invoker (RemoteControl) aggregates commands and calls their execute() method.
      - A client (CommandDemo) calls the invoker.

    Roles we report:
      - command_interface
      - concrete_commands
      - invokers
      - receivers
      - clients
    """

    pattern_name = "Command"

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        results: List[DetectionResult] = []

        # ---------- 1) Find Command-like interfaces ----------
        # command_iface -> set(simple command class names)
        command_ifaces: Dict[str, Set[str]] = {}
        for iface, impls in facts.interface_to_impls.items():
            if len(impls) < 2:
                continue  # need multiple commands to be interesting
            impl_simplenames = {simple_name(impl) for impl in impls}
            command_ifaces[iface] = impl_simplenames

        if not command_ifaces:
            return results

        # ---------- 2) Build simple-name views for fields and calls ----------
        # fields_simple: container_simple -> {contained_simple}
        fields_simple: Dict[str, Set[str]] = {}
        for container_cls, field_types in facts.class_fields.items():
            c_s = simple_name(container_cls)
            for ft in field_types:
                f_s = simple_name(ft)
                fields_simple.setdefault(c_s, set()).add(f_s)

        # calls_simple: caller_simple -> {callee_simple}
        calls_simple: Dict[str, Set[str]] = {}
        for caller_cls, callee_list in facts.class_calls.items():
            caller_s = simple_name(caller_cls)
            for callee_cls, _meth in callee_list:
                callee_s = simple_name(callee_cls)
                calls_simple.setdefault(caller_s, set()).add(callee_s)

        # For clients, we want caller->callee along with SYSTEM filtering,
        # so we'll also use dyn_calls at simple-name level:
        dyn_calls_simple = [
            (
                simple_name(facts.class_of(c.caller_obj)),
                simple_name(facts.class_of(c.callee_obj)),
                c.caller_obj,
                c.callee_obj,
                c.caller_meth,
                c.callee_meth,
            )
            for c in facts.dyn_calls
        ]

        # ---------- 3) Process each Command interface separately ----------
        for cmd_iface, command_simplenames in command_ifaces.items():

            # 3a) Receivers: classes aggregated by command objects
            receiver_candidates: Set[str] = set()
            for cmd_s in command_simplenames:
                for contained_s in fields_simple.get(cmd_s, set()):
                    # ignore obvious non-receiver things
                    if contained_s.lower() in {
                        "int", "float", "double", "boolean", "string",
                        "list", "arraylist", "map"
                    }:
                        continue
                    if contained_s in command_simplenames:
                        continue
                    receiver_candidates.add(contained_s)

            if not receiver_candidates:
                # commands don't hold any receivers -> unlikely to be Command
                continue

            # 3b) Invokers: classes that aggregate commands
            invoker_candidates: Set[str] = set()
            for container_s, contained_set in fields_simple.items():
                if any(cmd_s in contained_set for cmd_s in command_simplenames):
                    invoker_candidates.add(container_s)

            if not invoker_candidates:
                continue

            # 3c) Filter invokers to those that actually call commands
            real_invokers: Set[str] = set()
            for inv_s in invoker_candidates:
                callees = calls_simple.get(inv_s, set())
                if any(cmd_s in callees for cmd_s in command_simplenames):
                    real_invokers.add(inv_s)

            if not real_invokers:
                continue

            # 3d) Filter receivers to those actually called by commands
            real_receivers: Set[str] = set()
            for cmd_s in command_simplenames:
                callees = calls_simple.get(cmd_s, set())
                for recv_s in receiver_candidates:
                    if recv_s in callees:
                        real_receivers.add(recv_s)

            if not real_receivers:
                continue

            # 3e) Clients: classes that call invokers (but are not invokers/commands/receivers)
            clients: Set[str] = set()
            banned = set(real_invokers) | set(command_simplenames) | set(real_receivers)

            for caller_s, callee_s, caller_obj, _callee_obj, _cm, callee_meth in dyn_calls_simple:
                if caller_obj == "SYSTEM":
                    continue
                if callee_s in real_invokers and caller_s not in banned:
                    clients.add(caller_s)

            if not clients:
                continue

            roles = {
                "command_interface": [cmd_iface],
                "concrete_commands": sorted(command_simplenames),
                "invokers": sorted(real_invokers),
                "receivers": sorted(real_receivers),
                "clients": sorted(clients),
            }

            results.append(
                DetectionResult(
                    pattern_name=self.pattern_name,
                    roles=roles,
                )
            )

        return results
