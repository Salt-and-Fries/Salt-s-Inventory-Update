"""Generator Galore creates screen types from its generator JSON definitions."""
from . import pack

MOD = "generatorgalore"
PREFIX = "cy.jdkdigital.generatorgalore.common.container."
GENERATOR = PREFIX + "GeneratorScreen"
PROFILES = {"1.20.1": "1.20.1-1.2.5", "1.21.1": "1.21.1-1.7.0", "26.1.2": "26.1.2-1.8.0"}
KINDS = ("copper", "iron", "gold", "diamond", "emerald", "obsidian", "netherite", "culinary",
         "enchantment", "ender", "halitosis", "honey", "magmatic", "netherstar", "potion")
FRAMES = {"gg-" + kind for kind in KINDS} | {"gg-burning", "gg-lava", "gg-charging"}
CHECKS = {"gg-" + kind + "-route" for kind in KINDS} | {"gg-coal-server", "gg-coal-accepted", "gg-terminal",
                                                  "gg-lava-route", "gg-lava-server",
                                                  "gg-empty-battery", "gg-charged-server"}


def routes(version):
    entries = {}
    for kind in KINDS:
        source = MOD + ":" + kind + "_generator"
        # The three starter generators in 1.2.5 have no battery slot.
        single = version == "1.20.1" and kind in ("copper", "iron", "gold")
        entries["gg-" + kind] = source, source, 37 if single else 38
    if version != "1.20.1":
        for kind, tier in (("iron", "8x"), ("magmatic", "64x")):
            source = MOD + ":" + kind + "_generator"
            entries["gg-" + kind + "-" + tier] = source + "_" + tier, source, 38
    return entries


def stage(version, game):
    if version == "1.20.1":
        source, loader = "forge", "47.4.0"
        pin = {"project": 691049, "file": 7187726, "path": "mods/generatorgalore-1.20.1-1.2.5.jar",
               "size": 271192, "sha512": "3f70ce5cbf067dfce718f49a0cb6e411faa24e4c9016986d1732781e097d81ee"
               "05e4a27d4b860ad3e327f3a3ca84a027cfbc4638802b46c09fa84c5e32dc8d70"}
    else:
        source = "atm10" if version == "1.21.1" else "atm11"
        lock = pack.read_lock(source)
        loader = lock["neoforge"]
        pin = next(f for f in lock["files"] if f["project"] == 691049)
    pack.download(pin, game)
    return loader, {MOD: PROFILES[version]}, {"source": source, "files": [pin]}
