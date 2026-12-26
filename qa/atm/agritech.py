"""AgriTech Evolved machines. The 26.1.2 release is taken from the pack lock."""
from . import pack

PROJECT = 1287394
MOD = "agritechevolved"
ROOT = "com.misterd.agritechevolved.gui.custom."
RUNTIME = {"1.20.1": "47.4.0", "1.21.1": "21.1.268", "26.1.2": "26.1.2.130",
           "26.2": "26.2.0.95", "26.3": "26.3.0.119"}
PROFILES = tuple(RUNTIME)
VERSIONS = {"1.20.1": "1.1.0.9+forge-mc1.20.1", "1.21.1": "1.1.0.9+mc-1.21.1",
            "26.1.2": "2.2.0.9+neoforge-mc26.1.2", "26.2": "3.1.0.9+neoforge-mc26.2",
            "26.3": "4.0.0.5+neoforge-mc26.3"}
PINS = {
    "1.20.1": (10132868, 1049339, "43da806e78a7e6283cad92d8f66b1babbb2b3e389e13351336a0de7c3a463fbd"
                                 "97dde0ac77feddd89308f8841fc5f2238ea9a5e0319e05a6be7aced3e28c6889"),
    "1.21.1": (10132872, 1043470, "47925ac6b977c27350759e32035cedce5c7ef04facd09c593029f803ee96e328"
                                 "2fe52dbf5259110366d0d132765053d11cb38537bc3aab76e39e60b51e6503e4"),
    "26.2": (10132891, 1114673, "dac80234c5ca1f053755ff4df96b9c3a1257c33d822d470021b292708a35e798"
                               "17afafc15374099ccd5f41ae171738b2f17d7952eb39a50b8046c2fcc56590f6"),
    "26.3": (10132897, 1128817, "09a31d37f7875dbd84045e89d0290fcbd9d335aa57d5aba8eb52c27610d04dde"
                               "b19bf2b0e2ac335eea7ab860bdf24256ed037f82e0c86648c8a390ccdd492583"),
}
MACHINES = {
    "basic_planter": "planter_block",
    "advanced_planter": "advanced_planter_block",
    "composter": "composter",
    "biomass_burner": "burner",
    "capacitor_tier1": "capacitor",
    "capacitor_tier2": "capacitor",
    "capacitor_tier3": "capacitor",
    "silo": "silo",
    "fertilizer_spreader": "fertilizer_spreader",
}
BLOCKS = {"ate-" + name: MOD + ":" + name for name in MACHINES}
ACTIVE = {label + "-active": label for label in BLOCKS}
CYCLES = ("ate-basic_planter", "ate-advanced_planter", "ate-composter", "ate-silo", "ate-fertilizer_spreader")
HARVESTS = tuple(name for name in CYCLES if name != "ate-fertilizer_spreader")
JEI = ("1.21.1", "26.1.2")
RECIPES = tuple(name + "-jei" for name in ("ate-basic_planter", "ate-advanced_planter", "ate-composter"))
FRAMES = {**ACTIVE, **{name + suffix: name for name in CYCLES for suffix in ("-running", "-finished")},
          **{name + "-collected": name for name in HARVESTS}, "ate-silo-reopened": "ate-silo"}


def menu(block):
    return MOD + ":" + MACHINES[block.split(":")[1]] + "_menu"


def screen(block):
    machine = block.split(":")[1].split("_tier")[0]
    return ROOT + machine.title().replace("_", "") + "Screen"


def stage(version, game):
    release = VERSIONS[version]
    if version == "26.1.2":
        pin = next(entry for entry in pack.read_lock("atm11")["files"] if entry["project"] == PROJECT)
    else:
        number, size, digest = PINS[version]
        pin = {"project": PROJECT, "file": number, "path": f"mods/{MOD}-{release.replace('+', '-')}.jar",
               "size": size, "sha512": digest}
    pack.download(pin, game)
    return RUNTIME[version], {MOD: release}, {"files": [pin]}
