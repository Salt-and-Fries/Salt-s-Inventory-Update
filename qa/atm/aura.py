"""Nature's Aura named Ender Crates, portable Ocular and Book of Natural Aura."""

from . import ars, pack

MOD = "naturesaura"
PROFILES = {"1.20.1": "47.4.0", "1.21.1": "atm10"}
CRATE = MOD + ":ender_crate"
EYE = MOD + ":ender_access"
GUIDE = "vazkii.patchouli.client.book.gui.GuiBookLanding"
SCREEN = "de.ellpeck.naturesaura.gui.GuiEnderCrate"
MENUS = {"aura-crate": CRATE, "aura-stock": CRATE, "aura-eye": EYE, "aura-emptied": EYE}
FRAMES = set(MENUS) | {"aura-book", "aura-raised"}
CHECKS = {"aura-crate-captured-session", "aura-crate-menu-type", "aura-stock-server", "aura-crate-session-closed",
          "aura-unpowered", "aura-paid-once",
          "aura-eye-source", "aura-charge", "aura-eye-cache-clear", "aura-raised-cache-clear", "aura-emptied-server", "aura-released", "aura-book-native", "aura-return"}
FORGE = (306626, 4963590, "NaturesAura-39.4.jar", 1435571,
         "db075a28ff6e6c7775f3a9dcc62fb781b699965cdfb2ef9586b19c652df800fe"
         "af4e6e841c1aa574f9d593f402a790018534c220e6564a05dd56716315ae8075")


def stage(version, game):
    source = PROFILES[version]
    if version == "1.20.1":
        patchouli, = (pin for pin in ars.FORGE if pin[0] == 306770)
        files = [{"project": project, "file": file, "path": "mods/" + name, "size": size, "sha512": sha}
                 for project, file, name, size, sha in (FORGE, patchouli)]
        expected = {MOD: "39.4", "patchouli": "1.20.1-85-FORGE"}
        runtime = source
    else:
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        files = [pin for pin in lock["files"] if pin["project"] in (306626, 306770)]
        expected = {MOD: "41.10", "patchouli": "1.21.1-93-NEOFORGE"}
    for pin in files:
        pack.download(pin, game)
    return runtime, expected, {"source": "forge" if version == "1.20.1" else source, "files": files}
