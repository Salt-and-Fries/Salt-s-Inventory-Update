"""ATM10 ships one CC: Tweaked build in the manifest and one in overrides."""
from zipfile import ZipFile

from . import pack


BLOCKS = {
    "cc-printer": "computercraft:printer",
    "cc-disk": "computercraft:disk_drive",
    "cc-computer": "computercraft:computer_normal",
    "cc-turtle": "computercraft:turtle_advanced",
}
CHECKS = {"cc-printer-paper", "cc-printer-ink", "cc-printer-reject-output", "cc-disk-media",
          "cc-printer-restored", "cc-disk-restored", "cc-computer-echo", "cc-turtle-echo",
          "cc-turtle-storage", "cc-computer-return", "cc-turtle-return"}


def stage(game):
    lock = pack.read_lock("atm10")
    original, = (f for f in lock["files"] if f["project"] == 282001)
    pack.download(original, game)
    export = lock["export"]
    override = "mods/cc-tweaked-1.21.1-forge-1.120.2.jar"
    pack.download(export, game.parent)
    with ZipFile(game.parent / export["path"]) as archive:
        with (game / override).open("xb") as out:
            out.write(archive.read("overrides/" + override))
    return lock["neoforge"], {"computercraft": lock["expectedModules"]["computercraft"]}, {
        "manifest": original, "export": export, "override": override,
    }
