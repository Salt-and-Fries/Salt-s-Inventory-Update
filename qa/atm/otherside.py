"""Deeper and Darker portal, loading UI and return to the Overworld on ATM10."""
from . import pack


PROFILES = ("1.21.1",)
LOADING = "com.kyanite.deeperdarker.client.OthersideReceivingLevelScreen"
TRIPS = ("otherside-enter", "otherside-leave")
INVENTORY = {"otherside-inventory", "otherside-return-inventory"}
FRAMES = INVENTORY | {name + suffix for name in TRIPS for suffix in ("-loading", "-arrival")}
CHECKS = set(TRIPS) | INVENTORY | {name + "-clean" for name in TRIPS}


def stage(mc, game):
    lock = pack.read_lock("atm10")
    pin, = (item for item in lock["files"] if item["project"] == 659011)
    pack.download(pin, game)
    return lock["neoforge"], {"deeperdarker": "1.4.1"}, {"files": [pin]}
