"""Refined Storage's pack versions with a live, powered network."""

from . import pack, stick_links

CLASSIC = {"rs-classic-" + block: "refinedstorage:" + block for block in (
    "grid", "crafting_grid", "pattern_grid", "fluid_grid", "portable_grid", "disk_drive", "disk_manipulator",
    "1k_storage_block", "64k_fluid_storage_block", "interface", "fluid_interface", "detector",
    "wireless_transmitter", "network_transmitter", "crafter", "crafter_manager", "crafting_monitor",
    "security_manager", "relay", "importer", "exporter", "external_storage", "constructor", "destructor",
    "storage_monitor", "controller",
)}
CLASSIC_ITEMS = {"rs-classic-" + kind: "refinedstorage:" + item for kind, item in (
    ("filter", "filter"), ("portable_grid_item", "creative_portable_grid"),
    ("wireless_grid", "creative_wireless_grid"), ("wireless_fluid_grid", "creative_wireless_fluid_grid"),
    ("wireless_crafting_monitor", "creative_wireless_crafting_monitor"),
)}
CLASSIC_ACTIONS = {"rs-grid-deposit": "grid", "rs-grid-extract": "grid", "rs-priority-edit": "1k_storage_block"}
CLASSIC_PIN = {"project": 243076, "file": 4844585, "path": "mods/refinedstorage-1.12.4.jar",
               "size": 3300191, "sha512": "c5567666f7337c2c260bd8de96fafd8ebeddd33b0df61b76cb70f7b3940dafb5"
               "f40c082b0d897677aa47264f06c800ee24890db9e02382e9c55039e9d1248ef6"}


def classic_menu(block):
    if block.endswith("_grid") or block == "portable_grid_item":
        return "refinedstorage:grid"
    return "refinedstorage:" + {"1k_storage_block": "storage_block",
                                "64k_fluid_storage_block": "fluid_storage_block"}.get(block, block)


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
PATTERNS = {"rs-pattern-" + mode: "pattern_grid" for mode in ("processing", "stonecutter", "smithing", "crafting")}
FRAMES = {**PATTERNS, "rs-grid-deposit": "grid", "rs-grid-extract": "grid",
          "rs-detector-filter": "detector", "rs-detector-clear": "detector",
          "rs-priority-edit": "1k_storage_block"}


ADDON_ITEMS = {"rs-wireless_crafting_grid": "refinedstorage_quartz_arsenal:creative_wireless_crafting_grid"}
UPGRADE_ACTIONS = ("rs-upgrade", "rs-export", "rs-magnet")
WIRELESS_MENU = "refinedstorage_quartz_arsenal:wireless_crafting_grid"
UPGRADE_MENUS = {**{action + "-installed": WIRELESS_MENU for action in UPGRADE_ACTIONS},
                 **{f"rs-{upgrade}-{frame}": "rsinsertexportupgrade:" + upgrade + "_upgrade"
                    for upgrade in ("insert", "export", "magnet") for frame in ("upgrade", "selected")}}
ADDON_BLOCKS = {
    "rs-network_energizer": "refinedtypes:network_energizer",
    "rs-pattern_grid": "refinedstorage:pattern_grid",
    **{"rs-" + block: "refinedflowanalytics:" + block for block in ("flow_grid", "flow_monitor", "flow_detector")},
}
# Flow Analytics is in ATM11. Use its published 1.21.1 port alongside the ATM10 locks.
FLOW_PORT = {"project": 1733948, "file": 9617325, "path": "mods/refinedflowanalytics-neoforge-1.21.1-1.0.2.jar",
             "size": 602532, "sha512": "000fc5610dfa5ed824f31a69cfc4bffe7e2e8d00993c2ac395e573238bf9c677d5bdf9b6f88bd236e60bafd2f3005e252a04a2a5db60f437f6172ebd4d984760"}


def addon_blocks(loader):
    # Refined Types does not publish Fabric builds.
    return {name: block for name, block in ADDON_BLOCKS.items()
            if loader != "fabric" or not block.startswith("refinedtypes:")}


# The four tiers use different row counts or upgrade layouts and distinct menu ids.
TIERED_CABLES = {"rs-cable-" + tier + "_" + part: "cabletiers:" + tier + "_" + part
                 for tier in ("elite", "ultra", "mega", "creative")
                 for part in ("importer", "exporter", "constructor", "destructor", "interface",
                              "disk_interface", "autocrafter")}
EXTRA_BLOCKS = {"rs-extra-" + key: "extrastorage:" + key for key in (
    "advanced_importer", "advanced_exporter", "block_256k", "block_16384b_fluid",
    "iron_crafter", "gold_crafter", "diamond_crafter", "netherite_crafter",
)}
DISKS = {"rs-disks-" + key: "extradisks:" + key for key in (
    "256k_item_storage_block", "16384b_fluid_storage_block",
)}
TAG_FRAMES = {"rs-tag-seed", "rs-tag-select", "rs-tag-confirm"}
UNIVERSAL = {"rs-wireless_universal_grid": "universalgrid:creative_wireless_universal_grid"}
EXTRA_PORT = {"project": 410168, "file": 9221294, "path": "mods/ExtraStorage-26.1.2-6.1.0.jar",
              "size": 435240, "sha512": "3790ff4b361f27929f74bf9c5653132ad000e8449a9debb25126f4687f5879ff"
              "1debe4a9a41c193eb0fbdb24b7962cd7f37381d2639d4984e7233e5f86192871"}


def tier_blocks(loader):
    return TIERED_CABLES if loader == "fabric" else TIERED_CABLES | EXTRA_BLOCKS | DISKS


def native_tier_menu(label, block):
    # Both published clients call Menus.getTieredDestructors in the disk
    # interface constructor. Only the unmodified observer expects that ID.
    if label in TIERED_CABLES and block.endswith("_disk_interface"):
        return block.removesuffix("_disk_interface") + "_destructor"
    if label in DISKS:
        return "refinedstorage:" + block.split("_", 1)[1]
    return block


def stage_tiers(version, game):
    runtime, expected, receipt = stage(version, game)
    pins = {pin["project"]: pin for pin in pack.read_lock(receipt["source"])["files"]}
    if version == "1.21.1":
        expected.update(cabletiers="1.21.1-0.7.1", extradisks="1.21.1-4.0.15", extrastorage="5.1.0",
                        edivadlib="3.0.0", universalgrid="1.21.1-0.3.3", refinedstorage_quartz_arsenal="1.0.8")
    else:
        pins[410168] = EXTRA_PORT
        expected.update(cabletiers="26.1.2-1.0.3", extradisks="26.1.1", extrastorage="6.1.0",
                        edivadlib="4.0.1", universalgrid="26.1.2-1.0.3", refinedstorage_quartz_arsenal="2.0.6")
    for project in (454382, 351491, 410168, 638508, 536160, 1230483):
        pack.download(pins[project], game)
        receipt["files"].append(pins[project])
    return runtime, expected, receipt


def stage_addons(version, game):
    runtime, expected, receipt = stage(version, game)
    lock = pack.read_lock(receipt["source"])
    pins = {pin["project"]: pin for pin in lock["files"]}
    projects = [897173, 1230483, 1327983, 1654826, 1230729, 309927, 1230497, 238222, 1689768, 1733948]
    if version == "1.21.1":
        pins[1733948] = FLOW_PORT
        projects.extend((1230504, 268560))
        expected.update(refinedstorage_quartz_arsenal="1.0.8", refinedtypes="1.21.1-0.3.2",
                        rsinsertexportupgrade="1.21.1-2.1.3", refinedfluidsubstitution="1.21.1-2.0.1",
                        refinedstorage_curios_integration="1.0.0", curios="9.6.1+1.21.1",
                        refinedstorage_jei_integration="1.0.0", jei="19.76.1.484", mezz_config="0.7.5",
                        refinedstorage_mekanism_integration="1.2.0", mekanism="10.7.19",
                        refinedflowanalytics="1.21.1-1.0.2")
    else:
        expected.update(refinedstorage_quartz_arsenal="2.0.6", refinedtypes="26.1.2-1.0.3",
                        rsinsertexportupgrade="26.1.2-3.0.2", refinedfluidsubstitution="26.1.2-1.0.2",
                        refinedstorage_curios_integration="2.0.1", curios="15.0.1+26.1.2",
                        refinedstorage_jei_integration="2.0.1", jei="29.54.0.123", mezz_config="0.7.6",
                        refinedflowanalytics="26.1.2-2.0.1")
    for project in projects:
        pack.download(pins[project], game)
        receipt["files"].append(pins[project])
    return runtime, expected, receipt


def menu(block):
    return "refinedstorage:" + {"portable_grid": "portable_grid_block", "1k_storage_block": "item_storage_block",
                                "64b_fluid_storage_block": "fluid_storage_block"}.get(block, block)


def stage(version, game):
    if version == "1.20.1":
        pack.download(CLASSIC_PIN, game)
        return "47.4.0", {"refinedstorage": "1.12.4"}, {"source": "curseforge-standalone", "files": [CLASSIC_PIN]}
    source, release = PROFILES[version]
    lock = pack.read_lock(source)
    pin, = [f for f in lock["files"] if f["path"] == f"mods/refinedstorage-neoforge-{release}.jar"]
    pack.download(pin, game)
    return lock["neoforge"], {"refinedstorage": release}, {"source": source, "files": [pin]}


def stage_routes(version, game):
    runtime, expected, receipt = stage(version, game)
    pins = {pin["project"]: pin for pin in pack.read_lock(receipt["source"])["files"]}
    tools, mods = stick_links.select(version, "refinedsticks", pins)
    for pin in tools:
        pack.download(pin, game)
    expected.update(mods)
    receipt["files"].extend(tools)
    return runtime, expected, receipt
