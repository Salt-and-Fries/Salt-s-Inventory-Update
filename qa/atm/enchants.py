"""Enchantment hover and decorated tooltip providers on both loaders."""

import json
from pathlib import Path

from . import catalogfiles, fabric, landmarks

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = landmarks.PROFILES
FRAMES = {"ench-book", "ench-sword", "ench-plain", "ench-return"}
LIBRARY = {"ench-hint", "ench-expanded", "ench-collapsed"}
COMMAND = {"ench-hand-query", "ench-hand-feedback"}
CHECKS = {name + "-owned" for name in FRAMES}


def chest(version, mods):
    return version == "1.21.11" or ("neoforge" in mods and version in ("1.21.1", "26.1.2"))


def inputs(version, loader):
    files = PINS[version + ("-fabric" if loader == "fabric" else "")]
    if version == "26.3":
        # No matching Configured/Furniture releases. Observe Framework's screen
        # callbacks around the same real inventory and tooltips on both loaders.
        framework, = catalogfiles.inputs(version, loader, {"framework": "framework"}, {})
        files = files | {"framework": dict(framework, release=framework["filename"][:-4].rsplit("-", 1)[1])}
    return files


def stage(version, game):
    files = inputs(version, "forge" if version == "1.20.1" else "neoforge")
    artifacts = [fabric.artifact(file, game) for file in files.values()]
    expected = {mod: file["release"] for mod, file in files.items()}
    receipt = {"artifacts": artifacts}
    if version == "1.21.1":
        # ATM10 overrides the publisher default in overrides/config/enchdesc.json.
        settings = {"only_on_books": {"value": True}}
        path = game / "config/enchdesc.json"
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(json.dumps(settings), encoding="utf-8")
        receipt["config"] = settings
    return PROFILES[version], expected, receipt
