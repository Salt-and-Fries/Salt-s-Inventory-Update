"""Immersive Engineering on the ATM10 release and its matching legacy Forge line."""

from . import pack


PROFILES = ("1.20.1", "1.21.1")
MOD = "immersiveengineering"
SCREEN = "blusunrize.immersiveengineering.client.gui."
FORGE = {
    "project": 231951, "file": 6206989, "path": "mods/ImmersiveEngineering-1.20.1-10.2.0-183.jar",
    "size": 12129396, "sha512": "fdb52fb1faf5522c97820480e436216114c931672d3b0ff1c26c64a5bfd350d3"
                               "599df31dcb14a5dba49236d8fac3d99b4bb96b0a84d55443e282754d687536f7",
}
STATIONS = {
    "crate": "woodencrate",
    "reinforced_crate": "woodencrate",
    "craftingtable": "craftingtable",
    "circuit_table": "circuittable",
    "logic_unit": "logic_unit",
    "sorter": "sorter",
    "fluid_sorter": "fluidsorter",
    "item_batcher": "item_batcher",
    "toolbox_block": "toolboxblock",
    "workbench": "workbench",
    "cloche": "cloche",
    "turret_gun": "turret_gun",
    "turret_chem": "turret_chem",
}
BLOCKS = {"ie-" + block: MOD + ":" + block for block in STATIONS}
MENUS = {"ie-" + block: MOD + ":" + menu for block, menu in STATIONS.items()}
HELD = {
    "ie-item-toolbox": ("toolbox", "toolbox", "ToolboxScreen"),
    "ie-item-kit": ("maintenance_kit", "maintenancekit", "MaintenanceKitScreen"),
    "ie-item-revolver": ("revolver", "revolver", "RevolverScreen"),
    "ie-item-dual": ("speedloader", "revolver", "RevolverScreen"),
}
ITEMS = {label: MOD + ":" + item for label, (item, _, _) in HELD.items()}
ITEM_MENUS = {label: MOD + ":" + menu for label, (_, menu, _) in HELD.items()}
CONTROLS = ("ie-mode", "ie-color", "ie-sample")
MACHINES = {
    "coke_oven": "cokeoven",
    "alloy_smelter": "alloysmelter",
    "blast_furnace": "blastfurnace",
    "advanced_blast_furnace": "blastfurnace_advanced",
    "assembler": "assembler",
    "squeezer": "squeezer",
    "fermenter": "fermenter",
    "refinery": "refinery",
    "arc_furnace": "arcfurnace",
    "auto_workbench": "autoworkbench",
    "mixer": "mixer",
}
ALLOY = ("ie-alloy-running", "ie-alloy-finished", "ie-alloy-stored")
NEO_MACHINES = {"shelf": "shelf", "radio_tower": "radiotower", "chunk_loader": "chunkloader"}


def toggles(mc, scenario):
    if scenario == "iejobs":
        return {"ie-recursive": "assembler"}
    actions = {"ie-recursive": "assembler", "ie-output": "mixer"}
    if mc == "1.21.1":
        actions["ie-side"] = "shelf"
    return actions


def machines(mc, scenario):
    routes = MACHINES if mc == "1.20.1" else MACHINES | NEO_MACHINES
    if scenario == "iejobs":
        routes = {"assembler": MACHINES["assembler"]}
    return {"ie-formed-" + block: (MOD + ":" + block, MOD + ":" + menu)
            for block, menu in routes.items()}


def stage(mc, game):
    if mc == "1.20.1":
        pin, source, loader, version = FORGE, "forge", "47.4.0", "1.20.1-10.2.0-183"
    else:
        source, version = "atm10", "12.4.2-194"
        lock = pack.read_lock(source)
        loader = lock["neoforge"]
        pin, = (entry for entry in lock["files"] if entry["project"] == FORGE["project"])
    pack.download(pin, game)
    return loader, {MOD: version}, {"source": source, "files": [pin]}
