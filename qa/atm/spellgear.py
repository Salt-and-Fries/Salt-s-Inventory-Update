"""Equipping the two ATM gear addons and telling identically named Creative books apart."""
from . import ars, catalogfiles, catalogitems, fabric, forge, pack, spells

PROFILES = tuple(ars.PROFILES)
FRAMES, CHECKS = catalogitems.transfers(("mage-hat", "arcanist-boots", "mage-volume"))
BOOK_FRAMES, BOOK_CHECKS = catalogitems.transfers(("arcanist-volume",))
VIEWS = {"wardrobe-" + phase: "net.minecraft.client.gui.screens.inventory.InventoryScreen"
         for phase in ("hat", "boots", "wizard", "worn", "returned")}
BOOKS = {"wardrobe-arcanist": VIEWS["wardrobe-wizard"], "wardrobe-book": ars.PAGES["ars-book"],
         "wardrobe-radial": ars.PAGES["ars-radial"]}
CHECKS.update(VIEWS)
CHECKS.update(("wardrobe-worn-server", "wardrobe-returned-server", "wardrobe-closed"))


def stage(mc, game):
    runtime, expected, receipt = spells.stage(mc, game)
    legacy = mc == "1.20.1"
    if legacy:
        files = [{"project": project, "file": file, "path": "mods/" + name, "size": size, "sha512": digest}
                 for project, file, name, size, digest in ars.FORGE if project in (401955, 306770)]
        expected["patchouli"] = "1.20.1-85-FORGE"
    else:
        # NeoForge treats Arcanist Gear's legacy mandatory=false declaration as required.
        files = [entry for entry in pack.read_lock("atm10")["files"] if entry["project"] in (401955, 306770)]
        expected["patchouli"] = "1.21.1-93-NEOFORGE"
    for pin in files:
        pack.download(pin, game)
    receipt["files"].extend(files)
    expected["ars_nouveau"] = "4.12.7" if legacy else "5.14.0"
    expected["allthewizardgear"] = "1.20.1-1.1.12" if legacy else "1.21.1-1.2.0"
    expected["allthearcanistgear"] = "1.20.1-20.0.0" if legacy else "1.21.1-21.3.2"
    pins = catalogfiles.inputs(mc, "forge" if legacy else "neoforge",
                              {"all-the-arcanist-gear": "allthearcanistgear",
                               "all-the-wizard-gear": "allthewizardgear"}, {})
    receipt["artifacts"] = forge.artifacts(game, receipt["files"]) if legacy else []
    receipt["artifacts"].extend(fabric.artifact(pin, game) for pin in pins)
    return runtime, expected, receipt
