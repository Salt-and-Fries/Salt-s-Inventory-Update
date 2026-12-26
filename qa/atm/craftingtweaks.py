"""Crafting Tweaks with the pack locks or matching publisher ports and Balm."""
import json
from pathlib import Path

from . import kitchen

PACKS = {"1.21.1": ("atm10", "21.1.11", "21.0.68"), "26.1.2": ("atm11", "26.1.2.4", "26.1.2.16")}
PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
ACTIONS = {"table-balance", "table-rotate", "table-clear"}
FRAMES = ACTIONS | {"table-workbench", "table-seed"}
CHECKS = {label + "-server" for label in ACTIONS} | {
    "table-incompatible-server", "table-craft-stack-server", "table-full-server",
    "table-workbench-captured-session", "table-workbench-session-closed", "table-workbench-window-size-positive"}


def pins(mc, loader):
    return [PINS[mc][loader], kitchen.balm(mc, loader)]


def stage(version, game):
    return kitchen.stage_pair(version, game, "craftingtweaks", PACKS, pins)
