"""ModernFix option help and Simple Weather client configuration, using their registered factories."""
from . import building, catalogfiles, fabric


PROFILES = ("1.20.1", "1.21.1", "1.21.11", "26.1.2")
FRAMES = {"visual-parent"}
CHECKS = FRAMES | {"visual-world"}
CONFIG = "net.neoforged.neoforge.client.gui.ConfigurationScreen"


def screens(mc, is_fabric):
    views = {"visual-parent": "net.minecraft.client.gui.screens.PauseScreen"}
    if mc != "1.21.11":
        views["visual-modern"] = "org.embeddedt.modernfix.screen.ModernFixConfigScreen"
        views["visual-help"] = "org.embeddedt.modernfix.screen.ModernFixOptionInfoScreen"
    if not is_fabric and mc != "1.20.1":
        if mc != "1.21.1":
            views["visual-files"] = CONFIG
        views["visual-weather"] = CONFIG + "$ConfigurationSectionScreen"
    return views


def inputs(mc, loader):
    mods = {}
    if mc != "1.21.11":
        mods["modernfix"] = "modernfix"
    if loader == "neoforge":
        mods["simple-weather"] = "simple_weather"
    files = catalogfiles.inputs(mc, loader, mods, {}, ("Native", "Shared"))
    if loader == "fabric":
        files.append(building.mod_menu(mc))
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {}
    for pin in files:
        if pin["mod"] == "modernfix":
            version = pin["filename"].split("-", 2)[2][:-4].replace("-mc", "+mc")
        else:
            version = pin["filename"].removeprefix("simple_weather-")[:-4]
        expected[pin["mod"]] = version
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
