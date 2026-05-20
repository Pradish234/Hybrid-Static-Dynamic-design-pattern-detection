from dataclasses import dataclass, field
from typing import Dict, List, Protocol

from ..models import PrimitiveFacts


@dataclass
class DetectionResult:
    pattern_name: str
    roles: Dict[str, List[str]] = field(default_factory=dict)

    def pretty(self) -> str:
        lines = [f"Pattern: {self.pattern_name}"]
        for role, classes in self.roles.items():
            cls_list = ", ".join(sorted(set(classes)))
            lines.append(f"  {role}: {cls_list}")
        return "\n".join(lines)


class PatternDetector(Protocol):
    pattern_name: str

    def detect(self, facts: PrimitiveFacts) -> List[DetectionResult]:
        ...
