"""Run the publisher Market and Balm, including both packs' exact server releases."""
import json
from pathlib import Path

from . import kitchen

MOD = "farmingforblockheads"
PACKAGE = "net.blay09.mods.farmingforblockheads.client.gui.screen."
PACKS = {"1.21.1": ("atm10", "21.1.14", "21.0.68"), "26.1.2": ("atm11", "26.1.2.6", "26.1.2.16")}
PROFILES = kitchen.PROFILES
SLOTS = {"farm-market": 50, "farm-shipping_bin": 48, "farm-fishing_barrel": 45}


def blocks(version):
    return {label: MOD + ":" + label.split("-")[1] for label in SLOTS
            if version.startswith("26.") or label == "farm-market"}


def frames(label):
    states = ("search", "filtered", "selected", "bought") if label == "farm-market" else ("loaded", "finished")
    return [label + "-" + state for state in states]


def screen(label):
    return PACKAGE + label.split("-")[1].title().replace("_", "") + "Screen"


def pins(mc, loader):
    market = json.loads(Path(__file__).with_suffix(".json").read_bytes())[mc][loader]
    balm, = [p for p in kitchen.PINS[mc][loader] if p["project_id"] == "MBAkmtvl"]
    return [market, balm]


def stage(version, game):
    return kitchen.stage_pair(version, game, MOD, PACKS, pins)
