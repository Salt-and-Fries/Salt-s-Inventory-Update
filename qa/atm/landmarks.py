"""Publisher structures whose interactive blocks delegate to Minecraft."""
from . import pack

PROFILES = ("1.21.1",)
BOOKS = ("mangrove-hut", "old-manor", "old-mansion", "ship-lectern")
BARRELS = ("manor-treasure", "nomad-barrel")
FRAMES = {*BOOKS, *BARRELS, "vagabond", "vagabond-pay"}
CHECKS = {label + "-" + step for label in BOOKS for step in ("open", "take", "server")}
CHECKS.update(label + "-" + step for label in BARRELS for step in ("open", "pick", "return", "server", "close"))
CHECKS.update("vagabond-" + step for step in (
    "open", "bridge", "down", "up", "next", "row", "select", "cost", "take", "store", "close", "server"))


def stage(version, game):
    lock = pack.read_lock("atm10")
    files = {entry["project"]: entry for entry in lock["files"]}
    selected = [files[698309], files[636540], files[783522], files[1091632]]
    for entry in selected:
        pack.download(entry, game)
    expected = {"explorify": "1.6.6", "structory": "1.3.17", "structory_towers": "1.0.16", "illagerwarship": "1.0.1"}
    return lock["neoforge"], expected, {"source": "atm10", "files": selected}
