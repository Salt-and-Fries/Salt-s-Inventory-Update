"""Restrictions creative ownership and Glass Boots, CTM client configuration on the same loader."""
from . import catalogfiles, catalogitems, fabric

PROFILES = ("1.20.1", "1.21.1")
FRAMES, CHECKS = catalogitems.transfers(("restrictions",))
CHECKS.update({"glass-stow", "ctm-return", "glass-release"})


def screens(mc):
    inventory = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
    views = {"glass-short": inventory, "glass-shift": inventory}
    if mc == "1.21.1":
        views["ctm-options"] = views["ctm-changed"] = "net.neoforged.neoforge.client.gui.ConfigurationScreen$ConfigurationSectionScreen"
    return views


def stage(mc, game):
    classic = mc == "1.20.1"
    loader = "forge" if classic else "neoforge"
    pins = catalogfiles.inputs(mc, loader, {"ctm": "ctm", "restrictions": "restrictions",
                                            "mcjtylib": "mcjtylib"}, {}, ("Native", "Shared"))
    expected = {"ctm": "1.20.1-1.1.10" if classic else "1.21-1.2.1+3",
                "restrictions": "1.20-6.0.3" if classic else "1.21-7.0.3",
                "mcjtylib": "1.20-8.0.12" if classic else "1.21-9.0.23"}
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in pins]}
