"""Logistics Networks monitors, portable editors and both wrench workspaces."""
from . import pack

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
PKG = "me.almana.logisticsnetworks.client.screen."
MOD = "logisticsnetworks"
PREFIX = MOD + ":"
BLOCKS = {"ln-computer": PREFIX + "computer", "ln-server_rack": PREFIX + "server_rack"}
NODE = "ln-node"
BLOCKS[NODE] = "minecraft:barrel"
EDITS = ("ln-medium_filter", "ln-recipe_card", "ln-clipboard")
ROUTING = tuple(NODE + "-" + stage for stage in ("held", "sent", "paused", "resumed"))
FRAMES = {name + "-configured": name for name in EDITS}
FRAMES.update(dict.fromkeys(ROUTING, NODE))
FRAMES.update({"ln-pattern_setter-feedback": "ln-pattern_setter", "ln-node-network": NODE, "ln-node-assigned": NODE, "ln-node-settings": NODE,
               "ln-clipboard-settings": "ln-clipboard"})
FILTERS = ("small_filter", "medium_filter", "big_filter", "mod_filter", "name_filter")
ITEMS = {"ln-" + name: PREFIX + name for name in (*FILTERS, "pattern_setter", "recipe_card")}
ITEMS.update(dict.fromkeys(("ln-clipboard", "ln-mass_placement"), PREFIX + "wrench"))
SLOTS = {"computer": 1, "server_rack": 0, "pattern_setter": 38, "recipe_card": 36,
         "clipboard": 42, "node": 42, "mass_placement": 0, "mod_filter": 37, "name_filter": 36,
         "small_filter": 81, "medium_filter": 81, "big_filter": 81}
FORGE = {"project": 1448257, "file": 9642903, "path": "mods/logisticsnetworks-1.20.1-1.4.0.jar",
         "size": 2438725, "sha512": "6c3c9a9c418d0c62cf57ab330a3cfdc0305724e274444f00dd7355951287cc0b"
                                  "31b5859e869d04fddc618fb71babc2e17260484c2af9b4fb7ce61eb71a54a2b5"}


def route(label):
    name = label.removeprefix("ln-")
    menu = "filter" if name in FILTERS else name
    screen = "".join(word.title() for word in menu.split("_")) + "Screen"
    return PKG + screen, PREFIX + menu + "_menu", SLOTS[name]


def stage(version, game):
    if version == "1.20.1":
        runtime, source, pin, expected = "47.4.0", "forge", FORGE, "1.4.0"
    else:
        source, expected = ("atm10", "1.18.1") if version == "1.21.1" else ("atm11", "1.14.0")
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        pin = next(entry for entry in lock["files"] if entry["project"] == 1448257)
    pack.download(pin, game)
    return runtime, {MOD: expected}, {"source": source, "files": [pin]}
