"""Player-owned pylons placed with the publisher's ownership callback."""
from . import pack

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
FRAMES = {"pylon-harvester-tool", "pylon-harvester-saved"}
CHECKS = {"pylon-harvester-" + suffix for suffix in ("output", "warning", "range", "insert", "extract", "disconnected",
                                                    "reconnected", "persistent")}
TYPES = ("harvester", "infusion", "interdiction", "expulsion")


def blocks(version):
    kinds = TYPES if version == "1.20.1" else (*TYPES, "protection")
    return {"pylon-" + name: "pylons:" + name + "_pylon" for name in kinds}


def states(version):
    panels = blocks(version)
    return ({name + "-disabled": name for name in panels}
            | {name + "-area": name for name in panels if name != "pylon-infusion"}
            | {"pylon-harvester-tool": "pylon-harvester"})


def stage(version, game):
    if version == "1.20.1":
        pin = {"project": 518211, "file": 7357911, "path": "mods/pylons-1.20.1-4.3.0.jar", "size": 145274,
               "sha512": "283b47ccafc8e401bbbf09622c397793cd2eb429069d23a13a73d5a68e718448"
                         "b153ab07ef89c50ebc4d0b00c0658d935b38167133b99daa588aa1b0eec1b62a"}
        loader, mod = "47.4.0", "4.3.0"
    else:
        lock = pack.read_lock("atm10" if version == "1.21.1" else "atm11")
        pin, = [p for p in lock["files"] if p["project"] == 518211]
        loader = lock["neoforge"]
        mod = "5.4.2" if version == "1.21.1" else "6.0.1"
    pack.download(pin, game)
    return loader, {"pylons": mod}, {"files": [pin]}
