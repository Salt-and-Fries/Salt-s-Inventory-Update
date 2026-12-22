"""Real AE menu owners from the two pack releases, without unrelated integrations."""
from . import pack


CHECKS = {"ae2-reaction-survival", "ae2-reaction-reject-other-menu", "ae2-reaction-index-and-button",
          "ae2-reaction-filled-target", "ae2-reaction-filled-authority", "ae2-reaction-drained-target",
          "ae2-reaction-drained-authority", "ae2-reaction-return"}
CHECKS.update(f"ae2-{panel}-{check}" for panel in ("adv_pattern_provider", "small_adv_pattern_provider",
              "ex_interface", "oversize_interface", "ex_pattern_provider", "ex_molecular_assembler", "wireless_connect")
              for check in ("full-title", "title-clearance"))
CHECKS.update({"ae2-work-centered", "ae2-work-authority", "ae2-work-return"})
CHECKS.update({"ae2-reaction-filled-gauges", "ae2-reaction-drained-gauges"})
WORK_AREA = {"ae2-work-area", "ae2-work-offset", "ae2-work-return"}
PATTERN_PAGES = {f"ae2-pattern-page-{page}" for page in range(4)}
CHECKS.update(name + "-authority" for name in PATTERN_PAGES)
CHECKS.update(name + "-" + check for name in ("ae2-work-area", "ae2-adv_pattern_encoder",
              "ae2-void_cell", "ae2-quantum_armor_config",
              "ae2-part-precise_storage_bus", "ae2-part-threshold_level_emitter",
              "ae2-part-active_formation_plane", "ae2-part-smart_annihilation_plane",
              "ae2-part-ex_pattern_access_part", "ae2-wireless_ex_pat",
              "ae2-wireless_quantum_crafter_terminal") for check in ("full-title", "title-clearance"))
CHECKS.update({"ae2-wireless_quantum_crafter_terminal-search", "ae2-wireless_quantum_crafter_terminal-rows"})
CRAFTING = "ae2:wireless_crafting_terminal"
ENCODING = "ae2wtlib:wireless_pattern_encoding_terminal"
ACCESS = "ae2wtlib:wireless_pattern_access_terminal"
EXTENDED = "extendedae:wireless_ex_pat"
EXPANDED = "expandedae:wireless_exp_encoding_terminal"
ADVANCED = "net.pedroksl.advanced_ae.client.gui."
HELMET = "advanced_ae:quantum_helmet"
ARMOR_TOGGLES = {"ae2-armor-enabled", "ae2-armor-disabled"}
CHECKS.update(name + "-authority" for name in ARMOR_TOGGLES)
CHECKS.update({"ae2-quantum_armor_config-armor-selectors", "ae2-quantum_armor_style_config-armor-selectors"})
ARMOR_SCREENS = {
    "ae2-quantum_armor_config": ADVANCED + "QuantumArmorConfigScreen",
    "ae2-quantum_armor_style_config": ADVANCED + "QuantumArmorStyleConfigScreen",
    "ae2-portable_workbench": ADVANCED + "PortableWorkbenchScreen",
}
WT = "de.mari_023.ae2wtlib."
WIRELESS = {
    CRAFTING: WT + "wct.WCTScreen", ENCODING: WT + "wet.WETScreen", ACCESS: WT + "wat.WATScreen",
    "advanced_ae:wireless_quantum_crafter_terminal": ADVANCED + "QuantumCrafterWirelessTermScreen",
    EXTENDED: "com.glodblock.github.extendedae.xmod.wt.GuiWirelessExPAT",
    EXPANDED: "lu.kolja.expandedae.terminal.wtlib.ExpWETScreen",
}
CRAFTING_MENU = "ae2wtlib:wireless_crafting_terminal"
ITEM_MENUS = {CRAFTING: CRAFTING_MENU, EXTENDED: "extendedae:u_wireless_ex_pattern_access_terminal"}
PARTS = {
    **{"extendedae:" + name: "com.glodblock.github.extendedae.client.gui.Gui" + screen for name, screen in {
        "mod_export_bus": "ModExportBus", "mod_storage_bus": "ModStorageBus",
        "precise_export_bus": "PreciseExportBus", "precise_storage_bus": "PreciseStorageBus",
        "tag_export_bus": "TagExportBus", "tag_storage_bus": "TagStorageBus",
        "threshold_export_bus": "ThresholdExportBus", "threshold_level_emitter": "ThresholdLevelEmitter",
        "ex_export_bus_part": "ExIOBus", "ex_import_bus_part": "ExIOBus",
        "active_formation_plane": "ActiveFormationPlane", "smart_annihilation_plane": "SmartAnnihilationPlane",
        "ex_pattern_access_part": "ExPatternTerminal",
    }.items()},
    "advanced_ae:stock_export_bus_part": ADVANCED + "StockExportBusScreen",
    "advanced_ae:advanced_io_bus_part": ADVANCED + "AdvancedIOBusScreen",
    "advanced_ae:import_export_bus_part": ADVANCED + "ImportExportBusScreen",
    "advanced_ae:quantum_crafter_terminal": ADVANCED + "QuantumCrafterTermScreen",
    "advanced_ae:quantum_crafter_terminal_part": ADVANCED + "QuantumCrafterTermScreen",
    "megacells:cell_dock": "gripe._90.megacells.client.screen.CellDockScreen",
    "expandedae:exp_encoding_terminal": "lu.kolja.expandedae.terminal.ExpEncodingTerminalScreen",
}
ITEM_MENUS.update({item: item.removesuffix("_part") for item in PARTS})
ITEM_MENUS["extendedae:ex_pattern_access_part"] = "extendedae:ex_pattern_access_terminal"
WIRELESS_ACTIONS = {
    **{"ae2-wt-" + action: (CRAFTING, CRAFTING_MENU, WIRELESS[CRAFTING]) for action in ("withdraw", "deposit")},
    "ae2-wt-settings": (CRAFTING, CRAFTING_MENU, WT + "wct.WirelessTerminalSettingsScreen"),
    "ae2-wt-magnet": (CRAFTING, "ae2wtlib:magnet", WT + "wct.magnet_card.MagnetScreen"),
    "ae2-wt-trash": (CRAFTING, "ae2wtlib:trash", WT + "wct.TrashScreen"),
    **{"ae2-wt-" + action + "-return": (CRAFTING, CRAFTING_MENU, WIRELESS[CRAFTING])
       for action in ("settings", "magnet", "trash")},
    **{"ae2-wt-" + mode: (ENCODING, ENCODING, WIRELESS[ENCODING])
       for mode in ("processing", "smithing", "stonecutting", "crafting")},
    **{"ae2-expanded-" + mode: (EXPANDED, EXPANDED, WIRELESS[EXPANDED])
       for mode in ("processing", "crafting")},
}
CHECKS.update({"ae2-wt-withdraw-authority", "ae2-wt-deposit-authority"})
CHECKS.add("ae2-void-authority")
CHECKS.add("ae2-part-active_formation_plane-placement-mode")
REACTION = {"ae2-reaction-filled", "ae2-reaction-drained"}


def wireless_actions(version):
    selected = items(version).values()
    return {name: action for name, action in WIRELESS_ACTIONS.items() if action[0] in selected}


def frames(version):
    return REACTION | WORK_AREA | PATTERN_PAGES | ARMOR_TOGGLES | set(wireless_actions(version)) | {"ae2-void-matter"}


PINS = {
    "1.21.1": ("atm10", {
        "ae2": "19.2.20", "guideme": "21.1.22", "geckolib": "4.9.6", "glodium": "1.21-2.2-neoforge",
        "advanced_ae": "1.6.12-1.21.1", "ae2addonlib": "1.0.3-1.21.1",
        "extendedae": "1.21-2.2.44-neoforge", "megacells": "4.11.0", "expandedae": "2.1.4",
        "ae2wtlib": "19.6.1", "ae2wtlib_api": "19.6.1",
    }),
    "26.1.2": ("atm11", {
        "ae2": "26.1.16-beta", "guideme": "26.1.17-beta", "geckolib": "5.5.3", "glodium": "26.1-1.2-neoforge",
        "advanced_ae": "26.1.7", "ae2addonlib": "26.1.3-alpha", "extendedae": "26.1-1.1.3-neoforge",
        "ae2wtlib": "26.1.4-beta", "ae2wtlib_api": "26.1.4-beta",
    }),
}


def stage(version, game):
    source, expected = PINS[version]
    lock = pack.read_lock(source)
    # AE2 Addon Lib and the Wireless Terminals API are included by their publishers.
    projects = [223794, 1173950, 388172, 957920, 1084104, 892005, 459929]
    if "megacells" in expected:
        projects.append(622112)
    if "expandedae" in expected:
        projects.append(1213351)
    files = {item["project"]: item for item in lock["files"]}
    selection = [files[project] for project in projects]
    for item in selection:
        pack.download(item, game)
    return lock["neoforge"], expected, {"source": source, "files": selection}


def blocks(version):
    owners = {
        "advanced_ae": ["reaction_chamber", "adv_pattern_provider", "small_adv_pattern_provider", "quantum_crafter"],
        "extendedae": ["vacuum_interface", "crystal_assembler", "circuit_cutter", "caner", "ex_drive",
                       "ex_interface", "ex_io_port", "ex_molecular_assembler", "ex_pattern_provider",
                       "ingredient_buffer", "oversize_interface", "wireless_connect", "wireless_hub"],
    }
    if version == "1.21.1":
        owners["extendedae"].append("ex_inscriber")
        owners["megacells"] = ["mega_interface", "mega_pattern_provider"]
        owners["expandedae"] = ["exp_io_port", "exp_pattern_provider"]
    else:
        owners["extendedae"].append("pulverizer")
    return {"ae2-" + name: owner + ":" + name for owner, names in owners.items() for name in names}


def items(version):
    tools = {"ae2-" + name: "extendedae:" + name for name in ("config_modifier", "pattern_modifier", "void_cell")}
    tools["ae2-adv_pattern_encoder"] = "advanced_ae:adv_pattern_encoder"
    if version == "1.21.1":
        tools["ae2-portable_cell_workbench"] = "megacells:portable_cell_workbench"
    tools.update({"ae2-" + item.split(":")[1]: item for item in WIRELESS
                  if item != EXPANDED or "expandedae" in PINS[version][1]})
    quantum = "quantum_crafter_terminal" if version == "1.21.1" else "quantum_crafter_terminal_part"
    for item in PARTS:
        owner, name = item.split(":")
        if owner not in PINS[version][1]:
            continue
        if name.startswith("quantum_crafter_terminal") and name != quantum:
            continue
        tools["ae2-part-" + name] = item
    tools.update(dict.fromkeys(ARMOR_SCREENS, HELMET))
    return tools
