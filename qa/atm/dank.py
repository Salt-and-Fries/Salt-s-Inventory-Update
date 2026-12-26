"""Exercise each storage tier against the upstream stable release on its loader."""
from . import pack


ITEMS = {"dank-" + str(tier): "dankstorage:dank_" + str(tier) for tier in range(1, 8)}
DOCK_FRAMES = {"dank-dock", "dank-cursor", "dank-empty-filter", "dank-cleared"}
AUTO_CLEAR = "dank-auto-clear"
SCREENS = {"1.20.1": "CDankStorageScreen", "1.21.1": "DankStorageScreen", "26.1.2": "DankScreen"}
FABRIC = {
    "1.20.1": (7300644, "16", 234447,
               "6b421666e352e1569e6b387c7aa4d27f7e4ceac9454369665a06b7106c671842"
               "c8310d88a219a4647a70767ae9a0d4b9b90cd6ce9997171ddc1f5b6346e77601"),
    "1.21.1": (7539722, "20", 237099,
               "a9f86ed94ed2abad330868916f05b3e64f11b0a336739c7f43e5dc7a3d62ac89"
               "7d4ead08cbe7252445f3695680274bbb56a9ef0cf2ef329125064fef7759f419"),
    "26.1.2": (9262860, "2", 259284,
               "f5a83e87073817fb55e60ae6d8b0c1158bf2abdaed813179234835bb9b0ccac1"
               "9ff2ebf41ed7cf8a6ae7708e89f873b639987dee794d4443ff3819218b5ef827"),
}


PACK_RELEASE = "2"


def checks(mc, loader):
    actions = {"dank-focus", "dank-transfer-9", "dank-transfer-10", "dank-player-not-locked", "dank-ghost",
               "dank-server", "dank-frequency-toggle", "dank-frequency-restore", "dank-frequency-type",
               "dank-frequency-save", "dank-frequency-server", "dank-dock-type", "dank-dock-contents",
               "dank-dock-server", "dank-dock-close", "dank-extract-9", "dank-return-9", "dank-return-10",
               "dank-empty-filter", "dank-unlock", "dank-cleared-server"}
    actions.add("dank-remainder-10" if mc == "1.20.1" and loader == "fabric" else "dank-extract-10")
    if mc != "1.20.1":
        actions.update({"dank-hide", "dank-dock-auto-false", "dank-dock-auto-true",
                        "dank-relock", "dank-auto-clear", "dank-auto-server"})
    return actions


def frames(version):
    return {"dank-count", "dank-ghost", "dank-frequency-toggle", "dank-frequency-unavailable"} | DOCK_FRAMES | (
        set() if version == "1.20.1" else {"dank-config", "dank-auto", AUTO_CLEAR})


def menu(version, item):
    if version == "1.20.1":
        return item.replace("dankstorage:dank_", "dankstorage:portable_dank_")
    return item


def stage(version, game):
    if version == "1.20.1":
        pin = {"project": 335673, "file": 7300650, "path": "mods/dankstorage-forge-1.20.1-16.jar",
               "size": 245313,
               "sha512": "8250be51b53e9b73c82d8a686f7c6b7b240554d3abd58ea6b9e2c5e199036458"
                         "ab1808fcf80fb02e8bdd2694f44313d9014a1607c204e6b45ac25f93b0cccc75"}
        pack.download(pin, game)
        return "47.4.0", {"dankstorage": "16"}, {"files": [pin]}
    if version == "26.1.2":
        source, mod_version = "atm11", PACK_RELEASE
        pin, = [p for p in pack.read_lock(source)["files"] if p["project"] == 335673]
    else:
        source, mod_version = "atm10", "20"
        pin = {"project": 335673, "file": 7539725, "path": "mods/dankstorage-neoforge-1.21.1-20.jar",
               "size": 252846,
               "sha512": "df4d91803d320e7101f906fa7461494e33b532b125c9549bf15022b17ae556e4799dbd38a7c71675174746ab4c8b5ae82629e2ebc1e1d8facbb5ea6687242edb"}
    pack.download(pin, game)
    return pack.read_lock(source)["neoforge"], {"dankstorage": mod_version}, {"runtime": source, "files": [pin]}
