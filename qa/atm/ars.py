"""Ars Nouveau, Additions, Elemental, Ocultas and Not Enough Glyphs together."""

from . import ae2, fabric, forge, occnet, pack, relics


PROFILES = {"1.20.1": "47.4.0", "1.21.1": "atm10"}
LECTERN = "ars_nouveau:storage_lectern"
NEXUS = "ars_additions:warp_nexus"
JAR = "ars_nouveau:mob_jar"
JARS = {"ars-jar": ("com.klikli_dev.occultism.client.gui.spirit.SpiritGui", "ars_ocultas:spirit_wrapper", 37),
        "ars-carrier": ("com.mystchonky.arsocultas.{}.SpiritScreenWrapper$1", "ars_ocultas:spirit_transport_wrapper", 51)}
DESTINATIONS = "com.github.jarva.arsadditions.client.gui.WarpNexusScreen"
REPOSITORY = "ars_nouveau:repository"
ALTAR = "ars_ocultas:altar"
SCREENS = {"ars-lectern": ("com.hollingsworth.arsnouveau.client.container.CraftingTerminalScreen", LECTERN),
           "ars-nexus": ("net.minecraft.client.gui.screens.inventory.DispenserScreen", "minecraft:generic_3x3"),
           "ars-repository": ("net.minecraft.client.gui.screens.inventory.ContainerScreen", "minecraft:generic_9x6"),
           "ars-altar": ("com.mystchonky.arsocultas.content.altar.AltarScreen", ALTAR)}
ITEMS = {"ars-curio": "ars_elemental:curio_bag", "ars-caster": "ars_elemental:caster_bag",
         "ars-binder": "not_enough_glyphs:spell_binder"}
GUI = "com.hollingsworth.arsnouveau.client.gui."
PAGES = {"ars-book": GUI + "book.GuiSpellBook", "ars-radial": GUI + "radial_menu.GuiRadialMenu",
         "ars-glyphs": GUI + "book.GlyphUnlockMenu", "ars-guide": GUI + "documentation.IndexScreen"}
HOLDER = "alexthw.ars_elemental.client.CurioHolderScreen"
SCREENS.update({"ars-curio": (HOLDER, "ars_elemental:curio_holder"),
                "ars-caster": (HOLDER, "ars_elemental:caster_holder"),
                "ars-binder": ("alexthw.not_enough_glyphs.common.spellbinder.SpellBinderScreen",
                               "not_enough_glyphs:spell_holder")})
FRAMES = {"ars-lectern", "ars-repository", "ars-nexus", *JARS}
CHECKS = {name + "-" + phase for name in FRAMES for phase in
          ("captured-session", "menu-type", "window-size-positive", "session-closed")}
NETWORK = {"ars-listed", "ars-filter", "ars-withdrawn", "ars-expanded", "ars-remote", "ars-worn", "ars-linked"}
NETWORK.update({"ars-overflow", "ars-seven", "ars-deep", "ars-deep-tooltip", "ars-tail", "ars-reset", "ars-reset-tooltip"})
CHECKS.update("ars-" + action + "-" + movement + "-server"
              for action in ("deep", "reset") for movement in ("debit", "credit"))
CHECKS.add("ars-offset-reset")
FRAMES.add("ars-repository-stored")
CHECKS.update({"ars-repository-saved-server", "ars-repository-returned-server"})
OFFHAND = {"ars-curio-offhand", "ars-caster-offhand"}
FRAMES.update(OFFHAND)
CHECKS.update(label + "-" + phase for label in OFFHAND for phase in ("server", "client", "released"))
FRAMES.update(PAGES)
FRAMES.add("ars-hud")
CHECKS.update(name + "-" + phase for name in PAGES for phase in ("native", "return"))
FRAMES.update(NETWORK)
FRAMES.update(name + "-loaded" for name in JARS)
FRAMES.update({"spirits-filtered", "ars-jei", "ars-filled"})
CHECKS.update({"ars-jei-target", "ars-jei-server", "ars-crafted", "ars-conserved", "ars-jei-closed"})
CHECKS.update(name + "-" + phase for name in JARS for phase in ("server", "invalidated"))
CHECKS.update({"spirits-filter-rule", "spirits-filter-server", "spirits-filter-return",
               "spirits-tag-focus", "spirits-tag-edited"})
FRAMES.update({"ars-installed", "ars-destination"})
CHECKS.update({"ars-nexus-rejected", "ars-nexus-server", "ars-destination-native", "ars-destination-return"})
CHECKS.update({"ars-worn-menu", "ars-worn-locked", "ars-worn-closed"})
CHECKS.update({"ars-linked-active", "ars-linked-range", "ars-linked-restored", "ars-recipe-client", "ars-recipe-server"})
CHECKS.update({"ars-filtered", "ars-index-session", "ars-index-lock", "ars-index-withdrawn", "ars-index-restored"})
CHECKS.update("ars-" + phase + "-authority" for phase in ("taken", "restored", "full", "grid"))
FRAMES.update(ITEMS)
FRAMES.update(label + "-loaded" for label in ITEMS)
CHECKS.update(name + "-" + phase for name in ITEMS for phase in (
    "captured-session", "client-lock", "server-lock", "released", "menu-type", "api-definition",
    "slots", "restored", "server-restored", "session-closed"))


def blocks(version):
    return {**dict.fromkeys(JARS, JAR), "ars-nexus": NEXUS, "ars-lectern": LECTERN, "ars-repository": REPOSITORY,
            **({"ars-altar": ALTAR} if version == "1.21.1" else {})}


FORGE = (
    (401955, 6688854, "ars_nouveau-1.20.1-4.12.7-all.jar", 12430237,
     "f3e3abf260fb3ef4c5b6b7324c055802135f82f4c550986f4e93b1a186c9b495"
     "cd8b6396ed89ab088b95e6176c0b9e290ccc69a528c521cd1bff19935ac36836"),
    (974408, 5834672, "ars_additions-1.20.1-1.6.7.jar", 1287601,
     "6115833533b278ee663c23f2c4be0bdfb59bff4eccc2d1f713464fdc2868b9c6"
     "9e0c4b9e057152b7ea32942ca4351ac5e46cf55282d1caeb3b7cc8196b132317"),
    (561470, 8399870, "ars_elemental-1.20.1-0.6.8.0.jar", 1459126,
     "ee4910ef92dadd735125496c2a70960f90d342718bcd61b4afb185ebb30e2aa0"
     "28c4e2d497c1d23a2999a6d67398600bf45c5070d2520a2fde226797d95c04c1"),
    (907843, 5172064, "ars_ocultas-1.20.1-1.2.2-all.jar", 215015,
     "7930d235da8769d3b0d0f05831bf8febb3be5377637c833d8350c8cef11e1063"
     "83049543b09fa8f41257a45d0f4b84c8d3704978c7d81db3e9e1e4adef802c6d"),
    (306770, 7731017, "Patchouli-1.20.1-85-FORGE.jar", 642732,
     "15aedda4efcc553d5e3c83aa867b62554bc2fab298b43f55ed324e10507a3605"
     "f0ec2c59c01476e6d80b2a49275ef080142e43a6e663f9463b62f520960fc203"),
    (361026, 8194681, "occultism-1.20.1-1.158.0.jar", 3960907,
     "cd67823def83291dd4163a78d0bb97183fbe8e17a8f38077433b7978630160b9"
     "6319e9769b4b9dbce7126da8dc412c7919e3e62f97df5f3f32e6982005560bc9"),
    (538392, 7446143, "modonomicon-1.20.1-forge-1.79.3.jar", 2239688,
     "c316dc1e00943f6916410fe43756d7198f87d699ec5c859f35f4f5b1755d7b62"
     "b1877a36a30be15c09fe9c00173fa1b396ac4124e1d47e3e0088d1838464e03e"),
    (661293, 5654964, "SmartBrainLib-forge-1.20.1-1.15.jar", 362338,
     "d54142e8c8b28fe3ce5399e416df7d4a1fa1d6bb18aff66c6029bc6201dd6402"
     "8539b72d0a42081a7e248b798f64ffac35f79641053249f31c0d4dac1cd28eff"),
)
GLYPHS = {"project_id": "WgAFDDv0", "version_id": "r7CVtgDb", "filename": "not_enough_glyphs-1.20.1-3.2.1.1.jar",
          "sha512": "902c913f42702af13827fd3eceebd6c642ace7a78177316a6bff82d0805072fb"
                    "b0dd637528f1b09d9373006ea1710698e049fcf35d898825eb82f7498a3c1061"}


def stage(version, game):
    if version == "1.21.1":
        runtime, expected, receipt = occnet.stage(version, game)
        expected.update(ars_nouveau="5.14.0", ars_elemental="0.7.12.4", ars_additions="1.21.1-21.4.0",
                        ars_ocultas="2.6.2", not_enough_glyphs="4.6.4")
        lock = pack.read_lock("atm10")
        for project in (401955, 561470, 974408, 907843, 1023517):
            pin, = (pin for pin in lock["files"] if pin["project"] == project)
            pack.download(pin, game)
            receipt["files"].append(pin)
        return runtime, expected, receipt
    gecko, = (pin for pin in ae2.FORGE_FILES if pin[0] == 388172)
    files = [next(pin for pin in relics.FORGE if pin["project"] == 309927)]
    for project, file, name, size, digest in (*FORGE, gecko):
        files.append({"project": project, "file": file, "path": "mods/" + name, "size": size, "sha512": digest})
    for pin in files:
        pack.download(pin, game)
    artifacts = forge.artifacts(game, files)
    for mod in (GLYPHS, forge.JEI):
        path = game / "mods" / mod["filename"]
        fabric.download(mod, path)
        artifacts.append({"coordinate": f"maven.modrinth:{mod['project_id']}:{mod['version_id']}",
                          "filename": path.name, "path": str(path), "sha512": mod["sha512"]})
    expected = dict(jei="15.20.0.127", ars_nouveau="4.12.7", ars_additions="1.20.1-1.6.7", ars_elemental="0.6.8.0",
                    ars_ocultas="1.2.2", not_enough_glyphs="1.20.1-3.2.1.1", patchouli="1.20.1-85-FORGE",
                    occultism="1.158.0", modonomicon="1.79.3", curios="5.14.1+1.20.1",
                    geckolib="4.8.6", smartbrainlib="1.15")
    return PROFILES[version], expected, {"source": "forge", "artifacts": artifacts}


def library(mc, game, *, extra=()):
    """Stage Ars without the full terminal, summoning and storage addon family."""
    classic = mc == "1.20.1"
    if classic:
        runtime = PROFILES[mc]
        gecko, = (pin for pin in ae2.FORGE_FILES if pin[0] == 388172)
        files = [next(pin for pin in relics.FORGE if pin["project"] == 309927)]
        files.extend({"project": project, "file": file, "path": "mods/" + name, "size": size, "sha512": digest}
                     for project, file, name, size, digest in (*FORGE, gecko) if project in (401955, 306770, 388172))
        expected = dict(ars_nouveau="4.12.7", curios="5.14.1+1.20.1", patchouli="1.20.1-85-FORGE",
                        geckolib="4.8.6")
    else:
        lock = pack.read_lock("atm10")
        runtime = lock["neoforge"]
        files = [pin for pin in lock["files"] if pin["project"] in (401955, 388172, 309927, *extra)]
        expected = dict(ars_nouveau="5.14.0", curios="9.6.1+1.21.1", geckolib="4.9.6")
    for pin in files:
        pack.download(pin, game)
    artifacts = forge.artifacts(game, files) if classic else []
    return runtime, expected, {"source": "forge" if classic else "atm10", "files": files, "artifacts": artifacts}
