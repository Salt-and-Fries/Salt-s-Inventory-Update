"""Portable workstations, the modern selection wheel and legacy non-persistent grids."""
import json
from pathlib import Path
from . import fabric, pack


PACKS = {"1.21.1": ("atm10", "1.21.0.6"), "26.1.2": ("atm11", "26.1-1.1")}
PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
RELEASES = {"1.20.1": "1.1.5", "26.2": "26.2-1.1", "26.3": "26.3-1.0"}
PROFILES = (*PACKS, *RELEASES)
STATIONS = {
    "crafting_table": ("crafting", "Crafting"),
    "loom": ("loom", "Loom"),
    "grindstone": ("grindstone", "Grindstone"),
    "cartography_table": ("cartography_table", "CartographyTable"),
    "stonecutter": ("stonecutter", "Stonecutter"),
    "smithing_table": ("smithing", "Smithing"),
    "anvil": ("anvil", "Anvil"),
    "chipped_anvil": ("anvil", "Anvil"),
    "damaged_anvil": ("anvil", "Anvil"),
}
ITEMS = {"stick-" + path: "crafting_on_a_stick:" + path for path in STATIONS}
SCREENS = {"crafting_on_a_stick:" + path: "net.minecraft.client.gui.screens.inventory." + screen + "Screen"
           for path, (_, screen) in STATIONS.items()}
MENUS = {"crafting_on_a_stick:" + path: "minecraft:" + menu for path, (menu, _) in STATIONS.items()}
FRAMES = set(ITEMS) | {"crafting-output", "stick-offhand-grid"}
CHECKS = {"crafting-consumes-four-planks", "stick-lock-only-used-copy", "stick-untouched-twin", "stick-offhand-released"}
CHECKS.update(name + "-" + suffix for name in ITEMS for suffix in ("item-menu", "captured-session",
                                                                   "window-size-positive", "source-protected", "session-closed"))


def coverage(version):
    if version == "1.20.1":
        return FRAMES, CHECKS | {"stick-grid-returned"}
    return (FRAMES | {"stick-wheel", "stick-wheel-crafting"},
            CHECKS | {"stick-wheel-real-menu", "stick-wheel-closed", "stick-wheel-source-locked",
                      "stick-exact-grid-restored"})


def stage(version, game):
    if version in RELEASES:
        return fabric.stage_single_port(version, game, PINS[version], "crafting_on_a_stick", RELEASES[version])
    source, release = PACKS[version]
    lock = pack.read_lock(source)
    pin, = [entry for entry in lock["files"] if entry["project"] == 577850]
    pack.download(pin, game)
    return lock["neoforge"], {"crafting_on_a_stick": release}, {"source": source, "files": [pin]}
