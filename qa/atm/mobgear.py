"""Creeper and Enderman Overhaul tabs, native Resourceful settings and End attack HUD."""
from . import building, catalogfiles, catalogitems, drawlayers, fabric

PROFILES = ("1.20.1", "1.21.1")
FRAMES, CHECKS = catalogitems.transfers(("creeperoverhaul",))
CONFIG = "com.teamresourceful.resourcefulconfig.client.ConfigScreen"


def screens(mc, expected):
    views = {"creeper-settings": CONFIG}
    if mc == "1.21.1":
        views["creeper-login"] = "com.teamresourceful.resourcefulconfig.api.client.GenericModalOverlay"
    if "endermanoverhaul" in expected:
        frames, _ = catalogitems.transfers(("endermanoverhaul",))
        views.update(dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"))
        views.update({"ender-settings": CONFIG, "ender-pearl": "net.minecraft.client.gui.screens.inventory.InventoryScreen",
                      "ender-flash": "", "ender-clear": ""})
    return views


def checks(mc, expected):
    required = {"creeper-settings", "creeper-return", "mobgear-exit"}
    if mc == "1.21.1":
        required.update(("creeper-login", "creeper-cancel"))
    if "endermanoverhaul" in expected:
        _, transfers = catalogitems.transfers(("endermanoverhaul",))
        required.update(transfers)
        required.update(("ender-settings", "ender-return", "ender-pearl", "ender-flash", "ender-clear", "ender-sync",
                         "ender-teleport", "ender-ordinary", "ender-remove"))
    return required


def inputs(mc, loader):
    projects = {"creeper-overhaul": "creeperoverhaul"}
    if loader != "fabric" or mc == "1.20.1":
        projects["enderman-overhaul"] = "endermanoverhaul"
    files = catalogfiles.inputs(mc, loader, projects, {}, ("Native",))
    files += catalogfiles.inputs(mc, loader, {"resourceful-config": "resourcefulconfig",
                                            "resourceful-lib": "resourcefullib", "geckolib": "geckolib"}, {})
    if loader == "fabric":
        files.append(building.mod_menu(mc))
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {pin["mod"]: pin["filename"][:-4].rsplit("-", 1)[1] for pin in files}
    expected.update(geckolib=drawlayers.GECKO[PROFILES.index(mc)],
                    creeperoverhaul="3.0.2" if mc == "1.20.1" else "4.0.6",
                    endermanoverhaul="1.0.4" if mc == "1.20.1" else "2.0.3")
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
