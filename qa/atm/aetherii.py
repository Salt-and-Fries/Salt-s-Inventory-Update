"""Aether II guidebook and physical blocks on the two published SIU targets."""
from . import pack


BLOCKS = {"aetherii-" + key: "aether_ii:" + key for key in (
    "skyroot_crafting_table", "holystone_furnace", "holystone_smoker", "amber_hourglass",
    "altar", "artisans_bench", "arkenium_forge", "alkahest_purifier",
)}
PROCESSING = {"aetherii-" + key for key in ("holystone_smoker", "amber_hourglass", "altar", "alkahest_purifier")}
CYCLES = {label + "-" + state: BLOCKS[label] for label in PROCESSING
          for state in ("recipes", "placed", "burning", "advanced", "finished")}
FORGE = {"aetherii-forge-tier", "aetherii-forge-upgrade", "aetherii-forge-lock"}
BOOK = {label: "com.aetherteam.aetherii.client.gui.screen.guidebook.Guidebook"
        + ("DiscoveryScreen" if label == "aetherii-discovery" else "EquipmentScreen")
        for label in ("aetherii-guidebook", "aetherii-equip", "aetherii-return", "aetherii-discovery", "aetherii-equipment")}


def stage(mc, game):
    if mc == "1.21.11":
        pin = {"project": 223796, "file": 7927552, "path": "mods/aether_ii-1.21.11-alpha.2.1-neoforge.jar",
               "size": 80481379, "sha512":
               "9b625d6f0657bb331ae51b81c6199449065231c04d58f4a4592f7aa17afb5fa1"
               "fae2eaac6c78efc4992a203ae9ed99c180ff6df014ea8a8dcb40992bee980bbb"}
        pack.download(pin, game)
        return "21.11.42", {"aether_ii": "1.0-alpha.2.1", "nitrogen_internals": "1.2.12",
                            "cumulus_menus": "2.0.11"}, {"source": "curseforge", "files": [pin]}
    if mc != "26.1.2":
        raise ValueError("Unsupported Aether II release " + mc)
    lock = pack.read_lock("atm11")
    pin, = [entry for entry in lock["files"] if entry["project"] == 223796]
    pack.download(pin, game)
    return lock["neoforge"], {"aether_ii": "1.0-alpha.4.2", "nitrogen_internals": "1.3.5",
                              "cumulus_menus": "2.0.15"}, {"source": "atm11", "files": [pin]}
