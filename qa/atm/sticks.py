"""The nine portable workstations from the two release packs."""
from . import pack


PROFILES = {"1.21.1": ("atm10", "1.21.0.6"), "26.1.2": ("atm11", "26.1-1.1")}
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
FRAMES = set(ITEMS) | {"crafting-output", "stick-wheel", "stick-wheel-crafting", "stick-offhand-grid"}
CHECKS = {"crafting-consumes-four-planks", "stick-wheel-real-menu", "stick-wheel-closed", "stick-wheel-source-locked",
          "stick-lock-only-used-copy", "stick-untouched-twin", "stick-exact-grid-restored", "stick-offhand-released"}
CHECKS.update(name + "-" + suffix for name in ITEMS for suffix in ("item-menu", "captured-session",
                                                                   "window-size-positive", "source-protected", "session-closed"))


def stage(version, game):
    source, release = PROFILES[version]
    lock = pack.read_lock(source)
    pin, = [entry for entry in lock["files"] if entry["project"] == 577850]
    pack.download(pin, game)
    return lock["neoforge"], {"crafting_on_a_stick": release}, {"source": source, "files": [pin]}
