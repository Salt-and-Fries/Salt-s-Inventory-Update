"""Exact pack builds of Occultism and matching releases for other SIU targets."""
import json
from pathlib import Path

from . import pack

IN_PACK = {"1.21.1": "atm10", "26.1.2": "atm11"}
EXTRA = {"1.20.1": "47.4.0", "26.2": "26.2.0.95", "26.3": "26.3.0.119"}
PROFILES = (*IN_PACK, *EXTRA)
BLOCKS = {"occult-miner": "occultism:dimensional_mineshaft", "occult-battle": "occultism:dimensional_battlefield",
          "occult-anvil": "occultism:iesnium_anvil", "occult-grind": "occultism:spirit_grindstone"}
MENUS = {"occult-miner": ("occultism:otherworld_miner", 46), "occult-battle": ("occultism:otherworld_butcher", 64),
         "occult-anvil": ("minecraft:anvil", 39), "occult-grind": ("minecraft:grindstone", 39)}
SCREENS = {"occult-miner": "com.klikli_dev.occultism.client.gui.DimensionalMineshaftScreen",
           "occult-battle": "com.klikli_dev.occultism.client.gui.DimensionalBattlefieldScreen",
           "occult-anvil": "net.minecraft.client.gui.screens.inventory.AnvilScreen",
           "occult-grind": "net.minecraft.client.gui.screens.inventory.GrindstoneScreen"}
FRAMES = CHECKS = ()


def blocks(version):
    if version == "1.20.1":
        return {"occult-miner": BLOCKS["occult-miner"]}
    return BLOCKS


def coverage(version):
    names = blocks(version)
    frames = set(names) | {name + "-loaded" for name in names}
    checks = {name + "-" + action for name in names for action in
              ("captured-session", "route", "result", "authority", "session-closed")}
    return frames, checks


def stage(version, game):
    if version in EXTRA:
        pins = json.loads(Path(__file__).with_suffix(".json").read_bytes())[version]
        for entry in pins["files"]:
            pack.download(entry, game)
        return EXTRA[version], pins["mods"], {"files": pins["files"]}
    lock = pack.read_lock(IN_PACK[version])
    classic = version == "1.21.1"
    expected = ({"occultism": "1.228.0", "geckolib": "4.9.6", "curios": "9.6.1+1.21.1",
                 "modonomicon": "1.123.4", "smartbrainlib": "1.16.11"} if classic else
                {"occultism": "1.268.1", "geckolib": "5.5.3", "curios": "15.0.1+26.1.2",
                 "modonomicon": "2.26.0", "codedefinedgui": "1.13.0", "magicparticleslib": "1.4.0"})
    projects = [309927, 361026, 388172, 538392]
    if classic:
        projects.append(661293)
    else:
        # Occultism 1.268.1 loads its JEI plugin on client logout, including world creation.
        projects.extend((238222, 1689768))
        expected.update(jei="29.54.0.123", mezz_config="0.7.6")
    files = []
    for project in projects:
        pin, = [entry for entry in lock["files"] if entry["project"] == project]
        pack.download(pin, game)
        files.append(pin)
    return lock["neoforge"], expected, {"source": IN_PACK[version], "files": files}
