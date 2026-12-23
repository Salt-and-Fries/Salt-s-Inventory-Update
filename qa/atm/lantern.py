"""Torchmaster's slotless Feral Flare Lantern on the two 1.21.1 releases."""
from . import pack

PROFILES = ("1.21.1",)
BLOCKS = {"torch-lantern": "torchmaster:feral_flare_lantern"}
FRAMES = {*BLOCKS, "torch-changed", "torch-restored"}
CHECKS = {"torch-lantern-" + field for field in ("menu-type", "api-definition", "captured-session", "session-closed")}
CHECKS.update({"torch-changed-server", "torch-restored-server"})


def stage(version, game):
    lock = pack.read_lock("atm10")
    pin = next(file for file in lock["files"] if file["project"] == 254268)
    pack.download(pin, game)
    return lock["neoforge"], {"torchmaster": "21.1.13"}, {"files": [pin]}
