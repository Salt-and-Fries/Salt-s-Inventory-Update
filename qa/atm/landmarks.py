"""Publisher structures whose interactive blocks delegate to Minecraft."""
from . import pack

PROFILES = ("1.21.1",)
BOOKS = ("mangrove-hut", "old-manor", "old-mansion")
BARREL = "manor-treasure"
FRAMES = {*BOOKS, BARREL, "vagabond", "vagabond-pay"}
CHECKS = {label + "-" + step for label in BOOKS for step in ("open", "take", "server")}
CHECKS.update(BARREL + "-" + step for step in ("open", "pick", "return", "server", "close"))


CHECKS.update("vagabond-" + step for step in (
    "open", "bridge", "down", "up", "next", "row", "select", "cost", "take", "store", "close", "server"))


def stage(version, game):
    lock = pack.read_lock("atm10")
    files = {entry["project"]: entry for entry in lock["files"]}
    selected = [files[698309], files[636540]]
    for entry in selected:
        pack.download(entry, game)
    return lock["neoforge"], {"explorify": "1.6.6", "structory": "1.3.17"}, {"source": "atm10", "files": selected}
