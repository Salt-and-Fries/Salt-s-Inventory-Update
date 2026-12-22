"""Real AE menu owners from both pack releases and their legacy Forge and Fabric ports."""
from . import pack


REACTION_CHECKS = {"ae2-reaction-survival", "ae2-reaction-reject-other-menu", "ae2-reaction-index-and-button",
          "ae2-reaction-filled-target", "ae2-reaction-filled-authority", "ae2-reaction-drained-target",
          "ae2-reaction-drained-authority", "ae2-reaction-return",
          "ae2-reaction-filled-gauges", "ae2-reaction-drained-gauges"}
FORGE_CHECKS = REACTION_CHECKS | {
    f"ae2-{panel}-{check}" for panel in ("adv_pattern_provider", "small_adv_pattern_provider", "adv_pattern_encoder")
    for check in ("full-title", "title-clearance")}
CHECKS = set(FORGE_CHECKS)
CHECKS.update(f"ae2-{panel}-{check}" for panel in (
              "ex_interface", "oversize_interface", "ex_pattern_provider", "ex_molecular_assembler", "wireless_connect")
              for check in ("full-title", "title-clearance"))
CHECKS.update({"ae2-work-centered", "ae2-work-authority", "ae2-work-return"})
WORK_AREA = {"ae2-work-area", "ae2-work-offset", "ae2-work-return"}
PATTERN_PAGES = {f"ae2-pattern-page-{page}" for page in range(4)}
FORGE_PAGES = {f"ae2-pattern-page-{page}" for page in range(3)}
GIGA_PAGES = {f"ae2-giga-{direction}-{page}" for direction, pages in (("next", (1, 2, 3)), ("prev", (2, 1, 0)))
              for page in pages}
FORGE_CHECKS.update(name + "-" + check for name in GIGA_PAGES for check in ("authority", "hit-grid"))
CHECKS.update(name + "-authority" for name in PATTERN_PAGES)
CHECKS.update(name + "-" + check for name in ("ae2-work-area",
              "ae2-void_cell",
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
ARMOR_STYLE = {"ae2-armor-preview", "ae2-armor-tint"}
for required in (CHECKS, FORGE_CHECKS):
    required.update({"ae2-armor-tint-scope", "ae2-armor-tint-authority"})
    required.update(name + "-authority" for name in ARMOR_TOGGLES)
    required.update({"ae2-quantum_armor_config-armor-selectors", "ae2-quantum_armor_style_config-armor-selectors",
                     "ae2-quantum_armor_config-full-title", "ae2-quantum_armor_config-title-clearance"})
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
FORGE_WIRELESS = {
    **{item: screen for item, screen in WIRELESS.items() if item not in (EXTENDED, EXPANDED)},
    "expatternprovider:wireless_ex_pat": "com.glodblock.github.extendedae.xmod.wt.GuiUWirelessExPAT",
    "expatternprovider:wireless_ex_ct": "com.glodblock.github.extendedae.client.gui.GuiWirelessExCT",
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
FORGE_PARTS = {key.replace("extendedae:", "expatternprovider:"): value for key, value in PARTS.items()
               if key not in ("extendedae:smart_annihilation_plane", "advanced_ae:quantum_crafter_terminal_part",
                              "expandedae:exp_encoding_terminal")}
FORGE_PARTS["expatternprovider:ex_crafting_terminal"] = "com.glodblock.github.extendedae.client.gui.GuiExCraftingTerminal"
FORGE_PARTS["megacells:cell_dock"] = "gripe._90.megacells.client.gui.CellDockScreen"
FORGE_CHECKS.update(name + "-authority" for name in FORGE_PAGES)
FORGE_CHECKS.update(f"ae2-{panel}-{check}" for panel in (
    "ex_interface", "oversize_interface", "ex_pattern_provider", "ex_molecular_assembler", "wireless_connect",
    "exp_pattern_provider", "mega_pattern_provider", "giga_pattern_provider", "part-precise_storage_bus", "part-threshold_level_emitter",
    "part-active_formation_plane", "part-ex_pattern_access_part", "wireless_ex_pat",
    "wireless_quantum_crafter_terminal") for check in ("full-title", "title-clearance"))
FORGE_CHECKS.update({"ae2-wireless_quantum_crafter_terminal-search", "ae2-wireless_quantum_crafter_terminal-rows",
                     "ae2-wt-withdraw-authority", "ae2-wt-deposit-authority", "ae2-tree-authority", "ae2-tree-settings-tab"})
FORGE_CHECKS.add("ae2-part-active_formation_plane-placement-mode")
FORGE_CHECKS.update({"ae2-expanded-double-authority", "ae2-expanded-halve-authority", "ae2-expanded-rename-authority"})
CRAFT_MENU = "appeng.client.gui.me.crafting."
TREE_GUI = "com.neuvillette.ae2ct.gui."
TREE_ACTIONS = {
    "ae2-tree-amount": (CRAFTING, "ae2:craftamount", CRAFT_MENU + "CraftAmountScreen"),
    "ae2-tree-confirm": (CRAFTING, "ae2:craftconfirm", CRAFT_MENU + "CraftConfirmScreen"),
    "ae2-tree-open": (CRAFTING, "ae2:craftconfirm", TREE_GUI + "CraftingTreeScreen"),
    "ae2-tree-settings": (CRAFTING, "ae2:craftconfirm", TREE_GUI + "SettingScreen"),
    "ae2-tree-return": (CRAFTING, "ae2:craftconfirm", TREE_GUI + "CraftingTreeScreen"),
    "ae2-tree-back": (CRAFTING, "ae2:craftconfirm", CRAFT_MENU + "CraftConfirmScreen"),
}
WIRELESS_ACTIONS = {
    **TREE_ACTIONS,
    **{"ae2-wt-" + action: (CRAFTING, CRAFTING_MENU, WIRELESS[CRAFTING]) for action in ("withdraw", "deposit")},
    "ae2-wt-settings": (CRAFTING, CRAFTING_MENU, WT + "wct.WirelessTerminalSettingsScreen"),
    "ae2-wt-magnet": (CRAFTING, "ae2wtlib:magnet", WT + "wct.magnet_card.MagnetScreen"),
    "ae2-wt-trash": (CRAFTING, "ae2wtlib:trash", WT + "wct.TrashScreen"),
    **{"ae2-wt-" + action + "-return": (CRAFTING, CRAFTING_MENU, WIRELESS[CRAFTING])
       for action in ("settings", "magnet", "trash")},
    **{"ae2-wt-" + mode: (ENCODING, ENCODING, WIRELESS[ENCODING])
       for mode in ("processing", "smithing", "stonecutting", "crafting")},
    **{"ae2-expanded-" + mode: (EXPANDED, EXPANDED, WIRELESS[EXPANDED])
       for mode in ("processing", "double", "halve", "crafting")},
}
CHECKS.update({"ae2-wt-withdraw-authority", "ae2-wt-deposit-authority"})
CHECKS.add("ae2-void-authority")
CHECKS.add("ae2-part-active_formation_plane-placement-mode")
REACTION = {"ae2-reaction-filled", "ae2-reaction-drained"}
JEI_TRANSFERS = {"ae2-jei-craft", "ae2-jei-pattern"}


def wireless_actions(version):
    selected = items(version).values()
    actions = {name: action for name, action in WIRELESS_ACTIONS.items() if action[0] in selected
               and (name not in TREE_ACTIONS or "ae2ct" in PINS[version][1])}
    if version == "1.20.1":
        actions.update({"ae2-expanded-" + action: (ENCODING, ENCODING, WIRELESS[ENCODING])
                        for action in ("double", "halve", "rename")})
        actions.update({"ae2-expanded-" + action: (ENCODING, ENCODING, "lu.kolja.expandedae.screen.SetProcessingPatternNameScreen")
                        for action in ("name", "edit")})
        return {name: (item, menu.replace("ae2wtlib:", "ae2:"), screen.replace(".magnet_card.", ".magnet_card.config."))
                for name, (item, menu, screen) in actions.items()}
    return actions


def checks(version):
    if version == "1.20.1":
        return FORGE_CHECKS
    if version == "1.21.1":
        return CHECKS | {"ae2-expanded-double-authority", "ae2-expanded-halve-authority", "ae2-tree-authority",
                         "ae2-tree-settings-tab", "ae2-jei-clear-authority"} | {
                             f"{name}-{check}" for name in JEI_TRANSFERS for check in (
                                 "first-target", "target", "authority", "tooltip", "tab-clearance", "stable", "browser-hit")}
    return CHECKS


# The Fabric port uses different namespaces and has no Forge-only AdvancedAE,
# ExpandedAE or Crafting Tree. Derive shared part/screen contracts from the
# same IDs, without requiring absent toolbar controls or newer Pattern pages.
FABRIC_PREFIX = "com.github.glodblock.extendedae."
FABRIC_BLOCKS = {
    **{"ae2-" + name: "extendedae:" + name for name in (
        "caner", "ex_drive", "ex_inscriber", "ex_interface", "ex_io_port",
        "ex_molecular_assembler", "ex_pattern_provider", "ingredient_buffer", "wireless_connect")},
    **{"ae2-" + name: "megacells:" + name for name in ("mega_interface", "mega_pattern_provider")},
}
FABRIC_PARTS = {item: view.replace("com.glodblock.github.extendedae.", FABRIC_PREFIX)
                for item, view in PARTS.items() if item.startswith("extendedae:") and item != "extendedae:smart_annihilation_plane"}
FABRIC_PARTS["megacells:cell_dock"] = FORGE_PARTS["megacells:cell_dock"]
FABRIC_WIRELESS = {item: WIRELESS[item] for item in (CRAFTING, ENCODING, ACCESS)}
FABRIC_WIRELESS[EXTENDED] = FABRIC_PREFIX + "xmod.wt.GuiUWirelessExPAT"
FABRIC_ITEMS = {
    "ae2-pattern_modifier": "extendedae:pattern_modifier",
    **{"ae2-" + item.split(":")[1]: item for item in FABRIC_WIRELESS},
    **{"ae2-part-" + item.split(":")[1]: item for item in FABRIC_PARTS},
}
FABRIC_CHECKS = {"ae2-survival", "ae2-part-active_formation_plane-placement-mode",
                 "ae2-wt-withdraw-authority", "ae2-wt-deposit-authority"}
FABRIC_CHECKS.update(name + "-authority" for name in FORGE_PAGES)
FABRIC_CHECKS.update(f"ae2-{panel}-{check}" for panel in (
    "ex_interface", "ex_pattern_provider", "ex_molecular_assembler", "wireless_connect",
    "mega_pattern_provider", "part-precise_storage_bus", "part-threshold_level_emitter",
    "part-active_formation_plane", "part-ex_pattern_access_part", "wireless_ex_pat")
    for check in ("full-title", "title-clearance"))


def frames(version):
    if version == "1.20.1":
        return REACTION | FORGE_PAGES | GIGA_PAGES | ARMOR_TOGGLES | ARMOR_STYLE | set(wireless_actions(version))
    expected = REACTION | WORK_AREA | PATTERN_PAGES | ARMOR_TOGGLES | ARMOR_STYLE | set(wireless_actions(version)) | {"ae2-void-matter"}
    if "ae2jeiintegration" in PINS[version][1]:
        expected.update(JEI_TRANSFERS)
        expected.update(name + "-hover" for name in JEI_TRANSFERS)
    return expected


FORGE_FILES = [
    # Advanced AE 1.3.6 loads GeoItem during construction, before any GUI can open.
    (388172, 9842853, "geckolib-forge-1.20.1-4.8.6.jar", 1045192,
     "48492c749e3ef4ed12ee4211430e51b67c4aa05ac022fe18b498686769b430b2"
     "de925966b6739d6f277fa8c25dc92028892e4e4259d90f1816ce1415cd37113e"),
    (223794, 9357405, "appliedenergistics2-forge-15.4.12.jar", 8501298,
     "16c00668c82fc77d166f2917e38e940ef85bb80b05307c0da5d8ecd9f1de9dfb"
     "01c7d8fab32da84df1707c4eb3b5993634e794143243694ab66ae59289530457"),
    (1173950, 8204776, "guideme-20.1.15.jar", 9414827,
     "c08f2ab76b4442a5fcdd19c7ddc6e2a4c74469fd96844d2f868f2fb18517aced"
     "97bf40032c3036f7ca4b094de1ded9e3dab57924a49f3a3d499b61a0ecc2a9cc"),
    (1084104, 8564205, "AdvancedAE-1.3.6-1.20.1.jar", 2486306,
     "11a675245ce0d18428ceba4524a2e89e037d09d8a932ac5d50594b1a0d88920f"
     "f8d2dd4622b011c6f51454b211d5e33ca08450882bb6334c47bf693ccbd916ef"),
    (892005, 9304849, "ExtendedAE-1.20-1.4.22-forge.jar", 2973223,
     "7a9c79563fd32f8dc59387e8a485880b07125c518900bc9a905bdb292274d1d7"
     "0352211abdb5d1bf1395dfd183b235a7eb084db0ef5a045d3baecabe29c8a297"),
    (957920, 5226922, "Glodium-1.20-1.5-forge.jar", 60550,
     "57ba996845f588191b12f5e4c578b6f33a2b431facd54176dc61abba0f08f86c"
     "bc03c39cf795c7d5dea4926a923ec88e646a25d1a9a3a5bb9508fcb79a661a5e"),
    (348521, 10271108, "cloth-config-11.1.165-forge.jar", 1182234,
     "63b799f6a435851c623caabc9d5209716a81151e7f2f06ff5947dce7e74ffad9"
     "da9cf952c9256c23ec4e15e29dbd7d982cb0c8367b1e8ef319aeee496126ff9d"),
    (309927, 6418456, "curios-forge-5.14.1+1.20.1.jar", 398066,
     "1373f95fd111c977db2f6adcef8e4eb486a2d926a3e17374692dee4ac3d65857"
     "de6446c16922b531aa5ace2c23c666a7fcc28c720b2917c1e04808d15648ba87"),
    (419699, 5137938, "architectury-9.2.14-forge.jar", 580602,
     "cf67f2050cafa00f0bee42e6d7bef77fdb808ac4f71742f7b4d6d5c1e6ffb495"
     "61a5a252f332d2b78a9767bdb5faa284611790dba303fbdc736ae36d794f61c7"),
    (622112, 6175008, "megacells-forge-2.4.6-1.20.1.jar", 387196,
     "a4fe5ee459310785e3bfb2ec7ceab5fb817e2faa26397599cbb6a114147a0199"
     "254df2e35d110aa31b07379ac36a246fa4d5dac07020384316eb47ba6b322e25"),
    (459929, 7251206, "ae2wtlib-15.3.3-forge.jar", 229518,
     "f036f278e6d1360147b04f2090829154e75e456f3b2c0af7571b537bf0fd13e9"
     "7f29211f7a044f9437a171a1c525195737860895118eab70b2b4af54485367d4"),
    (1213351, 9225557, "expandedae-1.4.3.jar", 983237,
     "2c0eb6997e8c88948104e86e1b2e4f7fb6a927df4be507e029c3b3ad8363ca3f"
     "b5001388229205ad5421c98fb10760090607c9a1a7a1104788171647cb1c06ec"),
    (1086241, 7182165, "ae2ct-1.20.1-1.1.1.jar", 242196,
     "962bc5ff0421a959a0ddac6684e8b97bbcdb84b963c26b983283b1d3750221ae"
     "31dd5ff7a7db8aa794a62f29f50be6ce659e71de093a674775bb34f2918d3737"),
]
PINS = {
    "1.20.1": ("forge", {
        "ae2": "15.4.12", "guideme": "20.1.15", "advanced_ae": "1.3.6-1.20.1", "ae2addonlib": "1.0.4-1.20.1",
        "geckolib": "4.8.6", "expatternprovider": "1.20-1.4.22-forge", "glodium": "1.20-1.5-forge",
        "cloth_config": "11.1.165", "curios": "5.14.1+1.20.1", "architectury": "9.2.14",
        "megacells": "2.4.6-1.20.1", "ae2wtlib": "15.3.3-forge", "expandedae": "1.4.3", "ae2ct": "1.20.1-1.1.1",
    }),
    "1.21.1": ("atm10", {
        "ae2": "19.2.20", "guideme": "21.1.22", "geckolib": "4.9.6", "glodium": "1.21-2.2-neoforge",
        "advanced_ae": "1.6.12-1.21.1", "ae2addonlib": "1.0.3-1.21.1",
        "extendedae": "1.21-2.2.44-neoforge", "megacells": "4.11.0", "expandedae": "2.1.4",
        "ae2wtlib": "19.6.1", "ae2wtlib_api": "19.6.1", "ae2ct": "1.21.1-1.1.1",
        "jei": "19.76.1.484", "mezz_config": "0.7.5", "ae2jeiintegration": "1.2.1",
    }),
    "26.1.2": ("atm11", {
        "ae2": "26.1.16-beta", "guideme": "26.1.17-beta", "geckolib": "5.5.3", "glodium": "26.1-1.2-neoforge",
        "advanced_ae": "26.1.7", "ae2addonlib": "26.1.3-alpha", "extendedae": "26.1-1.1.3-neoforge",
        "ae2wtlib": "26.1.4-beta", "ae2wtlib_api": "26.1.4-beta",
    }),
}


def stage(version, game):
    source, expected = PINS[version]
    if source == "forge":
        inputs = [dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)
                  for project, file, name, size, digest in FORGE_FILES]
        for item in inputs:
            pack.download(item, game)
        return "47.4.0", expected, {"source": source, "files": inputs}
    lock = pack.read_lock(source)
    # AE2 Addon Lib and the Wireless Terminals API are included by their publishers.
    projects = [223794, 1173950, 388172, 957920, 1084104, 892005, 459929]
    if "megacells" in expected:
        projects.append(622112)
    if "expandedae" in expected:
        projects.append(1213351)
    if "ae2ct" in expected:
        projects.append(1086241)
    if "ae2jeiintegration" in expected:
        projects.extend((238222, 1689768, 1074338))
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
    if version in ("1.20.1", "1.21.1"):
        if version == "1.20.1":
            owners["expatternprovider"] = [name for name in owners.pop("extendedae")
                                            if name not in ("vacuum_interface", "crystal_assembler")]
            owners["expatternprovider"].append("ex_inscriber")
        else:
            owners["extendedae"].append("ex_inscriber")
        owners["megacells"] = ["mega_interface", "mega_pattern_provider"]
        owners["expandedae"] = ["exp_io_port", "exp_pattern_provider"]
        if version == "1.20.1":
            owners["expandedae"].append("giga_pattern_provider")
    else:
        owners["extendedae"].append("pulverizer")
    return {"ae2-" + name: owner + ":" + name for owner, names in owners.items() for name in names}


def items(version):
    if version == "1.20.1":
        return {"ae2-adv_pattern_encoder": "advanced_ae:adv_pattern_encoder",
                "ae2-pattern_modifier": "expatternprovider:pattern_modifier",
                **{"ae2-" + key.split(":")[1]: key for key in FORGE_WIRELESS},
                **{"ae2-part-" + key.split(":")[1]: key for key in FORGE_PARTS},
                **dict.fromkeys(ARMOR_SCREENS, HELMET)}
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


FABRIC_ACTIONS = {name: action for name, action in wireless_actions("1.20.1").items()
                  if name.startswith("ae2-wt-") and not name.startswith("ae2-wt-settings")}
