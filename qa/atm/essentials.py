"""Inventory Essentials on its ATM11 version and the matching NeoForge 1.21.1 release."""
from . import pack


PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
PORT = {"project": 368825, "file": 9035078, "path": "mods/inventoryessentials-neoforge-1.21.1-21.1.20.jar",
        "size": 201140, "sha512": "70687fe3abd640cd6f9145e107b58b1b11a94c2cbb67cd8e5aa9a924b33e9532fe8bd6a47026250d65f379c89202a67eb32ab74105cc717b70871a0481925a9c"}
FRAMES = {"essentials-chest", "essentials-mixed", "essentials-empty", "essentials-full", "essentials-player",
          "essentials-equipped", "essentials-removed"}
CHECKS = {"essentials-chest-captured-session", "essentials-chest-session-closed",
          "essentials-drag-cancelled", "essentials-drag-dedup", "essentials-stale-window",
          "essentials-single-server", "essentials-reverse-server", "essentials-type-server",
          "essentials-each-server", "essentials-all-server", "essentials-restock-server",
          "essentials-dump-server", "essentials-refill-server", "essentials-sort-server",
          "essentials-drag-server", "essentials-full-server", "essentials-player-server",
          "essentials-rejected", "essentials-cursor-server", "essentials-player-drop-server",
          "essentials-storage-drop-server", "essentials-equip-server", "essentials-remove-server"}


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    balm, = [entry for entry in lock["files"] if entry["project"] == 531761]
    if version == "26.1.2":
        release, = [entry for entry in lock["files"] if entry["project"] == 368825]
        expected = {"inventoryessentials": "26.1.2.8", "balm": "26.1.2.16"}
    else:
        release = PORT
        expected = {"inventoryessentials": "21.1.20", "balm": "21.0.68"}
    files = [release, balm]
    for pin in files:
        pack.download(pin, game)
    return lock["neoforge"], expected, {"source": "curseforge-standalone" if release is PORT else "atm11", "files": files}
