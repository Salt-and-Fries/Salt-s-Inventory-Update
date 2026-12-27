"""Real AE menu owners from both pack releases and their legacy Forge and Fabric ports."""
from . import forge, pack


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
CHECKS.add("ae2-part-flow_terminal-snapshot")
CHECKS.update({"ae2-flow-history", "ae2-flow-banner", "ae2-flow-one-session", "ae2-flow-resume-list"})
FLOW_EDITS = {"amount": "flow_level_emitter", "interval": "flow_monitor", "curve": "flow_monitor"}
CHECKS.update(f"ae2-flow-{frame}-{check}" for frame in FLOW_EDITS for check in ("hit", "authority"))
CHECKS.update(f"ae2-part-flow_{panel}-{check}" for panel in ("terminal", "monitor", "level_emitter")
              for check in ("full-title", "title-clearance"))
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
BASIC = "ae2:wireless_terminal"
BASIC_MENU = "ae2:wirelessterm"
ENCODING = "ae2wtlib:wireless_pattern_encoding_terminal"
ACCESS = "ae2wtlib:wireless_pattern_access_terminal"
EXTENDED = "extendedae:wireless_ex_pat"
EXPANDED = "expandedae:wireless_exp_encoding_terminal"
OMNI = "ae2omnicells:portable_omni_cell_1k"
OMNI_LARGE = "ae2omnicells:portable_omni_cell_256k"
UNIVERSAL = "ae2wtlib:wireless_universal_terminal"
OMNI_MENU = "ae2:portable_universal_cell"
PORTABLE_RUNTIME = {"26.2": "26.2.0.90", "26.3": "26.3.0.100"}
ADVANCED = "net.pedroksl.advanced_ae.client.gui."
HELMET = "advanced_ae:quantum_helmet"
ARMOR_TOGGLES = {"ae2-armor-enabled", "ae2-armor-disabled"}
ARMOR_STYLE = {"ae2-armor-preview", "ae2-armor-tint", "ae2-armor-reopen", "ae2-armor-discard"}
ARMOR_CHECKS = {"ae2-armor-unchanged-authority", "ae2-armor-tint-scope", "ae2-armor-tint-authority", "ae2-armor-retained",
                "ae2-quantum_armor_config-armor-selectors", "ae2-quantum_armor_style_config-armor-selectors",
                "ae2-quantum_armor_style_config-full-title", "ae2-quantum_armor_style_config-title-clearance",
                "ae2-quantum_armor_config-full-title", "ae2-quantum_armor_config-title-clearance"}
ARMOR_CHECKS.update(name + "-authority" for name in ARMOR_TOGGLES)
for required in (CHECKS, FORGE_CHECKS):
    required.update(ARMOR_CHECKS)
ARMOR_SCREENS = {
    "ae2-quantum_armor_config": ADVANCED + "QuantumArmorConfigScreen",
    "ae2-quantum_armor_style_config": ADVANCED + "QuantumArmorStyleConfigScreen",
    "ae2-portable_workbench": ADVANCED + "PortableWorkbenchScreen",
}
WT = "de.mari_023.ae2wtlib."
WIRELESS = {
    # The crafting terminal fixture creates the powered drive and wireless
    # access point after removing the independent Requester test network.
    CRAFTING: WT + "wct.WCTScreen", ENCODING: WT + "wet.WETScreen", ACCESS: WT + "wat.WATScreen",
    BASIC: "appeng.client.gui.me.common.MEStorageScreen",
    UNIVERSAL: WT + "wct.WCTScreen",
    OMNI: "appeng.client.gui.me.common.MEStorageScreen",
    OMNI_LARGE: "appeng.client.gui.me.common.MEStorageScreen",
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
ITEM_MENUS = {CRAFTING: CRAFTING_MENU, EXTENDED: "extendedae:u_wireless_ex_pattern_access_terminal",
              OMNI: OMNI_MENU, OMNI_LARGE: OMNI_MENU, UNIVERSAL: CRAFTING_MENU, BASIC: BASIC_MENU}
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
PARTS.update({"appliedflowanalytics:flow_" + name: "com.ultramega.appliedflowanalytics.screen.Flow" + screen + "Screen"
              for name, screen in (("level_emitter", "LevelEmitter"), ("monitor", "Monitor"), ("terminal", "Terminal"))})
FLOW_ID = "appliedflowanalytics:flow_terminal"
FLOW_TERMINAL = {"ae2-part-flow_terminal": FLOW_ID}
FLOW_ACTIONS = {"ae2-flow-" + frame: (FLOW_ID, FLOW_ID, PARTS[FLOW_ID])
                for frame in ("list", "details", "estimates", "return", "forward")}
FLOW_HISTORY = FLOW_ACTIONS | {"ae2-flow-" + frame: (FLOW_ID, FLOW_ID, PARTS[FLOW_ID])
                               for frame in ("restock", "longer")}
FORGE_CRAFT_MODES = {
    f"ae2-{kind}-exct-{mode}": (item, item.replace("expatternprovider:", "ae2:"), screens[item])
    for kind, item, screens in (("wireless", "expatternprovider:wireless_ex_ct", FORGE_WIRELESS),
                                ("part", "expatternprovider:ex_crafting_terminal", FORGE_PARTS))
    for mode in ("stonecutter", "smithing", "anvil", "crafting")
}
FORGE_CHECKS.update(name + "-authority" for name in FORGE_CRAFT_MODES)
FORGE_CHECKS.update(name + "-authority" for name in FORGE_PAGES)
FORGE_CHECKS.update(f"ae2-{panel}-{check}" for panel in (
    "ex_interface", "oversize_interface", "ex_pattern_provider", "ex_molecular_assembler", "wireless_connect",
    "exp_pattern_provider", "mega_pattern_provider", "giga_pattern_provider", "part-precise_storage_bus", "part-threshold_level_emitter",
    "part-active_formation_plane", "part-ex_pattern_access_part", "wireless_ex_pat",
    "wireless_quantum_crafter_terminal") for check in ("full-title", "title-clearance"))
FORGE_CHECKS.update({"ae2-wireless_quantum_crafter_terminal-search", "ae2-wireless_quantum_crafter_terminal-rows",
                     "ae2-wt-withdraw-authority", "ae2-wt-deposit-authority", "ae2-tree-authority", "ae2-tree-settings-tab"})
FORGE_CHECKS.add("ae2-part-active_formation_plane-placement-mode")
FILTER_CLEARANCE = {"ae2-wireless_ex_pat-filter-clearance", "ae2-part-ex_pattern_access_part-filter-clearance"}
FORGE_CHECKS.update(FILTER_CLEARANCE)
FORGE_CHECKS.update({"ae2-expanded-double-authority", "ae2-expanded-halve-authority", "ae2-expanded-rename-authority",
                     "ae2-expanded-scale-3-draft", "ae2-expanded-scale-2-draft",
                     "ae2-expanded-retained", "ae2-expanded-clear-authority"})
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
TREE_TERMINAL = {"ae2-wireless_crafting_terminal": CRAFTING}
TREE_INSPECTION = {f"ae2-tree-{state}": TREE_ACTIONS["ae2-tree-open"]
                   for state in ("zoom", "scale-3", "scale-2")}
WIRELESS_ACTIONS = {
    **TREE_ACTIONS,
    "ae2-wut-encoding": (UNIVERSAL, ENCODING, WIRELESS[ENCODING]),
    "ae2-wut-access": (UNIVERSAL, ACCESS, WIRELESS[ACCESS]),
    "ae2-wut-crafting": (UNIVERSAL, CRAFTING_MENU, WIRELESS[CRAFTING]),
    **{"ae2-omni-" + action: (OMNI, OMNI_MENU, WIRELESS[OMNI]) for action in ("withdraw", "deposit")},
    **{"ae2-omni-" + action: (OMNI_LARGE, OMNI_MENU, WIRELESS[OMNI]) for action in ("drain", "fill")},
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
OMNI_CHECKS = {"ae2-omni-withdraw-authority", "ae2-omni-deposit-authority",
               "ae2-omni-drain-authority", "ae2-omni-fill-authority", "ae2-omni-stow"}
WUT_CHECKS = {name + "-" + check for name in WIRELESS_ACTIONS if name.startswith("ae2-wut-")
              for check in ("single-session", "authority")}
WUT_LAYOUT = {name + "-panel-" + check for name in WIRELESS_ACTIONS if name.startswith("ae2-wut-")
              for check in ("hit", "fit")}
WUT_PANELS = {"ae2-wut-encoding-panel": (UNIVERSAL, CRAFTING_MENU, WIRELESS[CRAFTING]),
              "ae2-wut-access-panel": (UNIVERSAL, ENCODING, WIRELESS[ENCODING]),
              "ae2-wut-crafting-panel": (UNIVERSAL, ACCESS, WIRELESS[ACCESS])}
CHECKS.update(WUT_CHECKS)
FORGE_CHECKS.update(WUT_CHECKS)
CHECKS.update(OMNI_CHECKS)
FORGE_CHECKS.update(OMNI_CHECKS)
REACTION = {"ae2-reaction-filled", "ae2-reaction-drained"}
JEI_TRANSFERS = {"ae2-jei-missing", "ae2-jei-partial", "ae2-jei-craft", "ae2-jei-pattern"}
JEI_FRAMES = JEI_TRANSFERS | {name + "-hover" for name in JEI_TRANSFERS}
JEI_CHECKS = {"ae2-jei-clear-authority", "ae2-jei-partial-clear-authority",
              "ae2-jei-craft-first-target", "ae2-jei-pattern-first-target"} | {
                  f"{name}-{check}" for name in JEI_TRANSFERS for check in (
                      "preview", "target", "authority", "tooltip", "tab-clearance", "stable", "browser-hit")}
JEI_EXTRAS = {"ae2-jei-fixer", "ae2-jei-cutter", "ae2-jei-assembler"}


def card_edits(version):
    actions = {"import": ("slot", "bulk", "clear"), "export": ("hotbar", "second", "reset", "limit", "wrap")}
    if version != "1.20.1":
        actions["import"] += ("helmet",)
        actions["export"] += ("curios", "accessory", "remove", "page-next", "page-select",
                              "page-clear", "page-back", "page-return", "close")
        actions["picker"] = ("add", "subtract")
    return actions


CAPACITY_EDITS = tuple(f"ae2-card-export-{step}" for step in ("one", "two", "three", "select", "last", "shrink"))


def card_actions(version):
    legacy = version == "1.20.1"
    owner = "ae2insertexportcard" if legacy else "ae2importexportcard"
    package = "com.ultramega." + owner + ".screen."
    result = {}
    for action, edits in card_edits(version).items():
        card = "insert" if legacy and action == "import" else action
        menu = ("ae2:" if legacy else owner + ":") + card + "_card"
        if action == "picker":
            menu = BASIC_MENU
        view = "BlockPickerAmountScreen" if action == "picker" else "UpgradeScreen"
        result["ae2-card-" + action] = (BASIC, menu, package + view)
        for edit in edits:
            result[f"ae2-card-{action}-{edit}"] = (BASIC, menu, package + view)
        if action == "export" and not legacy:
            result.update(dict.fromkeys((*CAPACITY_EDITS, "ae2-card-export-pages", "ae2-card-export-clamped"),
                                        (BASIC, menu, package + view)))
        result["ae2-card-" + action + "-back"] = (BASIC, BASIC_MENU, WIRELESS[BASIC])
    if not legacy:
        result["ae2-card-export-reopen"] = result["ae2-card-export"]
        result["ae2-card-export-return"] = result["ae2-card-export-back"]
    return result


def wireless_actions(version):
    selected = items(version).values()
    actions = {name: action for name, action in WIRELESS_ACTIONS.items() if action[0] in selected
               and (name not in TREE_ACTIONS or "ae2ct" in PINS[version][1])}
    if BASIC in selected:
        actions.update(card_actions(version))
    if FLOW_ID in selected:
        actions.update(FLOW_ACTIONS)
        for frame, part in FLOW_EDITS.items():
            item = "appliedflowanalytics:" + part
            actions["ae2-flow-" + frame] = (item, item, PARTS[item])
    if version == "1.20.1":
        actions.update({"ae2-expanded-" + action: (ENCODING, ENCODING, WIRELESS[ENCODING])
                        for action in ("double", "halve", "rename")})
        actions.update({"ae2-expanded-" + action: (ENCODING, ENCODING, "lu.kolja.expandedae.screen.SetProcessingPatternNameScreen")
                        for action in ("name", "edit")})
        actions.update(FORGE_CRAFT_MODES)
        return {name: (item, menu.replace("ae2wtlib:", "ae2:"), screen.replace(".magnet_card.", ".magnet_card.config."))
                for name, (item, menu, screen) in actions.items()}
    if version == "1.21.1":
        actions.update(WUT_PANELS)
    return actions


REQUESTER = "merequester:requester"
REQUESTER_TERM = "merequester:requester_terminal"
REQUESTER_WT = "merequester:wireless_requester_terminal"
REQUESTER_CLIENT = "com.almostreliable.merequester."
REQUESTER_SCREENS = {REQUESTER: REQUESTER_CLIENT + "client.RequesterScreen",
                     REQUESTER_TERM: REQUESTER_CLIENT + "client.RequesterTerminalScreen",
                     REQUESTER_WT: REQUESTER_CLIENT + "compat.wtlib.ReqWirelessTerminalScreen"}


REQUESTER_CHANGES = {"ae2-request-" + step: REQUESTER_TERM for step in (
    "rename", "filter", "remove", "clear", "replace", "disconnect", "reconnect")}


def requester_actions(version):
    actions = {"ae2-request-disabled": REQUESTER, "ae2-request-template": REQUESTER,
               "ae2-request-submit": REQUESTER, "ae2-request-enter": REQUESTER_TERM,
               "ae2-request-terminal-active": REQUESTER_TERM, "ae2-request-tail-disabled": REQUESTER_TERM,
               "ae2-request-tail-restored": REQUESTER_TERM, "ae2-request-return": REQUESTER_TERM}
    if version != "1.20.1":
        actions["ae2-request-wireless-disabled"] = REQUESTER_WT
    return actions


def require_panels(menus, frames, required):
    for phase, panel in powered_panels(menus).items():
        frames.add(phase)
        required.add(phase + "-server")
        if panel in ("ae2-ex_interface", "ae2-ex_emc_interface"):
            required.add(phase + "-config-rows")


def powered_panels(menus):
    owners = {}
    if "ae2-wireless_connect" in menus:
        for phase in ("live", "zoom", "rotate", "mark"):
            owners["ae2-link-" + phase] = "ae2-wireless_connect"
    for label in ("ae2-mega_interface", "ae2-mega_pattern_provider", "ae2-ex_interface",
                  "ae2-ex_pattern_provider", "ae2-ex_drive", "ae2-part-cell_dock", "ae2-ex_io_port", "ae2-exp_io_port",
                  "ae2-ex_emc_interface", "ae2-mega_emc_interface"):
        if label in menus:
            owners[label + "-loaded"] = label
            if label in ("ae2-ex_interface", "ae2-ex_emc_interface"):
                owners[label + "-page-two"] = label
            elif not label.endswith("_interface"):
                owners[label + "-returned"] = label
    return owners


def checks(version):
    if version in PORTABLE_RUNTIME:
        return OMNI_CHECKS | WUT_CHECKS | WUT_LAYOUT | JEI_CHECKS | {"ae2-survival", "ae2-wt-withdraw-authority", "ae2-wt-deposit-authority"}
    card_checks = JEI_CHECKS | {name + "-single-session" for name in card_actions(version)}
    for editor in card_edits(version):
        card_checks.update((f"ae2-card-{editor}-locked", f"ae2-card-{editor}-back-locked"))
    card_checks.update(name + "-authority" for name in requester_actions(version))
    card_checks.update(f"ae2-card-{action}-{edit}-{check}" for action, edits in card_edits(version).items()
                       for edit in edits for check in ("hit", "authority"))
    if version == "1.20.1":
        return FORGE_CHECKS | card_checks
    card_checks.update(("ae2-card-picker-footer", "ae2-card-export-reopen-authority",
                        "ae2-card-export-reopen-locked", "ae2-card-export-return-locked"))
    card_checks.update(f"{name}-{check}" for name in CAPACITY_EDITS for check in ("authority", "height"))
    if version == "1.21.1":
        card_checks.update(f"{name}-{check}" for name in JEI_EXTRAS for check in ("recipe", "output", "server"))
        card_checks.add("ae2-jei-back")
        return CHECKS | card_checks | {name + "-hit" for name in WUT_PANELS} | {
                         "ae2-expanded-double-authority", "ae2-expanded-halve-authority", "ae2-tree-authority",
                         "ae2-tree-settings-tab"}
    return CHECKS | card_checks | WUT_LAYOUT | {"ae2-wut-extended-access-single-session", "ae2-wut-extended-access-authority",
                                  "ae2-wut-extended-access-panel-hit", "ae2-wut-extended-access-panel-fit"}


# The Fabric port uses different namespaces and has no Forge-only AdvancedAE,
# ExpandedAE or Crafting Tree. Derive shared part/screen contracts from the
# same IDs, without requiring absent toolbar controls or newer Pattern pages.
FABRIC_PREFIX = "com.github.glodblock.extendedae."
FABRIC_BLOCKS = {
    **{"ae2-" + name: "extendedae:" + name for name in (
        "caner", "ex_drive", "ex_inscriber", "ex_interface", "ex_io_port",
        "ex_molecular_assembler", "ex_pattern_provider", "ingredient_buffer", "wireless_connect")},
    **{"ae2-" + name: "megacells:" + name for name in ("mega_interface", "mega_pattern_provider")},
    "ae2-requester": REQUESTER,
}
FABRIC_PARTS = {item: view.replace("com.glodblock.github.extendedae.", FABRIC_PREFIX)
                for item, view in PARTS.items() if item.startswith("extendedae:") and item != "extendedae:smart_annihilation_plane"}
FABRIC_PARTS["megacells:cell_dock"] = FORGE_PARTS["megacells:cell_dock"]
FABRIC_WIRELESS = {item: WIRELESS[item] for item in (CRAFTING, ENCODING, ACCESS, UNIVERSAL)}
FABRIC_WIRELESS[EXTENDED] = FABRIC_PREFIX + "xmod.wt.GuiUWirelessExPAT"
FABRIC_ITEMS = {
    "ae2-part-requester_terminal": REQUESTER_TERM,
    "ae2-pattern_modifier": "extendedae:pattern_modifier",
    **{"ae2-" + item.split(":")[1]: item for item in FABRIC_WIRELESS},
    **{"ae2-part-" + item.split(":")[1]: item for item in FABRIC_PARTS},
}
FABRIC_CHECKS = WUT_CHECKS | FILTER_CLEARANCE | JEI_CHECKS | {"ae2-survival", "ae2-part-active_formation_plane-placement-mode",
                 "ae2-wt-withdraw-authority", "ae2-wt-deposit-authority"}
FABRIC_CHECKS.update(name + "-authority" for name in FORGE_PAGES)
FABRIC_CHECKS.update(name + "-authority" for name in requester_actions("1.20.1"))
FABRIC_CHECKS.update(f"ae2-{panel}-{check}" for panel in (
    "ex_interface", "ex_pattern_provider", "ex_molecular_assembler", "wireless_connect",
    "mega_pattern_provider", "part-precise_storage_bus", "part-threshold_level_emitter",
    "part-active_formation_plane", "part-ex_pattern_access_part", "wireless_ex_pat")
    for check in ("full-title", "title-clearance"))


def frames(version):
    wireless = set(wireless_actions(version)) | JEI_FRAMES
    if version in PORTABLE_RUNTIME:
        return wireless
    if version == "1.20.1":
        return (REACTION | FORGE_PAGES | GIGA_PAGES | ARMOR_TOGGLES | ARMOR_STYLE | wireless
                | set(requester_actions(version)) | {"ae2-expanded-scale-3", "ae2-expanded-scale-2"})
    expected = REACTION | WORK_AREA | PATTERN_PAGES | ARMOR_TOGGLES | ARMOR_STYLE | wireless | {"ae2-void-matter"}
    expected.update(requester_actions(version))
    if version == "26.1.2":
        expected.add("ae2-wut-extended-access")
    if "ftbjeiextras" in PINS[version][1]:
        expected.update(JEI_EXTRAS)
    return expected


FORGE_FILES = [
    (982512, 5551629, "ae2insertexportcard-1.20.1-1.3.0.jar", 213744,
     "5b478677e7f2b717657785ca3315534c5bc113c4a8b3a6497f613d97e9231f61"
     "4df80b42c71ffcf30ef3f789ea338f930c4a867cee7d216b52c8c5db3a39e668"),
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
    forge.CLOTH_CONFIG,
    (309927, 6418456, "curios-forge-5.14.1+1.20.1.jar", 398066,
     "1373f95fd111c977db2f6adcef8e4eb486a2d926a3e17374692dee4ac3d65857"
     "de6446c16922b531aa5ace2c23c666a7fcc28c720b2917c1e04808d15648ba87"),
    forge.ARCHITECTURY,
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
# ATM11 ships Omni Cells. The other profiles use the matching audited release
# as an extra fixture, without changing either pack lockfile.
EXTRA_FILES = {
    "1.20.1": [
        *FORGE_FILES,
        (688367, 8298547, "merequester-forge-1.20.1-1.2.1.jar", 168495,
         "1a8ed595acc1a1bb8c3d0c918540fa6ca1cab69bc23d80476374d7dba6c4febd"
         "0ea0d4e5f0d3d52b0d22084b6e9d73ad34c3b286ff09caf1f227bee46a2f8969"),
        (1359517, 8050975, "ae2omnicells-1.20.1-forge-1.1.6.jar", 838472,
         "36284ed5fd55f41d915808965730b7408e1dd43a9a4187343f20ec7bd3e23584"
         "01b53b4d0c2a3a99009a19b850091603b7ecda9e5af8579b7eeda236a25bec8e"),
    ],
    "1.21.1": [
        (1739441, 9683232, "appliedflowanalytics-1.21.1-1.0.2.jar", 1442594,
         "b3b17afe759d06528ad90e6ef2bc01690a1488a2bc50a606100cba3e358c5308"
         "d885954d8af07a3998d5ca7c4551c3ec14c3b5e04652720262c29d4104e77163"),
        (1359517, 8050965, "ae2omnicells-1.21.1-neoforge-1.1.6.jar", 867711,
         "9ff93665640e82900cc0d6cba5fd94e02f1125160e8535d851513420fd37b9e1"
         "36764cc8713ad5de7e18aedb21818a46fab6c285e577d153f677e535fc8ea7f6"),
    ],
    "26.2": [
        (223794, 9031936, "appliedenergistics2-26.2.1-alpha.jar", 8396211,
         "2ffb8fca6f606b60e4c8c2ab3f90e023de157ee24fe936b5fb349b4283164bea"
         "0b3124baf68dc150fc1bc89b8d453eed9426b8e5b02ab586776476def8c36925"),
        (1173950, 9094891, "guideme-26.2.2-alpha.jar", 5216193,
         "08fea710bd9edec972754dc76c4f06d470d8ec2c73f12e145fc656023c954fd0"
         "1e699a812ace279cf4d2a427e3b205546339a389e474e62ff043a15a827dd851"),
        (459929, 9032646, "ae2wtlib-26.2.0-beta.jar", 246949,
         "a1ff8a5551dfa07a59e9167fb5c9e9f16f715072e4057ce4ec635189ebfd3948"
         "face5b86f3279d1e7042f72b1ea4d72909093eefdae1f8bb9c5b8a98fde60ff3"),
        (1359517, 9058958, "ae2omnicells-26.2-neoforge-1.1.7.jar", 901100,
         "3cfbfb30afd57028c87216cc06674c199274a81f001e07530423d0e4b20c0226"
         "62539e2d7832356e5d10dffee65aabd82e3fcc3ef8f69257cd8edc6ed1eda713"),
    ],
    "26.3": [
        (223794, 10145035, "appliedenergistics2-26.3.3-alpha.jar", 8414741,
         "5224ebdb7afb5395d9a88672306036b9eb1856f395c9bddba53249d2f05264df"
         "eae6bdbad40d6feaab6d4124e91a489be31c927001efa719e9f1571ae62272b8"),
        (1173950, 9397723, "guideme-26.3.7-alpha.jar", 5327448,
         "8baf0f39168b59faed239689a220fe041c490c09d71086ec5986e6b34463f0c5"
         "6230cc0ba48c75fe8aaba9e30716416118d15d27ea938bee816d4f91557466f4"),
        (459929, 10237220, "ae2wtlib-26.3.3-beta.jar", 248534,
         "269394e2d283fd21aae32238aee3f69065596c2823788027b62b2656aae8eda8"
         "2de0830b2f014d882ec79bae3479a18f1afcb87cee541c270dedc64c4b278c6a"),
        (1359517, 9059137, "ae2omnicells-26.3-neoforge-1.1.7.jar", 900503,
         "26fde3bd21aff08502a144465dcebd7841caa4761eac6f1cc5b0fe63e1959d01"
         "bc4069c81cecf2a006c918995853bc93f9e51b6225f25bc26d053e283701c5c0"),
    ],
}
PINS = {
    "1.20.1": ("forge", {
        "merequester": "1.20.1-1.2.1",
        "ae2insertexportcard": "1.20.1-1.3.0",
        "ae2omnicells": "1.1.6",
        "ae2": "15.4.12", "guideme": "20.1.15", "advanced_ae": "1.3.6-1.20.1", "ae2addonlib": "1.0.4-1.20.1",
        "geckolib": "4.8.6", "expatternprovider": "1.20-1.4.22-forge", "glodium": "1.20-1.5-forge",
        "cloth_config": "11.1.165", "curios": "5.14.1+1.20.1", "architectury": "9.2.14",
        "megacells": "2.4.6-1.20.1", "ae2wtlib": "15.3.3-forge", "expandedae": "1.4.3", "ae2ct": "1.20.1-1.1.1",
    }),
    "1.21.1": ("atm10", {
        "merequester": "1.21.1-1.5.1",
        "ae2importexportcard": "1.21.1-1.9.1", "curios": "9.6.1+1.21.1",
        "appliedflowanalytics": "1.21.1-1.0.2",
        "ae2omnicells": "1.1.6",
        "ae2": "19.2.20", "guideme": "21.1.22", "geckolib": "4.9.6", "glodium": "1.21-2.2-neoforge",
        "advanced_ae": "1.6.12-1.21.1", "ae2addonlib": "1.0.3-1.21.1",
        "extendedae": "1.21-2.2.44-neoforge", "megacells": "4.11.0", "expandedae": "2.1.4",
        "ae2wtlib": "19.6.1", "ae2wtlib_api": "19.6.1", "ae2ct": "1.21.1-1.1.1",
        "jei": "19.76.1.484", "mezz_config": "0.7.5", "ae2jeiintegration": "1.2.1",
        "ftbjeiextras": "21.1.7",
    }),
    "26.1.2": ("atm11", {
        "merequester": "26.1.2-1.5.2",
        "ae2importexportcard": "26.1.2-2.3.1", "curios": "15.0.1+26.1.2",
        "appliedflowanalytics": "26.1.2-2.0.1",
        "ae2omnicells": "1.1.7",
        "ae2": "26.1.16-beta", "guideme": "26.1.17-beta", "geckolib": "5.5.3", "glodium": "26.1-1.2-neoforge",
        "advanced_ae": "26.1.7", "ae2addonlib": "26.1.3-alpha", "extendedae": "26.1-1.1.3-neoforge",
        "ae2wtlib": "26.1.4-beta", "ae2wtlib_api": "26.1.4-beta",
    }),
    "26.2": ("portable", {
        "ae2": "26.2.1-alpha", "guideme": "26.2.2-alpha", "ae2omnicells": "1.1.7",
        "ae2wtlib": "26.2.0-beta", "ae2wtlib_api": "26.2.0-beta",
    }),
    "26.3": ("portable", {
        "ae2": "26.3.3-alpha", "guideme": "26.3.7-alpha", "ae2omnicells": "1.1.7",
        "ae2wtlib": "26.3.3-beta", "ae2wtlib_api": "26.3.3-beta",
    }),
}


def requester_items(version):
    result = {"ae2-part-requester_terminal": REQUESTER_TERM}
    if version != "1.20.1":
        result["ae2-wireless_requester_terminal"] = REQUESTER_WT
    return result


def stage_requesters(version, game):
    # A requester network can run without Omni Cells and the other terminal providers.
    # Keep the exact AE and requester pins used by the larger addon suite.
    source, pins = PINS[version]
    projects = {223794, 1173950, 688367}
    names = {"ae2", "guideme", "merequester"}
    if source == "forge":
        runtime = "47.4.0"
        selection = [dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)
                     for project, file, name, size, digest in EXTRA_FILES[version] if project in projects]
    else:
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        projects.update((459929, 309927))
        names.update(("ae2wtlib", "ae2wtlib_api", "curios"))
        selection = [item for item in lock["files"] if item["project"] in projects]
    if {item["project"] for item in selection} != projects:
        raise ValueError(f"Incomplete requester network for {version}")
    for item in selection:
        pack.download(item, game)
    return runtime, {key: pins[key] for key in sorted(names)}, {"source": source, "files": selection}


def stage(version, game):
    source, expected = PINS[version]
    extra = [dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)
             for project, file, name, size, digest in EXTRA_FILES.get(version, ())]
    if source in ("forge", "portable"):
        for item in extra:
            pack.download(item, game)
        runtime = "47.4.0" if source == "forge" else PORTABLE_RUNTIME[version]
        return runtime, expected, {"source": source, "files": extra}
    lock = pack.read_lock(source)
    # AE2 Addon Lib and the Wireless Terminals API are included by their publishers.
    projects = [223794, 1173950, 388172, 957920, 1084104, 892005, 459929, 982512, 309927, 688367]
    if "megacells" in expected:
        projects.append(622112)
    if "expandedae" in expected:
        projects.append(1213351)
    if "ae2ct" in expected:
        projects.append(1086241)
    if "ae2jeiintegration" in expected:
        projects.extend((238222, 1689768, 1074338))
    if "ftbjeiextras" in expected:
        projects.append(1103259)
    files = {item["project"]: item for item in lock["files"]}
    if source == "atm11":
        projects.extend((1359517, 1739441))
    selection = [files[project] for project in projects] + extra
    for item in selection:
        pack.download(item, game)
    return lock["neoforge"], expected, {"source": source, "files": selection}


def blocks(version):
    if version in PORTABLE_RUNTIME:
        return {}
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
    # Keep the requester powered across the following two terminal opens.
    owners["merequester"] = ["requester"]
    return {"ae2-" + name: owner + ":" + name for owner, names in owners.items() for name in names}


def items(version):
    if version in PORTABLE_RUNTIME:
        return {"ae2-" + key.split(":")[1]: key for key in (CRAFTING, ENCODING, ACCESS, UNIVERSAL, OMNI, OMNI_LARGE)}
    if version == "1.20.1":
        return {**requester_items(version),
                "ae2-adv_pattern_encoder": "advanced_ae:adv_pattern_encoder",
                "ae2-pattern_modifier": "expatternprovider:pattern_modifier",
                **{"ae2-" + key.split(":")[1]: key for key in FORGE_WIRELESS if key not in (OMNI, OMNI_LARGE)},
                **{"ae2-part-" + key.split(":")[1]: key for key in FORGE_PARTS},
                **dict.fromkeys(ARMOR_SCREENS, HELMET),
                # Keep Omni Cells' known upstream 15.x client construction failure visible at the end.
                "ae2-portable_omni_cell_1k": OMNI, "ae2-portable_omni_cell_256k": OMNI_LARGE}
    tools = requester_items(version)
    tools.update({"ae2-" + name: "extendedae:" + name for name in ("config_modifier", "pattern_modifier", "void_cell")})
    tools["ae2-adv_pattern_encoder"] = "advanced_ae:adv_pattern_encoder"
    if version == "1.21.1":
        tools["ae2-portable_cell_workbench"] = "megacells:portable_cell_workbench"
    tools.update({"ae2-" + item.split(":")[1]: item for item in WIRELESS
                  if item != EXPANDED or "expandedae" in PINS[version][1]})
    tools["ae2-block-picker-terminal"] = BASIC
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
                  if name.startswith(("ae2-wt-", "ae2-wut-")) and not name.startswith("ae2-wt-settings")}
