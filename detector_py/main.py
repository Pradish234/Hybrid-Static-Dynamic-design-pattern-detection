import argparse
from pathlib import Path

from .loader import load_primitive_facts
from .detectors import ALL_DETECTORS


def main() -> None:
    parser = argparse.ArgumentParser(
        description="Design Pattern Detection using primitive relations"
    )
    parser.add_argument(
        "--relations",
        "-r",
        type=str,
        required=True,
        help="Path to relations.json (e.g., ../output/sortingstrategy/relations.json)",
    )
    parser.add_argument(
        "--pattern",
        "-p",
        type=str,
        default="all",
        help="Pattern name to run (e.g., Strategy) or 'all'",
    )

    args = parser.parse_args()

    relations_path = Path(args.relations)
    if not relations_path.exists():
        raise SystemExit(f"relations.json not found: {relations_path}")

    facts = load_primitive_facts(relations_path)

    print(f"Loaded primitives from: {relations_path}")

    detectors = ALL_DETECTORS
    if args.pattern.lower() != "all":
        detectors = [d for d in ALL_DETECTORS if d.pattern_name.lower() == args.pattern.lower()]
        if not detectors:
            raise SystemExit(f"No detector found for pattern: {args.pattern}")

    for detector in detectors:
        print(f"\n=== Running detector: {detector.pattern_name} ===")
        results = detector.detect(facts)
        if not results:
            print("No instances detected.")
        else:
            for res in results:
                print(res.pretty())
                print("-" * 40)


if __name__ == "__main__":
    main()
