"""Refined Storage's pack versions with a live, powered network."""

from . import pack

PROFILES = {"1.21.1": ("atm10", "2.0.9"), "26.1.2": ("atm11", "3.2.1")}
BLOCKS = {"rs-" + block: "refinedstorage:" + block for block in (
    "grid", "crafting_grid", "pattern_grid", "portable_grid", "disk_drive", "disk_interface",
    "1k_storage_block", "64b_fluid_storage_block", "interface", "detector", "wireless_transmitter",
    "network_transmitter", "autocrafter", "autocrafter_manager", "autocrafting_monitor",
    "security_manager", "relay", "controller",
)}
MOUNTED = {"rs-" + block: "refinedstorage:" + block for block in (
    "importer", "exporter", "external_storage", "constructor", "destructor", "storage_monitor",
)}
ITEMS = {"rs-" + menu: "refinedstorage:" + item for menu, item in (
    ("security_card", "security_card"), ("fallback_security_card", "fallback_security_card"),
    ("regulator_upgrade", "regulator_upgrade"), ("portable_grid_item", "creative_portable_grid"),
    ("wireless_grid", "creative_wireless_grid"),
    ("wireless_autocrafting_monitor", "creative_wireless_autocrafting_monitor"),
)}
FRAMES = {"rs-grid-deposit": "grid", "rs-grid-extract": "grid",
          "rs-detector-filter": "detector", "rs-detector-clear": "detector",
          "rs-priority-edit": "1k_storage_block"}


def menu(block):
    return "refinedstorage:" + {"portable_grid": "portable_grid_block", "1k_storage_block": "item_storage_block",
                                "64b_fluid_storage_block": "fluid_storage_block"}.get(block, block)


def stage(version, game):
    source, release = PROFILES[version]
    lock = pack.read_lock(source)
    pin, = [f for f in lock["files"] if f["path"] == f"mods/refinedstorage-neoforge-{release}.jar"]
    pack.download(pin, game)
    return lock["neoforge"], {"refinedstorage": release}, {"source": source, "files": [pin]}
