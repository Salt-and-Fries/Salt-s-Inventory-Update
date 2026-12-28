"""Use a real Ars Nouveau guide in the Akashic Tome's attachment recipe and selector."""
from . import ars, catalogfiles, fabric

PROFILES = tuple(ars.PROFILES)
SELECTOR = "vazkii.akashictome.client.TomeScreen"
FRAMES = {"tome-preview", "tome-bound", "tome-hover", "tome-morphed", "tome-reading", "tome-reopened"}
CHECKS = FRAMES | {"tome-take", "tome-selected", "tome-morphed-server", "tome-revert", "tome-return",
                   "tome-server", "tome-cancel", "tome-bound-server", "tome-reselected", "tome-restored"}


def screens(mc):
    return {"tome-preview": "net.minecraft.client.gui.screens.inventory.InventoryScreen",
            "tome-bound": "net.minecraft.client.gui.screens.inventory.InventoryScreen",
            "tome-hover": SELECTOR, "tome-reopened": SELECTOR, "tome-morphed": "",
            "tome-reading": "vazkii.patchouli.client.book.gui.GuiBookLanding" if mc == "1.20.1"
            else ars.PAGES["ars-guide"]}


def stage(mc, game):
    classic = mc == "1.20.1"
    runtime, expected, receipt = ars.library(mc, game)
    expected["akashictome"] = "1.7-27" if classic else "1.8-30"
    loader = "forge" if classic else "neoforge"
    tome, = catalogfiles.inputs(mc, loader, {"akashic-tome": "akashictome"}, {}, ("Native",))
    receipt["artifacts"].append(fabric.artifact(tome, game))
    return runtime, expected, receipt
