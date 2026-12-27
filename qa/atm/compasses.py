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
SAVED = "compasssaved-1.21.11-fabric"
SAVED_COSTS = {"minecraft:desert": 2, "minecraft:*caves": 3}


def configure_saved(game):
    path = game / "config/naturescompass.json"
    path.parent.mkdir(parents=True, exist_ok=True)
    config = {"common": {"perBiomeXpLevels": SAVED_COSTS, "maxNextSearches": 3}, "client": {}}
    path.write_text(json.dumps(config), encoding="utf-8")
    return config


def verify_saved(game):
    # The publisher writes default properties and comments alongside the provided values.
    common = json.loads((game / "config/naturescompass.json").read_bytes())["common"]
    if common["perBiomeXpLevels"] != SAVED_COSTS or common["maxNextSearches"] != 3:
        raise RuntimeError("Nature's Compass changed saved costs or the next-search limit")
    return common["perBiomeXpLevels"]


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
