"""Entangled's binder, selected-block tooltip and remote redstone output."""
from . import catalogfiles, corelib, fabric

PROFILES = corelib.PROFILES
FRAMES = {"binder-empty", "binder-selected", "binder-target", "binder-connected",
          "binder-cleared", "binder-tooltip-reset", "binder-disconnected"}
CHECKS = FRAMES | {"binder-prepare", "binder-synced", "binder-output", "binder-retained",
                   "binder-empty-hand", "binder-off", "binder-finish"}


def inputs(mc, loader):
    pins = [pin for pin in corelib.PINS[mc][loader]
            if pin["filename"].startswith(("supermartijn642corelib-", "supermartijn642configlib-"))]
    return pins + catalogfiles.inputs(mc, loader, {"entangled": "entangled"}, {})


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    pins = inputs(mc, loader)
    expected = {pin["filename"].split("-")[0]: pin["filename"].split("-")[1] for pin in pins}
    if mc == "26.2":
        # The Config Lib filename omits the '+' present in its NeoForge version.
        expected["supermartijn642configlib"] = "1.1.8+a"
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(p, game) for p in pins]}
