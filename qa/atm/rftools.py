"""Paired publisher and desktop routes for placed McJty machines."""
import json
from pathlib import Path

from . import pack

PROJECTS = {
    "rftoolsbase": 326041, "rftoolspower": 290209, "rftoolsstorage": 350006,
    "rftoolsbuilder": 347706, "rftoolsutility": 342466, "xnet": 260912, "mcjtylib": 233105,
}
IN_PACK = {
    "1.21.1": ("atm10", "1.21", ("6.0.14", "7.0.9", "6.0.6", "7.0.11", "7.0.16", "7.0.10", "9.0.23")),
    "26.1.2": ("atm11", "26.1.2", ("7.0.4", "8.0.6", "7.0.0", "8.0.4", "8.0.4", "8.0.4", "10.0.4")),
}
EXTRA = {"1.20.1": "47.4.0", "26.2": "26.2.0.90", "26.3": "26.3.0.100"}
PROFILES = (*IN_PACK, *EXTRA)

# Multiple blocks can expose the same menu with a different number of controls.
MACHINES = {
    "rftoolsbase": "machine_infuser",
    "rftoolspower": (
        "coalgenerator blazing_generator blazing_agitator blazing_infuser dimensionalcell "
        "dimensionalcell_simple dimensionalcell_advanced dimensionalcell_creative "
        "ender_monitor endergenic pearl_injector power_monitor"),
    "rftoolsstorage": "modular_storage storage_scanner crafting_manager",
    "rftoolsbuilder": (
        "builder composer scanner projector mover mover_controller vehicle_builder "
        "shield_block1 shield_block2 shield_block3 shield_block4"),
    "rftoolsutility": (
        "crafter1 crafter2 crafter3 tank analog counter timer invchecker logic redstone_receiver "
        "redstone_transmitter sensor sequencer environmental_controller matter_beamer spawner "
        "matter_receiver matter_transmitter dialing_device screen_controller screen creative_screen"),
    "xnet": "controller router wireless_router connector advanced_connector",
}
SHARED = {**dict.fromkeys(("dimensionalcell_simple", "dimensionalcell_advanced", "dimensionalcell_creative"),
                         "dimensionalcell"),
          **dict.fromkeys(("shield_block1", "shield_block2", "shield_block3", "shield_block4"), "shield"),
          **dict.fromkeys(("crafter1", "crafter2", "crafter3"), "crafter"),
          "advanced_connector": "connector", "creative_screen": "screen"}
BLOCKS = {"rf-" + block: mod + ":" + block for mod, names in MACHINES.items() for block in names.split()}
STATES = {state: "rf-timer" for state in ("rf-timer-paused", "rf-timer-running")}
STATES.update({"rf-controller-" + action: "rf-controller" for action in
               ("select", "create", "name", "disable", "enable")})
STATES.update({"rf-infuser-" + action: "rf-machine_infuser" for action in ("loaded", "reopened", "returned")})
STATES.update({"rf-modular-" + action: "rf-modular_storage" for action in
               ("installed", "locked", "stored", "filtered", "returned")})
CARD_MACHINES = ("rf-builder", "rf-composer")
STATES.update({source + suffix: source for source in CARD_MACHINES for suffix in ("-loaded", "-return")})
ITEM_SCREENS = {
    "rftoolsbase:crafting_card": "mcjty.rftoolsbase.modules.crafting.client.GuiCraftingCard",
    "rftoolsbase:filter_module": "mcjty.rftoolsbase.modules.filter.client.GuiFilterModule",
    "rftoolsbase:tablet": "mcjty.rftoolsbase.modules.tablet.client.GuiTablet",
    "rftoolsutility:redstone_information": "mcjty.rftoolsutility.modules.logic.client.GuiRedstoneInformation",
}
TABLETS = {
    "rf-item-tablet_scanner": ("rftoolsstorage:tablet_scanner", "rftoolsstorage:storage_scanner_remote"),
    "rf-item-tablet_screen": ("rftoolsutility:tablet_screen", "rftoolsutility:screen_remote"),
    "rf-item-tablet_screen_creative": ("rftoolsutility:tablet_screen", "rftoolsutility:screen_remote_creative"),
    "rf-item-tablet_redstone": ("rftoolsutility:tablet_redstone", "rftoolsutility:redstone_information"),
}
ITEMS = {"rf-item-" + item.split(":")[1]: item for item in ITEM_SCREENS}
ITEMS.update({name: row[0] for name, row in TABLETS.items()})
ITEM_SCREENS.update({
    "rftoolsstorage:tablet_scanner": "mcjty.rftoolsstorage.modules.scanner.client.GuiStorageScanner",
    "rftoolsutility:tablet_screen": "mcjty.rftoolsutility.modules.screen.client.GuiTabletScreen",
    "rftoolsutility:tablet_redstone": ITEM_SCREENS["rftoolsutility:redstone_information"],
})
TOOLS = {
    "rf-tool-shape": ("rftoolsbuilder:shape_card_def", "mcjty.rftoolsbuilder.modules.builder.client.GuiShapeCard"),
    "rf-tool-chamber": ("rftoolsbuilder:space_chamber_card", "mcjty.rftoolsbuilder.modules.builder.client.GuiChamberDetails"),
    "rf-tool-porter": ("rftoolsutility:advanced_charged_porter", "mcjty.rftoolsutility.modules.teleporter.client.GuiAdvancedPorter"),
    "rf-tool-probe": ("rftoolsutility:teleport_probe", "mcjty.rftoolsutility.modules.teleporter.client.GuiTeleportProbe"),
}
READOUTS = {**TOOLS, "rf-tool-shape-toggle": TOOLS["rf-tool-shape"], "rf-tool-porter-selected": TOOLS["rf-tool-porter"]}
GRIDS = ("rf-modular_storage", "rf-storage_scanner", "rf-item-tablet_scanner")
GRID_JEI = {"1.20.1", *IN_PACK}
MANUAL_GRID = ("rf-modular-sampled", "rf-modular-cleared")
READOUTS.update({source + suffix: (BLOCKS[source], TOOLS["rf-tool-shape"][1])
                 for source in CARD_MACHINES for suffix in ("-edit", "-toggle")})
FRAMES = set(BLOCKS).union(STATES, ITEMS, READOUTS)
CHECKS = {label + "-" + suffix for label in (*BLOCKS, *ITEMS)
          for suffix in ("captured-session", "menu-type", "api-definition", "window-size-positive", "separation", "session-closed")}


CHECKS.update(label + "-" + suffix for label in ITEMS for suffix in ("client-lock", "server-lock", "released"))
CHECKS.update(state + "-server" for state in STATES)
CHECKS.add("rf-modular-remove_locked-server")
CHECKS.update(label + suffix for label in TOOLS for suffix in ("-return", "-server"))
CHECKS.update({"rf-tool-porter-arrived", "rf-tool-porter-teleport-server"})
CHECKS.update(name + "-grid" for name in CARD_MACHINES)
CHECKS.update({"rf-builder-replaced", "rf-builder-no-reopen", "rf-builder-stale-rejected"})
CHECKS.update({"rf-infuser-split", "rf-infuser-loaded"})
CHECKS.update(label + suffix for label in BLOCKS if label.startswith("rf-shield_block")
              for suffix in ("-break", "-server-clear"))


def menu(block, label=None):
    if label in TABLETS:
        return TABLETS[label][1]
    owner, name = block.split(":")
    return owner + ":" + SHARED.get(name, name)


def stage(version, game):
    if version in IN_PACK:
        source, prefix, releases = IN_PACK[version]
        lock = pack.read_lock(source)
        pins = {entry["project"]: entry for entry in lock["files"]}
        files = [pins[project] for project in PROJECTS.values()]
        mods = {name: f"{prefix}-{release}" for name, release in zip(PROJECTS, releases, strict=True)}
        runtime = lock["neoforge"]
    else:
        pins = json.loads(Path(__file__).with_suffix(".json").read_bytes())[version]
        files, mods, runtime = pins["files"], pins["mods"], EXTRA[version]
    for entry in files:
        pack.download(entry, game)
    receipt = {"files": files}
    if version in GRID_JEI:
        from . import catalog
        catalog.stage(version, game, mods, receipt)
    return runtime, mods, receipt


class Storage:
    """Same ATM11 pins, without placing the unrelated projector before the tablet."""
    PROFILES = ("26.1.2",)
    stage = staticmethod(stage)
    BLOCKS = {name: source for name, source in BLOCKS.items() if name in GRIDS}
    ITEMS = {name: source for name, source in ITEMS.items() if name in GRIDS}
    STATES = {name: owner for name, owner in STATES.items() if owner in GRIDS}
    READOUTS = {}
    FRAMES = set(BLOCKS).union(ITEMS, STATES)
    CHECKS = {name for name in CHECKS if name.startswith(("rf-modular", "rf-storage_scanner", "rf-item-tablet_scanner"))}
