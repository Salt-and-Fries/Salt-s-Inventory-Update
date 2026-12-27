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
BASIC_GESTURES = ("search", "clear", "half", "insert-one", "stow", "wheel-send", "wheel-take", "repick",
                  "restore", "wheel-cursor", "wheel-return")
CLASSIC_ACTIONS = {"rs-classic-grid-" + action: "grid" for action in (*BASIC_GESTURES, "slot-cursor", "slot-return")}
CLASSIC_ACTIONS.update({"rs-grid-deposit": "grid", "rs-grid-extract": "grid", "rs-priority-edit": "1k_storage_block"})
CLASSIC_MATRICES = ("crafting_grid", "pattern_grid")
CLASSIC_ACTIONS.update({f"rs-classic-{block}-{state}": block
                        for block in CLASSIC_MATRICES for state in ("loaded", "cleared")})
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
ROUTE_BLOCKS = {"rs-preview-grid": "refinedstorage:grid", **{"rs-" + block: "refinedstorage:" + block for block in (
    "importer", "exporter", "external_storage", "constructor", "destructor", "storage_monitor",
)}}
GRID_PREVIEW = {"rs-preview-" + label for label in ("list", "tree", "full", "back", "list-restored")}
GRID_JOB = {"rs-job-ready", "rs-job-output", "rs-job-delivered"}
GRID_PINS = {"rs-pin-automatic", "rs-pin-remove", "rs-pin-manual", "rs-pin-clear"}
CARD_FRAMES = {source + suffix: source for source in ("rs-security_card", "rs-fallback_security_card")
               for suffix in ("-edited", "-saved", "-reset", "-restored")}
ITEMS = {"rs-" + menu: "refinedstorage:" + item for menu, item in (
    ("security_card", "security_card"), ("fallback_security_card", "fallback_security_card"),
    ("regulator_upgrade", "regulator_upgrade"), ("portable_grid_item", "creative_portable_grid"),
    ("wireless_grid", "creative_wireless_grid"),
    ("wireless_autocrafting_monitor", "creative_wireless_autocrafting_monitor"),
)}
PATTERNS = {"rs-pattern-" + mode: "pattern_grid" for mode in ("processing", "stonecutter", "smithing", "crafting")}
ALTERNATIVES = {"rs-alternative-" + mode for mode in ("cancel", "select", "retain", "clear", "plain")}
GRID_GESTURES = {"rs-grid-" + action: "grid" for action in (
    *BASIC_GESTURES, "load-fill", "load-page", "load-withdraw", "load-return", "load-drain",
)}
FRAMES = {**PATTERNS, **GRID_GESTURES, "rs-grid-deposit": "grid", "rs-grid-extract": "grid",
          "rs-detector-filter": "detector", "rs-detector-clear": "detector",
          "rs-priority-edit": "1k_storage_block"}
CLEAR_KEYS = {"rs-clear-network", "rs-clear-inventory"}
CLOSE_MODES = {"rs-close-none", "rs-close-network-x", "rs-close-inventory-x",
               "rs-close-network-escape", "rs-close-inventory-escape"}


QUARTZ_POWERED = "rs-wireless_crafting_grid-powered"
QUARTZ_FRAMES = {"rs-quartz-recipe", "rs-quartz-store"}
ADDON_ITEMS = {"rs-wireless_crafting_grid": "refinedstorage_quartz_arsenal:creative_wireless_crafting_grid",
               QUARTZ_POWERED: "refinedstorage_quartz_arsenal:wireless_crafting_grid"}
UPGRADE_ACTIONS = ("rs-upgrade", "rs-export", "rs-magnet")
WIRELESS_MENU = "refinedstorage_quartz_arsenal:wireless_crafting_grid"
PICKER_AMOUNT = "rs-block_picker-amount"
UPGRADE_MENUS = {**{action + "-installed": WIRELESS_MENU for action in (*UPGRADE_ACTIONS, "rs-block_picker")},
                 PICKER_AMOUNT: WIRELESS_MENU,
                 **{f"rs-{upgrade}-{frame}": "rsinsertexportupgrade:" + upgrade + "_upgrade"
                    for upgrade in ("insert", "export", "magnet") for frame in ("upgrade", "selected")}}
FLOW_FRAMES = {"rs-flow-stored", "rs-flow-details", "rs-flow-back", "rs-flow-forward", "rs-flow-escape"}
ENERGY_FRAMES = {"rs-energy-low", "rs-energy-high"}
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
DISK_FRAMES = {"rs-disk-output", "rs-disk-return"}
TAG_FRAMES = {"rs-tag-seed", "rs-tag-select", "rs-tag-confirm"}
UNIVERSAL_TABS = {"rs-universal-crafting": WIRELESS_MENU,
                  "rs-universal-monitor": "refinedstorage:wireless_autocrafting_monitor",
                  "rs-universal-grid": "refinedstorage:wireless_grid"}
RADIO_FRAMES = {"rs-radio-deposit", "rs-radio-offline", "rs-radio-reconnect", *UNIVERSAL_TABS}
UNIVERSAL = {"rs-wireless_universal_grid": "universalgrid:creative_wireless_universal_grid"}
EXTRA_PORT = {"project": 410168, "file": 9221294, "path": "mods/ExtraStorage-26.1.2-6.1.0.jar",
              "size": 435240, "sha512": "3790ff4b361f27929f74bf9c5653132ad000e8449a9debb25126f4687f5879ff"
              "1debe4a9a41c193eb0fbdb24b7962cd7f37381d2639d4984e7233e5f86192871"}


CLASSIC_CABLES = {"rs-classic-cable-" + tier + "_" + part: "cabletiers:" + tier + "_" + part
                  for tier in ("elite", "ultra", "mega")
                  for part in ("importer", "exporter", "constructor", "destructor", "interface",
                               "disk_manipulator", "requester")}
CLASSIC_EXTRA = {"rs-classic-extra-" + key: "extrastorage:" + key for key in (
    "advanced_importer", "advanced_exporter", "block_256k", "block_16384k_fluid",
    "iron_crafter", "gold_crafter", "diamond_crafter", "netherite_crafter",
)}
CLASSIC_DISKS = {"rs-classic-disks-" + key: "extradisks:" + key for key in (
    "256k_storage_block", "16384k_fluid_storage_block", "infinite_storage_block", "infinite_fluid_storage_block",
)}
TIER_PRIORITIES = {label + "-priority": label for label in EXTRA_BLOCKS | DISKS | CLASSIC_EXTRA | CLASSIC_DISKS
                   if label.startswith(("rs-extra-block_", "rs-disks-", "rs-classic-extra-block_", "rs-classic-disks-"))
                   and "-infinite" not in label}
ADVANCED_FILTERS = {label + suffix: label for label in EXTRA_BLOCKS | CLASSIC_EXTRA
                    if label.endswith(("advanced_importer", "advanced_exporter")) for suffix in ("-filter", "-clear")}
CRAFTER_NAMES = {label + suffix: label for label in ("rs-autocrafter", "rs-cable-elite_autocrafter", "rs-extra-gold_crafter")
                 for suffix in ("-draft", "-cancel", "-saved")}
CLASSIC_MODES = {"rs-classic-universal-" + mode for mode in ("crafting", "fluid", "normal")}
CLASSIC_RADIO = {"rs-classic-radio-deposit", "rs-classic-radio-reconnect"}
CLASSIC_TIER_ITEMS = {"rs-classic-wireless_universal_grid": "universalgrid:creative_wireless_universal_grid",
                      "rs-classic-insert_upgrade": "rsinsertexportupgrade:insert_upgrade",
                      "rs-classic-export_upgrade": "rsinsertexportupgrade:export_upgrade"}
CLASSIC_TIER_PINS = (
    (452645, 4845000, "creativewirelesstransmitter-1.20.1-1.1.jar", 109506,
     "d5263a012f35c14491aa1a2418b39550b72da9c3e7d379a9dc3cb23707dcc5a8"
     "11fde59e3e2055cd18c5993cf203d02891de7da55b1579446d0a0715c480bbac"),
    (454382, 5104156, "cabletiers-1.20.1-1.2.2.jar", 298768,
     "a47d2cd4ae9663062a6b8767564f5c445c3461968d74ae53b9c73ededfd268f0"
     "348856a74e898c12d01404c652897173c560d2718fc76cd497632ec7ec672861"),
    (351491, 6366217, "ExtraDisks-1.20.1-3.0.3.jar", 240420,
     "a5a211a44c83915e78df69924d32418d38499e507f28929a1944f76a73acbc49"
     "7733e9b47c300b7d2a0e9b1c7457ce59d70a30eb67d5e22dfef76275cf591988"),
    (410168, 5168999, "ExtraStorage-1.20.1-4.0.7.jar", 370532,
     "45345015591fcb371e030bcdf8e61d118987e401803ab83173eca975aa3b7b22"
     "4c00f44daed5174e9e85af4f45e9d9e4f9e29e596dc2213cb3a57a9b421176d5"),
    (638508, 4717006, "EdivadLib-1.20.1-2.0.1.jar", 14561,
     "1cfd9460c73fd7633bac7df8820f6a8c787a6cb7f28b4a847a4e80d078c87eed"
     "30bc54d1ebb68f0a2052a4d2deed97d610ee8d8ccc909b7dd7e87415e09bf104"),
    (536160, 4839781, "universalgrid-1.20.1-1.1.jar", 43879,
     "a70c721e06fc2a099f2045f3b9db335c1d749f068dcb582bbb0992d7f2f0fb4d"
     "793991d69d3177976dab40036eb969b610acfbb8d7cf4941392d7534d94fed2d"),
    (897173, 5355289, "rsinsertexportupgrade-1.20.1-1.4.0.jar", 66932,
     "205b5f18193e4d8633288c397a7430cb5262120c9286804056bdf21f666de624"
     "c1289ed623f958f94d02ca2fe66ab7ab03b1a11e49a89c4621991def7eca95a8"),
)


def tier_blocks(loader):
    if loader == "forge":
        return CLASSIC_CABLES | CLASSIC_EXTRA | CLASSIC_DISKS | {
            "rs-classic-transmitter": "creativewirelesstransmitter:creative_wireless_transmitter"}
    common = TIERED_CABLES | {"rs-interdimensional": "interdimensionalwirelesstransmitter:interdimensional_wireless_transmitter"}
    return common if loader == "fabric" else common | EXTRA_BLOCKS | DISKS


def native_tier_menu(label, block):
    # Both published clients call Menus.getTieredDestructors in the disk
    # interface constructor. Only the unmodified observer expects that ID.
    if label in TIERED_CABLES and block.endswith("_disk_interface"):
        return block.removesuffix("_disk_interface") + "_destructor"
    if label in DISKS:
        return "refinedstorage:" + block.split("_", 1)[1]
    return block


STEP_BLOCKS = {"rs-" + block: "stepcrafter:" + block for block in (
    "step_crafter", "step_requester", "step_crafter_manager", "step_requester_manager",
)}
STEP_BLOCKS["rs-grid"] = "refinedstorage:grid"
# Leave the same Step Crafter on the network between request and cancellation.
STEP_BLOCKS["rs-crafting_grid"] = "refinedstorage:crafting_grid"
STEP_BLOCKS["rs-step_crafting_monitor"] = "stepcrafter:step_crafting_monitor"
STEP_ORDER = {"rs-step-output", "rs-step-preview", "rs-step-batch-preview", "rs-step-crafted", "rs-step-delivered"}
STEP_TASK = {"rs-step-task", "rs-step-cancel"}
STEP_GRID = {"rs-grid-deposit", "rs-grid-extract"}
STEP_FILTER = {"rs-step-filter", "rs-step-editor", "rs-step-confirm", "rs-step-tooltip"}
STEP_PATTERN = {name.replace("rs-step-", "rs-step-pattern-") for name in STEP_FILTER}
STEP_NAMES = {"rs-step-edit", "rs-step-name"}
STEP_GROUPS = {name + suffix: owner for name, owner in STEP_BLOCKS.items()
               if name.endswith("_manager") for suffix in ("-group", "-search")}


def stage_steps(version, game):
    runtime, expected, receipt = stage(version, game)
    pin, = [p for p in pack.read_lock(receipt["source"])["files"] if p["project"] == 1398054]
    expected["stepcrafter"] = {"1.21.1": "1.21.1-0.1.12", "26.1.2": "26.1.2-1.0.6"}[version]
    pack.download(pin, game)
    receipt["files"].append(pin)
    return runtime, expected, receipt


CHEMICAL_MENU = "refinedstorage_mekanism_integration:chemical_storage_block"
CHEMICAL = {"rs-chemical-" + name: mod + ":" + name + "_chemical_storage_block"
            for mod, name in (("refinedstorage_mekanism_integration", "64b"),
                              ("refinedstorage_mekanism_integration", "creative"),
                              ("extradisks", "65536b"), ("extradisks", "infinite"))}
CHEMICAL_ACTIONS = {label + suffix: label for label in CHEMICAL for suffix in ("-gauge", "-filter", "-hydrogen", "-clear")}


GEAR_MOVES = {"rs-worn-grid-deposit", "rs-worn-grid-extract", "rs-worn-blocked-deposit"}


def gear_items(version):
    # Version 1.0.0 did not tag the monitor as wearable.
    types = ["portable_grid_item", "wireless_grid"]
    if version == "26.1.2":
        types.append("wireless_autocrafting_monitor")
    creative = {"rs-worn-" + name: ITEMS["rs-" + name] for name in types}
    powered = {"rs-worn-powered-" + name: ITEMS["rs-" + name].replace(":creative_", ":") for name in types}
    return {**creative, **powered, "rs-worn-empty-wireless_grid": "refinedstorage:wireless_grid"}


def type_blocks(version):
    sources = {"energy": "64k", "soul": "1k"}
    sources.update({"source": "64b"} if version == "1.21.1" else {"essentia": "64k"})
    return {"rs-type-" + kind: f"refinedtypes:{size}_{kind}_storage_block" for kind, size in sources.items()}


def stage_types(version, game):
    from . import industrial
    runtime, expected, receipt = stage(version, game)
    _, mods, industrial_files = industrial.stage(version, game)
    expected.update(mods)
    receipt["files"].extend(industrial_files["files"])
    pins = {entry["project"]: entry for entry in pack.read_lock(receipt["source"])["files"]}
    if version == "1.21.1":
        projects = (1327983, 309927, 388172, 401955)
        expected.update(refinedtypes="1.21.1-0.3.2", curios="9.6.1+1.21.1", geckolib="4.9.6", ars_nouveau="5.14.0")
    else:
        projects = (1327983, 309927, 936015, 1628024)
        expected.update(refinedtypes="26.1.2-1.0.3", curios="15.0.1+26.1.2", lithostitched="1.8.1", thaumaturge="1.1.0")
    for project in projects:
        pack.download(pins[project], game)
        receipt["files"].append(pins[project])
    return runtime, expected, receipt


def stage_gear(version, game):
    runtime, expected, receipt = stage(version, game)
    pins = {file["project"]: file for file in pack.read_lock(receipt["source"])["files"]}
    projects = [1230729, 309927]
    if version == "1.21.1":
        projects.extend((1230504, 268560, 351491))
        expected.update(refinedstorage_curios_integration="1.0.0", curios="9.6.1+1.21.1",
                        refinedstorage_mekanism_integration="1.2.0", mekanism="10.7.19",
                        extradisks="1.21.1-4.0.15")
    else:
        expected.update(refinedstorage_curios_integration="2.0.1", curios="15.0.1+26.1.2")
    for project in projects:
        pack.download(pins[project], game)
        receipt["files"].append(pins[project])
    return runtime, expected, receipt


def stage_tiers(version, game):
    runtime, expected, receipt = stage(version, game)
    if version == "1.20.1":
        for project, file_id, name, size, digest in CLASSIC_TIER_PINS:
            pin = dict(project=project, file=file_id, path="mods/" + name, size=size, sha512=digest)
            pack.download(pin, game)
            receipt["files"].append(pin)
        expected.update(creativewirelesstransmitter="1.20.1-1.1", cabletiers="1.20.1-1.2.2", extradisks="1.20.1-3.0.3", extrastorage="4.0.7",
                        edivadlib="2.0.1", universalgrid="1.20.1-1.1", rsinsertexportupgrade="1.20.1-1.4.0")
        return runtime, expected, receipt
    pins = {pin["project"]: pin for pin in pack.read_lock(receipt["source"])["files"]}
    if version == "1.21.1":
        expected.update(cabletiers="1.21.1-0.7.1", extradisks="1.21.1-4.0.15", extrastorage="5.1.0",
                        edivadlib="3.0.0", universalgrid="1.21.1-0.3.3", refinedstorage_quartz_arsenal="1.0.8")
    else:
        pins[410168] = EXTRA_PORT
        expected.update(cabletiers="26.1.2-1.0.3", extradisks="26.1.1", extrastorage="6.1.0",
                        edivadlib="4.0.1", universalgrid="26.1.2-1.0.3", refinedstorage_quartz_arsenal="2.0.6")
    expected["interdimensionalwirelesstransmitter"] = "1.21.1-0.1.5" if version == "1.21.1" else "26.1.2-1.0.1"
    for project in (452645, 454382, 351491, 410168, 638508, 536160, 1230483):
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
