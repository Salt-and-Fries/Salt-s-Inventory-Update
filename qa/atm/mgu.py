"""Mob Grinding Utils machine blocks and their published 1.20.1 and ATM10 builds."""
from . import pack

PROFILES = ("1.20.1", "1.21.1")
MOD = "mob_grinding_utils"
ROOT = MOD + ".inventory.client."
STATES = {"mgu-xp-gauge": "mgu-xpsolidifier", "mgu-jelly": "mgu-xpsolidifier",
          "mgu-loaded": "mgu-entity_spawner", "mgu-captured": "mgu-absorption_hopper"}
SCREENS = {"fan": "Fan", "saw": "Saw", "absorption_hopper": "AbsorptionHopper",
           "xpsolidifier": "XPSolidifier", "entity_spawner": "MGUSpawner"}


def blocks(_version):
    return {"mgu-" + name: MOD + ":" + name for name in SCREENS}


def menu(block):
    return block.replace(":xpsolidifier", ":solidifier") + "_container"


def screen(block):
    return ROOT + "Gui" + SCREENS[block.split(":")[1]]


def stage(version, game):
    if version == "1.20.1":
        runtime, source, release = "47.4.0", "forge", "1.20.1-1.1.0"
        pin = {"project": 254241, "file": 5131447, "path": "mods/mob_grinding_utils-1.20.1-1.1.0.jar",
               "size": 1357176,
               "sha512": "bfae1757848fef924e0d7d069cc60bc1e14d32082f320270a1a7f0e3d1a20f01"
                         "5afb9584d5a2941ecc6de17a8ae1f8830ca1907d84a90b0e043f0a966607116f"}
    else:
        lock = pack.read_lock("atm10")
        runtime, source, release = lock["neoforge"], "atm10", "1.1.10+mc1.21.1"
        pin = next(entry for entry in lock["files"] if entry["project"] == 254241)
    pack.download(pin, game)
    return runtime, {MOD: release}, {"source": source, "files": [pin]}
