"""Vanilla menu types backed by BWG and Everything is Copper server implementations."""

import json
from pathlib import Path

from . import boats, fabric, pack


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
ASPEN = "inherited-aspen"
ANVIL = "inherited-copper"
MENUS = {ASPEN: ("minecraft:crafting", 46), ANVIL: ("minecraft:anvil", 39)}
FRAMES = boats.FRAMES
CHECKS = boats.CHECKS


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
        return lock["neoforge"], expected, {"source": "atm10", "files": files}
    loader = "forge" if version == "1.20.1" else "neoforge"
    files = PINS[version][loader]
    target, = [t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
               if t["minecraft"] == version and t["loader"] == loader]
    runtime = "47.4.0" if loader == "forge" else target["qa_runtime"][loader]
    return runtime, {pin["mod"]: pin["release"] for pin in files}, {
        "source": "curseforge+modrinth", "artifacts": [fabric.artifact(pin, game) for pin in files]}
