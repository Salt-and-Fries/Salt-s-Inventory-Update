"""Apotheosis 7 with bundled enchanting, and the two pack pairs with Apothic Enchanting."""
from . import attributes, forge, pack, patchouli

PROFILES = {"1.20.1": None, "1.21.1": ("8.9.0", "1.6.4"), "26.1.2": ("9.1.0", "2.1.0")}
FORGE = [
    {"project": 313970, "file": 6461960, "path": "mods/Apotheosis-1.20.1-7.4.8.jar", "size": 2803994,
     "sha512": "40709a506f96e407d0d34f07e38916bd7238b2b56d54e806063fcc99ccc9fd97"
               "d8913afa57c5edfe58f71e2ea5f67c07510a8b5130cb8d9e16e7142b18e4a96c"},
    {"project": 898963, "file": 5634071, "path": "mods/ApothicAttributes-1.20.1-1.3.7.jar", "size": 227511,
     "sha512": "d0b7a9dac9e0d34cdec49afd9a3c9f5382dcfac69b18a7c7a600d4537cf26533"
               "68a00333389c8e7c9fdacf952e0e4f921464309e257a3dd992f1ba26f4ce6836"},
    forge.PLACEBO,
]
FRAMES = set()
CHECKS = set()


def transaction_frames(label):
    if label.endswith("library"):
        return [label + "-" + state for state in ("deposit", "empty", "match", "level-1", "level-2")]
    if label in ("apoth-vanilla", "apoth-table", "apoth-raven"):
        return [label + "-fuel", label + "-paid"]
    return []


def routes(version):
    classic = version == "1.20.1"
    adventure = "dev.shadowsoffire.apotheosis." + ("adventure." if classic else "")
    ench = "dev.shadowsoffire." + ("apotheosis.ench." if classic else "apothic_enchanting.")
    namespace = "apotheosis:" if classic else "apothic_enchanting:"
    definitions = {}

    def add(name, block, menu, slots, screen):
        definitions["apoth-" + name] = (block, menu, slots + 36, screen)

    for block, menu, count, screen in (
            ("salvaging_table", "salvage", 18, "affix.salvaging.SalvagingScreen"),
            ("gem_cutting_table", "gem_cutting", 4, "socket.gem.cutting.GemCuttingScreen"),
            ("simple_reforging_table", "reforging", 6, "affix.reforging.ReforgingScreen"),
            ("reforging_table", "reforging", 6, "affix.reforging.ReforgingScreen"),
            ("augmenting_table", "augmenting", 2, "affix.augmenting.AugmentingScreen")):
        add(block, "apotheosis:" + block, "apotheosis:" + menu, count, adventure + screen)
    for block in ("library", "ender_library"):
        add(block, namespace + block, namespace + "library", 3, ench + "library.EnchLibraryScreen")
    table = ench + ("table.ApothEnchantScreen" if classic else "table.ApothEnchantmentScreen")
    add("vanilla", "minecraft:enchanting_table", namespace + "enchanting_table", 2, table)
    if classic:
        add("fletching", "minecraft:fletching_table", "apotheosis:fletching", 4,
            "dev.shadowsoffire.apotheosis.village.fletching.FletchingScreen")
    else:
        for block in ("gem_case", "ender_gem_case"):
            add(block, "apotheosis:" + block, "apotheosis:gem_case", 14, adventure + "socket.gem.storage.GemCaseScreen")
        add("table", namespace + "apothic_enchanting_table", namespace + "enchanting_table", 2, table)
        add("raven", namespace + "raven_enchanting_table", namespace + "raven_enchanting_table", 2,
            ench + "table.RavenEnchantmentScreen")
    return definitions


def stage(version, game):
    if version == "1.20.1":
        for pin in FORGE:
            pack.download(pin, game)
        return "47.4.0", {"placebo": "8.6.3", "attributeslib": "1.3.7", "apotheosis": "7.4.8"}, {
            "source": None, "files": FORGE}
    runtime, expected, receipt = attributes.stage(version, game)
    files = pack.read_lock(receipt["source"])["files"]
    # The publisher ships a Chronicle recipe referencing Patchouli's item and component.
    for project, mod, release in zip((313970, 1063926, 306770), ("apotheosis", "apothic_enchanting", "patchouli"),
                                     (*PROFILES[version], patchouli.PROFILES[version][1])):
        pin, = [entry for entry in files if entry["project"] == project]
        pack.download(pin, game)
        receipt["files"].append(pin)
        expected[mod] = release
    return runtime, expected, receipt
