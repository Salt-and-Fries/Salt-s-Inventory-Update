"""Inventory Essentials input and authority checks with the publisher's Balm runtime."""
import json
from pathlib import Path
from . import kitchen, pack, refoxed


PROFILES = kitchen.PROFILES
PACKS = {"26.1.2": ("atm11", "26.1.2.8", "26.1.2.16")}
PORT = {"project": 368825, "file": 9035078, "path": "mods/inventoryessentials-neoforge-1.21.1-21.1.20.jar",
        "size": 201140, "sha512": "70687fe3abd640cd6f9145e107b58b1b11a94c2cbb67cd8e5aa9a924b33e9532fe8bd6a47026250d65f379c89202a67eb32ab74105cc717b70871a0481925a9c"}
FRAMES = {"essentials-chest", "essentials-mixed", "essentials-empty", "essentials-full", "essentials-player",
          "essentials-equipped", "essentials-removed"}
CHECKS = {"essentials-chest-captured-session", "essentials-chest-session-closed",
          "essentials-drag-cancelled", "essentials-drag-dedup", "essentials-stale-window",
          "essentials-single-server", "essentials-reverse-server", "essentials-type-server",
          "essentials-each-server", "essentials-all-server", "essentials-sort-server",
          "essentials-drag-server", "essentials-full-server", "essentials-player-server",
          "essentials-rejected", "essentials-cursor-server", "essentials-player-drop-server",
          "essentials-storage-drop-server", "essentials-equip-server", "essentials-remove-server"}


def extra_checks(version, loader):
    if version == "1.20.1":
        return {"essentials-legacy-operations-rejected"}
    checks = {"essentials-restock-server", "essentials-dump-server", "essentials-refill-server"}
    if version == "1.21.1":
        checks.update({"essentials-favorite-transfer-server", "essentials-favorite-retained"})
    if version == "1.21.1" and loader == "neoforge":
        checks.update({"essentials-drop-priority", "essentials-bulk-server"})
    if version != "1.21.1":
        checks.update({"essentials-bundle-server", "essentials-vanilla-wheel-server", "essentials-vanilla-wheel-restored"})
    if version == "26.1.2" and loader == "neoforge":
        checks.update({"essentials-tool-desktop-server", "essentials-tool-world-server"})
    return checks


def pins(mc, loader):
    controls = json.loads(Path(__file__).with_suffix(".json").read_bytes())[mc][loader]
    return [controls, kitchen.balm(mc, loader)]


def stage(version, game):
    if version != "1.21.1":
        return kitchen.stage_pair(version, game, "inventoryessentials", PACKS, pins)
    # ATM10 supplies Balm but does not bundle Inventory Essentials.
    lock = pack.read_lock("atm10")
    balm, = [entry for entry in lock["files"] if entry["project"] == 531761]
    expected = {"inventoryessentials": "21.1.20", "balm": "21.0.68"}
    files = [PORT, balm]
    for pin in files:
        pack.download(pin, game)
    # ReFoxed delegates its bulk drop to Inventory Essentials when both are loaded.
    runtime, modules, sorter = refoxed.stage(version, game)
    if runtime != lock["neoforge"]:
        raise ValueError("Inventory Essentials and ReFoxed require different test runtimes")
    expected.update(modules)
    return runtime, expected, {"source": "curseforge-standalone", "files": files + sorter["files"], "refoxed": sorter}
