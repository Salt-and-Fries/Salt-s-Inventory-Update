"""Persistent crafting grids and physical neighboring inventories on Just Enough Crafting Tables."""

import json
from pathlib import Path

from . import craftingtweaks, fabric, kitchen, overlays, pack


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PACKS = {"1.21.1": "atm10", "26.1.2": "atm11"}
PROFILES = tuple(PINS)
FABRIC_API = {"1.20.1": "0.92.12", "1.21.1": "0.116.17", "26.1.2": "0.155.3", "26.3": "0.165.0"}
PORT = {"project": 1757848, "file": 10416081, "path": "mods/justenoughcraftingtables-neoforge-1.21.1-1.0.4.jar",
        "size": 318288, "sha512": "fe676adb6f651677e0c4b78887ae12bdb869b59f5f8e3b180bad9fe27d507c3d"
                                  "79983d50eb0a259879e8c265ecb0ec1eff851be8c5d8997a696e7cd33f281c56"}
MOD = "justenoughcraftingtables"
MENU = MOD + ":crafting_station"
BLOCKS = {"station-full": MENU, "station-slab": MENU + "_slab"}
FRAMES = {*BLOCKS, "station-east", "station-reopened", "station-six", "station-cleared", "station-north", "station-rediscovered"}
FRAMES.update(("station-repeat", "station-to-store", "station-stored"))
TRANSFER_FRAMES = {"station-jei-missing", "station-jei-ready", "station-jei-filled"}
TWEAK_FRAMES = {"station-tweak-balance", "station-tweak-rotate", "station-tweak-clear"}
CHECKS = {key + "-" + suffix for key in BLOCKS for suffix in ("captured-session", "menu", "hosted", "server", "closed")}
CHECKS.update({"station-persisted", "station-reopened-identity", "station-two"})
CHECKS.update(f"station-{action}-server" for action in ("connected", "repeat", "single", "player", "to-store", "stored"))
CHECKS.update(f"station-side-{side}-{check}" for side in ("down", "up", "north", "south", "west", "east")
              for check in ("active", "identity"))
CHECKS.update(("station-west", "station-east-confirmed", "station-neighbor-pickup", "station-neighbor-return",
               "station-grid-cleared", "station-result-taken", "station-north-available",
               "station-north-selected", "station-reselected", "station-rediscovered-server",
               "station-output-identity", "station-changed-identity", "station-full-identity", "station-slab-identity",
               "station-jei-missing-target", "station-jei-ready-target", "station-jei-missing-inert",
               "station-jei-server", "station-jei-result", "station-jei-conservation", "station-jei-closed"))


def inputs(version, loader, jei):
    config, = [pin for pin in overlays.PINS[version][loader] if pin["project_id"] == "7tEfOcA7"]
    return [PINS[version][loader], config, jei]


def stage(version, game):
    if version not in PACKS:
        loader = "forge" if version == "1.20.1" else "neoforge"
        target, = [t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                   if t["minecraft"] == version and t["loader"] == loader]
        jei = target["integrations"]["jei"]
        files = inputs(version, loader, jei)
        # The publisher sets minimums above our normal Forge and NeoForge pins.
        runtime = "47.4.28" if loader == "forge" else "26.3.0.100"
        expected = {MOD: version + "-1.0.4", "mezz_config": "0.7.6", "jei": jei["version"]}
        return runtime, expected, {"source": "curseforge+modrinth",
                                   "artifacts": [fabric.artifact(pin, game) for pin in files]}
    lock = pack.read_lock(PACKS[version])
    pin = PORT if version == "1.21.1" else next(entry for entry in lock["files"] if entry["project"] == PORT["project"])
    files = [pin]
    for project in (238222, 1689768):
        dependency, = [entry for entry in lock["files"] if entry["project"] == project]
        files.append(dependency)
    for file in files:
        pack.download(file, game)
    expected = {"jei": "19.76.1.484", "mezz_config": "0.7.5"} if version == "1.21.1" else {
        "jei": "29.54.0.123", "mezz_config": "0.7.6"}
    expected[MOD] = version + "-1.0.4"
    # Use the pack's station provider and CT/Balm pair without adding the separate AE2 fixture.
    runtime, tweaks, receipt = kitchen.stage_pair(version, game, "craftingtweaks", craftingtweaks.PACKS, craftingtweaks.pins)
    if runtime != lock["neoforge"]:
        raise ValueError("Station and Crafting Tweaks runtimes must agree")
    expected.update(tweaks)
    files.extend(receipt["files"])
    return lock["neoforge"], expected, {"source": PACKS[version], "files": files}
