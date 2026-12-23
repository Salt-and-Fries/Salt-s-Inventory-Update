"""Rechiseled held chisel with the original Core Lib widgets and recipes."""
from . import pack

PROFILES = {"1.21.1": "atm10"}
ITEM = "rechiseled:chisel"
ITEMS = {"chisel": ITEM}
MENU = "rechiseled:chisel_container"
FRAMES = {"chisel", "chisel-loaded", "chisel-search", "chisel-clear", "chisel-bricks", "chisel-all"}
CHECKS = {"chisel-captured-session", "chisel-client-lock", "chisel-server-lock",
          "chisel-menu-type", "chisel-loaded", "chisel-search", "chisel-clear", "chisel-released", "chisel-server"}


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pins = []
    for project in (558998, 438332, 454372, 854949):
        pin, = [f for f in lock["files"] if f["project"] == project]
        pack.download(pin, game)
        pins.append(pin)
    return lock["neoforge"], {"rechiseled": "1.3.0", "supermartijn642corelib": "1.1.29",
                              "fusion": "1.3.18"}, {"source": PROFILES[version], "files": pins}
