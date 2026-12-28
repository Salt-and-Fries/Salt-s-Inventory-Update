"""Shrinking Device scale selector. The bottom 36 slots all belong to the player."""
from . import catalogfiles, fabric

PROFILES = ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.3")
FRAMES = {"scale-device", "scale-increase", "scale-reopen", "scale-reset"}
CHECKS = FRAMES | {"scale-increase-hover", "scale-reset-hover", "scale-equip", "scale-close", "scale-server", "scale-done", "scale-restored"}
SCREENS = ("net.gigabit101.shrink.client.screen.ShrinkScreen",
           "net.creeperhost.polylib.client.modulargui.ModularGuiContainer")


def inputs(mc, loader):
    mods = {"shrink_": "shrink"}
    if mc != "1.20.1":
        mods["polylib"] = "polylib"
        if mc.startswith("1."):
            mods["architectury-api"] = "architectury"
    return catalogfiles.inputs(mc, loader, mods, {}, ("Native", "Shared"))


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    releases = {"1.20.1": "1.4.5", "1.21.1": "2.0.1.47", "1.21.11": "2.0.1.9999",
                "26.1.2": "2.1.1", "26.3": "2.1.3"}
    expected = {"shrink": releases[mc]}
    if mc != "1.20.1":
        expected["polylib"] = {"1.21.1": "2100.1.0-build.183", "1.21.11": "2111.1.2",
                               "26.1.2": "2.0.11", "26.3": "2.0.17"}[mc]
        if mc.startswith("1."):
            expected["architectury"] = "13.0.12" if mc == "1.21.1" else "19.0.1"
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
