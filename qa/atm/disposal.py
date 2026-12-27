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
FRAMES.update(name + "-active" for name in CHARGERS)
for panel in ("bin-item", "bin-ultimate"):
    FRAMES.update(panel + "-" + state for state in ("items", "sample", "stored", "history"))
    CHECKS.update(panel + "-" + state for state in ("items-server", "denied", "history-protected", "conserved"))
for panels, actions in ((("bin-liquid", "bin-ultimate"), ("liquids", "water")),
                        (("bin-energy", "bin-ultimate"), ("limit", "more", "less"))):
    for name in panels:
        FRAMES.update(name + "-" + action for action in actions)
        CHECKS.update(name + "-" + action + "-server" for action in actions)


def pins(version, loader):
    libraries = [pin for pin in corelib.PINS[version][loader] if pin["filename"].startswith("supermartijn642")]
    return libraries + PINS[version][loader]


def stage(version, game):
    loader = "forge" if version == "1.20.1" else "neoforge"
    runtime, expected, receipt = corelib.stage_widgets(version, loader, game, pins(version, loader))
    if version == "1.21.1":
        # ATM10's exact 1.0.9a jar declares this build suffix in neoforge.mods.toml.
        expected["wirelesschargers"] = "1.0.9+a"
    return runtime, expected, receipt
