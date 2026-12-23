"""Trash Cans container controls and the standalone Wireless Chargers widget."""
import json
from pathlib import Path

from . import corelib


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
SCREEN = "com.supermartijn642.trashcans.screen.TrashCanWidgetContainerScreen"
WIDGET = "com.supermartijn642.core.gui.WidgetScreen"
SLOTS = {"item": 52, "liquid": 46, "energy": 37, "ultimate": 63}
BLOCKS = {"bin-" + kind: "trashcans:" + kind + "_trash_can" for kind in SLOTS}
CHARGERS = {f"charger-{tier}-{target}": f"wirelesschargers:{tier}_wireless_{target}_charger"
            for tier in ("basic", "advanced") for target in ("block", "player")}
FRAMES = set(BLOCKS) | set(CHARGERS)
CHECKS = {name + "-" + action for name in BLOCKS for action in ("layout", "captured-session", "session-closed")}
CHECKS.update(name + "-" + action for name in CHARGERS for action in ("controls", "return"))


def pins(version, loader):
    libraries = [pin for pin in corelib.PINS[version][loader] if pin["filename"].startswith("supermartijn642")]
    return libraries + PINS[version][loader]


def stage(version, game):
    loader = "forge" if version == "1.20.1" else "neoforge"
    return corelib.stage_widgets(version, loader, game, pins(version, loader))
