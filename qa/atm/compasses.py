"""Publisher standalone biome and structure searches on the same flat seed."""

import json
from pathlib import Path

from . import carving, fabric, landmarks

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


def pins(version, loader):
    files = list(PINS[version + ("-fabric" if loader == "fabric" else "")])
    if version.startswith("26."):
        # Exercise the same standalone Architectury releases used by Reborn.
        api = carving.PINS["reborn"][version][loader]["architectury"]
        files.append({"project_id": str(api["project"]), "version_id": str(api["file"]),
                      "filename": Path(api["path"]).name, "size": api["size"],
                      "sha512": api["sha512"], "curseforge": True})
    return files


def stage(version, game):
    files = pins(version, "forge" if version == "1.20.1" else "neoforge")
    # Both compass archives' published versions include game and loader.
    expected = {pin["filename"].split("-", 1)[0].lower(): pin["filename"].split("-", 1)[1][:-4]
                for pin in PINS[version]}
    if version.startswith("26."):
        expected["architectury"] = carving.PINS["reborn"][version]["neoforge"]["architectury"]["release"]
    return PROFILES[version], expected, {"source": "curseforge", "artifacts": [fabric.artifact(pin, game) for pin in files]}
