"""Real cable-mounted Integrated Dynamics family screens and their owning menu types."""
from . import dynamics, pack

PROFILES = dynamics.PROFILES
CABLE = dynamics.MOD + ":cable"
MOD = dynamics.MOD + ":"
TERM = "integratedterminals:"
SCRIPT = "integratedscripting:"
CRAFT = "integratedcrafting:"
SETTINGS = "org.cyclops.integrateddynamics.core.client.gui.container.ContainerScreen"
TERMINAL = "org.cyclops.integratedterminals.client.gui.container.ContainerScreenTerminalStorage"
ITEMS = {"idnet-tool-wrench": MOD + "wrench", "idnet-tool-portable": TERM + "terminal_storage_portable"}
TOOLS = {
    MOD + "wrench": (MOD + "wrench_config", dynamics.PACKAGE + "WrenchConfig"),
    TERM + "terminal_storage_portable": (TERM + "part_terminal_storage_item", TERMINAL),
}
PAGES = {
    "idnet-amount": (TERM + "part_terminal_storage_crafting_option_amount_part", TERMINAL + "CraftingOptionAmount"),
    "idnet-plan": (TERM + "part_terminal_storage_crafting_plan_part", TERMINAL + "CraftingPlan"),
    "idnet-settings": (MOD + "part_settings", SETTINGS + "PartSettings"),
    "idnet-back-reader": (MOD + "part_reader", dynamics.PACKAGE + "PartReader"),
    "idnet-offsets": (MOD + "part_offset", SETTINGS + "PartOffset"),
    "idnet-offsets-back": (MOD + "part_reader", dynamics.PACKAGE + "PartReader"),
    "idnet-aspects": (MOD + "aspect_settings", SETTINGS + "AspectSettings"),
    "idnet-back-importer": (MOD + "part_writer", dynamics.PACKAGE + "PartWriter"),
    "idnet-interface": (CRAFT + "part_interface_crafting_settings",
                        "org.cyclops.integratedcrafting.client.gui.ContainerScreenPartInterfaceCraftingSettings"),
    "idnet-attuned-offsets": (CRAFT + "part_interface_crafting_attuned_offsets",
                               "org.cyclops.integratedcrafting.client.gui.ContainerScreenPartInterfaceCraftingAttunedOffsets"),
}


def routes(mc):
    """Map mounted item to the menu it must open and the publisher's own screen."""
    pairs = {
        MOD + "part_block_reader": (MOD + "part_reader", "PartReader"),
        MOD + "part_redstone_writer": (MOD + "part_writer", "PartWriter"),
        MOD + "part_display_panel": (MOD + "part_display", "PartDisplay"),
        "integratedtunnels:part_importer_item": (MOD + "part_writer", "PartWriter"),
        CRAFT + "part_crafting_writer": (MOD + "part_writer", "PartWriter"),
        CRAFT + "part_interface_crafting": (CRAFT + "part_interface_crafting", "PartInterfaceCrafting"),
        CRAFT + "part_interface_crafting_attuned": (CRAFT + "part_interface_crafting_attuned_recipes",
                                                    "PartInterfaceCraftingAttunedRecipes"),
        TERM + "part_terminal_storage": (TERM + "part_terminal_storage_part", "TerminalStorage"),
        TERM + "part_terminal_crafting_job": (TERM + "part_terminal_crafting_jobs", "TerminalCraftingJobs"),
    }
    if mc == "1.21.1":
        pairs[SCRIPT + "part_terminal_scripting"] = (SCRIPT + "part_terminal_scripting", "TerminalScripting")
        pairs[SCRIPT + "scripting_drive"] = (SCRIPT + "scripting_drive", "ScriptingDrive")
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
    if mc == "1.21.1":
        result["idnet-disk"] = result["idnet-integratedscripting-part_terminal_scripting"]
    return result


def interactions(mc):
    result = dict.fromkeys(("idnet-selected", "idnet-extracted", "idnet-crafting",
                            "idnet-scaley", "idnet-scalex", "idnet-compact",
                            "idnet-recipe", "idnet-result"), "idnet-stocked")
    result["idnet-options"] = "idnet-request"
    if mc == "1.21.1":
        result["idnet-created"] = "idnet-disk"
    return result


def stage(mc, game):
    runtime, expected, record = dynamics.stage(mc, game)
    lock = pack.read_lock(record["source"])
    projects = [251389, 287357, 295910]
    versions = ("1.13.2", "1.8.3", "1.11.4") if mc == "1.21.1" else ("1.13.4", "1.8.4", "1.11.4")
    expected.update(zip(("integratedtunnels", "integratedcrafting", "integratedterminals"), versions, strict=True))
    if mc == "1.21.1":
        projects.append(889785)
        expected["integratedscripting"] = "1.1.1"
    for project in projects:
        entry, = [f for f in lock["files"] if f["project"] == project]
        pack.download(entry, game)
        record["files"].append(entry)
    return runtime, expected, record
