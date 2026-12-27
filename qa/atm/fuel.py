"""Fuel Goes Here, including a test-only dual-use log in its reloadable forced fuel tag."""

from . import furnaces, pack


PROFILES = {"1.20.1": "forge", "1.21.1": "atm10"}
FORGE = {"project": 659090, "file": 4579966, "path": "mods/fuelgoeshere-1.20.0-1.0.1.jar", "size": 9218,
         "sha512": "ebe0e04b4d0c83e872af27066d17caba16b81eb80903f24992304a2d1771085cb29255fa14afe0e88b7d9701d0c89b2fc169aef26a4aa04a3e7fe421a827cb28"}
VANILLA = {f"fuel-{name}": "minecraft:" + name for name in ("furnace", "smoker", "blast_furnace")}


def blocks(version):
    return VANILLA | ({"fuel-iron": furnaces.BLOCKS["if-iron"]} if version == "1.21.1" else {})


def transfers(label):
    if label in ("fuel-smoker", "fuel-blast_furnace"):
        return {label + "-coal"}
    prefix = "fuel" if label == "fuel-furnace" else label
    return {prefix + "-" + key for key in ("forced", "normal", "full", "other", "merge", "partial")}


def coverage(menus):
    actions = {action for label in menus for action in transfers(label)}
    checks = {name + "-" + side for name in actions for side in ("client", "server")}
    checks.update(name + "-" + suffix for name in menus
                  for suffix in ("captured-session", "api", "menu-type", "slot-count", "session-closed"))
    return set(menus) | actions, checks


FRAMES, CHECKS = coverage(VANILLA)
IRON_FRAMES, IRON_CHECKS = coverage(("fuel-iron",))


def stage(version, game):
    if version == "1.20.1":
        pin, runtime, release = FORGE, "47.4.0", "1.20.0-1.0.1"
    else:
        lock = pack.read_lock(PROFILES[version])
        pin, = [f for f in lock["files"] if f["file"] == 6003423]
        runtime, release = lock["neoforge"], "1.21.1-1.2.0"
    files = [pin]
    mods = {"fuelgoeshere": release}
    if version == "1.21.1":
        # Only this release has a second transfer mixin for Iron Furnaces.
        files.append(next(f for f in lock["files"] if f["file"] == 7034259))
        mods[furnaces.MOD] = furnaces.PROFILES[version]
    for file in files:
        pack.download(file, game)
    return runtime, mods, {"files": files, "fixture_tag_addition": "minecraft:oak_log"}
