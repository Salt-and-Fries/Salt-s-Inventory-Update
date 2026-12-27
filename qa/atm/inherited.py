"""Vanilla menu types backed by BWG and Everything is Copper server implementations."""

import json
from pathlib import Path

from . import boats, catalog, fabric, forge, pack


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
ASPEN = "inherited-aspen"
ANVIL = "inherited-copper"
MENUS = {ASPEN: ("minecraft:crafting", 46), ANVIL: ("minecraft:anvil", 39)}
SIGNS = {"aspen-sign": "net.minecraft.client.gui.screens.inventory.SignEditScreen",
         "aspen-hanging": "net.minecraft.client.gui.screens.inventory.HangingSignEditScreen"}
FRAMES = boats.SHARED_FRAMES | SIGNS.keys()
CHECKS = boats.SHARED_CHECKS | {label + "-" + check for label in SIGNS for check in ("native", "saved")}


def blocks(version, loader):
    routes = {ASPEN: "biomeswevegone:aspen_crafting_table"}
    if loader != "fabric" and version in ("1.20.1", "1.21.1"):
        routes[ANVIL] = "everythingcopper:copper_anvil"
    return routes


def stage(version, game):
    if version == "1.21.1":
        lock = pack.read_lock("atm10")
        pins = {entry["project"]: entry for entry in lock["files"]}
        files = [pins[project] for project in (1070751, 693313, 962544, 388172, 940057, 579545)]
        for pin in files:
            pack.download(pin, game)
        expected = {"biomeswevegone": "2.6.4", "corgilib": "5.0.0.10", "ohthetreesyoullgrow": "5.3.6",
                    "geckolib": "4.9.6", "terrablender": "4.1.0.8", "everythingcopper": "1.21.1-2.4.5"}
        receipt = {"source": "atm10", "files": files}
        catalog.stage(version, game, expected, receipt)
        return lock["neoforge"], expected, receipt
    loader = "forge" if version == "1.20.1" else "neoforge"
    files = PINS[version][loader]
    target, = [t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
               if t["minecraft"] == version and t["loader"] == loader]
    runtime = "47.4.0" if loader == "forge" else target["qa_runtime"][loader]
    expected = {pin["mod"]: pin["release"] for pin in files}
    if loader == "forge":
        files = [*files, forge.JEI]
        expected["jei"] = "15.20.0.127"
    return runtime, expected, {"source": "curseforge+modrinth",
                               "artifacts": [fabric.artifact(pin, game) for pin in files]}
