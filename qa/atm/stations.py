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
TRANSFER_FRAMES = {"station-jei-missing", "station-jei-ready", "station-jei-filled"}
CHECKS = {key + "-" + suffix for key in BLOCKS for suffix in ("captured-session", "menu", "hosted", "server", "closed")}
CHECKS.update(("station-west", "station-east-confirmed", "station-neighbor-pickup", "station-neighbor-return",
               "station-grid-cleared", "station-result-taken", "station-north-available",
               "station-north-selected", "station-reselected", "station-rediscovered-server",
               "station-output-identity", "station-changed-identity", "station-full-identity", "station-slab-identity",
               "station-jei-missing-target", "station-jei-ready-target", "station-jei-missing-inert",
               "station-jei-server", "station-jei-result", "station-jei-conservation", "station-jei-closed"))


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pin = PORT if version == "1.21.1" else next(entry for entry in lock["files"] if entry["project"] == PORT["project"])
    files = [pin]
    for project in (238222, 1689768):
        dependency, = [entry for entry in lock["files"] if entry["project"] == project]
        files.append(dependency)
    for file in files:
        pack.download(file, game)
    expected = {"jei": "19.76.1.484", "mezz_config": "0.7.5"} if version == "1.21.1" else {
        "jei": "29.54.0.123", "mezz_config": "0.7.6"}
    expected[MOD] = version + "-1.0.4"
    return lock["neoforge"], expected, {"source": PROFILES[version], "files": files}
