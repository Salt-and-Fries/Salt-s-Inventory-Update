"""Real cable-mounted Integrated Dynamics family screens and their owning menu types."""
from . import cyclops, dynamics

PROFILES = cyclops.PROFILES
CABLE = dynamics.MOD + ":cable"
MOD = dynamics.MOD + ":"
TERM = "integratedterminals:"
SCRIPT = "integratedscripting:"
CRAFT = "integratedcrafting:"
SETTINGS = "org.cyclops.integrateddynamics.core.client.gui.container.ContainerScreen"
TERMINAL = "org.cyclops.integratedterminals.client.gui.container.ContainerScreenTerminalStorage"
JOBS = "org.cyclops.integratedterminals.client.gui.container.ContainerScreenTerminalCraftingJobs"
EARLY = ("1.20.1", "1.21.11")
TOOLS = {
    MOD + "wrench": (MOD + "wrench_config", dynamics.PACKAGE + "WrenchConfig"),
    TERM + "terminal_storage_portable": (TERM + "part_terminal_storage_item", TERMINAL),
}
PLANNER = {
    "idnet-amount": (TERM + "part_terminal_storage_crafting_option_amount_part", TERMINAL + "CraftingOptionAmount"),
    "idnet-plan": (TERM + "part_terminal_storage_crafting_plan_part", TERMINAL + "CraftingPlan"),
    "idnet-start": (TERM + "part_terminal_storage_part", TERMINAL),
    "idnet-detail": (TERM + "part_terminal_crafting_jobs_plan", JOBS + "Plan"),
    "idnet-cancel": (TERM + "part_terminal_crafting_jobs", JOBS),
}
PAGES = {
    "idnet-settings": (MOD + "part_settings", SETTINGS + "PartSettings"),
    "idnet-back-reader": (MOD + "part_reader", dynamics.PACKAGE + "PartReader"),
    "idnet-offsets": (MOD + "part_offset", SETTINGS + "PartOffset"),
    "idnet-offsets-back": (MOD + "part_reader", dynamics.PACKAGE + "PartReader"),
    "idnet-aspects": (MOD + "aspect_settings", SETTINGS + "AspectSettings"),
    "idnet-back-importer": (MOD + "part_writer", dynamics.PACKAGE + "PartWriter"),
    "idnet-interface": (CRAFT + "part_interface_crafting_settings",
                        "org.cyclops.integratedcrafting.client.gui.ContainerScreenPartInterfaceCraftingSettings"),
}


def items(mc):
    result = {"idnet-tool-portable": TERM + "terminal_storage_portable"}
    if mc not in EARLY:
        result["idnet-tool-wrench"] = MOD + "wrench"
    return result


def pages(mc):
    result = dict(PAGES)
    result.update(PLANNER)
    if mc not in EARLY:
        result["idnet-attuned-offsets"] = (CRAFT + "part_interface_crafting_attuned_offsets",
            "org.cyclops.integratedcrafting.client.gui.ContainerScreenPartInterfaceCraftingAttunedOffsets")
    return result


def routes(mc):
    """Map mounted item to the menu it must open and the publisher's own screen."""
    pairs = {
        MOD + "part_block_reader": (MOD + "part_reader", "PartReader"),
        MOD + "part_redstone_writer": (MOD + "part_writer", "PartWriter"),
        MOD + "part_display_panel": (MOD + "part_display", "PartDisplay"),
        "integratedtunnels:part_importer_item": (MOD + "part_writer", "PartWriter"),
        CRAFT + "part_crafting_writer": (MOD + "part_writer", "PartWriter"),
        CRAFT + "part_interface_crafting": (CRAFT + "part_interface_crafting", "PartInterfaceCrafting"),
        TERM + "part_terminal_storage": (TERM + "part_terminal_storage_part", "TerminalStorage"),
        TERM + "part_terminal_crafting_job": (TERM + "part_terminal_crafting_jobs", "TerminalCraftingJobs"),
        SCRIPT + "part_terminal_scripting": (SCRIPT + "part_terminal_scripting", "TerminalScripting"),
        SCRIPT + "scripting_drive": (SCRIPT + "scripting_drive", "ScriptingDrive"),
    }
    if mc not in EARLY:
        pairs[CRAFT + "part_interface_crafting_attuned"] = (CRAFT + "part_interface_crafting_attuned_recipes",
                                                           "PartInterfaceCraftingAttunedRecipes")
    result = {}
    for item, (menu, kind) in pairs.items():
        owner = menu.split(":")[0]
        prefix = f"org.cyclops.{owner}.client.gui."
        if owner != "integratedcrafting":
            prefix += "container."
        block = item if item.endswith(":scripting_drive") else CABLE
        result["idnet-" + item.replace(":", "-")] = (block, menu, prefix + "ContainerScreen" + kind)
    # Retain the disconnected layouts. Both the terminal tabs and the script
    # editor depend on actual resources on the attached cable network.
    result["idnet-stocked"] = result["idnet-integratedterminals-part_terminal_storage"]
    result["idnet-request"] = result["idnet-stocked"]
    result["idnet-jobs"] = result["idnet-integratedterminals-part_terminal_crafting_job"]
    result["idnet-disk"] = result["idnet-integratedscripting-part_terminal_scripting"]
    return result


def interactions(mc):
    result = dict.fromkeys(("idnet-selected", "idnet-extracted", "idnet-crafting",
                            "idnet-scaley", "idnet-scalex", "idnet-compact",
                            "idnet-recipe", "idnet-result"), "idnet-stocked")
    result["idnet-options"] = "idnet-request"
    result["idnet-delivered"] = "idnet-request"
    result["idnet-listed"] = "idnet-jobs"
    result.update(dict.fromkeys(("idnet-created", "idnet-edited", "idnet-reopened", "idnet-delete"), "idnet-disk"))
    if mc in ("1.21.1", "26.1.2", "26.3"):
        result.update(dict.fromkeys(("idnet-focus", "idnet-search", "idnet-restored",
                                     "idnet-rename", "idnet-renamed"), "idnet-disk"))
    return result


def stage(mc, game, *, audited=False):
    return cyclops.stage(mc, game, "commoncapabilities", dynamics.MOD, "integratedtunnels",
                         "integratedcrafting", "integratedterminals", "integratedscripting", audited=audited)
