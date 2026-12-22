"""Prepare actual shipping archives for standalone hosted tests that inspect them."""
import json
import subprocess
import sys

from focused import GRADLE, ROOT, gradle_tasks, stage_subjects


def required_assemblies(profile):
    # Archive mutations exercise one example of each family and both 1.20.1 loaders.
    metadata = profile == "functional-tests/release-archive/test_metadata.py"
    recovery = profile == "functional-tests/blocked-setup-recovery/test_partitions.py"
    if not (metadata or recovery):
        return []
    targets = json.loads((ROOT / "controlify/targets.json").read_text(encoding="utf-8-sig"))["targets"]
    rows = []
    for target in targets:
        mc, loader = target["minecraft"], target["loader"]
        if metadata and mc != "1.20.1":
            continue
        kinds = ["core", "compatibility"] if recovery else (
            ["core", "compatibility", "controlify"] if loader == "fabric" else ["core"])
        rows.append(dict(key=f"{mc}:{loader}", minecraft=mc, loader=loader, kinds=kinds))
    return rows


def main(profile):
    rows = required_assemblies(profile)
    if not rows:
        return
    if (ROOT / "dist").exists():
        raise SystemExit("Standalone archive fixtures require a fresh checkout")
    subprocess.run([str(ROOT / GRADLE), "--no-daemon", "--max-workers=2", *gradle_tasks(rows)],
                   cwd=ROOT, check=True)
    receipts = stage_subjects(rows)
    output = ROOT / "build/ci-reports/fixture-assemblies.json"
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(receipts, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main(sys.argv[1])
