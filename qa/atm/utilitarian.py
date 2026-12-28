"""Shared redstone tab and TPS meter on all versions, overflow HUD on 26.1.2."""
from . import catalogfiles, catalogitems, fabric

PROFILES = {"1.20.1": "1.20.1-0.9.1", "1.21.1": "1.21.1-0.20.0", "26.1.2": "26.1.2-0.24.1"}
FRAMES, CHECKS = catalogitems.transfers(("utilitarian",))
VIEWS = {"utilitarian-inventory": "net.minecraft.client.gui.screens.inventory.InventoryScreen"}
OVERFLOW = {"utilitarian-boosted": "", "utilitarian-list": "", "utilitarian-recovered": ""}


def screens(mc):
    return VIEWS | OVERFLOW if mc == "26.1.2" else VIEWS


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    pin, = catalogfiles.inputs(mc, loader, {"utilitarian": "utilitarian"}, {}, ("Native",))
    return catalogfiles.runtime(mc, loader), {"utilitarian": PROFILES[mc]}, {"artifacts": [fabric.artifact(pin, game)]}
