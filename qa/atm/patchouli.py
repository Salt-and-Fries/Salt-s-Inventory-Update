"""Test the optional Patchouli inventory guide with an isolated external book."""
import json
from pathlib import Path

from . import fabric, pack


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PACKS = {"1.21.1": ("atm10", "1.21.1-93-NEOFORGE"), "26.1.2": ("atm11", "26.1-94")}
PROFILES = tuple(PINS)
FRAMES = {"patchouli-inventory", "patchouli-hover", "patchouli-book", "patchouli-tooltip", "patchouli-entry"}
CHECKS = {"patchouli-button", "patchouli-deny-cursor", "patchouli-return", "patchouli-lookup",
          "patchouli-key-release", "patchouli-item-conservation"}

PACK_SCREENS = {
    "laser-guide-book": ("vazkii.patchouli.client.book.gui.GuiBookLanding", "laserio:laseriobook", "", 0),
    "laser-guide-tooltip": ("net.minecraft.client.gui.screens.inventory.InventoryScreen", "", "minecraft:inventory", 46),
    "laser-guide-entry": ("vazkii.patchouli.client.book.gui.GuiBookEntry", "laserio:laser_node", "", 0),
}
PACK_CHECKS = {"laser-guide-default", "laser-guide-entry-id", "laser-guide-return", "laser-guide-server"}


def check_pack(version, mods):
    if (mods.get("patchouli") != PACKS[version][1]
            or mods.get("laserio") != {"1.21.1": "1.9.11", "26.1.2": "1.10.2"}[version]):
        raise RuntimeError("Unexpected Patchouli or LaserIO release")


def stage(version, game):
    if version == "1.20.1":
        return fabric.stage_single_port(version, game, PINS[version], "patchouli", "1.20.1-85-FORGE")
    source, expected = PACKS[version]
    lock = pack.read_lock(source)
    pin, = [entry for entry in lock["files"] if entry["project"] == 306770]
    pack.download(pin, game)
    return lock["neoforge"], {"patchouli": expected}, {"source": source, "files": [pin],
        "config": "patchouli-client.toml", "externalBook": "patchouli:workshop"}


def configure(game, loader):
    # Use the actual run directory on Forge. Inputs are remapped in a separate tree.
    folder = game / "config"
    folder.mkdir(parents=True, exist_ok=True)
    if loader == "fabric":
        (folder / "patchouli.json5").write_text(json.dumps({
            "inventoryButtonBook": "patchouli:workshop", "useShiftForQuickLookup": True,
        }), encoding="utf-8")
    else:
        (folder / "patchouli-client.toml").write_text(
            'inventoryButtonBook = "patchouli:workshop"\nuseShiftForQuickLookup = true\n', encoding="utf-8")
    book = game / "patchouli_books/workshop"
    for path, content in {
        "book.json": {"name": "Workshop Notes", "landing_text": "A guide to the workbench.", "version": "1"},
        "en_us/categories/tools.json": {"name": "Tools", "description": "Workshop equipment.", "icon": "minecraft:crafting_table"},
        "en_us/entries/workbench.json": {
            "name": "Workbenches", "icon": "minecraft:crafting_table", "category": "patchouli:tools",
            "extra_recipe_mappings": {"minecraft:crafting_table": 0},
            "pages": [{"type": "patchouli:text", "text": "Use a crafting table to unlock the larger crafting grid."}],
        },
    }.items():
        target = book / path
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(json.dumps(content), encoding="utf-8")
