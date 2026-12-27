"""AppleSkin plus installed armor, food history and stack tooltip providers."""

import json
from pathlib import Path

from . import fabric, jade, landmarks, pack, tooltips

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = landmarks.PROFILES
WORLD = {"food-idle", "food-preview", "food-eaten", "food-restored"}
INVENTORY = {"food-before", "food-after"}
BOOK = {"food-book", "food-settings", "food-tasted", "food-tasted-hover", "food-back"}
FRAMES = WORLD | INVENTORY
CHECKS = {label + "-owned" for label in FRAMES}


def fabric_pins(version):
    result = list(PINS[version + "-fabric"].values())
    if version == "1.20.1":
        result.append(jade.PINS[jade.FABRIC[version]])
    return result


def stage(version, game):
    files = PINS[version]
    artifacts = [fabric.artifact(file, game) for file in files.values()]
    expected = {mod: file["release"] for mod, file in files.items()}
    if version == "1.20.1":
        key, expected["jade"] = jade.FORGE[version]
        artifacts.append(fabric.artifact(jade.PINS[key], game))
    elif version in tooltips.PACK_JADE:
        lock = pack.read_lock(tooltips.PROFILES[version])
        file, = [f for f in lock["files"] if f["project"] == 324717]
        pack.download(file, game)
        artifacts.append(file)
        expected["jade"] = tooltips.PACK_JADE[version]
    return PROFILES[version], expected, {"artifacts": artifacts}
