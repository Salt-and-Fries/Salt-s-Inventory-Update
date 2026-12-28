"""Moonlight's per-loader settings and the oωo editor supplied by Deeper and Darker."""
from . import building, catalogfiles, fabric

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
FRAMES = {"moon-parent", "moon-settings", "moon-reopen"}
CHECKS = FRAMES | {"moon-return", "moon-close", "moon-world"}


def screens(mc, is_fabric):
    views = {"moon-parent": "net.minecraft.client.gui.screens.PauseScreen"}
    if is_fabric and mc.startswith("1."):
        views["moon-echo"] = views["moon-echo-reopen"] = "io.wispforest.owo.config.ui.ConfigScreen"
    if mc == "1.20.1":
        if is_fabric:
            settings = "me.shedaniel.clothconfig2.gui.ClothConfigScreen"
        else:
            root = "com.mrcrayfish.configured.client.screen."
            views["moon-files"] = root + "ModConfigSelectionScreen"
            settings = root + "ConfigScreen"
    else:
        root = "net.mehvahdjukaar.moonlight.core.client.config."
        views["moon-files"] = root + "MoonlightConfigSelectScreen"
        settings = root + "MoonlightConfigScreen"
    views["moon-settings"] = views["moon-reopen"] = settings
    views["moon-dummy-settings"] = views["moon-dummy-reopen"] = settings
    if "moon-files" in views:
        views["moon-dummy-files"] = views["moon-files"]
        if mc != "1.20.1":
            views["moon-dummy-swing"] = views["moon-files"]
    else:
        views["moon-dummy-files"] = "net.mehvahdjukaar.dummmmmmy.integration.fabric.ModMenuCompat$ModConfigSelectScreen"
    return views


def inputs(mc, loader):
    mods = {"selene": "moonlight", "mmmmmmmmmmmm": "dummmmmmy"}
    if loader == "forge":
        mods.update(configured="configured", framework="framework")
    if loader == "fabric" and mc.startswith("1."):
        mods.update({"deeperdarker": "deeperdarker", "owo-lib": "owo"})
        if mc == "1.20.1":
            mods["cloth-config"] = "cloth-config"
    pins = catalogfiles.inputs(mc, loader, mods, {}, ("Native", "Shared"))
    if loader == "fabric":
        pins.append(building.mod_menu(mc))
    return pins


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {pin["mod"]: pin["filename"][:-4].rsplit("-", 1)[1] for pin in files}
    expected["moonlight"] = {"1.20.1": "1.20-2.16.40", "1.21.1": "1.21.1-3.9.6",
                             "26.1.2": "26.1.2-4.4.5"}[mc]
    # File 7963208 is named 2.0.12 but declares 2.0.11 in its Forge descriptor.
    expected["dummmmmmy"] = {"1.20.1": "1.20-2.0.11", "1.21.1": "1.21-2.1.2",
                              "26.1.2": "26.1.2-3.0.1"}[mc]
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
