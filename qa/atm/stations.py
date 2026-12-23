"""Persistent crafting grids and physical neighboring inventories on Just Enough Crafting Tables."""

from . import pack


PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
PORT = {"project": 1757848, "file": 10416081, "path": "mods/justenoughcraftingtables-neoforge-1.21.1-1.0.4.jar",
        "size": 318288, "sha512": "fe676adb6f651677e0c4b78887ae12bdb869b59f5f8e3b180bad9fe27d507c3d"
                                  "79983d50eb0a259879e8c265ecb0ec1eff851be8c5d8997a696e7cd33f281c56"}
MOD = "justenoughcraftingtables"
MENU = MOD + ":crafting_station"
BLOCKS = {"station-full": MENU, "station-slab": MENU + "_slab"}
FRAMES = {*BLOCKS, "station-east", "station-cleared", "station-north", "station-rediscovered"}
CHECKS = {key + "-" + suffix for key in BLOCKS for suffix in ("captured-session", "menu", "hosted", "server", "closed")}
CHECKS.update(("station-west", "station-east-confirmed", "station-neighbor-pickup", "station-neighbor-return",
               "station-grid-cleared", "station-result-taken", "station-north-available",
               "station-north-selected", "station-reselected", "station-rediscovered-server",
               "station-output-identity", "station-changed-identity", "station-full-identity", "station-slab-identity"))


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pin = PORT if version == "1.21.1" else next(entry for entry in lock["files"] if entry["project"] == PORT["project"])
    pack.download(pin, game)
    return lock["neoforge"], {MOD: version + "-1.0.4"}, {"source": PROFILES[version], "files": [pin]}
