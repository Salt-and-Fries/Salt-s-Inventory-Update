"""Isolate Ars Magica Legacy, including its Forge-only obelisk and current arcane spell book."""
from . import ae2, ars, pack

MOD = "arsmagicalegacy"
PROFILES = {"1.20.1": "47.4.0", "26.1.2": "atm11"}
PACKAGES = {"1.20.1": "com.github.minecraftschurlimods.", "26.1.2": "at.minecraftschurli.mods."}
BOOK = MOD + ":spell_book"
BAG = MOD + ":rune_bag"
ITEMS = {"magica-runes": BAG, "magica-book": BOOK}
SCREENS = {"magica-rift": "RiftScreen", "magica-table": "inscriptiontable.InscriptionTableScreen", "magica-obelisk": "ObeliskScreen",
           "magica-book": "SpellBookScreen", "magica-arcane": "SpellBookScreen", "magica-runes": "RuneBagScreen"}
FORGE = (350734, 5581795, "arsmagicalegacy-1.20.1-1.5.0.jar", 20759106,
         "db300dcec330705cbba41c5f69cfece56c078270759d4b2cc68b10516158157ca"
         "ecc41668448931d1b49ea0a6e1338c788295d3336bdf8a4b182c037878f01ae")


def items(version):
    return ITEMS if version == "1.20.1" else {**ITEMS, "magica-arcane": MOD + ":arcane_spell_book"}


def blocks(version):
    return {"magica-table": MOD + ":inscription_table",
            **({"magica-obelisk": MOD + ":obelisk"} if version == "1.20.1" else {})}


def screen(version, name):
    return PACKAGES[version] + MOD + ".client.gui." + SCREENS[name]


def stage(version, game):
    runtime = PROFILES[version]
    if version == "1.20.1":
        gecko, = (pin for pin in ae2.FORGE_FILES if pin[0] == 388172)
        patchouli, = (pin for pin in ars.FORGE if pin[0] == 306770)
        pins = [{"project": project, "file": file, "path": "mods/" + name, "size": size, "sha512": digest}
                for project, file, name, size, digest in (FORGE, gecko, patchouli)]
        expected = {MOD: "1.20.1-1.5.0", "geckolib": "4.8.6", "patchouli": "1.20.1-85-FORGE"}
    else:
        lock = pack.read_lock(runtime)
        runtime = lock["neoforge"]
        pins = [pin for pin in lock["files"] if pin["project"] in (350734, 388172, 306770)]
        expected = {MOD: "1.7.1", "geckolib": "5.5.3", "patchouli": "26.1-94"}
    for pin in pins:
        pack.download(pin, game)
    return runtime, expected, {"source": "forge" if version == "1.20.1" else PROFILES[version], "files": pins}


RIFT = {"magica-rift", "magica-rift-loaded"}
TABLE = {"magica-table", "magica-name", "magica-reopened", "magica-self-search", "magica-self-placed",
         "magica-rift-search", "magica-rift-placed"}
FRAMES = TABLE | RIFT | {"inscription-start", "inscription-restored"}
CHECKS = {"magica-table-api-definition", "magica-name-server", "magica-recipe-server", "magica-rift-session",
          "magica-rift-server", "magica-rift-return"}
ITEM_PHASES = ("captured-session", "client-lock", "server-lock", "released", "menu-type", "api-definition",
               "slots", "restored", "server-restored", "session-closed")
