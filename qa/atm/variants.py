"""BetterBlockZ variant chooser, held stack gestures and the older inventory slot gesture."""
from . import catalogfiles, catalogitems, fabric

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
MODRINTH = {"jU3M3Rc4": "betterblockz-0.2.10-1.20.1-forge.jar",
            "7E52UnH3": "betterblockz-0.2.10-1.21.1-neoforge.jar"}
FRAMES, CHECKS = catalogitems.transfers({"betterblockz"})
CHECKS.update({"variant-ready", "variant-cancel", "variant-wheel-modifier", "variant-reset-modifier", "variant-reopen"})


def additional(mc):
    return catalogitems.transfers({"decorz"} if mc == "26.1.2" else set())


def controls(mc):
    current = mc == "26.1.2"
    selector = "net.ricmc." + ("z_core" if current else "betterblockz") + ".client.screen.BlockZVariantSelectorScreen"
    screens = dict.fromkeys(("variant-open", "variant-hover"), selector)
    actions = {"variant-wheel", "variant-reset", "variant-chosen"}
    screens.update(dict.fromkeys(actions, ""))
    if not current:
        screens["variant-inventory"] = screens["variant-slot"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        actions.add("variant-slot")
    return screens, screens.keys() | {label + "-server" for label in actions}


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    projects = {"betterblockz": "betterblockz"}
    if mc == "26.1.2":
        projects.update({"betterblockz-decorz": "decorz", "z-core": "z_core"})
    files = catalogfiles.inputs(mc, loader, projects, MODRINTH, ("Shared", "Native"))
    expected = {pin["mod"]: pin["filename"][:-4].split("-", 1)[1] for pin in files}
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
