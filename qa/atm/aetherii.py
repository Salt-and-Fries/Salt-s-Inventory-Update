"""Aether II guidebook and physical blocks from the ATM11 release."""
from . import pack


BLOCKS = {"aetherii-" + key: "aether_ii:" + key for key in (
    "skyroot_crafting_table", "holystone_furnace", "holystone_smoker", "amber_hourglass",
    "altar", "artisans_bench", "arkenium_forge", "alkahest_purifier",
)}


def stage(game):
    lock = pack.read_lock("atm11")
    pin, = [entry for entry in lock["files"] if entry["project"] == 223796]
    pack.download(pin, game)
    return lock["neoforge"], {"aether_ii": "1.0-alpha.4.2", "nitrogen_internals": "1.3.5",
                              "cumulus_menus": "2.0.15"}, {"source": "atm11", "files": [pin]}
