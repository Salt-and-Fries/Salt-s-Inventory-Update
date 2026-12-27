"""Paired YUNG structure loot, advancement trees, chest carts and Fabric configuration."""
import json
from pathlib import Path

from . import fabric, landmarks, pack, villages

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = ("1.20.1", "1.21.1", "26.1.2")
API = {"1.20.1-forge": "PJOYAmAs", "1.20.1-fabric": "lscV1N5k", "1.21.1-fabric": "9rzwORd6",
       "26.1.2-neoforge": "jPWeixDa", "26.1.2-fabric": "lmLenYfY"}
SITES = {"desert-puzzle": "lectern", "stronghold-library": "lectern", "dungeon-cache": "barrel",
         "jungle-cache": "barrel", "fortress-cache": "barrel", "witch-cache": "barrel",
         "monument-chest": "chest", "mineshaft-cart": "chest_minecart"}
TREES = {"tree-betterdeserttemples", "tree-betterdungeons", "tree-fortress", "tree-stronghold"}
TURNS = {"desert-puzzle-next", "desert-puzzle-back"}
HUD = {"dragon-before", "dragon-summoning", "dragon-hud", "dragon-clear"}
FRAMES = set(SITES) | TREES | TURNS | HUD | {"dragon-gear"}
CHECKS = {"tree-open", "tree-close", "mineshaft-cart-remove"} | {name + "-selected" for name in TREES}
CHECKS.update("dragon-" + phase for phase in ("enter", "summoning", "visible", "authority", "gear", "resume", "return"))
CHECKS.update(name + suffix for name in TURNS for suffix in ("", "-server"))
for label, block in SITES.items():
    steps = ("take",) if block == "lectern" else ("pick", "return", "close")
    CHECKS.update(label + "-" + step for step in ("place", "open", *steps, "server"))


def settings(version):
    return {"settings-" + pin["mod"] for pin in PINS[version + "-fabric"]}


def pins(version, loader):
    target = version + "-" + loader
    return [*PINS[target], villages.PINS[API[target]]]


def stage(version, game):
    if version == "1.21.1":
        lock = pack.read_lock("atm10")
        by_project = {entry["project"]: entry for entry in lock["files"]}
        selected = [by_project[key] for key in (1015100, 1015096, 1015105, 1015112, 1015114, 1015115,
                                                 1015118, 1015123, 1015127, 1015144)]
        for entry in selected:
            pack.download(entry, game)
        expected = {"yungsapi": "1.21.1-NeoForge-5.1.9", "bettermineshafts": "1.21.1-NeoForge-5.1.1",
                    "betterstrongholds": "1.21.1-NeoForge-5.1.3", "betterdungeons": "1.21.1-NeoForge-5.1.4",
                    "betterdeserttemples": "1.21.1-NeoForge-4.1.5", "betteroceanmonuments": "1.21.1-NeoForge-4.1.2",
                    "betterfortresses": "1.21.1-NeoForge-3.1.5", "betterjungletemples": "1.21.1-NeoForge-3.1.2",
                    "betterendisland": "1.21.1-NeoForge-3.1.2", "betterwitchhuts": "1.21.1-NeoForge-4.1.1"}
        return lock["neoforge"], expected, {"source": "atm10", "files": selected}
    loader = "forge" if version == "1.20.1" else "neoforge"
    expected = {pin["mod"]: pin["version"] for pin in PINS[version + "-" + loader]}
    expected["yungsapi"] = "1.20-Forge-4.0.6" if loader == "forge" else "26.1.2-NeoForge-6.1.3"
    return landmarks.PROFILES[version], expected, {"source": "publisher", "artifacts": [
        fabric.artifact(pin, game) for pin in pins(version, loader)]}
