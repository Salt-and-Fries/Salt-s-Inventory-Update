"""Pocket Storage tiers in ATM10 and the preceding Forge release."""

from . import pack

PROFILES = {"1.20.1": "1.20.1-1.0.4-build.28", "1.21.1": "1.2.5"}
FORGE = {"project": 367734, "file": 4689362, "path": "mods/pocketstorage-1.20.1-1.0.4-build.28.jar",
         "size": 260218, "sha512": "c049c16fa74dc9c0f85627ef4188ee3c4d60359c1f7c2be4320c03eb3005f786"
                                   "3239bde5b7bf7f281d22deb636b184ec77c594dd76182447c32a1bee1c871a66"}
ITEMS = {f"pocket-{i}": f"pocketstorage:psu_{i}" for i in range(1, 5)}
MENU = "pocketstorage:psu_container"
FRAMES = {name + "-" + action: owner for name, owner in ITEMS.items() if name in ("pocket-1", "pocket-4")
          for action in (("down", "load", "return", "up") if name == "pocket-4" else ("load", "return"))}
FRAMES.update(dict.fromkeys(("pocket-offhand", "pocket-inspect", "pocket-saved"), ITEMS["pocket-4"]))


def screen(version):
    return "com.flanks255." + ("psu" if version == "1.20.1" else "pocketstorage") + ".gui.PSUGui"


def stage(version, game):
    source = None if version == "1.20.1" else "atm10"
    runtime, pin = "47.4.0", FORGE
    if source:
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        pin = next(entry for entry in lock["files"] if entry["project"] == FORGE["project"])
    pack.download(pin, game)
    return runtime, {"pocketstorage": PROFILES[version]}, {"source": source, "files": [pin]}
