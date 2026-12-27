"""Publisher standalone biome and structure searches on the same flat seed."""

import json
from pathlib import Path

from . import fabric, landmarks

PROFILES = landmarks.PROFILES
PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
MODS = {"biome": "NaturesCompass", "structure": "ExplorersCompass"}
SELECTOR = ("open", "sort", "scroll", "filter", "select", "reopen")
WORLD = ("target", "restored", "reset")
VILLAGE_ACTIONS = ("next", "group-ready", "group", "travel-ready", "travel")
FRAMES = {f"compass-{kind}-{step}" for kind in MODS for step in (*SELECTOR, *WORLD, "inventory")}
CHECKS = {name + "-owned" for name in FRAMES}


def village_actions(version, mods):
    return version in ("1.21.1", "26.1.2") and "fabricloader" not in mods


def stage(version, game):
    files = PINS[version]
    # Each archive's published mod version includes both game and loader.
    expected = {pin["filename"].split("-", 1)[0].lower(): pin["filename"].split("-", 1)[1][:-4]
                for pin in files}
    return PROFILES[version], expected, {"source": "curseforge", "artifacts": [fabric.artifact(pin, game) for pin in files]}
