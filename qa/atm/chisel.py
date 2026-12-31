"""Rechiseled held chisel with the original Core Lib widgets and recipes."""
from . import pack

PROFILES = {"1.21.1": "atm10"}
ITEM = "rechiseled:chisel"
ITEMS = {"chisel": ITEM}
MENU = "rechiseled:chisel_container"
SHAPES = {f"chisel-{choice}-scale-3" for choice in ("stairs", "slab", "block", "tiles", "connect", "normal", "return")}
BASE_FRAMES = SHAPES | {"chisel-inventory", "chisel", "chisel-loaded", "chisel-search", "chisel-clear", "chisel-bricks", "chisel-all"}
BASE_CHECKS = {frame + "-server" for frame in SHAPES} | {
          "chisel-scale-3-visible", "chisel-scale-2-visible",
          "chisel-inventory-source", "chisel-inventory-locked", "chisel-inventory-released",
          "chisel-captured-session", "chisel-client-lock", "chisel-server-lock",
          "chisel-menu-type", "chisel-loaded", "chisel-search", "chisel-clear", "chisel-released", "chisel-server"}

FRAMES = BASE_FRAMES | {"chisel-belt"}
CHECKS = BASE_CHECKS | {"chisel-belt-source", "chisel-belt-locked", "chisel-belt-released"}


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pins = []
    for project in (558998, 438332, 454372, 854949, 309927, 238222, 1689768):
        pin, = [f for f in lock["files"] if f["project"] == project]
        pack.download(pin, game)
        pins.append(pin)
    return lock["neoforge"], {"rechiseled": "1.3.0", "supermartijn642corelib": "1.1.29",
                              "fusion": "1.3.18", "curios": "9.6.1+1.21.1", "jei": "19.76.1.484",
                              "mezz_config": "0.7.5"}, {"source": PROFILES[version], "files": pins}
