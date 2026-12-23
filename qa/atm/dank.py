"""Exercise each storage tier against the upstream stable release on its loader."""
from . import pack


ITEMS = {"dank-" + str(tier): "dankstorage:dank_" + str(tier) for tier in range(1, 8)}
FRAMES = {"dank-count", "dank-ghost", "dank-config", "dank-auto", "dank-dock"}
SCREENS = {"1.21.1": "DankStorageScreen", "26.1.2": "DankScreen"}


def stage(version, game):
    if version == "26.1.2":
        source, mod_version = "atm11", "2"
        pin, = [p for p in pack.read_lock(source)["files"] if p["project"] == 335673]
    else:
        source, mod_version = "atm10", "20"
        pin = {"project": 335673, "file": 7539725, "path": "mods/dankstorage-neoforge-1.21.1-20.jar",
               "size": 252846,
               "sha512": "df4d91803d320e7101f906fa7461494e33b532b125c9549bf15022b17ae556e4799dbd38a7c71675174746ab4c8b5ae82629e2ebc1e1d8facbb5ea6687242edb"}
    pack.download(pin, game)
    return pack.read_lock(source)["neoforge"], {"dankstorage": mod_version}, {"runtime": source, "files": [pin]}
