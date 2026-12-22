"""Test the optional Patchouli inventory guide with an isolated external book."""
import json

from . import pack


PROFILES = {"1.21.1": ("atm10", "1.21.1-93-NEOFORGE"), "26.1.2": ("atm11", "26.1-94")}
FRAMES = {"patchouli-inventory", "patchouli-hover", "patchouli-book", "patchouli-tooltip", "patchouli-entry"}
CHECKS = {"patchouli-button", "patchouli-deny-cursor", "patchouli-return", "patchouli-lookup",
          "patchouli-key-release", "patchouli-item-conservation"}


def stage(version, game):
    source, expected = PROFILES[version]
    lock = pack.read_lock(source)
    pin, = [entry for entry in lock["files"] if entry["project"] == 306770]
    pack.download(pin, game)
    config = game / "config/patchouli-client.toml"
    config.parent.mkdir(parents=True, exist_ok=True)
    config.write_text('inventoryButtonBook = "patchouli:workshop"\nuseShiftForQuickLookup = true\n', encoding="utf-8")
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
    return lock["neoforge"], {"patchouli": expected}, {"source": source, "files": [pin],
        "config": "patchouli-client.toml", "externalBook": "patchouli:workshop"}
