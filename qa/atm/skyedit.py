"""Real Sky Aesthetics renderer, configuration and interactive preview lifecycle."""
from . import building, catalogfiles, fabric

PROFILES = tuple(mc for mc in building.PROFILES if mc != "1.20.1")
FRAMES = {"sky-world", "sky-inventory", "sky-resume"}
CHECKS = FRAMES | {"sky-ready", "sky-return"}
EDITOR = "fr.tathan.sky_aesthetics.client.screens.editor."


def screens(mc):
    views = {"sky-world": "", "sky-inventory": "net.minecraft.client.gui.screens.inventory.InventoryScreen",
             "sky-resume": ""}
    if mc != "1.21.1":
        views["sky-config"] = "fr.tathan.exoconfig.client.screen.ConfigScreen"
    if mc.startswith("26."):
        views.update(dict.fromkeys(("sky-editor", "sky-preview", "sky-unpeek", "sky-stop", "sky-cancel"),
                                  EDITOR + "SkyEditorScreen"))
        views["sky-peek"] = ""
        views["sky-export"] = EDITOR + "ExportScreen"
    return views


def inputs(mc, loader):
    projects = {"sky-aesthetics": "sky_aesthetics"}
    if mc != "1.21.1":
        projects["exoconfig"] = "exoconfig"
    files = catalogfiles.inputs(mc, loader, projects, {}, ("Native", "Shared"))
    if loader == "fabric" and mc != "1.21.1":
        files.append(building.mod_menu(mc))
    return files


def stage(mc, game):
    files = inputs(mc, "neoforge")
    expected = {pin["mod"]: pin["filename"][:-4].rsplit("-", 1)[1] for pin in files}
    if mc == "1.21.11":
        expected["sky_aesthetics"] = "2.0.16-alpha"
    return catalogfiles.runtime(mc, "neoforge"), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
