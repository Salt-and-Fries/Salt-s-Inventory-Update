"""Fuel Goes Here, including a test-only dual-use log in its reloadable forced fuel tag."""

from . import pack


PROFILES = {"1.20.1": "forge", "1.21.1": "atm10"}
FORGE = {"project": 659090, "file": 4579966, "path": "mods/fuelgoeshere-1.20.0-1.0.1.jar", "size": 9218,
         "sha512": "ebe0e04b4d0c83e872af27066d17caba16b81eb80903f24992304a2d1771085cb29255fa14afe0e88b7d9701d0c89b2fc169aef26a4aa04a3e7fe421a827cb28"}
MENUS = {"fuel-furnace", "fuel-smoker", "fuel-blast_furnace"}
ROUTES = {"fuel-forced", "fuel-normal", "fuel-full", "fuel-other", "fuel-smoker-coal", "fuel-blast_furnace-coal"}
FRAMES = MENUS | ROUTES
CHECKS = {name + "-server" for name in ROUTES} | {
    name + "-" + suffix for name in MENUS for suffix in ("captured-session", "api", "session-closed")
}


def stage(version, game):
    if version == "1.20.1":
        pin, runtime, release = FORGE, "47.4.0", "1.20.0-1.0.1"
    else:
        lock = pack.read_lock(PROFILES[version])
        pin, = [f for f in lock["files"] if f["file"] == 6003423]
        runtime, release = lock["neoforge"], "1.21.1-1.2.0"
    pack.download(pin, game)
    return runtime, {"fuelgoeshere": release}, {"files": [pin], "fixture_tag_addition": "minecraft:oak_log"}
