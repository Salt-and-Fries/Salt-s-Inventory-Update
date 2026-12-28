"""Croptopia's own guide and Almond Brittle recipe under default Patchouli settings."""
from . import catalogfiles, fabric, pack, patchouli

PROFILES = tuple(patchouli.PINS)
SCREENS = {
    "crop-guide-book": ("vazkii.patchouli.client.book.gui.GuiBookLanding", "croptopia:guide", "", 0),
    "crop-guide-tooltip": ("net.minecraft.client.gui.screens.inventory.InventoryScreen", "", "minecraft:inventory", 46),
    "crop-guide-entry": ("vazkii.patchouli.client.book.gui.GuiBookEntry", "croptopia:almond_brittle", "", 0),
}
FRAMES = set(SCREENS)
CHECKS = {"crop-guide-default", "crop-guide-entry-id", "crop-guide-return", "crop-guide-server"}


def food(mc, loader):
    projects = {"croptopia": "croptopia", "epherolib": "epherolib"}
    return catalogfiles.inputs(mc, loader, projects, {}, ("Native", "Shared"))


class NoReader:
    PROFILES = ("26.2", "26.3")
    FRAMES = {"crop-reader"}
    CHECKS = {"crop-reader", "crop-reader-use", "crop-reader-server"}

    @staticmethod
    def stage(mc, game):
        files = food(mc, "neoforge")
        expected = {"croptopia": "4.3.3" if mc == "26.3" else "4.3.2", "epherolib": "1.3.0"}
        return catalogfiles.runtime(mc, "neoforge"), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}


def inputs(mc, loader):
    files = food(mc, loader)
    if loader == "neoforge":
        book, = (pin for pin in pack.read_lock(patchouli.PACKS[mc][0])["files"] if pin["project"] == 306770)
        files.append(dict(project_id=str(book["project"]), version_id=str(book["file"]), mod="patchouli",
                          filename=book["path"].split("/")[1], size=book["size"], curseforge=True, sha512=book["sha512"]))
    else:
        files.append(dict(patchouli.PINS[mc][loader], mod="patchouli"))
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    if loader == "forge":
        expected = {"epherolib": "0.1.2", "croptopia": "0.0NONE", "patchouli": "1.20.1-85-FORGE"}
    else:
        expected = {"croptopia": "4.2.4" if mc == "1.21.1" else "4.4.0",
                    "epherolib": "1.2.0" if mc == "1.21.1" else "1.3.0", "patchouli": patchouli.PACKS[mc][1]}
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
