"""Retain the images from one packaged AE2 atlas on GitHub-hosted runners."""
import argparse
from pathlib import Path
import shutil
import subprocess
import sys

from qa.selection import catalog


def profiles():
    return {f"atlas-{row['minecraft']}-{row['loader']}": key
            for key, row in catalog().items() if row["name"] == "ae2-atlas"}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    cases = profiles()
    parser.add_argument("profile", choices=cases)
    case = cases[parser.parse_args().profile]
    # Use the same packaging, game assertions and loaded JAR checks as shared-ci.
    try:
        subprocess.run([sys.executable, "qa/focused.py", f"--case={case}", "--stage-dist", "--run"], check=True)
    finally:
        subprocess.run([sys.executable, ".github/ci/collect-gameplay.py"], check=True)
    mc, loader, _ = case.split(":")
    source, = Path("build/gameplay-qa/packaged-native").glob(f"{mc}-{loader}-focus-*/atlas")
    output = Path("build/ci-reports/atlas")
    output.mkdir()
    for path in source.iterdir():
        if path.is_symlink() or not path.is_file():
            continue
        if path.name in {"manifest.csv", "native-coverage.txt"} or path.name.endswith(
                (".png", ".controls.json", ".geometry.json")):
            shutil.copyfile(path, output / path.name)
    if not (output / "native-coverage.txt").is_file() or not any(output.glob("*.png")):
        raise RuntimeError("Missing native atlas evidence")
    print((output / "native-coverage.txt").read_text(encoding="utf8"))


if __name__ == "__main__":
    main()
