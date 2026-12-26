"""Direwolf20 machine and item windows, using the pack pair and their Forge predecessors."""
from . import pack

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
MINE = "mininggadgets"
MINE_PROJECT = 351748
MINE_VERSIONS = {"1.20.1": "1.15.7", "1.21.1": "1.18.8", "26.1.2": "1.19.3"}
BUILD = "buildinggadgets2"
LASER = MINE + ":mininggadget"
FILTER_SCREEN = "com.direwolf20.mininggadgets.client.screens.FilterScreen"
FILTER = "mining-filter"
FILTER_FRAMES = (FILTER + "-sample", FILTER + "-clear")
BLOCKS = {"gadget-template": BUILD + ":template_manager", "gadget-table": MINE + ":modificationtable"}
MENUS = {"gadget-template": (BUILD + ":templatemanager", 38),
         "gadget-table": (MINE + ":modificationtable", 37)}
SCREENS = {BUILD: "com.direwolf20.buildinggadgets2.client.screen.TemplateManagerGUI",
           MINE: "com.direwolf20.mininggadgets.client.screens.ModificationTableScreen"}
ACTIONS = {"gadget-template": ("loaded", "materials", "preview", "saved", "populated", "rotated", "panned",
                               "zoomed", "reset", "vacant", "paste", "load"),
           "gadget-table": ("loaded", "installed", "hover", "retrieved")}
FORGE = [
    {"project": MINE_PROJECT, "file": 4864219, "path": "mods/mininggadgets-1.15.7.jar", "size": 642648,
     "sha512": "6b1e770e430d07ca9dd99f822e20775c63a701fc6b6884e9b74421136d1cf1a8"
               "3776079588109d2081348a1fc18cccee3246833a6b5e6de89bf1610ea85a56b4"},
    {"project": 298187, "file": 6850495, "path": "mods/buildinggadgets2-1.0.8.jar", "size": 3833683,
     "sha512": "130261b9e77c7fb968711d377d6cb2b849e172277f996c6f982ab5caa6b891c4"
               "d1c8bffd7fac3b79953f47e28d05809647c69675d994201114737d98084ed3c6"}
]


def stage(version, game):
    if version == "1.20.1":
        source, runtime, files = "forge", "47.4.0", FORGE
        expected = {MINE: MINE_VERSIONS[version], BUILD: "1.0.8"}
    else:
        ten = version == "1.21.1"
        source = "atm10" if ten else "atm11"
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        by_project = {entry["project"]: entry for entry in lock["files"]}
        files = [by_project[MINE_PROJECT], by_project[298187]]
        expected = {MINE: MINE_VERSIONS[version], BUILD: "21.1.1" if ten else "26.1.2.4"}
    for entry in files:
        pack.download(entry, game)
    return runtime, expected, {"source": source, "files": files}
