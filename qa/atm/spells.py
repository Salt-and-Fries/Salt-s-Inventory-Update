"""Iron's Spells 'n Spellbooks, with the exact ATM10 files and the matching Forge port."""

from . import ae2, artifice, pack, relics


PROFILES = {"1.20.1": "47.4.0", "1.21.1": "atm10"}
MOD = "irons_spellbooks"
PACKAGE = "io.redspace.ironsspellbooks.gui."
BLOCKS = {"spells-anvil": MOD + ":arcane_anvil", "spells-inscription": MOD + ":inscription_table",
          "spells-forge": MOD + ":scroll_forge"}
SCREENS = {"spells-anvil": "ArcaneAnvilScreen", "spells-inscription": "InscriptionTableScreen",
           "spells-forge": "ScrollForgeScreen"}
FORGE_PAGES = {"spells-forge-next", "spells-forge-end", "spells-forge-top"}
STATIONS = set(BLOCKS) | FORGE_PAGES | {name + "-" + phase for name in BLOCKS for phase in ("preview", "crafted")}
RESEARCH = PACKAGE + "EldritchResearchScreen"
FRAMES = STATIONS | {"spells-research"}
CHECKS = {name + "-" + phase for name in BLOCKS for phase in
          ("captured-session", "api-definition", "menu-type", "window-size-positive", "session-closed", "balance")}
CHECKS.update({"spells-inscription-released", "spells-research-native", "spells-research-return",
               "spells-forge-handoff-safe", "spells-forge-peer", "spells-forge-wheel", "spells-forge-card-server"})
SPELLS = (855414, 10427296, "irons_spellbooks-1.20.1-3.16.5.jar", 15771537,
          "a260abb03f4730d0f0ff87ea7469fc102679e2e2a1fb2df4799e8422352a6431"
          "084305821008559b285f843b53ad03b0e9acb99707f7148bd6f904ff0b61d2fc")
ANIMATOR = (658587, 4587214, "player-animation-lib-forge-1.0.2-rc1+1.20.jar", 181437,
            "cb9f6a3aaa943823a85fdd716ddb3c7623af2b3520926c3a98d170c52d319088"
            "94808fb61c52bea39bae622dbab59d50b4bad56f7ca0533a9c3350d412c33729")


def stage(version, game):
    runtime = PROFILES[version]
    expected = {MOD: version + "-3.16.5", "irons_lib": version + "-2.5.0"}
    if runtime == "atm10":
        lock = pack.read_lock(runtime)
        runtime = lock["neoforge"]
        files = [next(pin for pin in lock["files"] if pin["project"] == project)
                 for project in (855414, 1492763, 388172, 309927, 658587)]
        expected.update(curios="9.6.1+1.21.1", geckolib="4.9.6", playeranimator="2.0.4+1.21.1")
    else:
        gecko, = (pin for pin in ae2.FORGE_FILES if pin[0] == 388172)
        files = [next(pin for pin in relics.FORGE if pin["project"] == 309927)]
        for project, file, name, size, digest in (SPELLS, ANIMATOR, artifice.IRON_LIB, gecko):
            files.append({"project": project, "file": file, "path": "mods/" + name,
                          "size": size, "sha512": digest})
        expected.update(curios="5.14.1+1.20.1", geckolib="4.8.6", playeranimator="1.0.2-rc1+1.20")
    for pin in files:
        pack.download(pin, game)
    return runtime, expected, {"source": "atm10" if version == "1.21.1" else None, "files": files}
