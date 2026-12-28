"""Use a real Ars Nouveau guide in the Akashic Tome's attachment recipe and selector."""
from . import ae2, ars, catalogfiles, fabric, forge, pack, relics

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
    if classic:
        runtime = ars.PROFILES[mc]
        gecko, = (pin for pin in ae2.FORGE_FILES if pin[0] == 388172)
        files = [next(pin for pin in relics.FORGE if pin["project"] == 309927)]
        files.extend({"project": project, "file": file, "path": "mods/" + name, "size": size, "sha512": digest}
                     for project, file, name, size, digest in (*ars.FORGE, gecko) if project in (401955, 306770, 388172))
        expected = dict(ars_nouveau="4.12.7", curios="5.14.1+1.20.1", patchouli="1.20.1-85-FORGE",
                        geckolib="4.8.6", akashictome="1.7-27")
    else:
        lock = pack.read_lock("atm10")
        runtime = lock["neoforge"]
        files = [pin for pin in lock["files"] if pin["project"] in (401955, 388172, 309927)]
        expected = dict(ars_nouveau="5.14.0", curios="9.6.1+1.21.1", geckolib="4.9.6", akashictome="1.8-30")
    for pin in files:
        pack.download(pin, game)
    loader = "forge" if classic else "neoforge"
    tome, = catalogfiles.inputs(mc, loader, {"akashic-tome": "akashictome"}, {}, ("Native",))
    artifacts = forge.artifacts(game, files) if classic else []
    artifacts.append(fabric.artifact(tome, game))
    return runtime, expected, {"source": "forge" if classic else "atm10", "files": files, "artifacts": artifacts}
