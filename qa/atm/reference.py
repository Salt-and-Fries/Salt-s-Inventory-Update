"""Capture native menus without SIU in an isolated hosted client."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import struct
import shutil
import subprocess
import sys

from . import createfly, fabric

from . import ae2, aearcane, aeflux, dank, drawers, industrial, aekeys, aeemc, aenet, aetherii, cc, client, craftingtweaks, enderio, energized, forge, mekanism, villagers, mystical, quarry, farming, kitchen, pocket, neural, overlays, refined, sections, categories, stick_links, sticks, tanks


PROFILES = tuple(profile for profile in client.PROFILES if profile.startswith(("atm", "decor-", "biblio-", "biblionext-", "biblioforms-", "bibliowood-", "tweaks-", "mekanism-", "mekjei-", "mekdevices-", "refined-", "rsclassic-", "rsroutes-", "rsaddons-", "pocket-", "villagers-", "mystical-", "gadgets-", "laserio-", "dire-", "classicpipes-", "labels-", "logistics-", "pnc-", "pnctools-", "pncwork-", "silent-", "productive-", "modbees-", "modbeesplain-", "mgu-", "theurgy-", "forcecraft-", "security-", "keypads-", "sushi-", "agritech-", "equipment-", "quarry-", "farming-", "cookbook-", "kitchen-", "neural-", "rsgear-", "rstypes-", "rstiers-", "powah-", "tanks-", "aeaddons-", "aearmor-", "aeflow-", "aetree-", "aerequests-", "aeemc-", "aeworn-", "aenet-", "steps-", "dank-", "drawers-", "industrial-", "dyson-", "infinity-", "aeflux-", "enderdrives-", "aekeys-", "aearcane-", aearcane.AUDIT_PROFILE, "cc-", "ccnext-", "evil-", "fieldnet-", "fieldchem-", "colony-", "engineering-", "iefactory-", "iejobs-", "railcraft-", "railvoid-", "railedit-", "railfleet-", "railworks-", "steves-", "oritech-", "oriparts-", "circuitry-", "automation-", "factory-", "idnet-", "idnetlibs-", "theurgygui-", "dynamics-", "modular-", "aether-", "aetherii-", "enderio-", "endfilter-", "energized-", "overlays-", "transmog-", "relics-", "relicgear-", "relicpack-", "scans-", "lights-", "witchery-", "lootr-", "fastbench-", "darkmode-", "stations-", "jade-", "tooltips-", "patchouli-", "modonomicon-", "derivatives-", "packdata-", "sections-", "categories-", "starlight-", "mahou-", "appliances-", "workshop-", "refurbished-", "occultism-", "satchels-", "occnet-", "toolbelt-", "spirits-", "boats-", "apotheosis-", "apothlatest-", "bhearts-", "jewelry-", "irontable-", "artifice-", "spells-", "ars-", "magica-", "vest-", "astral-", "aura-", "reliq-", "fa-", "fapreview-", "draconic-", "actual-", "enviro-", "reactors-", "fluxgrid-", "stellaris-", "stellarcraft-", "myths-", "tamed-", "galore-", "furnaces-", "disposal-", "hosted-", "pantry-", "workbenches-", "cataclysm-", "landmarks-", "discoveries-", "villages-", "villagesdata-", "villagesprod-", "hamlets-", "living-", "compasses-", "compasssaved-", "elevators-", "colorwheel-", "cloudglass-", "entangled-", "yungs-", "disenchant-", "amendments-", "fts-", "magnets-", "coils-", "chisel-", "corelib-", "collectors-", "trainingdummy-", "dummysolo-", "pylons-", "meter-", "pipez-", "framing-", "framingae-", "uncraft-", "extcraft-", "shell-", "epitaphs-", "enderlinks-", "compactrooms-", "witchtrades-", "witchmagic-", "waystones-", "crashui-", "crashcurios-", "crashslots-", "arsenal-", "arsenalnext-", "vitae-", "fishing-", "tempad-", "tombstone-", "miaddons-", "mijei-", "coven-", "fly-", "flyjei-", "flycolor-", "create-", "flow-", "adastra-", "rftools-", "rfstorage-", "xycraft-", "xyexperimental-", "niard-", "xytank-", "xynegative-", "xyore-", "lantern-", "tabfocus-", "tabmanual-", "macaw-", "building-", "catalogitems-", "itemtabs-", "minerals-", "essences-", "jetpacks-", "edgelights-", "glasswands-", "merry-", "scriptmenus-", "scriptponder-", "groovymenus-", "scriptcells-", "artifactgear-", "mobgear-", "utilitarian-", "spellgear-", "pearls-", "pearlpack-", "glassgear-", "harvestgear-", "spiritjar-", "glyphgear-", "technica-", "variants-", "bindings-", "configured-", "settinglibs-", "fzzy-", "observable-", "terrain-", "terrainpack-", "editors-", "editorsgl-", "libhooks-", "worldflow-", "drawlayers-", "statuslayers-", "notices-", "noticecatalog-", "craters-", "tome-", "spawnstats-", "leakcycle-", "journey-", "glassbrush-", "camp-", "modreports-", "reportpack-", "shrink-", "carrytools-", "carrypack-", "accounts-", "accountpack-", "lobby-", "memoryprompt-", "shaderoptions-", "skyedit-", "oracle-", "videopack-", "cropguide-", "cropfood-", "moddiff-", "videomods-", "oculus-", "sodiumonly-", "unified-", "unifiedpack-", "jeistuff-", "xpcatalog-", "worldtabs-", "harvesttabs-", "glyphtabs-", "milltabs-", "blazeguide-", "kinetic-", "dragonworks-", "dragonpack-", "tidetabs-", "mekgear-", "mekgearpack-", "casting-", "castingpack-", "mewires-", "packlinks-", "mekplans-", "jeitabs-", "modoptions-", "displaymods-", "visualsettings-", "moonoptions-", "construction-", "roots-", "connector-", "connectoraudit-", "otherside-", "frontmenu-", "enchants-", "nutrition-", "fuel-", "reborn-", "teamchisel-", "sticks-")))
PROFILES += tuple(profile for profile in client.PROFILES if profile.startswith(("advancements-", "attributes-", "inherited-", "vessels-", "wearables-", "cloudcurios-")))
PROFILES += tuple(profile for profile in client.PROFILES if profile.startswith("bumblezone-"))
PROFILES += tuple(profile for profile in client.PROFILES if profile.startswith(
    ("thaumaturge-", "thaumgear-", "thaumcodex-", "thaumconstruct-", "thaumbell-")))
PROFILES += tuple(profile for profile in client.PROFILES if profile.startswith("cosmetic-"))
# On these two releases an upstream sea boat cast crashes the original server on open.
# Keep the full security scenario as a reproducer and independently compare every other device.
PROFILES += ("securitydevices-26.2", "securitydevices-26.3")
# MI 2.5.14 keeps the same mutable reactor tiles between broadcasts. Reproduce stale live coolant separately.
PROFILES += ("milive-1.21.1",)
PROFILES += tuple(profile for profile in client.PROFILES if profile.startswith("mobile-"))
# Explicit reproduction of the upstream 26.x saddle-slot crash, separate from the in-world equip route.
PROFILES += ("mobileslot-26.1.2", "mobileslot-26.2", "mobileslot-26.3")
PROFILES += tuple(profile for profile in client.PROFILES if profile.startswith(("mounted-", "mountedpack-", "backpack-", "stash-", "decoration-", "aefabric-", "ftb-", "essentials-", "esm-", "trashslot-")))
MOBILE_MENUS = {
    **{label: "sophisticatedstorage:tank" for label in ("sophisticated-netherite-tank", "tank-pump-disabled", "tank-advanced-pump")},
    **{label: "sophisticatedstorageinmotion:moving_tank" for label in
       ("moving-tank", "moving-tank-filled", "moving-tank-drained", "moving-tank-fluid-tooltip",
        "moving-tank-bucket-emptied", "moving-tank-bucket-filled")},
    **{label + suffix: f"sophisticatedstorageinmotion:moving_{menu}" + ("_settings" if suffix == "-settings" else "")
       for label, menu in (("moving-barrel", "storage"), ("moving-limited", "limited_barrel"))
       for suffix in ("", "-loaded", "-settings", "-returned")},
    **{label + suffix: f"sophisticatedstorageinmotion:moving_{menu}"
       for label, menu in tanks.RIDING.items() for suffix in ("", "-saddled")},
    **dict.fromkeys(("llama-barrel", "llama-barrel-carpeted"), "sophisticatedstorageinmotion:moving_storage"),
}
MOUNTED_MENUS = {
    label.replace("moving-", "mounted-"): menu.replace("sophisticatedstorageinmotion:moving_",
                                                       "sophisticatedstoragecreateintegration:mounted_")
    for label, menu in MOBILE_MENUS.items() if label.startswith("moving-")
}
PACK_BLOCKS = {
    "ae2-sky_stone_chest": "ae2:sky_stone_chest",
    "ae2-drive": "ae2:drive",
    "sophisticated-barrel": "sophisticatedstorage:barrel",
    "sophisticated-tank": "sophisticatedstorage:tank",
    "powah-furnator": "powah:furnator_basic",
    mystical.REPROCESSOR: "mysticalagriculture:seed_reprocessor",
    "quarry-mover": "quarryplus:mover",
    client.magnets.PACK_COIL: client.magnets.BLOCKS[client.magnets.PACK_COIL],
    "appliance-stove": client.appliances.BLOCKS["appliance-stove"],
    "villager-auto_trader": "easy_villagers:auto_trader",
    "evil-blood_infuser": client.evil.BLOCKS["evil-blood_infuser"],
}
BROWSERS = {"jei": "mezz.jei.", "rei": "me.shedaniel.rei.", "emi": "dev.emi."}
PROFILES += tuple("browser-" + name for name in BROWSERS)


def prepare_browser(profile, directory):
    """Use the same locked upstream artifacts as the packaged shelf tests."""
    mods = directory / "game" / "mods"
    mods.mkdir(parents=True)
    manifest = directory / "fixtures.json"
    subprocess.run([sys.executable, "tools/prepare-compatibility-qa.py", "--minecraft", "1.21.1",
                    "--loader", "neoforge", "--scenario", profile, "--output", str(manifest)], check=True)
    for entry in json.loads(manifest.read_bytes())["artifacts"]:
        shutil.copyfile(entry["path"], mods / Path(entry["filename"]).name)
        print(entry["filename"], entry["sha512"])
    return "1.21.1", manifest, {}


SCREEN_PACKAGES = {
    "sawmill": "net.mehvahdjukaar.sawmill.",
    "chipped": "earth.terrarium.chipped.client.screens.",
    "auroral": "com.breakinblocks.auroral.",
    "farmersdelight": "vectorwing.farmersdelight.",
    "supplementaries": "net.mehvahdjukaar.supplementaries.",
    "botanypots": "net.darkhax.botanypots.",
    "itemcollectors": "com.supermartijn642.core.gui.",
    "herbsandharvest": "com.mamailes.herbsandharvest.",
    "morered": "net.commoble.morered.client.",
    "undergarden": "quek.undergarden.",
    **client.colony.SCREENS,
    client.engineering.MOD: client.engineering.SCREEN,
    client.railcraft.MOD: client.railcraft.SCREEN,
    client.steves.MOD: client.steves.SCREEN,
    client.oritech.MOD: client.oritech.SCREEN,
    client.spells.MOD: client.spells.PACKAGE,
    client.magica.MOD: tuple(client.magica.PACKAGES.values()),
    client.vest.MOD: client.vest.ROOT,
    client.astral.MOD: client.astral.ROOT,
    client.fa.MOD: client.fa.ROOT,
    client.draconic.MOD: client.draconic.SCREEN,
    "bigreactors": client.reactors.PREFIX,
    client.fluxgrid.MOD: client.fluxgrid.PREFIX,
    "iceandfire": client.myths.PREFIX,
    client.galore.MOD: client.galore.PREFIX,
    client.furnaces.MOD: client.furnaces.PREFIX,
    "create": createfly.ROOT,
    "witchery": client.witchery.SCREENS,
    "modern_industrialization": client.miaddons.ROOT,
    "industrialization_overdrive": client.miaddons.ROOT,
    "extended_industrialization": client.miaddons.ROOT,
    "tempad": client.tempad.ROOT,
    client.stellaris.MOD: tuple(client.stellaris.PREFIX.values()),
    "envirocore": "com.valoryk.envirocore.",
    "envirotech": "com.valoryk.envirotech.",
    client.actual.MOD: client.actual.ROOT,
    "trashcans": client.disposal.SCREEN,
    client.disenchant.MOD: "disenchanting_table",
    client.aura.MOD: client.aura.SCREEN,
    "ars_additions": "com.github.jarva.arsadditions.",
    "ars_nouveau": "com.hollingsworth.arsnouveau.", "ars_ocultas": "com.mystchonky.arsocultas.",
    "functionalstorage": drawers.ADDON,
    "dysoncubeproject": drawers.ADDON,
    industrial.MOD: drawers.ADDON,
    industrial.SOULS: drawers.ADDON,
    **client.gadgets.SCREENS,
    "justdirethings": client.dire.PKG,
    "classicpipes": client.classicpipes.PKG,
    client.logistics.MOD: client.logistics.PKG,
    client.pnc.MOD: client.pnc.PKG,
    "silentgear": client.silent.ROOT,
    **client.productive.SCREEN_PACKAGES,
    client.modbees.MOD: client.modbees.ROOT,
    client.mgu.MOD: client.mgu.ROOT,
    "forcecraft": client.forcecraft.ROOT,
    "securitycraft": client.security.ROOT,
    client.sushi.MOD: drawers.ADDON,
    client.agritech.MOD: client.agritech.ROOT,
    "dimstorage": "edivad.dimstorage.client.screen.",
    "aquaculture": "com.teammetallurgy.aquaculture.client.gui.screen.",
    "charginggadgets": "com.direwolf20.charginggadgets.blocks.chargingstation.",
    "theurgy": client.theurgy.ROOT, "codedefinedgui": client.theurgy.MODERN,
    "laserio": client.laserio.PACKAGE + "LaserNodeScreen",
    quarry.MOD: quarry.PACKAGE,
    villagers.MOD: villagers.PACKAGE,
    villagers.PIGLIN: villagers.PIGLIN_PACKAGE,
    mystical.AGRICULTURE: "com.blakebr0.mysticalagriculture.client.screen.",
    mystical.AUTOMATION: "com.blakebr0.mysticalautomation.client.screen.",
    farming.MOD: farming.PACKAGE,
    kitchen.MOD: kitchen.PACKAGE,
    "hostilenetworks": neural.PACKAGE,
    "eternal_starlight": "cn.leolezury.eternalstarlight.common.client.gui.screen.",
    "irons_lib": client.irontable.SCREEN,
    "irons_jewelry": client.jewelry.STATION,
    "apotheosis": "dev.shadowsoffire.apotheosis.",
    "apothic_enchanting": "dev.shadowsoffire.apothic_enchanting.",
    "occultism": "com.klikli_dev.occultism.client.gui.",
    "refurbished_furniture": "com.mrcrayfish.furniture.refurbished.client.gui.screen.",
    "minecraft": "net.minecraft.client.gui.screens.inventory.CraftingScreen",
    "biomeswevegone": "net.minecraft.client.gui.screens.inventory.CraftingScreen",
    "everythingcopper": "net.minecraft.client.gui.screens.inventory.AnvilScreen",
    "lootr": "net.minecraft.client.gui.screens.inventory.ContainerScreen",
    "justenoughcraftingtables": "com.breakinblocks.justenoughcraftingtables.client.gui.StationScreen",
    "bibliocraft": "bibliocraft",
    "mcwfurnitures": "net.minecraft.client.gui.screens.inventory.ContainerScreen",
    "handcrafted": "net.minecraft.client.gui.screens.inventory.",
    "storagedelight": "net.minecraft.client.gui.screens.inventory.ContainerScreen",
    "ae2": "appeng.client.",
    "appflux": aeflux.FLUX_SCREEN,
    "stepcrafter": "com.ultramega.stepcrafter.common.",
    "appliedthaumaturge": aearcane.CLIENT + "ArcaneAssemblerScreen",
    "thaumaturge": client.thaumaturge.PREFIX,
    "thaumgear": client.thaumaturge.PREFIX,
    "merequester": ae2.REQUESTER_SCREENS[ae2.REQUESTER],
    "enderio": "com.enderio.",
    "energizedpower": "me.jddev0.ep.screen.",
    "aether": "com.aetherteam.aether.client.gui.screen.inventory.",
    "the_bumblezone": "com.telepathicgrunt.the_bumblezone.client.screens.",
    "little_big_redstone": "net.swedz.little_big_redstone.gui.",
    "redstonepen": "wile.redstonepen.blocks.ControlBox$ControlBoxGui",
    "integratedscripting": "org.cyclops.integratedscripting.client.gui.container.",
    client.dynamics.MOD: client.dynamics.PACKAGE,
    client.evil.MOD: client.evil.PACKAGE,
    "advancedperipherals": client.automation.AP,
    "sfm": client.automation.SFM,
    "mffs": "dev.su5ed.mffs.screen.",
    "routers": "com.benbenlaw.routers.screen.",
    "modularrouters": client.modular.SCREENS + "ModularRouterScreen",
    "aether_ii": "com.aetherteam.aetherii.client.gui.screen.inventory.",
    "computercraft": "dan200.computercraft.client.gui.",
    "advanced_ae": "net.pedroksl.advanced_ae.client.gui.",
    "expandedae": "appeng.client.gui.implementations.IOPortScreen",
    "extendedae": "com.glodblock.github.extendedae.client.gui.",
    "expatternprovider": "com.glodblock.github.extendedae.client.gui.",
    # Both stationary MEGA Cells blocks use upstream AE2 screens.
    "megacells": "appeng.client.",
    "sophisticatedstorage": "net.p3pp3rf1y.",
    "powah": "owmii.powah.",
    "pylons": "net.permutated.pylons.machines.",
    "pipez": "de.maxhenkel.pipez.gui.",
    "starcatcher": "com.wdiscute.starcatcher.",
    "selling_bin": "com.wdiscute.sellingbin.",
    "neovitae": client.vitae.PACKAGE,
    "hephaestus_tools": client.arsenal.PACKAGE,
    "playershells": client.shell.PACKAGE,
    "extendedcrafting": client.extcraft.PACKAGE,
    "framedblocks": ("xfacthd.framedblocks.client.screen.", "io.github.xfacthd.framedblocks.client.screen."),
    "twilightforest": "twilightforest.client.UncraftingScreen",
    "moderndynamics": "dev.technici4n.moderndynamics.client.screen.",
    **client.adastra.PACKAGES,
    **{mod: "mcjty." + mod + "." for mod in client.rftools.MACHINES},
    "xycraft_machines": "tv.soaryn.xycraft.machines.",
    "torchmaster": "net.xalcon.torchmaster.client.gui.FeralFlareLanternScreen",
    "energymeter": "com.",  # The older release changes package. Exact owner is checked below.
    "chisel": "io.github.chiselteam.chisel.client.gui.AutoChiselScreen",
    "simplemagnets": "com.supermartijn642.core.gui.WidgetContainerScreen",
    "mekanism": "mekanism.client.gui.",
    "mekanismgenerators": "mekanism.generators.client.gui.",
    "mekmm": "com.jerry.mek",
    "refinedstorage": "com.refinedmods.refinedstorage.common.",
    "refinedstorage_mekanism_integration": "com.refinedmods.refinedstorage.common.",
    "creativewirelesstransmitter": "com.ultramega.creativewirelesstransmitter.gui.CreativeWirelessTransmitterScreen",
    "interdimensionalwirelesstransmitter": ("com.ultramega.interdimensionalwirelesstransmitter.common."
                                             "interdimensionalwirelesstransmitter.InterdimensionalWirelessTransmitterScreen"),
    "extradisks": "com.refinedmods.refinedstorage.common.",
    "extrastorage": "edivad.extrastorage.",
    "cabletiers": "com.ultramega.cabletiers.common.",
    "refinedflowanalytics": "com.ultramega.refinedflowanalytics.screen.",
    "refinedtypes": "com.ultramega.refinedtypes.networkenergizer.",
    "cataclysm": "com.github.L_Ender.cataclysm.client.gui.GUIWeponfusion",
    "transmog": "com.hidoni.transmog.gui.TransmogScreen",
}


def blocks(scenario, minecraft, cable_boundary=False, loader=None):
    if scenario in ("landmarks", "discoveries", "villages", "villagesdata", "villagesprod", "hamlets", "living", "catalogitems", "bindings", "configured", "settinglibs", "fzzy", "observable", "terrain", "terrainpack", "editors", "libhooks", "worldflow", "drawlayers", "statuslayers", "notices", "noticecatalog", "craters", "tome", "spawnstats", "leakcycle", "journey", "glassbrush", "camp", "modreports", "reportpack", "shrink", "carrytools", "carrypack", "accounts", "accountpack", "lobby", "memoryprompt", "shaderoptions", "skyedit", "oracle", "videopack", "cropguide", "cropfood", "moddiff", "videomods", "oculus", "sodiumonly", "unified", "unifiedpack", "jeistuff", "xpcatalog", "worldtabs", "harvesttabs", "glyphtabs", "milltabs", "blazeguide", "kinetic", "dragonworks", "dragonpack", "tidetabs", "mekgear", "mekgearpack", "casting", "castingpack", "mewires", "packlinks", "mekplans", "jeitabs", "modoptions", "displaymods", "visualsettings", "moonoptions", "construction", "roots", "connector", "otherside", "frontmenu", "enchants", "nutrition", "compasses", "elevators", "colorwheel", "cloudglass", "entangled", "yungs"):
        return {}
    if scenario in ("transmog", "cataclysm"):
        return client.PANELS[scenario].BLOCKS
    if scenario == "tweaks":
        return {"table-workbench": "minecraft:crafting_table"}
    if scenario == "endfilter":
        return {}
    if scenario == "niard":
        return client.niard.BLOCKS
    if scenario == "enderio":
        return enderio.blocks(minecraft)
    if scenario == "energized":
        return energized.blocks(minecraft)
    if scenario == "aether":
        return client.aether.BLOCKS | client.DUNGEON_STORAGE[scenario]
    if scenario == "bumblezone":
        return client.bumblezone.BLOCKS
    if scenario == "circuitry":
        return client.circuitry.blocks(minecraft, loader)
    if scenario == "colony":
        return client.colony.BLOCKS
    if scenario == "engineering":
        return client.engineering.BLOCKS
    if scenario in ("oritech", "oriparts"):
        return {name: block for name, (block, _) in client.oritech.routes(minecraft, scenario).items()}
    if scenario == "steves":
        return {name: block for name, (block, _) in client.steves.ROUTES.items()}
    if scenario == "railvoid":
        return client.railcraft.VoidChest.BLOCKS
    if scenario in ("railfleet", "railedit"):
        return {}
    if scenario in ("railcraft", "railworks"):
        stations = client.railcraft.routes(minecraft, scenario)
        if scenario == "railcraft" and minecraft == "26.1.2":
            # File 10306839 crashes on the item detector's fill pipeline.
            # Retain that strict failure after recording the other originals.
            stations["rail-item_detector"] = stations.pop("rail-item_detector")
        if scenario == "railworks" and minecraft == "26.1.2":
            # On this same file the turbine crashes the vanilla world renderer
            # with a missing texture sampler. Still require that opening last.
            stations["rail-formed-steam_turbine"] = stations.pop("rail-formed-steam_turbine")
        return {name: block for name, (block, _) in stations.items()}
    if scenario in ("iefactory", "iejobs"):
        return {name: block for name, (block, _) in client.engineering.machines(minecraft, scenario).items()}
    if scenario in ("fieldnet", "fieldchem"):
        return client.PANELS[scenario].blocks(minecraft)
    if scenario in ("automation", "factory"):
        return client.PANELS[scenario].blocks(minecraft)
    if scenario == "idnet":
        return {label: route[0] for label, route in client.idnet.routes(minecraft).items()}
    if scenario == "dynamics":
        return client.dynamics.BLOCKS
    if scenario == "evil":
        return client.evil.BLOCKS
    if scenario == "modular":
        return client.modular.BLOCKS
    if scenario == "aetherii":
        return aetherii.BLOCKS | client.DUNGEON_STORAGE[scenario]
    if scenario in ("cc", "ccnext"):
        return cc.BLOCKS
    if scenario == "aerequests":
        return {"ae2-requester": ae2.REQUESTER}
    if scenario == "aeaddons":
        return ae2.blocks(minecraft)
    if scenario == "aeemc":
        return aeemc.blocks(minecraft)
    if scenario in ("aeworn", "aearmor", "aeflow", "aetree"):
        return {}
    if scenario == "aenet":
        return aenet.BLOCKS
    if scenario == "aearcane":
        return aearcane.BLOCKS
    if scenario == "drawers":
        return drawers.blocks(minecraft)
    if scenario == "dyson":
        return industrial.DYSON
    if scenario == "industrial":
        return industrial.blocks(minecraft)
    if scenario == "infinity":
        return industrial.TRANSPORT
    if scenario in ("aekeys", "dank", "enderdrives"):
        return {}
    if scenario == "steps":
        return refined.STEP_BLOCKS
    if scenario == "aeflux":
        selected = {"ae2-flux-provider": aeflux.PROVIDER}
        if minecraft != "1.20.1":
            selected["ae2-flux-accessor"] = aeflux.ACCESSOR
        return selected
    if scenario == "aefabric":
        return ae2.FABRIC_BLOCKS
    if scenario == "tanks":
        return {"sophisticated-tank": "sophisticatedstorage:tank",
                "sophisticated-netherite-tank": "sophisticatedstorage:netherite_tank"}
    if scenario == "decoration":
        return {"sophisticated-decoration": "sophisticatedstorage:decoration_table",
                **{name: data[0] for name, data in tanks.BARRELS.items()}}
    if scenario in ("mobile", "mobileslot"):
        if minecraft == "1.21.11":
            return {}
        return {"sophisticated-netherite-tank": "sophisticatedstorage:netherite_tank"}
    if scenario == "aura":
        return {"aura-crate": client.aura.CRATE}
    if scenario == "astral":
        return client.astral.BLOCKS
    if scenario == "fa":
        return client.fa.blocks(minecraft)
    if scenario == "fapreview":
        return client.fapreview.BLOCKS
    if scenario in ("trainingdummy", "dummysolo"):
        return {}
    if scenario == "collectors":
        return client.collectors.BLOCKS
    if scenario in ("hosted", "pantry", "workbenches"):
        return {key: entry[0] for key, entry in client.PANELS[scenario].routes(minecraft, loader).items()}
    if scenario == "disenchant":
        return client.disenchant.blocks(minecraft)
    if scenario == "disposal":
        return client.disposal.BLOCKS
    if scenario == "bibliowood":
        return client.biblio.wood_blocks(minecraft)
    if scenario == "biblioforms":
        return {}
    if scenario in ("biblio", "biblionext"):
        return client.biblio.BLOCKS
    if scenario == "decor":
        return {label: block for label, (block, _) in client.decor.routes(minecraft, loader).items()}
    if scenario == "galore":
        return {label: source for label, (source, _, _) in client.galore.routes(minecraft).items()}
    if scenario == "stellaris":
        return client.stellaris.blocks(minecraft)
    if scenario in ("actual", "enviro", "reactors", "fluxgrid", "myths", "furnaces", "fishing"):
        return client.PANELS[scenario].BLOCKS
    if scenario == "draconic":
        return client.draconic.BLOCKS
    if scenario in ("vest", "reliq", "amendments", "ftb", "fts", "esm", "trashslot"):
        return {}
    if scenario == "magica":
        return client.magica.blocks(minecraft)
    if scenario == "ars":
        return client.ars.blocks(minecraft)
    if scenario == "spells":
        return client.spells.BLOCKS
    if scenario == "irontable":
        return client.irontable.BLOCKS
    if scenario == "jewelry":
        return client.jewelry.BLOCKS
    if scenario in ("apotheosis", "apothlatest"):
        return {name: target[0] for name, target in client.apotheosis.routes(minecraft).items()}
    if scenario == "adastra":
        return client.adastra.BLOCKS
    if scenario in ("rftools", "rfstorage"):
        return client.PANELS[scenario].BLOCKS
    if scenario in ("xycraft", "xyexperimental"):
        return client.PANELS[scenario].blocks(minecraft)
    if scenario == "xyore":
        return {}
    if scenario in ("xytank", "xynegative"):
        return client.xytank.BLOCKS
    if scenario == "lantern":
        return {} if minecraft == "1.20.1" else client.lantern.BLOCKS
    if scenario == "framing":
        return client.framing.blocks(minecraft)
    if scenario == "framingae":
        return client.framingae.BLOCKS
    if scenario == "uncraft":
        return client.uncraft.BLOCKS | client.uncraft.storage(minecraft)
    if scenario in ("extcraft",):
        return client.PANELS[scenario].BLOCKS
    if scenario in ("shell",):
        return client.PANELS[scenario].BLOCKS
    if scenario in ("epitaphs",):
        return client.PANELS[scenario].BLOCKS
    if scenario in ("enderlinks", "compactrooms", "witchtrades", "witchmagic", "waystones"):
        return {}
    if scenario in ("crashui", "crashcurios", "crashslots"):
        return client.PANELS[scenario].BLOCKS
    if scenario in ("arsenal", "arsenalnext",):
        return client.PANELS[scenario].BLOCKS
    if scenario in ("vitae",):
        return client.PANELS[scenario].BLOCKS
    if scenario == "tempad":
        return {} if minecraft == "1.20.1" else {"tp-metronome": client.tempad.METRONOME}
    if scenario in ("tombstone",):
        return client.PANELS[scenario].BLOCKS
    if scenario in createfly.PAGES:
        return {}
    if scenario in ("create", "fly"):
        return createfly.sources(createfly.BLOCKS)
    if scenario == "coven":
        return {key: route[0] for key, route in client.witchery.machines(loader).items()}
    if scenario == "milive":
        return {"mi-reactor": client.miaddons.BLOCKS["mi-reactor"]}
    if scenario == "mijei":
        return client.miaddons.JEI_BLOCKS
    if scenario == "miaddons":
        return client.miaddons.blocks(minecraft)
    if scenario == "flow":
        return client.flow.BLOCKS
    if scenario == "pipez":
        return client.pipez.BLOCKS
    if scenario == "meter":
        return client.meter.blocks(minecraft)
    if scenario == "pylons":
        return client.pylons.blocks(minecraft)
    if scenario == "thaumaturge":
        return client.thaumaturge.BLOCKS
    if scenario in ("thaumgear", "thaumcodex", "thaumconstruct", "thaumbell"):
        return {}
    if scenario in ("tabfocus", "tabmanual", "macaw", "building", "catalogitems", "itemtabs", "minerals", "essences", "jetpacks", "edgelights", "glasswands", "merry", "artifactgear", "mobgear", "utilitarian", "spellgear", "pearls", "pearlpack", "glassgear", "harvestgear", "spiritjar", "glyphgear", "technica", "variants"):
        return {}
    if scenario in ("scriptmenus", "groovymenus", "scriptcells", "scriptponder"):
        return {}
    if scenario == "fuel":
        return client.fuel.blocks(minecraft)
    if scenario in ("reborn", "teamchisel"):
        return client.carving.AUTO if scenario == "teamchisel" else {}
    if scenario in ("wearables", "cloudcurios", "cosmetic"):
        return {}
    if scenario == "inherited":
        return client.inherited.blocks(minecraft, loader)
    if scenario == "vessels":
        return {}
    if scenario == "stations":
        return client.PANELS["stations"].BLOCKS
    if scenario == "occultism":
        return client.PANELS[scenario].blocks(minecraft)
    if scenario in ("starlight", "appliances", "workshop", "refurbished", "magnets", "coils", "corelib"):
        return client.PANELS[scenario].BLOCKS
    if scenario == "fastbench":
        return {"fastbench-crafting": "minecraft:crafting_table", "fastbench-furnace": "minecraft:furnace"}
    if scenario in ("advancements", "attributes"):
        return {}
    if scenario == "lootr":
        return client.PANELS["lootr"].blocks(minecraft)
    if scenario == "stash":
        return {"stash-chest": "minecraft:chest"}
    if scenario in ("mounted", "mountedpack", "backpack", "overlays", "darkmode", "relics", "scans", "lights", "witchery", "jade", "tooltips", "patchouli", "modonomicon", "derivatives", "packdata", "sections", "categories", "mahou", "satchels", "occnet", "toolbelt", "spirits", "boats", "stellarcraft", "tamed", "sticks", "chisel"):
        return {}
    if scenario == "mekdevices":
        return {}
    if scenario == "mekanism":
        return mekanism.blocks(minecraft)
    if scenario in ("bhearts", "artifice"):
        return {}
    if scenario == "pocket":
        return {}
    if scenario == "cookbook":
        return kitchen.TABLE if minecraft == "1.20.1" else kitchen.TABLE | {kitchen.BOARD: kitchen.BOARD_ID}
    if scenario == "villagers":
        return villagers.blocks(minecraft)
    if scenario == "logistics":
        return client.logistics.BLOCKS
    if scenario == "pnc":
        return client.pnc.BLOCKS
    if scenario == "theurgy":
        return {}
    if scenario == "sushi":
        return client.sushi.BLOCKS
    if scenario == "equipment":
        return client.equipment.blocks(minecraft)
    if scenario == "agritech":
        return client.agritech.BLOCKS
    if scenario == "keypads":
        return {}
    if scenario in ("security", "securitydevices"):
        return client.security.BLOCKS
    if scenario == "forcecraft":
        return client.forcecraft.blocks(minecraft)
    if scenario == "mgu":
        return client.mgu.blocks(minecraft)
    if scenario in ("modbees", "modbeesplain"):
        return client.PANELS[scenario].blocks(minecraft)
    if scenario == "productive":
        return client.productive.blocks(minecraft)
    if scenario == "silent":
        return client.silent.blocks(minecraft)
    if scenario == "pncwork":
        return client.pncwork.BLOCKS
    if scenario == "pnctools":
        return client.pnctools.BLOCKS
    if scenario == "labels":
        return client.labels.BLOCKS
    if scenario == "classicpipes":
        return client.classicpipes.BLOCKS
    if scenario == "dire":
        return client.dire.BLOCKS
    if scenario == "laserio":
        return client.laserio.BLOCKS
    if scenario == "gadgets":
        return client.gadgets.BLOCKS
    if scenario == "quarry":
        return quarry.blocks(minecraft, loader)
    if scenario == "mystical":
        return mystical.blocks(minecraft)
    if scenario == "essentials":
        return {"essentials-chest": "minecraft:chest"}
    if scenario == "farming":
        return farming.blocks(minecraft)
    if scenario == "kitchen":
        return kitchen.blocks(minecraft)
    if scenario == "neural":
        return neural.blocks(minecraft)
    if scenario == "rstypes":
        return refined.type_blocks(minecraft)
    if scenario == "rsgear":
        return refined.CHEMICAL if minecraft == "1.21.1" else {}
    if scenario == "rstiers":
        return refined.tier_blocks(loader)
    if scenario == "rsaddons":
        return refined.addon_blocks(loader)
    if scenario == "rsclassic":
        return refined.CLASSIC
    if scenario == "rsroutes":
        return refined.ROUTE_BLOCKS
    if scenario == "refined":
        return refined.BLOCKS
    if scenario == "powah":
        selected = {"powah-" + key: "powah:" + key + ("_starter" if key == "energy_cable" else "_basic")
                    for key in client.POWAH}
        if cable_boundary:
            selected["powah-energy_cable-synthetic-boundary"] = selected.pop("powah-energy_cable")
        return selected
    machines = PACK_BLOCKS
    if scenario == "atm10":
        machines = machines | cc.PACK_BLOCKS | {
            "ap-inventory": client.automation.blocks(minecraft)["ap-inventory"],
            "host-inferium": client.hosted.ATM10["pot"][0],
        }
        machines.update({label: block for label, (block, _, _) in client.pantry.atm10().items()})
    elif scenario == "atm11":
        machines = machines | {energized.FURNACE: energized.BLOCKS[energized.FURNACE]}
    return {**machines, **{name: block for name, (block, _) in client.furniture(minecraft).items()}}


def framebuffer(output, label):
    image = output / "screenshots" / (label + ".png")
    if not image.is_file() or image.is_symlink() or not 1000 < image.stat().st_size < 12_000_000:
        raise RuntimeError("Missing native framebuffer for " + label)
    data = image.read_bytes()
    if data[:8] != b"\x89PNG\r\n\x1a\n" or struct.unpack(">II", data[16:24]) != (1280, 900):
        raise RuntimeError("Wrong framebuffer size for " + label)
    return hashlib.sha256(data).hexdigest()


def verify(plan, expected, output):
    report = json.loads((output / "results.json").read_bytes())
    if report["status"] != "passed":
        raise RuntimeError(f"Native capture failed during {report['lastStep']}. See launch.log for details.")
    if report["plan"] != plan:
        raise RuntimeError("Incorrect reference plan")
    mods = report["loadedMods"]
    if plan["scenario"] == "villagesdata":
        client.villages.Data.verify(mods)
    if any(key.startswith("salts_inventory") for key in mods) or "salts_gameplay_qa" in mods:
        raise RuntimeError("SIU or its gameplay driver was loaded in a native reference")
    for mod, version in {"minecraft": plan["minecraft"], "atm_ui_reference": "1.0.0", **expected}.items():
        if mods.get(mod) != version:
            raise RuntimeError(f"Expected {mod} {version}, observed {mods.get(mod)}")
    if plan["scenario"] == "browser":
        package = BROWSERS[plan["items"]["provider"]]
        names = {"browser-inventory": "net.minecraft.client.gui.screens.inventory.InventoryScreen",
                 "browser-view": package, "browser-uses": package}
        for name, prefix in names.items():
            frame = report["frames"][name]
            if not frame["screen"].startswith(prefix) or frame["guiScale"] != 2:
                raise RuntimeError(f"Unexpected native recipe browser frame {frame}")
        return {"frames": {label: framebuffer(output, label) for label in names}, "elapsedMs": report["elapsedMs"]}
    if plan["scenario"] in ("cc", "ccnext", "atm10"):
        cc.verify_source(report, plan["minecraft"], "fabric" if "fabricloader" in mods else client.loader_for(plan["minecraft"]))
    if plan.get("timingOnly"):
        label = "pack-inventory"
        frame = report["frames"][label]
        if (set(report["frames"]) != {label} or report["closedBlocks"] or report.get("gatedBlocks")
                or frame["screen"] != "net.minecraft.client.gui.screens.inventory.InventoryScreen"
                or frame["menu"] != "minecraft:inventory" or frame["slots"] != 46 or frame["guiScale"] != 2):
            raise RuntimeError("Unexpected native timing scene")
        client.performance.summary(output)
        return {"frames": {label: framebuffer(output, label)}, "elapsedMs": report["elapsedMs"]}
    required = {name: SCREEN_PACKAGES[block.split(":")[0]] for name, block in plan["blocks"].items()}
    if plan["scenario"] == "biblioforms":
        root = "com.github.minecraftschurlimods" if plan["minecraft"] == "1.21.1" else "at.minecraftschurli.mods"
        for label, screen in client.biblio.EDITORS.SCREENS.items():
            required[label] = root + ".bibliocraft.client.screen." + screen
            frame = report["frames"][label]
            source = "oak_fancy_clock" if label == "bc-trigger" else label.removeprefix("bc-")
            if (frame["block"], frame["menu"], frame["slots"], frame["screen"]) != (
                    "bibliocraft:" + source, "", 0, required[label]):
                raise RuntimeError(f"Unexpected BiblioCraft editor for {label}: {frame}")
    if plan["scenario"] in ("biblio", "biblionext", "bibliowood"):
        for label, source, menu, slots, screen in client.biblio.routes(plan["minecraft"], plan["scenario"]):
            required[label] = screen
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"], frame["screen"]) != (source, menu, slots, screen):
                raise RuntimeError(f"Unexpected BiblioCraft opening for {label}: {frame}")
    furniture = client.furniture(plan["minecraft"])
    if plan["scenario"] == "refurbished":
        furniture = client.refurbished.STORAGE
        required.update(dict.fromkeys(furniture, "net.minecraft.client.gui.screens.inventory.ContainerScreen"))
        for label, source in client.refurbished.HUD.items():
            frame = report["frames"][label]
            if frame["screen"] or (frame["block"], frame["menu"], frame["slots"]) != (source, "minecraft:inventory", 46):
                raise RuntimeError("Incorrect furniture HUD owner for " + label)
            required[label] = ""
    if plan["scenario"] == "decor":
        loader = "fabric" if "fabricloader" in expected else client.loader_for(plan["minecraft"])
        furniture = client.decor.routes(plan["minecraft"], loader)
        for label, (_, menu) in furniture.items():
            if menu == client.decor.FABRIC_MENU:
                required[label] = client.decor.FABRIC_SCREEN
    gated = set()
    if plan["scenario"] in ("framing", "framingae"):
        required.update(dict.fromkeys(client.PANELS[plan["scenario"]].STATES, SCREEN_PACKAGES["framedblocks"]))
    if plan["scenario"] == "uncraft":
        required.update(dict.fromkeys(client.uncraft.states(plan["minecraft"]), SCREEN_PACKAGES["twilightforest"]))
        required.update(dict.fromkeys(client.uncraft.storage(plan["minecraft"]),
                                      "net.minecraft.client.gui.screens.inventory.ContainerScreen"))
        if plan["minecraft"] == "1.21.1" and "fabricloader" in expected:
            required.update(client.vessels.native(plan["minecraft"], ("canopy",)))
    if plan["scenario"] == "extcraft":
        required.update({label: required[owner] for label, owner in client.extcraft.ACTIONS.items()})
    if plan["scenario"] == "flow":
        required.update({state: required[owner] for state, owner in client.flow.STATES.items()})
        sample = "pipe-md-jei-applied" if plan["minecraft"] in client.flow.PROFILES else "pipe-md-refilled"
        required[sample] = required[client.flow.EXTRACTOR]
        if plan["minecraft"] == "1.21.1":
            required["pipe-md-fluid-hotbar"] = required[client.flow.EXTRACTORS["pipe-md-fluid"]]
        if plan["minecraft"].startswith("26."):
            required["pipe-md-fluid-upgrades"] = "mezz.jei.gui.recipes.RecipesGui"
    if plan["scenario"] == "adastra":
        for label, (entity, slots) in client.adastra.VEHICLES.items():
            kind = label[4:]
            required[label] = "earth.terrarium.adastra.client.screens.vehicles." + kind.title() + "Screen"
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"], frame["screen"]) != (
                    entity, "ad_astra:" + kind + "_menu", slots, required[label]):
                raise RuntimeError(f"Unexpected Ad Astra vehicle for {label}: {frame}")
        for label in client.adastra.PLANETS:
            required[label] = "earth.terrarium.adastra.client.screens.PlanetsScreen"
            frame = report["frames"][label]
            if (frame["menu"], frame["slots"]) != ("ad_astra:planets_menu", 0):
                raise RuntimeError(f"Expected native planet navigation for {label}: {frame}")
        for label, item in (("ada-suit", "ad_astra:space_suit"), ("gis-can", "ad_astra_giselle_addon:oxygen_can")):
            required[label] = ""
            suit = report["frames"][label]
            if (suit["screen"], suit["block"], suit["menu"]) != ("", item, "minecraft:inventory"):
                raise RuntimeError(f"Expected native oxygen overlay: {suit}")
        required["ada-flag"] = "earth.terrarium.adastra.client.screens.blocks.FlagUrlScreen"
        flag = report["frames"]["ada-flag"]
        if (flag["block"], flag["menu"], flag["slots"]) != ("ad_astra:white_flag", "", 0):
            raise RuntimeError(f"Unexpected flag owner: {flag}")
        for label in ("ada-radio", "ada-volume"):
            required[label] = "earth.terrarium.adastra.client.radio.screen.RadioScreen"
            radio = report["frames"][label]
            if (radio["block"], radio["menu"], radio["slots"]) != ("ad_astra:radio", "", 0):
                raise RuntimeError(f"Unexpected radio owner: {radio}")
        owners = client.adastra.STATES | client.adastra.DRAWERS
        for label in (*client.adastra.BLOCKS, *owners):
            owner = owners.get(label, label)
            block = plan["blocks"][owner]
            required[label] = client.adastra.screen(block)
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"], frame["screen"]) != (
                    block, client.adastra.menu(block), client.adastra.SLOTS[owner], required[label]):
                raise RuntimeError(f"Unexpected Ad Astra or Giselle owner for {label}: {frame}")
    if plan["scenario"] in ("rftools", "rfstorage"):
        machines = client.PANELS[plan["scenario"]]
        required.update({state: required[owner] for state, owner in machines.STATES.items()})
        required.update({name: row[1] for name, row in machines.READOUTS.items()})
        if "jei" in expected:
            for grid in client.rftools.GRIDS:
                required[grid + "-jei"] = "mezz.jei.gui.recipes.RecipesGui"
                required[grid + "-jei-preview"] = report["frames"][grid]["screen"]
                required[grid + "-jei-cleared"] = report["frames"][grid]["screen"]
        else:
            required.update(dict.fromkeys(client.rftools.MANUAL_GRID, required["rf-modular_storage"]))
    if plan["scenario"] == "niard":
        required.update(dict.fromkeys(client.niard.FRAMES, SCREEN_PACKAGES["enderio"]))
    if plan["scenario"] == "xyexperimental":
        for label in client.xyexperimental.devices(plan["minecraft"]):
            required[label + "-loaded"] = SCREEN_PACKAGES[client.xycraft.MOD]
    if plan["scenario"] == "xyexperimental" and plan["minecraft"] == "1.21.1":
        required.update(dict.fromkeys(client.xyexperimental.PREVIEWS, SCREEN_PACKAGES[client.xycraft.MOD]))
    if plan["scenario"] == "xyore":
        required.update(dict.fromkeys(client.xyore.FRAMES, SCREEN_PACKAGES[client.xycraft.MOD]))
    if plan["scenario"] in ("xytank", "xynegative"):
        required.update(dict.fromkeys(client.xytank.FRAMES, SCREEN_PACKAGES[client.xycraft.MOD]))
    if plan["scenario"] == "xycraft":
        # The reference driver must attempt these blocks, observe disabled
        # feature flags and verify no menu opens on either logical side.
        required.update(dict.fromkeys(client.xycraft.FRAMES, SCREEN_PACKAGES[client.xycraft.MOD]))
        gated = client.xycraft.experimental(plan["minecraft"])
        for label in gated:
            required.pop(label)
    if plan["scenario"] == "lantern":
        required.update(dict.fromkeys(client.lantern.world(plan["minecraft"]), ""))
        if plan["minecraft"] == "1.21.1":
            required.update(dict.fromkeys(client.lantern.LANTERN, SCREEN_PACKAGES["torchmaster"]))
            required.update(dict.fromkeys(client.lantern.SETTINGS, client.lantern.EDITOR))
    if plan["scenario"] == "pylons":
        required.update({frame: required[name] for frame, name in client.pylons.states(plan["minecraft"]).items()})
    if plan["scenario"] == "meter":
        required.update(dict.fromkeys(client.meter.FRAMES, required["meter-meter"]))
        if plan["minecraft"] == "1.20.1":
            required["meter-interval"] = required["meter-meter"]
        else:
            required.update(dict.fromkeys(client.meter.TABS, required["meter-meter"]))
            required["meter-guide"] = "guideme.internal.screen.GuideScreen"
    if plan["scenario"] == "pipez":
        required.update(dict.fromkeys(client.pipez.FRAMES, SCREEN_PACKAGES["pipez"]))
        if plan["minecraft"] in client.pipez.JEI:
            required.update(dict.fromkeys(client.pipez.JEI_FRAMES, SCREEN_PACKAGES["pipez"]))
    if "drawer-armory_cabinet" in required:
        required["drawer-armory_cabinet"] = drawers.ARMORY
    if plan["scenario"] == "drawers":
        for label, owner in drawers.frames(plan["minecraft"]).items():
            required[label] = required[owner]
    if plan["scenario"] == "industrial":
        for label, owner in industrial.reference_frames(plan["minecraft"]).items():
            required[label] = required[owner]
    if plan["scenario"] == "ars":
        for label, screen in client.ars.PAGES.items():
            if label == "ars-guide" and plan["minecraft"] == "1.20.1":
                screen = "vazkii.patchouli.client.book.gui.GuiBookLanding"
            page = report["frames"][label]
            item = "ars_nouveau:" + ("worn_notebook" if label == "ars-guide" else "novice_spell_book")
            if (page["screen"], page["block"], page["menu"], page["slots"]) != (screen, item, "", 0):
                raise RuntimeError("Incorrect Ars standalone screen " + label)
            required[label] = screen
        hud = report["frames"]["ars-hud"]
        if (hud["screen"], hud["block"], hud["menu"]) != ("", "ars_nouveau:novice_spell_book", "minecraft:inventory"):
            raise RuntimeError("Incorrect spell HUD owner")
        required["ars-hud"] = ""
        for label, block in client.ars.blocks(plan["minecraft"]).items():
            frame = report["frames"][label]
            if label in client.ars.JARS:
                pattern, menu, slots = client.ars.JARS[label]
                package = "common.mob_jar" if plan["minecraft"] == "1.20.1" else "content.spirit_jar"
                screen = pattern.format(package)
                loaded = report["frames"][label + "-loaded"]
                if frame["slots"] != slots or (loaded["menu"], loaded["block"], loaded["slots"]) != (menu, block, slots):
                    raise RuntimeError("Incorrect contained spirit " + label)
                required[label + "-loaded"] = screen
            else:
                screen, menu = client.ars.SCREENS[label]
                if label in ("ars-repository", "ars-altar"):
                    loaded = report["frames"][label + "-stored"]
                    count = 90 if label == "ars-repository" else 63
                    if frame["slots"] != count or (loaded["menu"], loaded["block"], loaded["slots"]) != (menu, block, count):
                        raise RuntimeError("Incorrect reopened Ars storage " + label)
                    required[label + "-stored"] = screen
            if (frame["block"], frame["menu"], frame["screen"]) != (block, menu, screen) or frame["slots"] < 36:
                raise RuntimeError(f"Incorrect Ars menu {label}: {frame}")
            required[label] = screen
    if plan["scenario"] == "spells":
        required["spells-research"] = client.spells.RESEARCH
        for label in client.spells.STATIONS:
            owner = "spells-forge" if label in client.spells.FORGE_PAGES else label.removesuffix("-crafted").removesuffix("-preview")
            block = client.spells.BLOCKS[owner]
            frame = report["frames"][label]
            screen = client.spells.PACKAGE + block.split(":")[1] + "." + client.spells.SCREENS[owner]
            if (frame["block"], frame["menu"], frame["slots"], frame["screen"]) != (
                    block, block + "_menu", 40 if owner == "spells-forge" else 39, screen):
                raise RuntimeError(f"Incorrect spell station original {label}: {frame}")
            required[label] = screen
    if plan["scenario"] == "irontable":
        required.update(dict.fromkeys(client.irontable.STATUE,
                                      "io.redspace.ironslib.statue.block.statue_block.StatuePoseScreen"))
        for label in client.irontable.TABLE:
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"], frame["screen"]) != (
                    client.irontable.BLOCKS["iron-table"], "irons_lib:transmog_menu", 41, client.irontable.SCREEN):
                raise RuntimeError(f"Incorrect transmog original {label}: {frame}")
            required[label] = client.irontable.SCREEN
    if plan["scenario"] == "jewelry":
        for label in client.jewelry.WORK:
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"], frame["screen"]) != (
                    client.jewelry.BLOCKS["jewelry-station"], "irons_jewelry:jewelcrafting_station_menu",
                    47, client.jewelry.STATION):
                raise RuntimeError(f"Incorrect jewelcrafting original {label}: {frame}")
            required[label] = client.jewelry.STATION
        required.update(dict.fromkeys(client.jewelry.READ, client.jewelry.GUIDE))
    if plan["scenario"] == "thaumbell":
        fixture = client.thaumaturge.Bell
        for label in fixture.FRAMES:
            screen, menu, cells = (("SealScreen", "seal", 45) if label in fixture.SEAL else
                                   ("GolemLogisticsScreen", "golem_logistics", 81))
            frame = report["frames"][label]
            owner = client.thaumaturge.PREFIX + "golem." + screen
            if (frame["screen"], frame["menu"], frame["slots"]) != (owner, "thaumaturge:" + menu, cells):
                raise RuntimeError(f"Wrong owner for {label}: {frame}")
            required[label] = owner
    if plan["scenario"] == "thaumconstruct":
        fixture = client.thaumaturge
        for label in fixture.Constructs.FRAMES:
            name = "construct-advanced" if label in fixture.TARGETS else label.removesuffix("-loaded")
            menu, owner = fixture.MACHINES[name]
            frame = report["frames"][label]
            screen = fixture.PREFIX + owner + "Screen"
            if (frame["screen"], frame["menu"], frame["slots"]) != (screen, "thaumaturge:" + menu, 41 if menu == "pech" else 37):
                raise RuntimeError(f"Wrong owner for {label}: {frame}")
            required[label] = screen
    if plan["scenario"] == "thaumcodex":
        fixture = client.thaumaturge.Codex
        required.update(fixture.VIEWERS)
        for name in fixture.HUD:
            frame = report["frames"][name]
            if (frame["screen"], frame["menu"]) != ("", "minecraft:inventory"):
                raise RuntimeError(f"Expected Thaumaturge HUD outside any screen for {name}: {frame}")
            required[name] = ""
    if plan["scenario"] == "thaumgear":
        sample = (output / "harness-glow.png").read_bytes()
        if sample[:8] != b"\x89PNG\r\n\x1a\n" or struct.unpack(">II", sample[16:24]) != (16, 1280):
            raise RuntimeError("Missing Thaumaturge harness animation samples")
        (client.EVIDENCE / "harness-glow.png").write_bytes(sample)
        for name in client.thaumaturge.Gear.FRAMES:
            menu, screen, slots = client.thaumaturge.DEVICES[name.removesuffix("-used")]
            frame = report["frames"][name]
            if (frame["menu"], frame["screen"], frame["slots"]) != (menu, screen, slots):
                raise RuntimeError(f"Unexpected handheld owner for {name}: {frame}")
            required[name] = screen
    if plan["scenario"] == "thaumaturge":
        fixture = client.thaumaturge
        for name in fixture.FRAMES:
            target = fixture.BLOCKS[fixture.EXTRA.get(name, name)]
            menu, screen, slots = fixture.route(target)
            frame = report["frames"][name]
            if (frame["block"], frame["menu"], frame["slots"], frame["screen"]) != (target, menu, slots, screen):
                raise RuntimeError(f"Unexpected Thaumaturge owner for {name}: {frame}")
            required[name] = screen
    if plan["scenario"] in ("apotheosis", "apothlatest"):
        for label, target in client.apotheosis.routes(plan["minecraft"]).items():
            names = [label, label + "-loaded"]
            names.extend(client.apotheosis.transaction_frames(label))
            if label in ("apoth-salvaging_table", "apoth-raven"):
                names.append(label + "-operated")
            if label == "apoth-gem_case":
                names.append(label + "-selected")
            if label == "apoth-vanilla":
                info = label + "-info"
                screen = target[3].rsplit(".", 1)[0] + ".EnchantingInfoScreen"
                frame = report["frames"][info]
                if (frame["block"], frame["menu"], frame["slots"], frame["screen"]) != (*target[:3], screen):
                    raise RuntimeError(f"Incorrect native information tab {frame}")
                required[info] = screen
            for name in names:
                frame = report["frames"][name]
                if (frame["block"], frame["menu"], frame["slots"], frame["screen"]) != target:
                    raise RuntimeError(f"Incorrect Apotheosis original {name}: {frame}")
                required[name] = target[3]
    if plan["scenario"] == "occultism":
        fixture = client.PANELS["occultism"]
        for key in fixture.blocks(plan["minecraft"]):
            required[key] = required[key + "-loaded"] = fixture.SCREENS[key]
    if plan["scenario"] in ("workshop", "refurbished"):
        prefix = SCREEN_PACKAGES["refurbished_furniture"]
        required.update({name: prefix + kind for name, kind in client.PANELS["workshop"].SCREENS.items()})
    if plan["scenario"] in ("appliances", "refurbished"):
        fixture = client.PANELS["appliances"]
        for label, kind in fixture.SCREENS.items():
            base = "appliance-" + label
            port = "fabricloader" in mods and base in fixture.BOOKS
            if port:
                required[base] = "com.mrcrayfish.furniture.refurbished.client.screen.Fabric"
            required[base] += kind + "Screen"
            required[base + "-switched"] = required[base]
            if not port and base in fixture.BOOKS:
                required[base + "-book"] = required[base]
        required["appliance-recycle_bin-withdrawn"] = required["appliance-recycle_bin"]
    if plan["scenario"] == "starlight":
        for label in required:
            required[label] += {"starlight-crate": "CrateScreen", "starlight-catalyst": "CrystalbornCatalystScreen"}.get(
                label, "AlloyFurnaceScreen")
        required.update({name: required[owner] for name, owner in client.starlight.PROCESS.items()})
        required.update(dict.fromkeys(client.starlight.CREATIVE, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"))
        for label, (item, screen) in client.starlight.PAGES.items():
            required[label] = SCREEN_PACKAGES["eternal_starlight"] + screen
            cell = report["frames"][label]
            if (cell["block"], cell["menu"], cell["slots"]) != ("eternal_starlight:" + item, "", 0):
                raise RuntimeError("Unexpected standalone Eternal Starlight screen " + label)
        for label in client.starlight.MERCHANT:
            required[label] = "net.minecraft.client.gui.screens.inventory.MerchantScreen"
            cell = report["frames"][label]
            if (cell["menu"], cell["slots"]) != ("minecraft:merchant", 39):
                raise RuntimeError("Unexpected Gatekeeper merchant " + label)
    if plan["scenario"] == "mekanism":
        pages = mekanism.pages(plan["minecraft"]) | mekanism.wireless_frames(plan["minecraft"])
        required.update({label: SCREEN_PACKAGES[menu_id.split(":")[0]] for label, menu_id in pages.items()})
        for name in mekanism.STRUCTURES:
            if name.startswith("mek-formed-logic-"):
                required[name + "-selected"] = SCREEN_PACKAGES["mekanismgenerators"]
        required["mek-smelter-panel"] = SCREEN_PACKAGES["mekanism"]
        # More Machine registers both of these menus with Mekanism's stock screen.
        for label in ("mek-mm-cnc_lathe", "mek-mm-cnc_rolling_mill"):
            required[label] = "mekanism.client.gui.machine.GuiElectricMachine"
    item_screens = {
        **client.rftools.ITEM_SCREENS,
        **ae2.REQUESTER_SCREENS,
        **sticks.SCREENS,
        **aenet.SCREENS,
        **aeflux.SCREENS,
        **dict.fromkeys(refined.ITEMS.values(), SCREEN_PACKAGES["refinedstorage"]),
        **dict.fromkeys(refined.ADDON_ITEMS.values(), SCREEN_PACKAGES["refinedstorage"]),
        **dict.fromkeys(refined.UNIVERSAL.values(), SCREEN_PACKAGES["refinedstorage"]),
        **dict.fromkeys(enderio.filters(plan["minecraft"]).values(), "com.enderio."),
        "energizedpower:inventory_charger": "me.jddev0.ep.screen.InventoryChargerScreen",
        "energizedpower:inventory_teleporter": "me.jddev0.ep.screen.InventoryTeleporterScreen",
        **(ae2.FORGE_WIRELESS if plan["minecraft"] == "1.20.1" else ae2.WIRELESS),
        **(ae2.FORGE_PARTS if plan["minecraft"] == "1.20.1" else ae2.PARTS),
        "advanced_ae:adv_pattern_encoder": ae2.ADVANCED + "AdvPatternEncoderScreen",
        "extendedae:config_modifier": "com.glodblock.github.extendedae.client.gui.GuiConfigModifier",
        "extendedae:pattern_modifier": "com.glodblock.github.extendedae.client.gui.GuiPatternModifier",
        "expatternprovider:pattern_modifier": "com.glodblock.github.extendedae.client.gui.GuiPatternModifier",
        "extendedae:void_cell": "com.glodblock.github.extendedae.client.gui.GuiVoidCell",
        "megacells:portable_cell_workbench": "gripe._90.megacells.client.screen.PortableCellWorkbenchScreen",
    }
    if plan["scenario"] == "endfilter":
        required["eio-coordinate"] = required["eio-printout"] = "com.enderio."
        if plan["minecraft"] == "1.21.1":
            required.update(dict.fromkeys(enderio.EXTENSIONS, SCREEN_PACKAGES["enderio"]))
        required.update(dict.fromkeys(enderio.SIGNALS, "com.enderio."))
        filters = enderio.filters(plan["minecraft"])
        required.update({name + "-loaded": item_screens[filters[name]]
                         for name in enderio.edited_filters(plan["minecraft"])})
    if plan["scenario"] == "aeemc":
        required.update(aeemc.SCREENS)
        item_screens.update(dict.fromkeys(plan["items"].values(), aeemc.BUS))
    requester = ae2.requester_actions(plan["minecraft"]) if "ae2-requester" in plan["blocks"] else {}
    if plan["scenario"] == "aerequests":
        requester.update(ae2.REQUESTER_CHANGES)
    required.update({label: ae2.REQUESTER_SCREENS[item] for label, item in requester.items()})
    if plan["scenario"] == "aefabric":
        item_screens.update(ae2.FABRIC_PARTS | ae2.FABRIC_WIRELESS)
        item_screens["extendedae:pattern_modifier"] = ae2.FABRIC_PREFIX + "client.gui.GuiPatternModifier"
        required.update({name: ae2.FABRIC_PREFIX + "client.gui." for name, block in plan["blocks"].items()
                         if block.startswith("extendedae:")})
        required.update(dict.fromkeys(ae2.FORGE_PAGES, item_screens["extendedae:pattern_modifier"]))
    if plan["scenario"] in ("reborn", "teamchisel"):
        fixture = client.PANELS[plan["scenario"]]
        item_screens[fixture.item] = fixture.screen
        required.update(dict.fromkeys(fixture.FRAMES, fixture.screen))
    if plan["scenario"] in ("chisel", "corelib"):
        fixture = client.PANELS["chisel"]
        item_screens[fixture.ITEM] = SCREEN_PACKAGES["simplemagnets"]
        equipped = plan["scenario"] == "chisel" or "trinkets" in mods or "trinkets_updated" in mods
        frames = fixture.FRAMES if equipped else fixture.BASE_FRAMES
        if "pack-chipped" in plan["items"]:
            frames = frames | client.corelib.addon_evidence("pack-chipped")[0]
        required.update(dict.fromkeys(frames, item_screens[fixture.ITEM]))
    if plan["scenario"] in ("atm10", "atm11"):
        client.patchouli.check_pack(plan["minecraft"], mods)
        required.update({label: spec[0] for label, spec in client.patchouli.PACK_SCREENS.items()})
        client.magnets.check_pack(mods)
        required.update(dict.fromkeys(client.magnets.PACK_FRAMES, SCREEN_PACKAGES["simplemagnets"]))
    if plan["scenario"] in ("magnets", "coils", "corelib"):
        fixture = client.coils if plan["scenario"] == "coils" else client.magnets
        item_screens.update(dict.fromkeys(fixture.ITEMS.values(), SCREEN_PACKAGES["simplemagnets"]))
        required.update(dict.fromkeys(fixture.FRAMES, SCREEN_PACKAGES["simplemagnets"]))
    if plan["scenario"] == "mekdevices":
        item_screens.update(mekanism.DEVICE_SCREENS)
        required.update(dict.fromkeys(("mek-module", "mek-options"), "mekanism.client.gui.GuiModuleTweaker"))
        robot = "mekanism.client.gui.robit.GuiRobit"
        required.update({"mek-robit": robot + "Main", "mek-robit-drop": robot + "Main"})
        required.update({label: robot + label.removeprefix("mek-robit-").title() for label in mekanism.ROBIT})
        required["mek-portable-frequency"] = "mekanism.client.gui.qio.GuiQIOItemFrequencySelect"
        required["mek-portable-return"] = "mekanism.client.gui.qio.GuiPortableQIODashboard"
        required[mekanism.CRAFTING] = required["mek-portable-return"]
    if plan["scenario"] == "circuitry":
        if "logic-table" in plan["blocks"]:
            for label, menu in client.circuitry.LOGIC_FRAMES.items():
                if report["frames"][label]["menu"] != menu:
                    raise RuntimeError(f"Unexpected editor for {label}")
                required[label] = SCREEN_PACKAGES["little_big_redstone"]
        if "pen-box" in plan["blocks"]:
            for label in client.circuitry.PEN_FRAMES:
                frame = report["frames"][label]
                if (frame["block"], frame["menu"]) != (client.circuitry.PEN, client.circuitry.menu(client.circuitry.PEN)):
                    raise RuntimeError(f"Lost control box editor during {label}")
                required[label] = SCREEN_PACKAGES["redstonepen"]
        for label, source in (plan["blocks"] | plan["items"]).items():
            frame = report["frames"][label]
            if frame["menu"] != client.circuitry.menu(source):
                raise RuntimeError(f"Unexpected circuit menu for {label}: {frame}")
        item_screens.update(dict.fromkeys(plan["items"].values(), SCREEN_PACKAGES["little_big_redstone"]))
    if plan["scenario"] == "oriparts":
        targets = client.oritech.peripherals(plan["minecraft"])
        required["ori-physical"] = client.oritech.SCREEN + "ItemFilterScreen"
        for label, target in (targets | {"ori-physical": targets["ori-filter"]}).items():
            frame = report["frames"][label]
            if (frame["block"], frame["menu"]) != target:
                raise RuntimeError(f"Unexpected Oritech peripheral for {label}: {frame}")
    if plan["scenario"] == "oritech":
        targets = client.oritech.routes(plan["minecraft"])
        tank = targets.get("ori-portable_tank") or targets["ori-small_tank_block"]
        pulverizer = targets.get("ori-pulverizer") or targets["ori-pulverizer_block"]
        charger = targets.get("ori-equipment_charger") or targets["ori-charger_block"]
        furnace = targets.get("ori-powered_furnace") or targets["ori-powered_furnace_block"]
        actions = {"ori-filled": tank, "ori-drained": tank, "ori-addons": pulverizer, "ori-equipped": charger}
        actions.update(dict.fromkeys(("ori-unpowered", "ori-smelted"), furnace))
        if plan["minecraft"] == "26.1.2":
            actions["ori-history"] = targets["ori-energy_transmission_pole"]
        required.update(dict.fromkeys(actions, client.oritech.SCREEN))
        for label, target in (targets | actions).items():
            frame = report["frames"][label]
            if (frame["block"], frame["menu"]) != target:
                raise RuntimeError(f"Unexpected Oritech menu for {label}: {frame}")
    if plan["scenario"] == "steves":
        vehicles = dict.fromkeys({client.steves.CART, client.steves.FREIGHT} | client.steves.TRIP,
                                 ("stevescarts:minecart",) * 2)
        required.update(dict.fromkeys(vehicles, client.steves.SCREEN + "GuiMinecart"))
        required["sc-grouped"] = client.steves.SCREEN + "GuiCargo"
        for label, target in (client.steves.ROUTES | vehicles | {"sc-grouped": client.steves.ROUTES["sc-cargo"]}).items():
            frame = report["frames"][label]
            if (frame["block"], frame["menu"]) != target:
                raise RuntimeError(f"Unexpected Steve's Carts menu for {label}: {frame}")
    if plan["scenario"] == "railedit":
        for label, (source, screen) in client.railcraft.editor_frames(plan["minecraft"]).items():
            frame = report["frames"][label]
            required[label] = screen
            if (frame["block"], frame["screen"], frame["menu"], frame["slots"]) != (source, screen, "", 0):
                raise RuntimeError("Wrong Railcraft standalone editor " + label)
    if plan["scenario"] == "railvoid":
        for label, block in client.railcraft.VoidChest.BLOCKS.items():
            frame = report["frames"][label]
            required[label] = "net.minecraft.client.gui.screens.inventory.ContainerScreen"
            if (frame["block"], frame["menu"], frame["slots"]) != (block, "minecraft:generic_9x3", 63):
                raise RuntimeError("Wrong native Void Chest comparison " + label)
    if plan["scenario"] == "railfleet":
        for label, menu in client.railcraft.carts(plan["minecraft"]).items():
            required[label] = client.railcraft.SCREEN
            frame = report["frames"][label]
            if (frame["block"], frame["menu"]) != (menu, menu):
                raise RuntimeError(f"Unexpected Railcraft vehicle for {label}: {frame}")
    if plan["scenario"] == "railcraft":
        required["rail-filter"] = client.railcraft.SCREEN + "detector.ItemDetectorScreen"
        required["rail-water"] = client.railcraft.SCREEN + "FluidManipulatorScreen"
    if plan["scenario"] in ("railcraft", "railworks"):
        for label, target in client.railcraft.routes(plan["minecraft"], plan["scenario"]).items():
            frame = report["frames"][label]
            if (frame["block"], frame["menu"]) != target:
                raise RuntimeError(f"Unexpected Railcraft station for {label}: {frame}")
    if plan["scenario"] in ("iefactory", "iejobs"):
        for label, target in client.engineering.machines(plan["minecraft"], plan["scenario"]).items():
            frame = report["frames"][label]
            if (frame["block"], frame["menu"]) != target:
                raise RuntimeError(f"Unexpected Immersive Engineering multiblock for {label}: {frame}")
        for label, block in client.engineering.toggles(plan["minecraft"], plan["scenario"]).items():
            required[label] = client.engineering.SCREEN + block.title() + "Screen"
            if report["frames"][label]["menu"] != "immersiveengineering:" + block:
                raise RuntimeError(f"Wrong multiblock for {label}")
        if plan["scenario"] == "iefactory":
            for name in client.engineering.ALLOY:
                required[name] = client.engineering.SCREEN + "AlloySmelterScreen"
                if report["frames"][name]["menu"] != "immersiveengineering:alloysmelter":
                    raise RuntimeError(f"Wrong active alloy smelter for {name}")
        if plan["scenario"] == "iejobs":
            required["ie-jei"] = "mezz.jei.gui.recipes.RecipesGui"
            required["ie-jei-preview"] = client.engineering.SCREEN + "AssemblerScreen"
            for name in ("ie-jei", "ie-jei-preview"):
                if report["frames"][name]["menu"] != "immersiveengineering:assembler":
                    raise RuntimeError(f"Wrong JEI target for {name}")
    if plan["scenario"] == "engineering":
        for label, (item, _, screen) in client.engineering.HELD.items():
            item_screens[client.engineering.MOD + ":" + item] = client.engineering.SCREEN + screen
        if report["frames"]["ie-item-dual"]["slots"] != 52:
            raise RuntimeError("Both eight-slot IE cylinders must open together")
        required.update(dict.fromkeys(client.engineering.CONTROLS, client.engineering.SCREEN + "ItemBatcherScreen"))
        required["ie-charge"] = client.engineering.SCREEN + "CircuitTableScreen"
        required["ie-cart"] = client.engineering.SCREEN + "CrateScreen"
        cart = report["frames"]["ie-cart"]
        if (cart["block"], cart["menu"], cart["slots"]) != (
                "immersiveengineering:minecart_woodencrate", "immersiveengineering:woodencrate", 63):
            raise RuntimeError(f"Unexpected crate cart menu: {cart}")
        if plan["minecraft"] == "1.21.1":
            required["ie-rename"] = client.engineering.SCREEN + "CrateScreen$StandardCrate"
        for label in client.engineering.CONTROLS:
            frame = report["frames"][label]
            if frame["menu"] != client.engineering.MENUS["ie-item_batcher"] or frame["slots"] != 54:
                raise RuntimeError(f"Unexpected Item Batcher editor for {label}: {frame}")
        for label, menu in client.engineering.MENUS.items():
            frame = report["frames"][label]
            if (frame["block"], frame["menu"]) != (plan["blocks"][label], menu):
                raise RuntimeError(f"Unexpected Immersive Engineering station for {label}: {frame}")
    if plan["scenario"] == "colony":
        colony = client.colony
        required["colony-variant"] = required["colony-gate"] = colony.SCREENS["domum_ornamentum"]
        for label in (*colony.BLOCKS, "colony-variant", "colony-gate", "colony-rack-stored", "colony-grave-stored"):
            owner = "colony-cutter" if label in ("colony-variant", "colony-gate") else label.removesuffix("-stored")
            if label.endswith("-stored"):
                required[label] = colony.SCREENS["minecolonies"]
            frame = report["frames"][label]
            if (frame["block"], frame["menu"]) != (colony.BLOCKS[owner], colony.MENUS[owner]) or frame["slots"] <= 36:
                raise RuntimeError(f"Unexpected colony inventory for {label}: {frame}")
        for label, source in colony.BLOCK_UI.items():
            required[label] = "com.ldtteam.blockui.BOScreen"
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != (source, "", 0):
                raise RuntimeError(f"Unexpected BlockUI owner for {label}: {frame}")
        for kind, editor in (("crafting", "crafting"), ("hay", "crafting"), ("smelting", "furnace")):
            menu = colony.SETTLEMENT["colony-" + editor]
            for suffix in ("", "-preview"):
                label = "colony-jei-" + kind + suffix
                required[label] = colony.SCREENS["minecolonies"] if suffix else "mezz.jei.gui.recipes.RecipesGui"
                frame = report["frames"][label]
                if (frame["block"], frame["menu"]) != (menu, menu) or frame["slots"] <= 36:
                    raise RuntimeError(f"Unexpected colony lesson owner for {label}: {frame}")
        extra = {owner + "-stored": colony.SETTLEMENT[owner] for owner in ("colony-building", "colony-citizen")}
        extra["colony-result"] = colony.SETTLEMENT["colony-crafting"]
        for label, menu in (colony.SETTLEMENT | extra).items():
            required[label] = colony.SCREENS["minecolonies"]
            frame = report["frames"][label]
            if frame["menu"] != menu or frame["slots"] <= 0:
                raise RuntimeError(f"Unexpected settlement screen for {label}: {frame}")
    if plan["scenario"] in ("fieldnet", "fieldchem"):
        item_screens.update(dict.fromkeys(plan["items"].values(), "com.benbenlaw.routers.screen.ConfigScreen"))
        if plan["scenario"] == "fieldnet":
            for label, source in client.fieldnet.selectors(plan["minecraft"]).items():
                required[label] = "com.benbenlaw.routers.screen.ConfigScreen"
                frame = report["frames"][label]
                if (frame["block"], frame["menu"], frame["slots"]) != (source, "", 0):
                    raise RuntimeError("Unexpected standalone router selector " + label)
            for label, source in client.fieldnet.CONSOLES.items():
                frame = report["frames"][label]
                expected = report["frames"][source.replace(":", "-")]
                if (frame["block"], frame["menu"], frame["slots"]) != (source, source, expected["slots"]):
                    raise RuntimeError(f"Unexpected MFFS console during {label}: {frame}")
                required[label] = expected["screen"]
        routes = client.fieldnet.frames if plan["scenario"] == "fieldnet" else client.fieldnet.pages
        for label, menu in routes(plan["minecraft"]).items():
            frame = report["frames"][label]
            if frame["menu"] != menu:
                raise RuntimeError(f"Unexpected router page for {label}: {frame}")
            required[label] = "com.benbenlaw.routers.screen."
        for label, source in client.PANELS[plan["scenario"]].blocks(plan["minecraft"]).items():
            frame = report["frames"][label]
            if (frame["block"], frame["menu"]) != (source, client.fieldnet.menu(source)):
                raise RuntimeError(f"Unexpected controller menu for {label}: {frame}")
    if "ap-inventory" in plan["blocks"]:
        if plan["scenario"] == "atm10" and mods.get("advancedperipherals") != client.automation.PACK_RELEASE:
            raise RuntimeError("Unexpected Advanced Peripherals release")
        for label in ("ap-inventory", *client.automation.CARD_STATES):
            frame = report["frames"][label]
            required[label] = client.automation.AP
            if (frame["block"], frame["menu"], frame["slots"]) != (
                    plan["blocks"]["ap-inventory"], client.automation.INVENTORY, 37):
                raise RuntimeError(f"Unexpected Inventory Manager source or slots for {label}: {frame}")
    if plan["scenario"] in ("automation", "factory"):
        automation = client.automation
        mc = plan["minecraft"]
        item_screens.update(dict.fromkeys(automation.items(mc).values(), automation.AP + "client.screens.SmartGlassesScreen"))
        required["sfm-label"] = "ca.teamdman.sfm.client.screen.LabelGunScreen"
        frame = report["frames"]["sfm-label"]
        if (frame["block"], frame["menu"], frame["slots"]) != ("sfm:labelgun", "", 0):
            raise RuntimeError("Unexpected Label Gun source or owner")
        pages = {**automation.PAGES, **automation.PROGRAM, "sfm-take": automation.SFM}
        required.update(pages)
        sources = plan["blocks"] | automation.items(mc) | dict.fromkeys(pages, automation.MANAGER)
        sources.pop("ap-inventory", None)
        if "ap-glasses" in sources:
            required.update(dict.fromkeys(automation.GLASSES_STATES, item_screens[sources["ap-glasses"]]))
            sources.update(dict.fromkeys(automation.GLASSES_STATES, sources["ap-glasses"]))
            for label in automation.KEYBOARD_STATES:
                keyboard = label == "ap-keyboard"
                required[label] = (automation.AP + "client.screens.KeyboardScreen" if keyboard
                                   else SCREEN_PACKAGES["computercraft"] + "ComputerScreen")
                sources[label] = "advancedperipherals:keyboard" if keyboard else "computercraft:computer_normal"
        for label, source in sources.items():
            frame = report["frames"][label]
            if (frame["block"], frame["menu"]) != (source, automation.menu(label)):
                raise RuntimeError(f"Unexpected automation source or menu for {label}: {frame}")
            slots = {automation.GLASSES: 83, "advancedperipherals:keyboard_container": 0, "computercraft:computer": 9}
            if frame["slots"] != slots.get(frame["menu"], 37):
                raise RuntimeError(f"Unexpected automation slot count for {label}: {frame}")
    if plan["scenario"] == "idnet":
        item_screens.update({item: screen for item, (_, screen) in client.idnet.TOOLS.items()})
        for label, (menu, screen) in client.idnet.pages(plan["minecraft"]).items():
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["screen"]) != (client.idnet.CABLE, menu, screen):
                raise RuntimeError(f"Wrong mounted child page for {label}: {frame}")
            required[label] = screen
        routes = client.idnet.routes(plan["minecraft"])
        for child, parent in client.idnet.interactions(plan["minecraft"]).items():
            routes[child] = routes[parent]
        for label, (block, menu, screen) in routes.items():
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["screen"]) != (block, menu, screen):
                raise RuntimeError(f"Wrong cable part, menu or screen for {label}: {frame}")
            required[label] = screen
    if plan["scenario"] == "evil":
        item_screens.update(dict.fromkeys(client.evil.ITEMS.values(), client.evil.PACKAGE))
        required.update(dict.fromkeys(client.evil.PAGES, client.evil.PACKAGE))
        required.update(dict.fromkeys(client.evil.CRAFTING, client.evil.PACKAGE))
    if "evil-blood_infuser" in plan["blocks"]:
        for label in ("evil-blood_infuser", *client.evil.INFUSION):
            required[label] = client.evil.PACKAGE + "BloodInfuser"
    if plan["scenario"] == "dynamics":
        item_screens.update(dict.fromkeys(client.dynamics.ITEMS.values(), client.dynamics.PACKAGE))
        required.update(dict.fromkeys(client.dynamics.ACTIONS, client.dynamics.PACKAGE))
        required.update(dict.fromkeys(client.dynamics.PAGES, client.dynamics.PACKAGE))
    if plan["scenario"] == "modular":
        devices = client.modular.items(plan["minecraft"])
        item_screens.update({item: screen for item, (_, screen) in devices.items()})
        required.update(dict.fromkeys(client.modular.ROUTER_STEPS, SCREEN_PACKAGES["modularrouters"]))
        required.update(client.modular.DIALOGS)
        if plan["minecraft"] != "1.20.1":
            required.update(dict.fromkeys(("mr-inspect-overflow", "mr-inspect-scroll"), client.modular.DIALOGS["mr-inspect"]))
        required.update(dict.fromkeys((*client.modular.FILTER_STEPS, *client.modular.INSTALLED, *client.modular.RETURN),
                                     devices[client.modular.PULLER][1]))
        required.update(dict.fromkeys((*client.modular.MOD_STEPS, *client.modular.NESTED),
                                      devices[client.modular.BASE + "mod_filter"][1]))
        required.update(dict.fromkeys(client.modular.TAG_STEPS, devices[client.modular.BASE + "tag_filter"][1]))
        required.update({label: devices[item][1] for label, item in client.modular.CHEMICAL.items() if item in devices})
    if plan["scenario"] == "bumblezone":
        root = SCREEN_PACKAGES["the_bumblezone"]
        item_screens[client.bumblezone.CASE] = root + "BuzzingBriefcaseScreen"
        for label in set(client.bumblezone.MENUS) | client.bumblezone.FRAMES:
            kind = label.split("-")[1]
            required[label] = root + {"case": "BuzzingBriefcaseScreen", "flower": "CrystallineFlowerScreen",
                                      "cocoon": "StrictChestScreen"}[kind]
        inventory = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        required["essence-inventory"] = inventory
        world = {"essence-hud", "essence-clear"}
        if plan["minecraft"] != "1.20.1" and "fabricloader" not in mods:
            required["hive-loading"] = "net.minecraft.client.gui.screens." + (
                "ReceivingLevelScreen" if plan["minecraft"] == "1.21.1" else "LevelLoadingScreen")
            required["hive-inventory"] = inventory
            world.add("hive-arrival")
        for label in world:
            required[label] = ""
            if report["frames"][label]["screen"] or report["frames"][label]["menu"] != "minecraft:inventory":
                raise RuntimeError(f"Unexpected Bumblezone overlay context for {label}")
    if plan["scenario"] in client.DUNGEON_STORAGE:
        required.update(dict.fromkeys(client.DUNGEON_STORAGE[plan["scenario"]],
                                      "net.minecraft.client.gui.screens.inventory.ContainerScreen"))
    if plan["scenario"] in ("aether", "aetherii"):
        required.update(client.aether.libraries(plan["minecraft"]))
        expected = "aether_ii:ambrosium_shard" if plan["scenario"] == "aetherii" else "aether:skyroot_axe"
        ability = report["frames"]["nitrogen-ability"]
        if (ability["block"], ability["menu"], ability["slots"]) != (expected, "minecraft:inventory", 46):
            raise RuntimeError("Unexpected Nitrogen ability owner")
        if report["frames"]["cumulus-title"]["screen"] != report["frames"]["cumulus-return"]["screen"]:
            raise RuntimeError("Cumulus did not return to the original menu")
    if plan["scenario"] == "aether":
        required.update(client.vessels.native(plan["minecraft"], ("skyroot",)))
        item_screens[client.aether.BOOK] = SCREEN_PACKAGES["aether"] + "LoreBookScreen"
        required.update(dict.fromkeys(client.aether.PAGES, item_screens[client.aether.BOOK]))
        required.update(dict.fromkeys(client.aether.CYCLES, SCREEN_PACKAGES["aether"]))
    if plan["scenario"] == "aetherii":
        required.update(dict.fromkeys(aetherii.CYCLES, SCREEN_PACKAGES["aether_ii"]))
        required.update(dict.fromkeys(aetherii.FORGE, SCREEN_PACKAGES["aether_ii"] + "ArkeniumForgeScreen"))
        required.update(aetherii.BOOK)
        required["aetherii-inventory"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        required["aetherii-resumed"] = required["aetherii-guidebook"]
        required["aetherii-back"] = required["aetherii-inventory"]
    if plan["scenario"] in ("aether", "cloudcurios"):
        required["cloud-inventory"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        cloud = "AccessoriesScreen" if plan["minecraft"] == "1.20.1" else "AetherAccessoriesScreen"
        required.update(dict.fromkeys(("cloud-open", "cloud-ring"), SCREEN_PACKAGES["aether"] + cloud))
        if "accessories" in mods or plan["scenario"] == "cloudcurios":
            provider = "wearables-open" if "accessories" in mods else "wearables-curios"
            required["cloud-provider"] = client.wearables.native(plan["minecraft"], mods)[provider]
    if plan["scenario"] == "aearcane":
        item_screens.update(aearcane.SCREENS)
        required.update({label: aearcane.SCREENS[item] for label, item in aearcane.ACTIONS.items()})
        required.update(dict.fromkeys(aearcane.SCANS, aearcane.WIRELESS + "ArcaneWTScreen"))
        required["ae2-essentia-hover"] = aekeys.TERMINAL
        required.update(dict.fromkeys(("ae2-arcane-primal", "ae2-arcane-available"),
                                      SCREEN_PACKAGES["appliedthaumaturge"]))
    if plan["scenario"] == "aura":
        for name, menu in client.aura.MENUS.items():
            required[name] = client.aura.SCREEN
            frame = report["frames"][name]
            if (frame["menu"], frame["block"], frame["slots"]) != (menu, menu, 63):
                raise RuntimeError(f"Wrong Nature's Aura route for {name}: {frame}")
        required["aura-book"] = client.aura.GUIDE
        book = report["frames"]["aura-book"]
        if (book["menu"], book["block"], book["slots"]) != ("", "naturesaura:book", 0):
            raise RuntimeError(f"Wrong Nature's Aura guide route: {book}")
    if plan["scenario"] == "astral":
        module = client.astral
        for label in module.WORLD | {"astral-inventory"}:
            required[label] = "" if label in module.WORLD else "net.minecraft.client.gui.screens.inventory.InventoryScreen"
            frame = report["frames"][label]
            if frame["menu"] != "minecraft:inventory" or frame["slots"] != 46 or frame["screen"] != required[label]:
                raise RuntimeError(f"Unexpected Astral Sorcery preview frame {label}: {frame}")
        sources = {
            "astral-tome": ("tome.Tome", module.TOME, "", 0),
            "astral-pages": ("container.ScreenContainerTomePapers", module.TOME, module.PAPERS, 37),
            "astral-paper": ("ScreenConstellationPaper", module.PAPER, "", 0),
        }
        for label, block in module.BLOCKS.items():
            tier = label.removeprefix("astral-")
            for name in label, label + "-grid":
                sources[name] = ("container.altar.ScreenContainerAltar" + tier.title(), block, block, module.SLOTS[tier])
            if tier in ("luminance", "radiance"):
                sources[label + "-focused"] = sources[label]
        sources["astral-expanded"] = (*sources["astral-resonance"][:3], 69)
        for name, (screen, source, menu, slots) in sources.items():
            required[name] = module.ROOT + screen
            frame = report["frames"][name]
            if (frame["block"], frame["menu"], frame["slots"]) != (source, menu, slots):
                raise RuntimeError(f"Wrong Astral Sorcery route or slots for {name}: {frame}")
    if plan["scenario"] in ("ftb", "esm", "trashslot"):
        name = plan["scenario"] + "-inventory"
        frame = report["frames"][name]
        if (frame["menu"], frame["slots"]) != ("minecraft:inventory", 46):
            raise RuntimeError("Unexpected inventory behind " + name)
        required[name] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
    if plan["scenario"] == "ftb":
        if mods.get("ftbranks") != client.ftb.RANKS[plan["minecraft"]]:
            raise RuntimeError("Unexpected native FTB Ranks release")
        if mods.get("ftbxmodcompat") != client.ftb.XMOD[plan["minecraft"]]:
            raise RuntimeError("Unexpected native FTB XMod Compat release")
        required.update(dict.fromkeys(client.ftb.JEI_PAGES, "mezz.jei.gui.recipes.RecipesGui"))
        if "jade" in mods:
            required.update(dict.fromkeys(client.ftb.BARRIER_FRAMES, ""))
            required.update(dict.fromkeys(client.ftb.JADE_LOOKUPS, "mezz.jei.gui.recipes.RecipesGui"))
            required["jade-quest-book"] = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"
        required["ftb-reward-detail"] = ("dev.ftb.mods.ftblibrary.ui.ScreenWrapper"
                                         if plan["minecraft"] in ("1.20.1", "1.21.1")
                                         else "dev.ftb.mods.ftblibrary.client.gui.widget.ScreenWrapper")
        required.update(dict.fromkeys(client.ftb.RANK_FRAMES, "net.minecraft.client.gui.screens.ChatScreen"))
        if plan["minecraft"] == "1.20.1":
            required.update(dict.fromkeys(client.ftb.ULTIMINE_FRAMES, ""))
        for name in ("ftb-trash", "ftb-trash-filled", "ftb-trash-empty"):
            frame = report["frames"][name]
            if (frame["menu"], frame["slots"]) != ("minecraft:generic_9x4", 72):
                raise RuntimeError(f"Wrong FTB Essentials disposal menu for {name}: {frame}")
            required[name] = "net.minecraft.client.gui.screens.inventory.ContainerScreen"
    if plan["scenario"] in ("fts", "atm10", "atm11"):
        if plan["scenario"] != "fts" and mods.get("ftbfiltersystem") != client.fts.PROFILES[plan["minecraft"]][1]["ftbfiltersystem"]:
            raise RuntimeError("Unexpected FTB Filter System release")
        for label, screen in client.fts.SCREENS.items():
            frame = report["frames"][label]
            required[label] = screen
            if (frame["block"], frame["menu"], frame["slots"]) != (client.fts.ITEM, "", 0):
                raise RuntimeError(f"Wrong FTB Smart Filter route for {label}: {frame}")
    if plan["scenario"] in ("amendments", "atm10"):
        if plan["scenario"] == "atm10" and mods.get("amendments") != client.amendments.PROFILES[plan["minecraft"]][1]:
            raise RuntimeError("Unexpected Amendments lectern release")
        for label in client.amendments.FRAMES:
            frame = report["frames"][label]
            required[label] = (client.amendments.SIGNER if label == "amendments-title"
                               and plan["minecraft"] == "26.1.2" else client.amendments.BOOK)
            if (frame["block"], frame["menu"], frame["slots"]) != ("minecraft:lectern", "amendments:lectern_edit", 1):
                raise RuntimeError(f"Wrong writable-book route for {label}: {frame}")
    if plan["scenario"] in ("trainingdummy", "dummysolo"):
        for label in client.trainingdummy.FRAMES:
            frame = report["frames"][label]
            required[label] = "com.trainingdummy.client.DummyScreen"
            if (frame["block"], frame["menu"]) != (client.trainingdummy.SPAWNER, client.trainingdummy.MENU):
                raise RuntimeError(f"Wrong dummy opening route for {label}: {frame}")
            if frame["slots"] < 42 or plan["scenario"] == "dummysolo" and frame["slots"] != 42:
                raise RuntimeError(f"Unexpected dummy equipment for {label}: {frame}")
    if plan["scenario"] == "collectors":
        fixture = client.collectors
        for label in fixture.FRAMES:
            basic = label.startswith("collector-basic")
            required[label] = SCREEN_PACKAGES["itemcollectors"] + ("WidgetScreen" if basic else "WidgetContainerScreen")
            expected = (fixture.BASIC, "", 0) if basic else (fixture.ADVANCED, fixture.MENU, 45)
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != expected:
                raise RuntimeError(f"Unexpected Item Collectors route for {label}: {frame}")
    if client.hosted.guide_book(plan["scenario"], plan["minecraft"], expected):
        required.update(client.hosted.GUIDEME)
    if plan["scenario"] == "workbenches":
        platform = "fabric" if "fabricloader" in expected else client.loader_for(plan["minecraft"])
        for label, (block, menu, screen) in client.workbenches.routes(plan["minecraft"], platform).items():
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["screen"]) != (block, menu, screen):
                raise RuntimeError(f"Unexpected workbench in {label}: {frame}")
            required[label] = screen
            if label == client.workbenches.SAW:
                required[label + "-scroll"] = screen
                if plan["minecraft"] == "26.1.2":
                    required[label + "-filter"] = screen
                required.update(dict.fromkeys((label + "-recipes", label + "-selected", label + "-result"), screen))
            elif label == client.workbenches.MASON:
                required["mason-variants"] = screen
    if plan["scenario"] in ("pantry", "atm10"):
        platform = "fabric" if "fabricloader" in expected else client.loader_for(plan["minecraft"])
        if plan["scenario"] == "atm10":
            client.pantry.check_pack(mods)
            pantry_routes = client.pantry.atm10()
        else:
            pantry_routes = client.pantry.routes(plan["minecraft"], platform)
        if "host-supp-safe" in plan["blocks"]:
            for label, screen in client.pantry.EDITORS.items():
                key = label.removeprefix("edit-")
                if key == "way_sign" and plan["minecraft"] == "1.20.1":
                    key = "sign_post"
                required[label] = "net.mehvahdjukaar.supplementaries.client.screens." + screen
                actual = report["frames"][label]
                if (actual["menu"], actual["slots"], actual["block"]) != ("", 0, "supplementaries:" + key):
                    raise RuntimeError(f"Unexpected Supplementaries editor for {label}: {actual}")
            required.update(dict.fromkeys(("red-merchant", "red-merchant-pay"),
                                          "net.mehvahdjukaar.supplementaries.client.screens.RedMerchantScreen"))
        for label, (block, menu, screen) in pantry_routes.items():
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["screen"].split(".")[-1]) != (block, menu, screen):
                raise RuntimeError(f"Unexpected original screen for {label}: {frame}")
            required[label] = frame["screen"]
            if label in {"host-supp-present", "host-supp-trapped_present"}:
                required[label + "-action"] = frame["screen"]
            if label == "host-supp-present":
                required.update(dict.fromkeys(("gift-note", "gift-reopened"), frame["screen"]))
            if label == "host-supp-cannon":
                required["cannon-power"] = frame["screen"]
            if label == "host-supp-notice_board":
                required[label + "-product"] = frame["screen"]
            if label == "host-cabinet":
                required.update(dict.fromkeys(("host-cabinet-action", "cabinet-tooltip"), frame["screen"]))
                if frame["slots"] != 63:
                    raise RuntimeError(f"Unexpected native cabinet grid: {frame}")
            if label == "host-rice" and plan["scenario"] == "pantry":
                required["host-effects-hud"] = ""
                required["host-effects-inventory"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
                if report["frames"]["host-effects-hud"]["screen"]:
                    raise RuntimeError("Expected unobstructed Farmer's Delight HUD")
                if plan["minecraft"] not in ("1.20.1", "1.21.1"):
                    required.update(dict.fromkeys(("soup-book-open", "soup-book-ghost"), frame["screen"]))
                for sign, editor in client.pantry.signs(plan["minecraft"]).items():
                    required[sign] = editor
                    actual = report["frames"][sign]
                    if (actual["menu"], actual["slots"], actual["block"]) != ("", 0, client.pantry.CANVAS[sign]):
                        raise RuntimeError(f"Unexpected native canvas sign for {sign}: {actual}")
            if label == "host-rice":
                required.update(dict.fromkeys(("host-rice-working", "host-rice-product", "pot-book-open",
                                              "pot-book-ghost"), frame["screen"]))
    if plan["scenario"] == "hosted":
        platform = "fabric" if "fabricloader" in expected else client.loader_for(plan["minecraft"])
        if "herbsandharvest" in expected:
            required.update(dict.fromkeys(client.hosted.GUIDE_FRAMES, "com.mamailes.herbsandharvest.book.HHGuideBookScreen"))
        if "host-infuser" in plan["blocks"]:
            for label in client.hosted.infuser_frames(plan["minecraft"]):
                required[label] = required["host-infuser"]
                if report["frames"][label]["menu"] != "undergarden:infuser":
                    raise RuntimeError(f"Unexpected Infuser recipe book owner for {label}")
        if "undergarden" in expected:
            required["host-effects-hud"] = ""
            required["host-effects-inventory"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
            if report["frames"]["host-effects-hud"]["screen"]:
                raise RuntimeError("Expected unobstructed Undergarden HUD")
        for label, (block, menu, screen) in client.hosted.routes(plan["minecraft"], platform).items():
            frame = report["frames"][label]
            if plan["minecraft"] in ("1.20.1", "1.21.1") and block.startswith("morered:"):
                required[label] = "commoble.morered.client."
            if (frame["block"], frame["menu"], frame["screen"].split(".")[-1], frame["slots"]) != (
                    block, menu, screen, client.hosted.slots(label, plan["minecraft"])):
                raise RuntimeError(f"Unexpected original screen for {label}: {frame}")
            if label == "host-solder":
                for action in ("solder-result", "solder-bulk"):
                    required[action] = frame["screen"]
                    if any(report["frames"][action][key] != frame[key] for key in ("block", "menu", "screen", "slots")):
                        raise RuntimeError(f"Soldering screen changed during {action}")
            for product in client.hosted.product_frames(label):
                required[product] = frame["screen"]
                if report["frames"][product]["menu"] != menu:
                    raise RuntimeError(f"Unexpected original product menu for {product}")
    if plan["scenario"] == "disenchant":
        table = client.disenchant
        version = plan["minecraft"]
        loader = "fabric" if "fabricloader" in expected else client.loader_for(version)
        for name in table.blocks(version):
            required[name] = table.screen(version, loader, name)
            menu = table.MANUAL if version.startswith("1.") and name == "det-manual" else table.TABLE
            frame = report["frames"][name]
            if (frame["block"], frame["menu"], frame["slots"]) != (table.TABLE, menu, 39):
                raise RuntimeError(f"Unexpected Dis-Enchanting Table for {name}: {frame}")
    if plan["scenario"] == "disposal":
        for label, block in client.disposal.BLOCKS.items():
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != (
                    block, block + "_container", client.disposal.SLOTS[label.removeprefix("bin-")]):
                raise RuntimeError(f"Unexpected disposal menu for {label}: {frame}")
        for label, block in client.disposal.CHARGERS.items():
            required[label] = client.disposal.WIDGET
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != (block, "", 0):
                raise RuntimeError(f"Unexpected standalone charger widget for {label}: {frame}")
    if plan["scenario"] == "fishing":
        required["fish-equipped"] = client.fishing.BOX[1]
        required.update(dict.fromkeys(client.fishing.BOAT_FRAMES, client.fishing.BOX[1]))
        required.update(dict.fromkeys(client.fishing.JOURNAL_FRAMES, client.fishing.ROUTES["fish-stand"][1]))
        required.update(dict.fromkeys(client.fishing.SALES, client.fishing.ROUTES["fish-bin"][1]))
    if plan["scenario"] == "vitae":
        for label, source in {**client.vitae.BLOCKS, **client.vitae.ITEMS}.items():
            menu, screen = client.vitae.route(label)
            if label in client.vitae.ITEMS:
                item_screens[source] = screen
            frame = report["frames"][label]
            required[label] = screen
            if (frame["block"], frame["menu"], frame["screen"]) != (source, menu, screen):
                raise RuntimeError(f"Unexpected Neo Vitae route for {label}: {frame}")
    platform = "fabric" if "fabricloader" in expected else client.loader_for(plan["minecraft"])
    for label, source in createfly.ponder_scenes(plan["scenario"], plan["minecraft"], platform).items():
        publisher = "net.createmod" if plan["scenario"] in ("create", "technica", "kinetic", "dragonworks", "dragonpack") else "com.zurrtum.create.client"
        if plan["scenario"] == "scriptponder":
            required[label] = ("com.simibubi.create.foundation.ponder.ui.PonderUI" if platform == "fabric"
                               else "net.createmod.ponder.foundation.ui.PonderUI")
        else:
            required[label] = publisher + ".ponder.foundation.ui.PonderUI"
        required[label + "-hover"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        for name, menu, slots in ((label, "", 0), (label + "-hover", "minecraft:inventory", 46)):
            frame = report["frames"][name]
            if (frame["block"], frame["menu"], frame["slots"]) != (source, menu, slots):
                raise RuntimeError(f"Unexpected Create Fly scene for {name}: {frame}")
    if plan["scenario"] == "flyjei":
        for label in ("fly-drain", "fly-goggles"):
            required[label] = ""
            frame = report["frames"][label]
            if (frame["block"], frame["screen"], frame["menu"], frame["slots"]) != (
                    "create_enchantment_industry:grindstone_drain", "", "minecraft:inventory", 46):
                raise RuntimeError(f"Unexpected Fly HUD state for {label}: {frame}")
    if plan["scenario"] in createfly.PAGES:
        for label, source in createfly.PAGES[plan["scenario"]].items():
            required[label] = "mezz.jei.gui.recipes.RecipesGui"
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != (source, "", 0):
                raise RuntimeError(f"Unexpected Fly recipe page for {label}: {frame}")
    if plan["scenario"] == "blazeguide":
        guide = client.blazeguide
        item_screens[guide.ITEM] = guide.SCREEN
        for label in guide.FRAMES:
            frame = report["frames"][label]
            required[label] = guide.SCREEN
            source = "create_enchantment_industry:blaze_enchanter" if label in guide.MACHINE else guide.ITEM
            if (frame["block"], frame["menu"], frame["slots"]) != (source, guide.MENU, 37):
                raise RuntimeError("Unexpected enchantment guide " + str(frame))
    if plan["scenario"] in ("create", "fly"):
        root = client.create.ROOT if plan["scenario"] == "create" else createfly.ROOT
        for label, (source, menu, screen) in (createfly.BLOCKS | createfly.ITEMS).items():
            frame = report["frames"][label]
            required[label] = root + screen
            if label in createfly.ITEMS:
                item_screens["create:" + source] = required[label]
            if (frame["block"], frame["menu"], frame["screen"]) != (
                    "create:" + source, "create:" + menu, required[label]):
                raise RuntimeError(f"Unexpected Create route for {label}: {frame}")
    if plan["scenario"] == "coven":
        platform = "fabric" if "fabricloader" in expected else client.loader_for(plan["minecraft"])
        routes = client.witchery.machines(platform)
        for label in (*routes, *client.witchery.ACTIVE):
            owner = client.witchery.ACTIVE.get(label, label)
            block, menu, screen = routes[owner]
            frame = report["frames"][label]
            required[label] = client.witchery.SCREENS + screen
            if (frame["block"], frame["menu"], frame["screen"], frame["slots"]) != (
                    block, menu, required[label], client.witchery.SLOTS[owner]):
                raise RuntimeError(f"Unexpected {platform} Witchery route for {label}: {frame}")
    if plan["scenario"] == "milive":
        base = "mi-reactor"
        for label in (base, *client.miaddons.REACTOR, "mi-reactor-filled"):
            required[label] = client.miaddons.screen(base, plan["minecraft"])
            frame = report["frames"][label]
            if (frame["menu"], frame["block"], frame["slots"]) != (client.miaddons.menu(base),
                    client.miaddons.BLOCKS[base], report["frames"][base]["slots"]):
                raise RuntimeError("Wrong MI live reactor " + label)
    if plan["scenario"] == "mijei":
        for label, base in (("mi-ghost", "mi-ghost"), ("mi-lock-applied", "mi-ghost"),
                            ("mi-wiremill", "mi-wiremill"), ("mi-wire", "mi-wiremill"), ("mi-wire-locked", "mi-wiremill")):
            required[label] = ("mezz.jei.gui.recipes.RecipesGui" if label == "mi-wire"
                               else client.miaddons.screen(base, plan["minecraft"]))
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != (
                    client.miaddons.JEI_BLOCKS[base], client.miaddons.menu(base), report["frames"][base]["slots"]):
                raise RuntimeError("Unexpected MI lock owner " + label)
    if plan["scenario"] == "miaddons":
        for label, block in client.miaddons.blocks(plan["minecraft"]).items():
            required[label] = client.miaddons.screen(label, plan["minecraft"])
            frame = report["frames"][label]
            if (frame["block"], frame["menu"]) != (block, client.miaddons.menu(label)) or frame["slots"] < 36:
                raise RuntimeError("Wrong Modern Industrialization machine " + label)
        root = "aztech.modern_industrialization." if plan["minecraft"] == "1.20.1" else client.miaddons.ROOT
        for label in client.miaddons.CRAFTING:
            base = label.rsplit("-", 1)[0]
            required[label] = client.miaddons.screen(base, plan["minecraft"])
            frame = report["frames"][label]
            if frame["menu"] != client.miaddons.menu(base) or frame["slots"] != report["frames"][base]["slots"]:
                raise RuntimeError("Wrong Modern Industrialization processing capture " + label)
        shapes = client.miaddons.REACTOR | client.miaddons.WATER
        if plan["minecraft"] == "1.21.1":
            shapes.update(client.miaddons.SHAPE_FRAMES)
            shapes.update(client.miaddons.COIL)
        for label, base in shapes.items():
            required[label] = client.miaddons.screen(base, plan["minecraft"])
            frame = report["frames"][label]
            if (frame["menu"], frame["block"], frame["slots"]) != (client.miaddons.menu(base),
                    client.miaddons.BLOCKS[base], report["frames"][base]["slots"]):
                raise RuntimeError("Wrong MI structure " + label)
        if plan["minecraft"] == "1.21.1":
            for label in client.miaddons.EDITOR_FRAMES:
                if label.endswith("-restored"):
                    menu, screen = client.miaddons.MI + "machine", client.miaddons.ROOT + "machines.gui.MachineScreen"
                elif "priority" in label:
                    menu, screen = "ae2:priority", "appeng.client.gui.implementations.PriorityScreen"
                else:
                    menu = client.miaddons.IO + "me_hatch_amount"
                    screen = "dev.wp.industrialization_overdrive.machines.guicomponents.mehatch.MEHatchAmountScreen"
                required[label] = screen
                if report["frames"][label]["menu"] != menu:
                    raise RuntimeError("Wrong Overdrive editor " + label)
        for label, kind in client.miaddons.PIPES.items():
            required[label] = root + f"pipes.{kind}.{kind.title()}PipeScreen"
            frame = report["frames"][label]
            if (frame["menu"], frame["slots"]) != (client.miaddons.MI + kind + "_pipe", 58 if kind == "item" else 36):
                raise RuntimeError(f"Wrong Modern Industrialization pipe {label} {frame}")
    if plan["scenario"] == "tombstone":
        for label, screen in client.tombstone.PAGES.items():
            required[label] = screen
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != (label, "", 0):
                raise RuntimeError("Expected a standalone Corail page " + label)
        required["tb-key"] = ""
        key = report["frames"]["tb-key"]
        if (key["block"], key["screen"], key["menu"]) != ("tombstone:grave_key", "", "minecraft:inventory"):
            raise RuntimeError("Expected Corail's grave key HUD")
        for label in ("tb-before", "tb-after"):
            required[label] = "net.minecraft.client.gui.screens.inventory.ContainerScreen"
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != ("minecraft:chest", "minecraft:generic_9x3", 63):
                raise RuntimeError("Lost live chest route during grave recovery " + label)
    if plan["scenario"] == "tempad":
        tp = client.tempad
        legacy = plan["minecraft"] == "1.20.1"
        routes = {"tp-map": (tp.MAP, "", tp.LEGACY, 0)} if legacy else dict(tp.ROUTES)
        if not legacy:
            routes.update(dict.fromkeys(tp.CARD, routes["tp-map"]))
            for label in tp.COLORS:
                screen = ("earth.terrarium.olympus.client.components.color.ColorPickerOverlay"
                          if label in tp.PALETTE else tp.ROOT + "tempad.NewLocationScreen")
                routes[label] = (tp.MAP, "tempad:new_location", screen, 36)
            routes.update(dict.fromkeys(tp.STATION, ("tempad:workstation_child", "tempad:portal_setup",
                                                     tp.ROOT + "tempad.PortalSetupScreen", 36)))
        for label in tp.TRAVEL:
            routes[label] = ((tp.MAP, "tempad:new_location", tp.ROOT + "tempad.NewLocationScreen", 36)
                             if label in tp.EDITOR and not legacy else routes["tp-map"])
        for label, (source, menu, screen, slots) in routes.items():
            required[label] = screen
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != (source, menu, slots):
                raise RuntimeError(f"Unexpected TemPad route for {label}: {frame}")
            if label in plan["items"]:
                item_screens[source] = screen
    if plan["scenario"] == "galore":
        for label, route in client.galore.routes(plan["minecraft"]).items():
            frame = report["frames"][label]
            required[label] = client.galore.GENERATOR
            if (frame["block"], frame["menu"], frame["slots"]) != route:
                raise RuntimeError(f"Unexpected generator route for {label}: {frame}")
    if plan["scenario"] == "stellaris":
        for label, (menu, screen, slots) in client.stellaris.tablet(plan["minecraft"]).items():
            required[label] = screen
            frame = report["frames"][label]
            if (frame["menu"], frame["slots"]) != (menu, slots):
                raise RuntimeError(f"Unexpected Stellaris tablet for {label}: {frame}")
        routes = client.stellaris.routes(plan["minecraft"]) | client.stellaris.tabs(plan["minecraft"])
        routes.update(client.stellaris.production(plan["minecraft"]))
        for label, (source, menu, screen, slots) in routes.items():
            required[label] = screen
            if label in client.stellaris.ITEMS:
                item_screens[source] = screen
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != (source, menu, slots):
                raise RuntimeError(f"Unexpected Stellaris route for {label}: {frame}")
    if plan["scenario"] in ("actual", "enviro", "reactors", "fluxgrid", "myths", "furnaces", "fishing"):
        routes = client.PANELS[plan["scenario"]]
        item_screens.update({source: routes.ROUTES[label][1] for label, source in routes.ITEMS.items()})
        for label, source in {**routes.BLOCKS, **routes.ITEMS}.items():
            menu, screen, slots = (routes.route(label, plan["minecraft"]) if plan["scenario"] == "fishing"
                                   else routes.ROUTES[label])
            frame = report["frames"][label]
            required[label] = screen
            if (frame["block"], frame["menu"], frame["slots"]) != (source, menu, slots):
                raise RuntimeError(f"Unexpected route for {label}: {frame}")
    if plan["scenario"] == "enviro":
        for label, (owner, screen) in client.enviro.DIALOGS.items():
            required[label] = screen
            frame, opened = report["frames"][label], report["frames"][owner]
            if any(frame[key] != opened[key] for key in ("block", "menu", "slots")):
                raise RuntimeError(f"Unexpected Void Miner dialog owner for {label}: {frame}")
    if plan["scenario"] == "reactors":
        for label in ("er-charging", "er-ejected", "er-fuel-return", "er-waste-return"):
            owner = "er-reactor-accessport" if label in ("er-fuel-return", "er-waste-return") else "er-reactor-chargingport"
            required[label] = required[owner]
            frame, opened = report["frames"][label], report["frames"][owner]
            if any(frame[key] != opened[key] for key in ("block", "screen", "menu", "slots")):
                raise RuntimeError(f"Unexpected reactor port for {label}: {frame}")
    if plan["scenario"] == "fluxgrid":
        for label, screen in client.fluxgrid.ACTIONS.items():
            frame = report["frames"][label]
            required[label] = client.fluxgrid.PREFIX + screen
            source = client.fluxgrid.BLOCKS["fn-gargantuan_flux_storage" if label.startswith("fn-edited") else "fn-flux_controller"]
            if (frame["block"], frame["menu"], frame["slots"]) != (source, client.fluxgrid.MENU, 0):
                raise RuntimeError(f"Unexpected Flux Networks action for {label}: {frame}")
    if plan["scenario"] == "myths":
        for label, owner in client.myths.ACTIONS.items():
            required[label] = required[owner]
            frame, opened = report["frames"][label], report["frames"][owner]
            if any(frame[key] != opened[key] for key in ("block", "screen", "menu", "slots")):
                raise RuntimeError(f"Unexpected Ice and Fire action for {label}: {frame}")
    if plan["scenario"] == "furnaces" and "invtweaks" in expected:
        action = "if-factory-sorted" if plan["minecraft"] == "1.20.1" else "if-factory-stacked"
        for label in ("if-factory", action):
            required[label] = required["if-netherite"]
            frame = report["frames"][label]
            if frame["menu"] != "ironfurnaces:netherite_furnace" or frame["slots"] != 55:
                raise RuntimeError(f"Unexpected factory layout {frame}")
    if plan["scenario"] == "actual":
        for label, owner in client.actual.ACTIONS.items():
            required[label] = required[owner]
            frame, opened = report["frames"][label], report["frames"][owner]
            if any(frame[key] != opened[key] for key in ("block", "screen", "menu", "slots")):
                raise RuntimeError(f"Unexpected Actually Additions machine for {label}: {frame}")
        required["aa-book"] = client.actual.PAGE
        page = report["frames"]["aa-book"]
        if (page["block"], page["menu"], page["slots"]) != (client.actual.BOOK, "", 0):
            raise RuntimeError(f"Unexpected booklet source: {page}")
    if plan["scenario"] == "draconic":
        required["de-hud-editor"] = "com.brandon3055.brandonscore.client.gui.HudConfigGui$Screen"
        hud = report["frames"]["de-hud-editor"]
        if (hud["block"], hud["menu"], hud["slots"]) != client.draconic.GEAR["de-toolModules"][1:]:
            raise RuntimeError(f"Unexpected original HUD handoff: {hud}")
        for label, (view, item, menu, count) in client.draconic.GEAR.items():
            required[label] = client.draconic.SCREEN + view + "Gui$Screen"
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != (item, menu, count):
                raise RuntimeError(f"Unexpected Draconic item for {label}: {frame}")
        variants = {"de-generator-charged": "de-generator", **dict.fromkeys(client.draconic.FUSION, "de-crafting_core")}
        for label in (*client.draconic.BLOCKS, *variants):
            frame = report["frames"][label]
            machine = variants.get(label, label)
            block = client.draconic.BLOCKS[machine]
            required[label] = client.draconic.screen(machine)
            if (frame["block"], frame["menu"], frame["slots"]) != (block, *client.draconic.menu(machine, plan["minecraft"])):
                raise RuntimeError(f"Unexpected Draconic machine for {label}: {frame}")
    if plan["scenario"] in ("fa", "fapreview"):
        for label, block in plan["blocks"].items():
            if label == "fa-research" or plan["scenario"] == "fa" and label == "fa-wand":
                gated.add(label)
                del required[label]
                continue
            screen, menu, slots = client.fa.screens(plan["minecraft"])[label]
            required[label] = client.fa.ROOT + screen
            if label == "fa-wand":
                required.update(dict.fromkeys(client.fapreview.FRAMES, required[label]))
            else:
                required[label + "-loaded"] = required[label]
                if label == "fa-forge":
                    required["fa-enhancer"] = required[label]
                if label == "fa-clibano" and plan["minecraft"].startswith("26."):
                    required.update(dict.fromkeys(("fa-bottom", "fa-alloy", "fa-reopened", "fa-tip"), required[label]))
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != (block, client.fa.MOD + ":" + menu, slots):
                raise RuntimeError(f"Wrong Forbidden & Arcanus block or slots for {label}: {frame}")
    if plan["scenario"] == "reliq":
        version = plan["minecraft"]
        suffix = "Gui" if version == "1.20.1" else "Screen"
        for name in client.reliq.ORIGINAL:
            reader = name == "reliq-tome"
            required[name] = "reliquary.client.gui." + ("AlkahestryTome" if reader else "MobCharmBelt") + suffix
            frame = report["frames"][name]
            item = "reliquary:alkahestry_tome" if reader else "reliquary:mob_charm_belt"
            tome = "reliquary:alkahest_tome" if version in ("1.20.1", "1.21.1") else "reliquary:alkahestry_tome"
            if ((frame["block"], frame["menu"]) != (item, tome if reader else "reliquary:mob_char_belt")
                    or (frame["slots"] != 0 if reader else frame["slots"] < 39)):
                raise RuntimeError(f"Wrong Reliquary source or slots for {name}: {frame}")
    if plan["scenario"] == "vest":
        for name, (screen, item, menu, slots) in client.vest.SCREENS.items():
            required[name] = client.vest.ROOT + screen
            frame = report["frames"][name]
            if (frame["block"], frame["menu"], frame["slots"]) != (item, menu, slots):
                raise RuntimeError(f"Wrong Utility Vest opening or row count for {name}: {frame}")
    if plan["scenario"] == "magica":
        for name, item in client.magica.items(plan["minecraft"]).items():
            item_screens[item] = required[name + "-loaded"] = client.magica.screen(plan["minecraft"], name)
        for name in client.magica.RIFT:
            required[name] = client.magica.screen(plan["minecraft"], "magica-rift")
            frame = report["frames"][name]
            if (frame["block"], frame["menu"], frame["slots"]) != ("arsmagicalegacy:spell", "arsmagicalegacy:rift", 45):
                raise RuntimeError(f"Incorrect Rift menu {name}: {frame}")
        machines = client.magica.blocks(plan["minecraft"])
        roles = {name: "magica-table" for name in client.magica.TABLE}
        if "magica-obelisk" in machines:
            roles.update({"magica-obelisk": "magica-obelisk", "magica-lit": "magica-obelisk"})
        for name, role in roles.items():
            owner = machines[role]
            required[name] = client.magica.screen(plan["minecraft"], role)
            frame = report["frames"][name]
            if (frame["block"], frame["menu"], frame["slots"]) != (owner, owner, 37):
                raise RuntimeError(f"Incorrect Ars Magica block menu {name}: {frame}")
    if plan["scenario"] == "ars":
        for name, item in client.ars.ITEMS.items():
            item_screens[item] = required[name + "-loaded"] = client.ars.SCREENS[name][0]
        for label, slots, expected_menu, expected in (
                ("ars-installed", 45, "minecraft:generic_3x3", client.ars.SCREENS["ars-nexus"][0]),
                ("ars-destination", 0, "", client.ars.DESTINATIONS)):
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != (client.ars.NEXUS, expected_menu, slots):
                raise RuntimeError(f"Incorrect Warp Nexus frame {label}: {frame}")
            required[label] = expected
        for label in client.ars.NETWORK:
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != (client.ars.LECTERN, client.ars.LECTERN, 46):
                raise RuntimeError("Incorrect terminal storage frame " + label)
            required[label] = client.ars.SCREENS["ars-lectern"][0]
    if plan["scenario"] in ("artifice", "atm11"):
        if plan["scenario"] == "atm11" and mods.get("irons_artifice") != "26.1.2-1.2.0":
            raise RuntimeError("Unexpected Artifice release")
        item_screens.update(dict.fromkeys(client.artifice.ITEMS.values(), client.artifice.SCREEN))
        required.update(dict.fromkeys(client.artifice.FRAMES, client.artifice.SCREEN))
    if plan["scenario"] == "sticks":
        if "curios" in expected:
            required.update(dict.fromkeys(sticks.WORN, sticks.SCREENS[sticks.ITEMS["stick-crafting_table"]]))
        required.update({label: sticks.SCREENS[item] for label, item in sticks.ANVIL.items()})
        if plan["minecraft"] != "1.20.1":
            wheel = "COAS" if plan["minecraft"] == "1.21.1" else "Coas"
            required["stick-wheel"] = "com.ofekn.crafting_on_a_stick.client." + wheel + "WheelScreen"
            required["stick-wheel-crafting"] = sticks.SCREENS[sticks.ITEMS["stick-crafting_table"]]
            frame = report["frames"]["stick-wheel"]
            if (frame["block"], frame["menu"], frame["slots"]) != (sticks.ITEMS["stick-crafting_table"], "", 0):
                raise RuntimeError("Expected the original standalone Crafting on a Stick wheel")
    if plan["scenario"] == "bhearts":
        provider = client.wearables.native(plan["minecraft"], expected)["wearables-curios"]
        required.update({"worn-" + name: provider for name in client.bhearts.AMULETS})
        required.update(dict.fromkeys(client.bhearts.combat(plan["minecraft"]), ""))
        for name, item in client.bhearts.items(plan["minecraft"]).items():
            item_screens[item] = required[name + "-loaded"] = client.bhearts.screen(item)
    if plan["scenario"] == "pocket":
        item_screens.update(dict.fromkeys(pocket.ITEMS.values(), pocket.screen(plan["minecraft"])))
        required.update(dict.fromkeys(pocket.FRAMES, pocket.screen(plan["minecraft"])))
    for label in plan["blocks"]:
        if label.startswith("villager-"):
            required[label] = villagers.screen(label)
            required.update(dict.fromkeys(villagers.frames(label), villagers.screen(label)))
    if plan["scenario"] == "theurgy":
        required["filter-tab"] = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"
        required["wand-hud"] = required["wand-away"] = ""
        required["wand-inventory"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        for label in ("wand-hud", "wand-inventory", "wand-away"):
            frame = report["frames"][label]
            if (frame["screen"], frame["block"], frame["menu"]) != (
                    required[label], "theurgy:mercurial_wand", "minecraft:inventory"):
                raise RuntimeError("Incorrect Mercurial Wand HUD owner for " + label)
        item_screens.update({item: client.theurgy.screen(item, plan["minecraft"]) for item in plan["items"].values()})
        required.update({label + "-loaded": item_screens[item] for label, item in plan["items"].items()})
    if plan["scenario"] == "equipment":
        routes = client.equipment.routes(plan["minecraft"])
        required.update({label: client.equipment.SCREENS[source] for label, source in routes.items()})
        required.update({frame: client.equipment.SCREENS[routes[owner]]
                         for frame, owner in client.equipment.frames(plan["minecraft"]).items()})
    if plan["scenario"] == "agritech":
        required.update({label: client.agritech.screen(block) for label, block in plan["blocks"].items()})
        required.update({frame: client.agritech.screen(plan["blocks"][label])
                         for frame, label in client.agritech.FRAMES.items()})
        if plan["minecraft"] in client.agritech.JEI:
            required.update(dict.fromkeys(client.agritech.RECIPES, "mezz.jei.gui.recipes.RecipesGui"))
    if plan["scenario"] == "sushi":
        required.update(dict.fromkeys(client.sushi.reference_frames(plan["minecraft"]), drawers.ADDON))
    if plan["scenario"] == "keypads":
        required.update({label: info[1] for label, info in client.security.keypad_frames().items()})
    if plan["scenario"] in ("security", "securitydevices"):
        item_screens.update({item: client.security.screen(item) for item in plan["items"].values()})
        required["sc-held-disguise_module-loaded"] = client.security.screen("securitycraft:disguise_module")
        owners = {**plan["items"], **plan["blocks"]}
        required.update({label: client.security.screen(owners[owner])
                         for label, owner in client.security.VISIT_FRAMES.items()})
        required.update({label: client.security.screen(block) for label, block in plan["blocks"].items()})
        if plan["scenario"] == "security":
            required.update(dict.fromkeys(("security-boat", "security-boat-active"), client.security.ROOT + "CustomizeBlockScreen"))
        required.update(dict.fromkeys(client.security.BOOK, client.security.ROOT + "ReinforcedLecternScreen"))
        required.update({name + "-active": client.security.screen(plan["blocks"][name]) for name in client.security.ACTIVE})
    if plan["scenario"] == "forcecraft":
        item_screens.update({item: client.forcecraft.screen(item, plan["minecraft"]) for item in plan["items"].values()})
        required.update({label: client.forcecraft.screen(block, plan["minecraft"]) for label, block in plan["blocks"].items()})
        subjects = plan["blocks"] | plan["items"]
        required.update({action: client.forcecraft.screen(subjects[label], plan["minecraft"])
                         for action, label in client.forcecraft.interactions(plan["minecraft"]).items()})
        required.update({label: screen for label, (_, screen) in client.forcecraft.editors(plan["minecraft"]).items()})
    if plan["scenario"] == "mgu":
        required.update({name: client.mgu.screen(plan["blocks"][owner]) for name, owner in client.mgu.STATES.items()})
        required.update({label + suffix: client.mgu.screen(block) for label, block in plan["blocks"].items()
                         for suffix in ("", "-active")})
    if plan["scenario"] in ("modbees", "modbeesplain"):
        required.update({label: client.modbees.screen(block) for label, block in plan["blocks"].items()})
        states = client.modbees.states(plan["minecraft"], plan["scenario"] == "modbeesplain")
        required.update({label: required[base] for label, base in states.items()})
    if plan["scenario"] == "productive":
        required.update({label: client.productive.screen(block) for label, block in plan["blocks"].items()})
        required.update({label: required[base] for label, base in client.productive.states(plan["minecraft"]).items()})
        gated = client.productive.inactive(plan["minecraft"])
        for label in gated:
            required.pop(label)
    if plan["scenario"] == "silent":
        required.update({label: client.silent.screen(block, plan["minecraft"])
                         for label, block in plan["blocks"].items()})
        item_screens.update({item: client.silent.screen(item, plan["minecraft"]) for item in plan["items"].values()})
        silent_routes = plan["blocks"] | plan["items"]
        silent_states = client.silent.states(plan["minecraft"])
        required.update({label: client.silent.screen(silent_routes[owner], plan["minecraft"])
                         for label, owner in silent_states.items()})
        if plan["minecraft"] != "1.20.1":
            required["gems-flavor"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        else:
            required["nbt-entity"] = required["nbt-scroll"] = "net.silentchaos512.lib.client.gui.nbt.DisplayNBTScreen"
    if plan["scenario"] == "pncwork":
        fixture = client.pncwork
        required[fixture.ARMOR] = client.pnc.PKG + "pneumatic_armor.ArmorMainScreen"
        required.update({name: fixture.page(name, plan["minecraft"])[2] for name in fixture.PAGES})
        item_screens.update(dict.fromkeys(fixture.ITEMS.values(), client.pnc.PKG))
    if plan["scenario"] == "pnctools":
        fixture = client.pnctools
        required.update({name: fixture.route(name)[2] for name in set(fixture.BLOCKS) | fixture.FRAMES | fixture.FILTERED})
        required.update(fixture.PICKERS)
        item_screens.update({item: fixture.tool(item)[1] for item in fixture.ITEMS.values()})
    if plan["scenario"] == "pnc":
        required.update({name: client.pnc.screen(block, plan["minecraft"]) for name, block in plan["blocks"].items()})
        required.update({name: required[owner] for name, owner in client.pnc.FRAMES.items()})
    if plan["scenario"] == "logistics":
        # Both editor modes use the same wrench. Check the exact individual screen below.
        item_screens.update(dict.fromkeys(client.logistics.ITEMS.values(), client.logistics.PKG))
        required[client.logistics.NODE] = client.logistics.route(client.logistics.NODE)[0]
        required.update({name: client.logistics.route(owner)[0] for name, owner in client.logistics.FRAMES.items()})
    if plan["scenario"] == "labels":
        required.update(dict.fromkeys(client.labels.BLOCKS, client.labels.SCREEN))
        required.update(dict.fromkeys(client.labels.FRAMES, client.labels.SCREEN))
    if plan["scenario"] == "classicpipes":
        required.update({name: client.classicpipes.route(name)[0] for name in plan["blocks"]})
        required.update({name: required[owner] for name, owner in client.classicpipes.FRAMES.items()})
        required["classic-request-amount"] = client.classicpipes.PKG + "RequestAmountScreen"
    if plan["scenario"] == "dire":
        required.update({name: route[0] for name, route in client.dire.ROUTES.items()})
        required.update(dict.fromkeys(client.dire.COPIER, client.dire.PKG + "MachineSettingsCopierScreen"))
        required.update({name: client.dire.ROUTES[owner][0] for name, owner in client.dire.FRAMES.items()})
        item_screens.update({item: client.dire.ROUTES[name][0] for name, item in client.dire.ITEMS.items()})
    if plan["scenario"] == "laserio":
        for label, item in client.laserio.items(plan["minecraft"]).items():
            item_screens[item] = client.laserio.route(plan["minecraft"], label)[1]
        for frame in client.laserio.NODE_FRAMES:
            screen = ("LaserNodeSettingsScreen" if frame in client.laserio.DIALOGS else
                      "CardItemScreen" if frame == "laser-node-card" else "LaserNodeScreen")
            required[frame] = client.laserio.PACKAGE + screen
        for frame, owner in client.laserio.FRAMES.items():
            required[frame] = client.laserio.route(plan["minecraft"], owner)[1]
    if plan["scenario"] == "gadgets":
        item_screens[client.gadgets.LASER] = client.gadgets.FILTER_SCREEN
        required.update(dict.fromkeys(client.gadgets.FILTER_FRAMES, client.gadgets.FILTER_SCREEN))
        for name, actions in client.gadgets.ACTIONS.items():
            required.update(dict.fromkeys((name + "-" + suffix for suffix in actions), required[name]))
    if plan["scenario"] == "quarry":
        mc = plan["minecraft"]
        port = "fabric" if "fabricloader" in expected else client.loader_for(mc)
        required.update({"quarry-" + name: screen for name, screen in quarry.screens(mc, port).items()})
        required.update(quarry.changes(mc, port))
        required.update(quarry.module_pages(mc, port))
        if "quarry-debug_storage" in required:
            for suffix in ("refresh", "scroll"):
                required["quarry-debug_storage-" + suffix] = required["quarry-debug_storage"]
        if "quarry-mover" in required:
            for suffix in ("ready", "moved"):
                required["quarry-mover-" + suffix] = required["quarry-mover"]
        if quarry.items(mc, port):
            package = quarry.LEGACY if mc == "1.20.1" else quarry.PACKAGE
            item_screens[quarry.FILTER] = package + "module.FilterModuleScreen"
            for item in quarry.items(mc, port):
                required[item + "-loaded"] = item_screens[quarry.FILTER]
    if plan["scenario"] in ("mystical", "atm10", "atm11"):
        for label, block in plan["blocks"].items():
            if not label.startswith("mystical-"):
                continue
            required[label] = mystical.screen(block)
            required.update(dict.fromkeys(mystical.frames(label), mystical.screen(block)))
            if label == "mystical-crafter":
                required["mystical-crafter-jei"] = "mezz.jei.gui.recipes.RecipesGui"
    if plan["scenario"] == "essentials":
        chest = report["frames"]["essentials-chest"]
        if (chest["block"], chest["menu"], chest["slots"]) != ("minecraft:chest", "minecraft:generic_9x3", 63):
            raise RuntimeError("Expected the standard single chest for Inventory Essentials")
        required["essentials-chest"] = "net.minecraft.client.gui.screens.inventory.ContainerScreen"
    if plan["scenario"] == "farming":
        for label in plan["blocks"]:
            required[label] = farming.screen(label)
            required.update(dict.fromkeys(farming.frames(label), farming.screen(label)))
    if plan["scenario"] == "cookbook":
        screen = kitchen.PACKAGE + ("RecipeBookScreen" if plan["minecraft"] == "1.20.1" else "KitchenScreen")
        if kitchen.BOARD in plan["blocks"]:
            board = ("net.minecraft.client.gui.screens.inventory.CraftingScreen" if plan["minecraft"] == "1.21.1"
                     else kitchen.PACKAGE + "CuttingBoardScreen")
            required[kitchen.BOARD] = required[kitchen.BOARD + "-result"] = board
        item_screens.update(dict.fromkeys(kitchen.BOOKS.values(), screen))
        for label in kitchen.TABLE | kitchen.BOOKS:
            required[label] = required[label + "-search"] = required[label + "-selected"] = screen
            if label in kitchen.CRAFTING:
                required[label + "-crafted"] = screen
        if plan["minecraft"] in kitchen.PACKS:
            required.update(dict.fromkeys(kitchen.QUEUE | kitchen.PREFERENCES, screen))
            required.update(dict.fromkeys(kitchen.navigation(plan["minecraft"]), screen))
            required.update(dict.fromkeys(kitchen.CONNECTED_OVEN, kitchen.screen("kitchen-oven")))
    if plan["scenario"] == "kitchen":
        for label in plan["blocks"]:
            required[label] = required[label + "-loaded"] = kitchen.screen(label)
        required[kitchen.ENERGY] = kitchen.screen(kitchen.ENERGY)
        required.update({label: kitchen.screen(label) for label in kitchen.OVEN_FRAMES})
        required.update({label + "-reopened": kitchen.screen(label) for label in kitchen.PERSISTENT})
        if plan["minecraft"] in kitchen.PACKS:
            required.update(dict.fromkeys(kitchen.POWERED, kitchen.screen(kitchen.ENERGY)))
    if plan["scenario"] == "neural":
        item_screens.update(dict.fromkeys(neural.ITEMS.values(), neural.PACKAGE + neural.SCREENS["deep_learner"]))
        for label, key in (plan["blocks"] | plan["items"]).items():
            screen = neural.PACKAGE + neural.SCREENS[key.split(":")[1]]
            required[label] = required[label + "-loaded"] = screen
        required.update({key: screen for key, screen, _ in neural.actions(plan["minecraft"])})
        required["neural-sim_chamber-energy"] = required["neural-sim_chamber"]
        required["neural-deep_learner-offhand"] = required["neural-deep_learner"]
        required["learner-held-hud"] = required["learner-offhand-hud"] = ""
        if plan["minecraft"] != "1.20.1":
            required.update(dict.fromkeys(neural.CYCLE, required["neural-data_center"]))
            required["learner-worn-hud"] = ""
            required["directive-tooltip"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
            required["neural-deep_learner-worn"] = neural.PACKAGE + neural.SCREENS["deep_learner"]
    if plan["scenario"] == "infinity":
        item_screens.update(dict.fromkeys(industrial.INFINITY.values(), drawers.ADDON))
        required.update(dict.fromkeys(industrial.PORTABLE_FRAMES, drawers.ADDON))
        if plan["minecraft"] != "1.20.1":
            required.update(dict.fromkeys(industrial.PLACED, drawers.ADDON))
        for name, block in industrial.reference_transport(plan["minecraft"]).items():
            required[name] = industrial.transport_screen(block)
    if plan["scenario"] in ("dank", "atm11"):
        item_screens.update(dict.fromkeys(dank.ITEMS.values(), "tfar.dankstorage.client.screens."
                                           + dank.SCREENS[plan["minecraft"]]))
        required.update(dict.fromkeys(dank.frames(plan["minecraft"]), item_screens[dank.ITEMS["dank-1"]]))
    if plan["scenario"] == "aekeys":
        item_screens.update(dict.fromkeys(plan["items"].values(), aekeys.TERMINAL))
        required.update({label + "-hover": aekeys.TERMINAL for label in plan["items"]})
        required.update(dict.fromkeys(aekeys.transfers(plan["minecraft"]), aekeys.TERMINAL))
        if "ae2-chemical" in plan["items"]:
            required.update(aekeys.PATTERN)
    if plan["scenario"] == "rstiers" and plan["minecraft"] == "1.20.1":
        required.update(dict.fromkeys(refined.CLASSIC_CABLES, "com.ultramega.cabletiers.screen."))
        required.update(dict.fromkeys(refined.CLASSIC_MODES | refined.CLASSIC_RADIO,
                                      "com.refinedmods.refinedstorage.screen.grid.GridScreen"))
        required["rs-amount-edit"] = "com.ultramega.cabletiers.screen.TieredItemAmountScreen"
        required["rs-amount-confirm"] = "com.ultramega.cabletiers.screen.TieredInterfaceScreen"
        required.update(dict.fromkeys(refined.CLASSIC_DISKS, "de.melanx.extradisks.blocks."))
        for label, item in refined.CLASSIC_TIER_ITEMS.items():
            if label.endswith("_upgrade"):
                required[label + "-selected"] = "com.ultramega.rsinsertexportupgrade.screen.UpgradeScreen"
            item_screens[item] = ("com.ultramega.rsinsertexportupgrade.screen.UpgradeScreen" if label.endswith("_upgrade")
                                  else "com.refinedmods.refinedstorage.screen.grid.GridScreen")
    if plan["scenario"] == "rstypes":
        for label in plan["blocks"]:
            required[label] = required[label + "-gauge"] = SCREEN_PACKAGES["refinedstorage"] + "storage.storageblock.StorageBlockScreen"
            required[label + "-priority-edit"] = SCREEN_PACKAGES["refinedstorage"] + "support.amount.PriorityScreen"
    if plan["scenario"] == "rsgear":
        item_screens.update(dict.fromkeys(refined.gear_items(plan["minecraft"]).values(), SCREEN_PACKAGES["refinedstorage"]))
        required.update(dict.fromkeys(refined.GEAR_MOVES, SCREEN_PACKAGES["refinedstorage"]))
        if plan["minecraft"] == "1.21.1":
            required.update(dict.fromkeys(refined.CHEMICAL_ACTIONS, SCREEN_PACKAGES["refinedstorage"]))
    if plan["scenario"] == "rsclassic":
        item_screens.update(dict.fromkeys(refined.CLASSIC_ITEMS.values(), "com.refinedmods.refinedstorage.screen."))
    if plan["scenario"] in ("biblio", "biblionext"):
        item_screens.update({source: required[label] for label, source in client.biblio.ITEMS.items()})
    if "cc-printer" in plan["blocks"]:
        required["cc-printer-printing"] = SCREEN_PACKAGES["computercraft"] + "PrinterScreen"
        if plan["scenario"] in ("cc", "ccnext") and "invtweaks" in expected:
            if plan["scenario"] != "ccnext":
                required["cc-printer-sorted"] = required["cc-printer-printing"]
            if plan["minecraft"] != "1.20.1":
                required["cc-printer-stacked"] = required["cc-printer-printing"]
    if plan["scenario"] in ("cc", "ccnext"):
        item_screens.update(dict.fromkeys(cc.ITEMS.values(), SCREEN_PACKAGES["computercraft"]))
        required["cc-upload-warning"] = SCREEN_PACKAGES["computercraft"] + "OptionScreen"
        warning = report["frames"]["cc-upload-warning"]
        if (warning["block"], warning["menu"], warning["slots"]) != (cc.BLOCKS["cc-advanced"], "computercraft:computer", 9):
            raise RuntimeError("CC warning replaced the live advanced computer menu")
    required.update({name: ae2.ARMOR_SCREENS[name] if item == ae2.HELMET else item_screens[item]
                     for name, item in plan["items"].items()})
    if plan["scenario"] == "aeworn":
        required.update(dict.fromkeys(client.aeworn.frames(plan["minecraft"]), ae2.WIRELESS[ae2.UNIVERSAL]))
    if plan["scenario"] == "aenet":
        required.update(aenet.actions(plan["minecraft"]))
        if "ae2-scan-world" in required:
            frame = report["frames"]["ae2-scan-world"]
            if frame["screen"] or frame["menu"] != "minecraft:inventory":
                raise RuntimeError("Expected an unobstructed network analyser overlay")
    if plan["scenario"] == "steps":
        required.update(dict.fromkeys(refined.STEP_GRID, SCREEN_PACKAGES["refinedstorage"]))
        required.update(dict.fromkeys(refined.STEP_NAMES | refined.STEP_PATTERN,
                                      SCREEN_PACKAGES["stepcrafter"] + "stepcrafter.StepCrafterScreen"))
        required.update(dict.fromkeys(refined.STEP_GROUPS, SCREEN_PACKAGES["stepcrafter"]))
        required.update(dict.fromkeys(refined.STEP_FILTER, SCREEN_PACKAGES["stepcrafter"] + "steprequester.StepRequesterScreen"))
        required["rs-step-editor"] = SCREEN_PACKAGES["stepcrafter"] + "resourceconfiguration.ResourceConfigurationScreen"
        required["rs-step-pattern-editor"] = required["rs-step-editor"]
        required.update(dict.fromkeys(refined.STEP_ORDER, SCREEN_PACKAGES["refinedstorage"]))
        required["rs-step-preview"] = SCREEN_PACKAGES["stepcrafter"] + "stepcrafter.preview.StepCraftingPreviewScreen"
        required["rs-step-batch-preview"] = required["rs-step-preview"]
        required.update(dict.fromkeys(refined.STEP_TASK, SCREEN_PACKAGES["stepcrafter"]
                                      + "stepcrafter.stepcraftingmonitor.StepCraftingMonitorScreen"))
    if plan["scenario"] == "aeflux":
        required.update(aeflux.actions(plan["minecraft"]))
    if plan["scenario"] == "enderdrives":
        required.update(aeflux.disk_actions(teams=True))
    if plan["scenario"] in ("aeaddons", "aefabric", "aeemc"):
        for phase, panel in ae2.powered_panels(set(plan["blocks"]) | set(plan["items"])).items():
            required[phase] = required[panel]
            snapshot, initial = report["frames"][phase], report["frames"][panel]
            if any(snapshot[field] != initial[field] for field in ("block", "menu", "slots", "screen")):
                raise RuntimeError("Powered AE panel changed owner " + phase)
    wireless = ae2.wireless_actions(plan["minecraft"]) if plan["scenario"] == "aeaddons" else {}
    if plan["scenario"] == "aeflow":
        wireless = ae2.FLOW_HISTORY
    if plan["scenario"] == "aetree":
        wireless = ae2.TREE_ACTIONS | ae2.TREE_INSPECTION
    if plan["scenario"] == "aefabric":
        wireless = ae2.FABRIC_ACTIONS
    if plan["scenario"] == "aeworn":
        wireless = client.aeworn.switches(plan["minecraft"])
    required.update({name: view for name, (_, _, view) in wireless.items()})
    if ae2.HELMET in plan["items"].values():
        required.update(dict.fromkeys(ae2.ARMOR_TOGGLES, ae2.ARMOR_SCREENS["ae2-quantum_armor_config"]))
        required.update(dict.fromkeys(ae2.ARMOR_STYLE, ae2.ARMOR_SCREENS["ae2-quantum_armor_style_config"]))
    if plan["scenario"] == "aeaddons" and plan["minecraft"] not in ae2.PORTABLE_RUNTIME:
        required.update({name: ae2.ADVANCED + "ReactionChamberScreen" for name in ae2.REACTION})
        if plan["minecraft"] == "1.20.1":
            required.update(dict.fromkeys(ae2.FORGE_PAGES, item_screens["expatternprovider:pattern_modifier"]))
            required["ae2-giga_pattern_provider"] = "lu.kolja.expandedae.screen.GigaPatternProviderScreen"
            required.update(dict.fromkeys(ae2.GIGA_PAGES, required["ae2-giga_pattern_provider"]))
    if plan["scenario"] == "aeaddons" and "extendedae" in expected:
        if "ftbjeiextras" in expected:
            required.update(dict.fromkeys(ae2.JEI_EXTRAS, "mezz.jei.gui.recipes.RecipesGui"))
        required.update({name: item_screens["extendedae:pattern_modifier"] for name in ae2.PATTERN_PAGES})
        required["ae2-void-matter"] = item_screens["extendedae:void_cell"]
        for name in ae2.WORK_AREA:
            required[name] = SCREEN_PACKAGES["extendedae"] + (
                "GuiVacuumInterface" if name == "ae2-work-return" else "subgui.WorkAreaConfig")
    if "ae2-exp_pattern_provider" in required:
        required["ae2-exp_pattern_provider"] = "appeng.client.gui.implementations.PatternProviderScreen"
    if plan["scenario"] == "tweaks":
        required.update(dict.fromkeys(craftingtweaks.FRAMES, SCREEN_PACKAGES["minecraft"]))
        if "ae2" in expected:
            required.update(dict.fromkeys(craftingtweaks.TERMINALS | craftingtweaks.TERMINAL_CONTROLS,
                                          "appeng.client.gui.me.items.CraftingTermScreen"))
    if plan["scenario"] == "atm11":
        if mods.get("dankstorage") != dank.PACK_RELEASE or mods.get("energizedpower") != energized.PACK_RELEASE:
            raise RuntimeError("Unexpected ATM11 Dank Storage or Energized Power release")
        required.update(dict.fromkeys(energized.FURNACE_CONTROLS, SCREEN_PACKAGES["energizedpower"]))
    if plan["scenario"] == "energized":
        routes = energized.controls(plan["minecraft"]) | energized.carts(plan["minecraft"])
        required.update(dict.fromkeys(routes, SCREEN_PACKAGES["energizedpower"]))
        if "jei" in expected:
            for station, menu in plan["blocks"].items():
                if not station.endswith("auto_crafter"):
                    continue
                for suffix in ("-jei", "-jei-preview"):
                    name = station + suffix
                    frame = report["frames"][name]
                    required[name] = ("mezz.jei.gui.recipes.RecipesGui" if suffix == "-jei"
                                      else SCREEN_PACKAGES["energizedpower"])
                    if (frame["block"], frame["menu"]) != (menu, menu) or frame["slots"] <= 36:
                        raise RuntimeError("Unexpected JEI pattern owner for " + name)
        required.update(dict.fromkeys(energized.GUIDE, "me.jddev0.ep.screen.EnergizedPowerBookScreen"))
        for label in energized.GUIDE:
            page = report["frames"][label]
            stand = "minecraft:lectern" if label.startswith("energy-book-lectern") else "energizedpower:energized_power_book"
            if (page["block"], page["menu"], page["slots"]) != (stand, "", 0):
                raise RuntimeError("Unexpected Energized Power guide owner for " + label)
        required.update({name + "-loaded": item_screens[item] for name, item in energized.ITEMS.items()})
    if plan["scenario"] == "rsclassic":
        root = "com.refinedmods.refinedstorage.screen."
        required.update(dict.fromkeys(refined.CLASSIC, root))
        for label, block in refined.CLASSIC_ACTIONS.items():
            required[label] = root + ("grid.GridScreen" if block in ("grid", *refined.CLASSIC_MATRICES) else "PriorityScreen")
    if plan["scenario"] == "rsroutes":
        required["rs-monitor-preview"] = SCREEN_PACKAGES["refinedstorage"] + "autocrafting.preview.AutocraftingPreviewScreen"
        for label in refined.GRID_PREVIEW:
            screen = "FullscreenTreePreviewScreen" if label == "rs-preview-full" else "AutocraftingPreviewScreen"
            required[label] = SCREEN_PACKAGES["refinedstorage"] + "autocrafting.preview." + screen
        for label in refined.GRID_JOB:
            required[label] = required["rs-preview-list"] if label == "rs-job-ready" else report["frames"]["rs-preview-grid"]["screen"]
        if plan["minecraft"] == "26.1.2":
            for label in refined.GRID_PINS:
                required[label] = report["frames"]["rs-preview-grid"]["screen"]
        for label, source in refined.CARD_FRAMES.items():
            required[label] = report["frames"][source]["screen"]
        if "refinedsticks" in expected:
            required.update(dict.fromkeys(stick_links.REFINED, stick_links.SCREEN))
            required.update(dict.fromkeys(stick_links.REFINED_JOB, ""))
    if plan["scenario"] == "rstiers":
        priority = ("com.refinedmods.refinedstorage.screen.PriorityScreen" if plan["minecraft"] == "1.20.1"
                    else SCREEN_PACKAGES["refinedstorage"] + "support.amount.PriorityScreen")
        disk = ("com.ultramega.cabletiers.screen.TieredDiskManipulatorScreen" if plan["minecraft"] == "1.20.1"
                else SCREEN_PACKAGES["cabletiers"] + "storage.diskinterface.TieredDiskInterfaceScreen")
        required.update(dict.fromkeys(refined.DISK_FRAMES, disk))
        for probe, label in refined.ADVANCED_FILTERS.items():
            if label in plan["blocks"]:
                required[probe] = SCREEN_PACKAGES["extrastorage"]
        for probe, label in refined.TIER_PRIORITIES.items():
            if label in plan["blocks"]:
                required[probe + "-edit"] = priority
    if plan["scenario"] == "rstiers" and plan["minecraft"] != "1.20.1":
        required.update(dict.fromkeys(refined.RADIO_FRAMES, SCREEN_PACKAGES["refinedstorage"]))
        required.update(dict.fromkeys(refined.TAG_FRAMES, SCREEN_PACKAGES["cabletiers"] + "importer.TieredImporterScreen"))
        required["rs-tag-select"] = SCREEN_PACKAGES["cabletiers"] + "advancedfilter.AdvancedFilterScreen"
    if plan["scenario"] == "rsaddons":
        required.update(dict.fromkeys(refined.PATTERNS, SCREEN_PACKAGES["refinedstorage"]))
        required.update(dict.fromkeys(refined.ALTERNATIVES,
                                      SCREEN_PACKAGES["refinedstorage"] + "autocrafting.patterngrid.AlternativesScreen"))
        required.update(dict.fromkeys(refined.FLOW_FRAMES, SCREEN_PACKAGES["refinedflowanalytics"] + "FlowGridScreen"))
        required.update(dict.fromkeys(refined.QUARTZ_FRAMES, SCREEN_PACKAGES["refinedstorage"]))
        if "rs-network_energizer" in plan["blocks"]:
            required.update(dict.fromkeys(refined.ENERGY_FRAMES, SCREEN_PACKAGES["refinedtypes"] + "NetworkEnergizerScreen"))
        required["rs-fluid-pattern"] = SCREEN_PACKAGES["refinedstorage"] + "autocrafting.patterngrid.PatternGridScreen"
        for label, menu in refined.UPGRADE_MENUS.items():
            if label == refined.PICKER_AMOUNT:
                required[label] = "com.ultramega.refinedwirelessupgrades.common.screen.BlockPickerAmountScreen"
            elif menu == refined.WIRELESS_MENU:
                required[label] = SCREEN_PACKAGES["refinedstorage"]
            else:
                screen = "MagnetScreen" if label.startswith("rs-magnet-") else "UpgradeScreen"
                required[label] = "com.ultramega.refinedwirelessupgrades.common.screen." + screen
    if plan["scenario"] == "refined":
        required.update(dict.fromkeys(refined.FRAMES, SCREEN_PACKAGES["refinedstorage"]))
        required.update(dict.fromkeys(refined.CLOSE_MODES, SCREEN_PACKAGES["refinedstorage"] + "grid.screen.CraftingGridScreen"))
        if "fabricloader" not in expected:
            required.update(dict.fromkeys(refined.CLEAR_KEYS, SCREEN_PACKAGES["refinedstorage"] + "grid.screen.CraftingGridScreen"))
    if plan["scenario"] in ("refined", "rstiers"):
        for probe, label in refined.CRAFTER_NAMES.items():
            if label in plan["blocks"]:
                required[probe] = SCREEN_PACKAGES[plan["blocks"][label].split(":")[0]]
    if plan["scenario"] == "powah":
        if plan["minecraft"] != "1.20.1":
            required.update(dict.fromkeys(client.POWAH_DRAINS, SCREEN_PACKAGES["powah"]))
        for name, source in client.POWAH_FRAMES.items():
            if source == "energy_cable" and "powah-energy_cable-synthetic-boundary" in plan["blocks"]:
                continue
            required[name] = SCREEN_PACKAGES["powah"]
    elif plan["scenario"] == "tanks":
        # Both tank tiers also work on targets without In Motion.
        for name in tanks.FRAMES:
            required[name] = SCREEN_PACKAGES["sophisticatedstorage"]
    elif plan["scenario"] in ("mobile", "mobileslot"):
        for name, menu in MOBILE_MENUS.items():
            if name.startswith("llama-") and not plan["minecraft"].startswith("26."):
                continue
            if plan["minecraft"] == "1.21.11" and menu in ("sophisticatedstorage:tank", "sophisticatedstorageinmotion:moving_tank"):
                continue
            required[name] = "net.p3pp3rf1y." + menu.split(":")[0] + ".client.gui."
    elif plan["scenario"] == "decoration":
        required.update({label: data[2] for label, data in tanks.BARREL_FRAMES.items()})
        for name in tanks.DECORATION_FRAMES:
            required[name] = "net.p3pp3rf1y.sophisticatedstorage.client.gui.DecorationTableScreen"
    elif plan["scenario"] == "stash":
        required.update(dict.fromkeys(tanks.STASH_INVENTORY, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
        required.update(dict.fromkeys(tanks.STASH_CHEST, "net.minecraft.client.gui.screens.inventory.ContainerScreen"))
        required.update(dict.fromkeys(tanks.STASH_BACKPACK, "net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen"))
    elif plan["scenario"] == "backpack":
        required["backpack-target"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        for name in tanks.PORTABLE_FRAMES:
            required[name] = "net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen"
    elif plan["scenario"] == "mountedpack":
        for name in tanks.BACKPACK_FRAMES:
            required[name] = "net.p3pp3rf1y.sophisticatedbackpackscreateintegration.client."
    elif plan["scenario"] == "mounted":
        for name in MOUNTED_MENUS:
            required[name] = "net.p3pp3rf1y.sophisticatedstoragecreateintegration.client."
    elif plan["scenario"] == "attributes":
        for name in ("attributes-native", "attributes-tooltip", "attributes-filtered"):
            required[name] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
    elif plan["scenario"] == "advancements":
        required["advancements-native"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        required["advancements-tree"] = "betteradvancements.common.gui.BetterAdvancementsScreen"
    elif plan["scenario"] == "overlays":
        if "owo" in expected:
            required["overlays-disabled"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        for name in overlays.NATIVE_FRAMES:
            required[name] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
    elif plan["scenario"] == "enderio":
        for name in enderio.controls(plan["minecraft"]):
            required[name] = SCREEN_PACKAGES["enderio"]
    elif plan["scenario"] == "stations":
        stations = client.PANELS["stations"]
        required.update(dict.fromkeys(stations.FRAMES, SCREEN_PACKAGES[stations.MOD]))
        if "craftingtweaks" in expected:
            required.update(dict.fromkeys(stations.TWEAK_FRAMES, SCREEN_PACKAGES[stations.MOD]))
    elif plan["scenario"] == "darkmode":
        required.update(dict.fromkeys(("darkmode-native", "darkmode-native-dark"),
                                      "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
    elif plan["scenario"] == "fastbench":
        required["fastbench-furnace"] = "net.minecraft.client.gui.screens.inventory.FurnaceScreen"
        required["fastbench-character"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        required["fastbench-character-restored"] = required["fastbench-character"]
    elif plan["scenario"] == "witchery":
        witchery = client.PANELS["witchery"]
        required.update(dict.fromkeys(witchery.INVENTORY, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
        required.update(dict.fromkeys(witchery.CREATIVE, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"))
    elif plan["scenario"] == "lights":
        required.update(dict.fromkeys(client.PANELS["lights"].CREATIVE, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"))
        required.update(dict.fromkeys(client.PANELS["lights"].SURVIVAL, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
    elif plan["scenario"] == "scans":
        required.update(dict.fromkeys(client.PANELS["scans"].NATIVE_FRAMES, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
    elif plan["scenario"] == "relics":
        relics = client.PANELS["relics"]
        frames = relics.FRAMES | relics.SATCHEL_FRAMES if expected["relics"] == "0.12.14" else relics.FRAMES
        required.update(dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
        subpackage = "" if plan["minecraft"] == "1.20.1" else "relic."
        required["relics-research"] = "it.hurts.sskirillss.relics.client.screen.description." + subpackage + "RelicDescriptionScreen"
        required["relics-experience"] = required["relics-research"]
    elif plan["scenario"] == "transmog":
        required.update(dict.fromkeys(client.PANELS["transmog"].TABLE_STATES, SCREEN_PACKAGES["transmog"]))
        required.update(dict.fromkeys(client.PANELS["transmog"].MODES, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
    elif plan["scenario"] in ("jade", "tooltips"):
        required.update(client.jade.screens(plan["minecraft"], with_bat=plan["scenario"] == "tooltips"))
        for name in client.PANELS[plan["scenario"]].FRAMES:
            required[name] = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"
    elif plan["scenario"] in ("scriptmenus", "groovymenus", "scriptcells"):
        required.update(client.scriptmenus.original(plan["scenario"], report["frames"]))
    elif plan["scenario"] in ("derivatives", "packdata"):
        required.update(dict.fromkeys(client.PANELS[plan["scenario"]].FRAMES,
                                      "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
    elif plan["scenario"] == "modonomicon":
        required.update(client.PANELS["modonomicon"].screens(plan["minecraft"], "fabricloader" in expected))
        if "theurgy" in expected:
            required["sulfur-tooltip"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
            required["sulfur-jei"] = "mezz.jei.gui.recipes.RecipesGui"
    elif plan["scenario"] == "cropfood":
        required["crop-reader"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
    elif plan["scenario"] == "cropguide":
        required.update({label: spec[0] for label, spec in client.cropguide.SCREENS.items()})
    elif plan["scenario"] == "patchouli":
        required["patchouli-inventory"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        required["patchouli-hover"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        required["patchouli-book"] = "vazkii.patchouli.client.book.gui.GuiBook"
    elif plan["scenario"] == "entangled":
        for label in client.entangled.FRAMES:
            tooltip = label in {"binder-target", "binder-tooltip-reset"}
            required[label] = "net.minecraft.client.gui.screens.inventory.InventoryScreen" if tooltip else ""
            if not tooltip and report["frames"][label]["screen"]:
                raise RuntimeError("Binder unexpectedly opened a screen at " + label)
    elif plan["scenario"] == "cloudglass":
        for label in client.cloudglass.FRAMES:
            gear = label.endswith("-gear")
            required[label] = "net.minecraft.client.gui.screens.inventory.InventoryScreen" if gear else ""
            if not gear and report["frames"][label]["screen"]:
                raise RuntimeError("Unexpected screen above the camera layer at " + label)
    elif plan["scenario"] in ("colorwheel", "moddiff"):
        required.update(dict.fromkeys(client.PANELS[plan["scenario"]].FRAMES, "net.minecraft.client.gui.screens.ChatScreen"))
    elif plan["scenario"] == "bindings":
        required.update(client.bindings.screens(plan["minecraft"], expected))
    elif plan["scenario"] == "configured":
        required.update(client.configured.SCREENS)
    elif plan["scenario"] == "settinglibs":
        required.update(client.settinglibs.screens(plan["minecraft"], "fabricloader" in expected))
    elif plan["scenario"] == "observable":
        required.update(client.observable.SCREENS)
    elif plan["scenario"] == "fzzy":
        required.update(client.fzzy.SCREENS)
    elif plan["scenario"] in ("terrain", "terrainpack"):
        required.update(client.terrain.screens(plan["minecraft"], "fabricloader" in expected))
    elif plan["scenario"] == "editors":
        required.update(client.editors.screens(plan["minecraft"], "fabricloader" in expected))
    elif plan["scenario"] == "shaderoptions":
        required.update(dict.fromkeys(client.videopack.Settings.FRAMES, client.videopack.SHADERS))
    elif plan["scenario"] == "memoryprompt":
        required.update(client.memoryprompt.SCREENS)
    elif plan["scenario"] in ("videopack", "videomods", "oculus", "sodiumonly"):
        screens = client.videopack.screens(plan["minecraft"], plan["scenario"])
        required.update({key: screens[key] for key in client.PANELS[plan["scenario"]].FRAMES})
    elif plan["scenario"] == "oracle":
        required.update(client.oracle.SCREENS)
    elif plan["scenario"] == "skyedit":
        for name, screen in client.skyedit.screens(plan["minecraft"]).items():
            required[name] = screen
            if not screen and report["frames"][name]["screen"]:
                raise RuntimeError("Unexpected screen over sky at " + name)
    elif plan["scenario"] in ("lobby", "accounts", "accountpack"):
        loader = "fabric" if "fabricloader" in expected else client.loader_for(plan["minecraft"])
        required.update(client.lobby.screens(plan["minecraft"], loader, plan["scenario"] != "lobby"))
    elif plan["scenario"] in ("carrytools", "carrypack"):
        loader = "fabric" if "fabricloader" in expected else client.loader_for(plan["minecraft"])
        screens, _ = client.carrytools.coverage(plan["minecraft"], loader)
        required.update(screens)
        for name, screen in screens.items():
            if not screen and report["frames"][name]["screen"]:
                raise RuntimeError("Unexpected screen during tool use at " + name)
    elif plan["scenario"] == "shrink":
        legacy = plan["minecraft"] == "1.20.1"
        screen = client.shrink.SCREENS[0 if legacy else 1]
        required.update(dict.fromkeys(client.shrink.FRAMES, screen))
        for name in client.shrink.FRAMES:
            frame = report["frames"][name]
            menu = "shrink:shrinkingdevice" if legacy else "shrink:shrinking_device"
            if frame["menu"] != menu or frame["slots"] != 36:
                raise ValueError(f"Unexpected device menu {frame}")
    elif plan["scenario"] in ("modreports", "reportpack"):
        required["report-character"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        loader = "fabric" if "fabricloader" in expected else client.loader_for(plan["minecraft"])
        required.update(client.modreports.coverage(plan["minecraft"], loader)[0])
    elif plan["scenario"] == "camp":
        required.update(dict.fromkeys(client.camp.STRUCTURE, "net.minecraft.client.gui.screens.inventory.StructureBlockEditScreen"))
        if plan["minecraft"] != "26.3":
            required.update(client.camp.SLEEP)
    elif plan["scenario"] == "glassbrush":
        required.update(client.glassbrush.coverage("fabricloader" in expected)[0])
    elif plan["scenario"] == "journey":
        required.update(dict.fromkeys(client.journey.FRAMES, ""))
        required["journey-character"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        required.update(client.journey.SCREENS)
    elif plan["scenario"] == "craters":
        required.update(client.craters.VIEWS)
    elif plan["scenario"] == "tome":
        required.update(client.tome.screens(plan["minecraft"]))
    elif plan["scenario"] == "spawnstats":
        required.update(dict.fromkeys(client.spawnstats.WORLD, ""))
        required.update(dict.fromkeys(client.spawnstats.INVENTORY, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
    elif plan["scenario"] == "leakcycle":
        required.update(client.leakcycle.VIEWS)
    elif plan["scenario"] in ("notices", "noticecatalog"):
        required.update(dict.fromkeys(client.notices.FRAMES, ""))
        required["notice-inventory"] = required["notice-cleared"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
    elif plan["scenario"] == "statuslayers":
        required.update(dict.fromkeys(client.statuslayers.FRAMES, ""))
        required["effects-character"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        required.update(client.statuslayers.screens(plan["minecraft"]))
    elif plan["scenario"] == "drawlayers":
        required.update(dict.fromkeys(client.drawlayers.BARREL, "net.minecraft.client.gui.screens.inventory.ContainerScreen"))
        required.update(dict.fromkeys(client.drawlayers.PAGES, "dev.tr7zw."))
        required["layers-search"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
    elif plan["scenario"] == "worldflow":
        required.update(dict.fromkeys(client.worldflow.FRAMES, "net.minecraft.client.gui.screens.ChatScreen"))
    elif plan["scenario"] == "xpcatalog":
        required.update(dict.fromkeys(client.xpcatalog.FRAMES, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
    elif plan["scenario"] in ("dragonworks", "dragonpack"):
        required.update(dict.fromkeys(client.dragonworks.views(platform), "mezz.jei.gui.recipes.RecipesGui"))
    elif plan["scenario"] == "kinetic":
        required.update(dict.fromkeys(client.kinetic.FRAMES, "mezz.jei.gui.recipes.RecipesGui"))
        samples, _ = client.kinetic.catalog("create_hypertube" in expected)
        required.update(samples)
    elif plan["scenario"] in ("milltabs", "tidetabs"):
        loader = "fabric" if "fabricloader" in expected else client.loader_for(plan["minecraft"])
        frames = client.milltabs.views(plan["minecraft"], loader, plan["scenario"])
        required.update(dict.fromkeys(frames, "mezz.jei.gui.recipes.RecipesGui"))
    elif plan["scenario"] in ("worldtabs", "harvesttabs", "glyphtabs"):
        fixture = client.PANELS[plan["scenario"]]
        frames = fixture.FRAMES | fixture.views(plan["minecraft"])
        required.update(dict.fromkeys(frames, "mezz.jei.gui.recipes.RecipesGui"))
    elif plan["scenario"] in ("mekgear", "mekgearpack"):
        gear = client.mekgear
        required.update(dict.fromkeys(gear.FRAMES - gear.MODULE - gear.COVER, "mezz.jei.gui.recipes.RecipesGui"))
        required.update(dict.fromkeys(gear.MODULE, "mekanism.client.gui.GuiModuleTweaker"))
        required.update(dict.fromkeys(gear.COVER, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
        for name in gear.MODULE:
            if report["frames"][name]["menu"] != "mekanism:module_tweaker":
                raise RuntimeError(f"Wrong module editor for {name}")
    elif plan["scenario"] in ("casting", "castingpack"):
        required.update(dict.fromkeys(client.casting.views(plan["minecraft"]), "mezz.jei.gui.recipes.RecipesGui"))
    elif plan["scenario"] == "packlinks":
        required.update(dict.fromkeys(client.packlinks.views(plan["minecraft"]), "mezz.jei.gui.recipes.RecipesGui"))
    elif plan["scenario"] == "mewires":
        required.update(dict.fromkeys(client.mewires.RECIPES, "mezz.jei.gui.recipes.RecipesGui"))
        required.update(dict.fromkeys(client.mewires.CREATIVE, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"))
    elif plan["scenario"] == "mekplans":
        required.update(dict.fromkeys(client.mekplans.PAGES | client.mekplans.WIDGETS, "mezz.jei.gui.recipes.RecipesGui"))
        required.update(dict.fromkeys(client.mekplans.PREVIEW, "giselle.jei_mekanism_multiblocks.client.gui.PreviewScreen"))
    elif plan["scenario"] in ("unified", "unifiedpack", "jeistuff"):
        fixture = client.PANELS[plan["scenario"]]
        required.update(dict.fromkeys(fixture.FRAMES, "mezz.jei.gui.recipes.RecipesGui"))
        if plan["scenario"] == "jeistuff":
            required["tabs-firework-pin"] = "mezz.jei.gui.recipes.RecipesGui"
    elif plan["scenario"] == "jeitabs":
        pages = client.jeitabs.views(plan["minecraft"], "fabric" if "fabricloader" in expected else "native")
        rejected = plan["minecraft"] == "1.20.1" or (plan["minecraft"] == "1.21.1" and "fabricloader" in expected)
        controls = {"tabs-adjust"} if rejected else {"tabs-adjust", "tabs-grow"}
        if "tabs-template" in pages:
            controls.add("tabs-trimmed")
        required.update(dict.fromkeys(pages | controls, "mezz.jei.gui.recipes.RecipesGui"))
        if "tabs-share" in pages:
            required["tabs-sent"] = ""
            required["tabs-received"] = "mezz.jei.gui.recipes.RecipesGui"
    elif plan["scenario"] == "connector":
        required.update(dict.fromkeys(client.connector.FRAMES, "com.heaser.pipeconnector.client.gui.PipeConnectorGui"))
        for label in client.connector.FRAMES:
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != ("pipe_connector:pipe_connector", "", 0):
                raise RuntimeError("Unexpected pipe connector source " + str(frame))
    elif plan["scenario"] == "roots":
        required.update(dict.fromkeys(client.roots.INDEX, "elucent.rootsclassic.client.screen.TabletScreen"))
        required.update(dict.fromkeys(client.roots.PAGES, "elucent.rootsclassic.client.screen.TabletPageScreen"))
        for label in client.roots.FRAMES:
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != ("rootsclassic:runic_tablet", "", 0):
                raise RuntimeError("Unexpected tablet source " + str(frame))
    elif plan["scenario"] == "construction":
        required.update(dict.fromkeys(client.construction.OPTIONS, "mrbysco.constructionstick.client.StickScreen"))
        required.update(dict.fromkeys(client.construction.WORLD, ""))
        for label in client.construction.OPTIONS:
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != ("constructionstick:diamond_stick", "", 0):
                raise RuntimeError("Unexpected Construction Sticks entry " + str(frame))
    elif plan["scenario"] == "otherside":
        for label in client.otherside.TRIPS:
            required[label + "-loading"] = client.otherside.LOADING
            required[label + "-arrival"] = ""
        required.update(dict.fromkeys(client.otherside.INVENTORY, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
    elif plan["scenario"] == "moonoptions":
        required.update(client.moonoptions.screens(plan["minecraft"], "fabricloader" in expected))
    elif plan["scenario"] == "visualsettings":
        required.update(client.visualsettings.screens(plan["minecraft"], "fabricloader" in expected))
    elif plan["scenario"] == "displaymods":
        required.update(client.displaymods.screens(plan["minecraft"], "fabricloader" in expected, False))
    elif plan["scenario"] == "modoptions":
        required.update(client.modoptions.screens(plan["minecraft"], "fabricloader" in expected))
        required.update(dict.fromkeys(client.modoptions.PREVIEWS, ""))
    elif plan["scenario"] == "libhooks":
        required.update(client.libhooks.screens(plan["minecraft"], "fabricloader" in expected))
    elif plan["scenario"] == "frontmenu":
        required.update(client.frontmenu.screens(plan["minecraft"]))
    elif plan["scenario"] == "enchants":
        labels = client.enchants.FRAMES
        if client.enchants.chest(plan["minecraft"], expected):
            required["ench-chest"] = "net.minecraft.client.gui.screens.inventory.ContainerScreen"
        if "libtooltips" in expected:
            labels = labels | client.enchants.LIBRARY
        if "bookshelf" in expected:
            required.update(dict.fromkeys(client.enchants.COMMAND, "net.minecraft.client.gui.screens.ChatScreen"))
        required.update(dict.fromkeys(labels, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
    elif plan["scenario"] == "nutrition":
        required.update(dict.fromkeys(client.nutrition.WORLD, ""))
        required.update(dict.fromkeys(client.nutrition.INVENTORY, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
        if "solcarrot" in expected:
            required.update(dict.fromkeys(client.nutrition.BOOK, "com.cazsius.solcarrot.client.gui.FoodBookScreen"))
        if "overloadedarmorbar" in expected:
            required["food-armor"] = ""
        if "jade" in expected:
            required["food-creative"] = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"
    elif plan["scenario"] == "compasses":
        for kind, name in client.compasses.MODS.items():
            prefix, mod = "compass-" + kind + "-", name.lower()
            extra = client.compasses.VILLAGE_ACTIONS if kind == "structure" and client.compasses.village_actions(
                plan["minecraft"], expected) else ()
            for step in (*client.compasses.SELECTOR, *(action for action in extra if action.endswith("-ready"))):
                label = prefix + step
                required[label] = f"com.chaosthedude.{mod}.gui.{name}Screen"
                frame = report["frames"][label]
                if (frame["block"], frame["menu"], frame["slots"]) != (f"{mod}:{mod}", "", 0):
                    raise RuntimeError("Unexpected standalone selector " + label)
            for step in (*client.compasses.WORLD, *(action for action in extra if not action.endswith("-ready"))):
                label = prefix + step
                required[label] = ""
                if report["frames"][label]["screen"]:
                    raise RuntimeError("Expected world compass overlay " + label)
            required[prefix + "inventory"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
    elif plan["scenario"] == "elevators":
        screen = "xyz.vsngamer.elevatorid" if plan["minecraft"] == "1.20.1" else "com.vsngarcia"
        if plan["minecraft"] == "1.21.1" and "fabricloader" in expected:
            screen = "com.vsngarcia.fabric"
        panels = {"lift": client.elevators.WHITE}
        if "dyenamics" in expected:
            panels["amber"] = client.elevators.COLORED
            for label in client.elevators.CARGO:
                required[label] = "net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen"
                frame = report["frames"][label]
                if (frame["block"], frame["menu"], frame["slots"]) != ("dyenamics:amber_shulker_box", "minecraft:shulker_box", 63):
                    raise RuntimeError("Unexpected colored shulker " + label)
        for prefix, source in panels.items():
            for step in client.elevators.PAGES:
                label = prefix + "-" + step
                required[label] = screen + ".client.gui.ElevatorScreen"
                frame = report["frames"][label]
                if (frame["block"], frame["menu"], frame["slots"]) != (source, "elevatorid:elevator_container", 0):
                    raise RuntimeError("Unexpected elevator editor " + label)
        required["lift-tab"] = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"
        required.update({"lift-up": "", "lift-down": ""})
    elif plan["scenario"] == "living":
        required["blaze-gear"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        if "caelus" in expected:
            for label in client.living.GEAR_FRAMES:
                world = label in ("soul-hud", "soul-clear")
                required[label] = "" if world else required["blaze-gear"]
                frame = report["frames"][label]
                if world and frame["screen"] or not world and frame["menu"] != "minecraft:inventory":
                    raise RuntimeError("Unexpected player screen for " + label)
        for label in ("blaze-hud", "blaze-clear", "living-lexicon"):
            if label == "living-lexicon" and "patchouli" in expected:
                required[label] = "vazkii.patchouli.client.book.gui.GuiBookLanding"
                continue
            required[label] = ""
            if report["frames"][label]["screen"]:
                raise RuntimeError("Expected unobstructed Living Things feedback for " + label)
        for label in client.living.CARGO:
            required[label] = "net.minecraft.client.gui.screens.inventory.ContainerScreen"
            frame = report["frames"][label]
            if (frame["block"], frame["menu"], frame["slots"]) != ("livingthings:elephant", "minecraft:generic_9x3", 63):
                raise RuntimeError("Unexpected elephant inventory " + label)
    elif plan["scenario"] == "hamlets":
        prefix = "net.minecraft.client.gui.screens."
        extra, _ = client.hamlets.extra(plan["minecraft"], "fabricloader" in expected)
        required.update(dict.fromkeys(("wits-query", "wits-feedback"), prefix + "ChatScreen"))
        containers = {"wagon": ("chest", "generic_9x6", 90), "wreck": ("chest", "generic_9x3", 63)}
        for label in extra:
            if label.startswith("pub-book"):
                containers[label] = ("lectern", "lectern", 1)
        for label, (block, menu, slots) in containers.items():
            cell = report["frames"][label]
            required[label] = prefix + "inventory." + ("LecternScreen" if block == "lectern" else "ContainerScreen")
            if (cell["block"], cell["menu"], cell["slots"]) != ("minecraft:" + block, "minecraft:" + menu, slots):
                raise RuntimeError("Unexpected hamlet container " + label)
        for label in extra - containers.keys():
            required[label] = prefix + ("advancements.AdvancementsScreen" if label.startswith("tree-")
                                        else "debug.DebugOptionsScreen" if label.startswith("litho-")
                                        else "inventory.BookEditScreen")
    elif plan["scenario"] in ("villages", "villagesdata", "villagesprod"):
        prefix = "net.minecraft.client.gui.screens.inventory."
        for label, block in client.villages.sites(plan["minecraft"], "fabricloader" in expected).items():
            screen, menu, slots = (("DispenserScreen", "generic_3x3", 45) if block == "dispenser"
                                   else ("ContainerScreen", "generic_9x3", 63))
            required[label] = prefix + screen
            cell = report["frames"][label]
            if (cell["block"], cell["menu"], cell["slots"]) != ("minecraft:" + block, "minecraft:" + menu, slots):
                raise RuntimeError("Unexpected village container " + label)
        required["witch-sign"] = prefix + "SignEditScreen"
        required.update(dict.fromkeys(client.villages.FRAMES - {"witch-sign"}, prefix + "BookEditScreen"))
        if plan["minecraft"] in client.villages.TRIALS:
            required.update(dict.fromkeys(("trial-diary", "trial-diary-next"), prefix + "BookEditScreen"))
    elif plan["scenario"] in ("discoveries", "yungs"):
        yungs = plan["scenario"] == "yungs"
        fixture = client.yungs if yungs else client.discoveries
        required.update(dict.fromkeys(fixture.TREES,
                                      "net.minecraft.client.gui.screens.advancements.AdvancementsScreen"))
        if yungs:
            sites = {**fixture.SITES, **dict.fromkeys(fixture.TURNS, "lectern")}
            required["dragon-gear"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
            for label in fixture.HUD:
                required[label] = ""
                if report["frames"][label]["screen"]:
                    raise RuntimeError("Expected unobstructed dragon HUD for " + label)
            if "fabricloader" in expected:
                for label in fixture.settings(plan["minecraft"]):
                    screen = report["frames"][label]["screen"]
                    if not screen.startswith("me.shedaniel.clothconfig"):
                        raise RuntimeError("Missing YUNG's Cloth editor " + label)
                    required[label] = screen
        else:
            sites = fixture.sites(plan["minecraft"])
            settings = report["frames"]["moogs-settings"]["screen"]
            if "cloth_config" in expected:
                if not settings.startswith("me.shedaniel.clothconfig"):
                    raise RuntimeError("Missing Moog's Cloth editor " + settings)
            elif settings != "com.finndog.moogs_structures.client.ClothRequiredScreen":
                raise RuntimeError("Missing Moog's optional dependency prompt " + settings)
            required["moogs-settings"] = settings
        for label, block in sites.items():
            if block == "lectern":
                screen, menu, slots = "LecternScreen", "lectern", 1
            elif block == "brewing_stand":
                screen, menu, slots = "BrewingStandScreen", "brewing_stand", 41
            else:
                screen, menu, slots = "ContainerScreen", "generic_9x3", 63
            required[label] = "net.minecraft.client.gui.screens.inventory." + screen
            cell = report["frames"][label]
            if (cell["block"], cell["menu"], cell["slots"]) != ("minecraft:" + block, "minecraft:" + menu, slots):
                raise RuntimeError("Unexpected discovery container " + label)
    elif plan["scenario"] == "landmarks":
        for label in ("vagabond", "vagabond-pay"):
            required[label] = "net.minecraft.client.gui.screens.inventory.MerchantScreen"
            cell = report["frames"][label]
            if (cell["menu"], cell["slots"]) != ("minecraft:merchant", 39):
                raise RuntimeError("Unexpected Structory merchant " + label)
        for label in client.landmarks.BOOKS:
            required[label] = "net.minecraft.client.gui.screens.inventory.LecternScreen"
            cell = report["frames"][label]
            if (cell["block"], cell["menu"]) != ("minecraft:lectern", "minecraft:lectern"):
                raise RuntimeError("Publisher lectern changed owner " + label)
        for label in client.landmarks.BARRELS:
            required[label] = "net.minecraft.client.gui.screens.inventory.ContainerScreen"
            cell = report["frames"][label]
            if (cell["block"], cell["menu"], cell["slots"]) != ("minecraft:barrel", "minecraft:generic_9x3", 63):
                raise RuntimeError("Unexpected Structory barrel " + label)
    elif plan["scenario"] == "cataclysm":
        required["ignis-gear"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        for label in ("ignis-hud", "ignis-clear"):
            required[label] = ""
            if report["frames"][label]["screen"]:
                raise RuntimeError("Expected unobstructed boss HUD for " + label)
        required[client.cataclysm.PET] = "com.github.L_Ender.cataclysm.client.gui.MinistrosityInventoryScreen"
        pet = report["frames"][client.cataclysm.PET]
        if pet["menu"] or pet["slots"] != 51:
            raise RuntimeError(f"Unexpected untyped Ministrosity cargo: {pet}")
        for label in set(client.cataclysm.BLOCKS) | client.cataclysm.STATES:
            required[label] = SCREEN_PACKAGES["cataclysm"]
            cell = report["frames"][label]
            if (cell["block"], cell["menu"], cell["slots"]) != (
                    client.cataclysm.BLOCKS["fusion-anvil"], "cataclysm:weapon_fusion", 39):
                raise RuntimeError(f"Unexpected fusion menu: {cell}")
    elif plan["scenario"] == "tamed":
        for label, (menu, screen, slots) in client.tamed.mounts(plan["minecraft"]).items():
            required[label] = screen
            frame = report["frames"][label]
            if (frame["menu"], frame["slots"]) != (menu, slots):
                raise RuntimeError(f"Unexpected creature inventory for {label}: {frame}")
    elif plan["scenario"] == "stellarcraft":
        for label, (menu, screen, slots) in client.stellarcraft.vehicles(plan["minecraft"]).items():
            required[label] = screen
            frame = report["frames"][label]
            if (frame["menu"], frame["slots"]) != (menu, slots):
                raise RuntimeError(f"Unexpected vehicle page for {label}: {frame}")
    elif plan["scenario"] in ("wearables", "cloudcurios"):
        required.update(client.wearables.native(plan["minecraft"], expected))
    elif plan["scenario"] == "cosmetic":
        required.update(client.cosmetic.ORIGINAL)
        for label in client.cosmetic.ORIGINAL:
            frame = report["frames"][label]
            identity = "minecraft:inventory" if label == "cosmetic-native" else "cosmeticarmorreworked:inventorycosarmor"
            if frame["menu"] != identity or frame["slots"] < (46 if label == "cosmetic-native" else 50):
                raise RuntimeError(f"Wrong cosmetic armor menu for {label}: {frame}")
    elif plan["scenario"] == "vessels":
        loader = "fabric" if "fabricloader" in expected else client.loader_for(plan["minecraft"])
        required.update(client.vessels.native(plan["minecraft"], client.vessels.WOODS[plan["minecraft"], loader]))
        if plan["minecraft"] == "26.3":
            for wood in ("aurum", "edelwood"):
                required[f"boats-{wood}-item"] = required[f"boats-{wood}-sneak"]
        required.update(client.vessels.catalog(plan["minecraft"], loader)[0])
    elif plan["scenario"] in ("boats", "inherited"):
        if plan["scenario"] == "inherited":
            required.update(client.inherited.SIGNS)
            if "everythingcopper" in expected:
                required["copper-jei"] = "mezz.jei.gui.recipes.RecipesGui"
            for name in plan["blocks"]:
                required[name + "-ready"] = required[name]
        boats = client.PANELS["boats"]
        frames = boats.SHARED_FRAMES if plan["scenario"] == "inherited" else boats.FRAMES
        required.update(dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.ContainerScreen"))
    elif plan["scenario"] == "spirits":
        required.update(client.PANELS["spirits"].SCREENS)
        required.update(client.PANELS["spirits"].guides(plan["minecraft"]))
        if not plan["minecraft"].startswith("26."):
            required["spirits-timed"] = required["spirits-transporter"]
    elif plan["scenario"] == "toolbelt":
        root = "dev.gigaherz.toolbelt."
        required["toolbelt-storage"] = root + "common.BeltScreen"
        required["toolbelt-slot"] = root + ("common." if plan["minecraft"] == "1.20.1" else "slot.") + "BeltSlotScreen"
        required["toolbelt-slot-worn"] = required["toolbelt-slot"]
        required["toolbelt-reopened"] = required["toolbelt-storage"]
        required["toolbelt-radial"] = root + "client.RadialMenuScreen"
    elif plan["scenario"] == "occnet":
        fixture = client.PANELS["occnet"]
        required.update({label: fixture.ROOT + data[0] for label, data in fixture.ROUTES.items()})
        required.update(dict.fromkeys(fixture.coverage(plan["minecraft"])[0], required["occnet-controller"]))
    elif plan["scenario"] == "satchels":
        required.update(client.PANELS["satchels"].screens(plan["minecraft"]))
    elif plan["scenario"] == "mahou":
        required["mahou-effects"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        required.update(dict.fromkeys(client.PANELS["mahou"].FRAMES - {"mahou-effects"},
            "stepsword.mahoutsukai.render.gui.MysticCodeInventoryGui"))
    elif plan["scenario"] in ("categories", "refurbished"):
        star = plan["scenario"] == "categories" and plan["minecraft"] == "1.21.1"
        frames = categories.NATIVE_FRAMES | (categories.STAR_FRAMES if star else set())
        required.update(dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"))
    elif plan["scenario"] == "sections":
        for name in sections.NATIVE_FRAMES:
            required[name] = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"
    elif plan["scenario"] in ("tabfocus", "tabmanual", "macaw", "building", "catalogitems", "itemtabs", "minerals", "essences", "jetpacks", "edgelights", "glasswands", "merry", "artifactgear", "mobgear", "utilitarian", "spellgear", "pearls", "pearlpack", "glassgear", "harvestgear", "spiritjar", "glyphgear", "technica", "variants"):
        for name in client.PANELS[plan["scenario"]].FRAMES:
            required[name] = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"
        if plan["scenario"] == "spellgear":
            required.update(client.spellgear.VIEWS)
            if plan["minecraft"] == "1.21.1":
                required.update(client.spellgear.BOOKS)
                required.update(dict.fromkeys(client.spellgear.BOOK_FRAMES,
                                              "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"))
        if plan["scenario"] in ("pearls", "pearlpack"):
            required.update(client.pearls.VIEWS)
        if plan["scenario"] in ("harvestgear", "spiritjar", "glyphgear", "technica"):
            required.update(client.PANELS[plan["scenario"]].coverage(plan["minecraft"])[0])
        if plan["scenario"] == "glassgear":
            required.update(client.glassgear.screens(plan["minecraft"]))
        if plan["scenario"] == "utilitarian":
            required.update(client.utilitarian.screens(plan["minecraft"]))
        if plan["scenario"] == "mobgear":
            required.update(client.mobgear.screens(plan["minecraft"], expected))
        if plan["scenario"] == "merry":
            required.update(client.merry.coverage(plan["minecraft"])[0])
        if plan["scenario"] == "artifactgear":
            required.update(client.artifactgear.VIEWS)
        if plan["scenario"] == "glasswands":
            required.update(client.glasswands.controls(plan["minecraft"]))
        if plan["scenario"] in ("edgelights", "glasswands"):
            if "luminax" in expected:
                frames, _ = client.catalogitems.transfers(("luminax",))
                required.update(dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"))
            if plan["scenario"] == "edgelights" and plan["minecraft"] == "1.21.1":
                required.update(dict.fromkeys(client.edgelights.EDITOR, client.edgelights.SCREEN))
        if plan["scenario"] == "jetpacks":
            required.update(dict.fromkeys(client.jetpacks.ARMOR, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
            required.update(dict.fromkeys(client.jetpacks.HUD, ""))
        if plan["scenario"] == "building":
            frames, _ = client.building.additional(expected)
            required.update(dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"))
            required.update(client.building.CONTROLS)
            required.update(client.building.settings(plan["minecraft"], expected, False)[0])
        if plan["scenario"] == "catalogitems":
            frames, _ = client.catalogitems.additional(expected)
            required.update(dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"))
            if "rangedpumps" in expected:
                required["pump-status"] = ""
            required.update(client.catalogitems.SETTINGS)
        if plan["scenario"] == "essences" and plan["minecraft"] in client.mystical.PROFILES:
            frames, _ = client.catalogitems.transfers(client.essences.ADDONS.values())
            required.update(dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"))
        if plan["scenario"] == "minerals" and plan["minecraft"] in client.minerals.CAMOL:
            frames, _ = client.catalogitems.transfers(("camol",))
            required.update(dict.fromkeys(client.minerals.PADS, ""))
            required.update(dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"))
        if plan["scenario"] in ("itemtabs", "variants"):
            fixture = client.PANELS[plan["scenario"]]
            frames, _ = fixture.additional(plan["minecraft"])
            required.update(dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"))
            editor, _ = fixture.controls(plan["minecraft"])
            required.update(editor)
    elif plan["scenario"] == "fuel":
        for name, block in client.fuel.blocks(plan["minecraft"]).items():
            if name == "fuel-iron":
                menu, screen, count = client.furnaces.ROUTES["if-iron"]
            else:
                kind = block.split(":")[1].title().replace("_", "")
                menu, screen, count = block, "net.minecraft.client.gui.screens.inventory." + kind + "Screen", 39
            for action in {name} | client.fuel.transfers(name):
                frame = report["frames"][action]
                if (frame["block"], frame["screen"], frame["menu"], frame["slots"]) != (block, screen, menu, count):
                    raise RuntimeError(f"Unexpected native fuel destination {action}: {frame}")
                required[action] = screen
    elif plan["scenario"].startswith("atm"):
        tanks.check_pack_backpack(mods, plan["minecraft"])
        required.update(dict.fromkeys(tanks.STASH_INVENTORY, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
        required["stash-contents"] = "net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen"
        for label in tanks.NATIVE_FRAMES | {"sophisticated-tank"}:
            required[label] = "net.p3pp3rf1y.sophisticatedstorage.client.gui.TankScreen"
            frame = report["frames"][label]
            if frame["block"] != "sophisticatedstorage:tank" or frame["menu"] != "sophisticatedstorage:tank":
                raise RuntimeError("Unexpected pack tank source for " + label)
        if mods.get(quarry.MOD) != quarry.PACK_RELEASES[plan["scenario"]]:
            raise RuntimeError("Unexpected pack QuarryPlus release")
        for suffix in ("", "-ready", "-moved"):
            required["quarry-mover" + suffix] = quarry.PACKAGE + quarry.SCREENS["mover"]
        if plan["scenario"] == "atm10":
            client.pack.check_overlay_mods(mods)
            required["pack-debug"] = ""
            required["pack-quest"] = "dev.ftb.mods.ftblibrary.ui.ScreenWrapper"
            for label in client.colorwheel.FRAMES:
                required[label] = "net.minecraft.client.gui.screens.ChatScreen"
            if mods.get("botanypotsmystical") != "21.1.12":
                raise RuntimeError("Unexpected Mystical Agriculture crop provider")
            block, menu, screen = client.hosted.ATM10["pot"]
            for label in ("host-inferium", "host-inferium-product", "host-inferium-preview"):
                required[label] = SCREEN_PACKAGES["botanypots"]
                frame = report["frames"][label]
                if (frame["block"], frame["menu"], frame["screen"].split(".")[-1], frame["slots"]) != (
                        block, menu, screen, 38):
                    raise RuntimeError(f"Unexpected Inferium pot frame for {label}")
        for frame in client.appliances.PACK_FRAMES:
            required[frame] = SCREEN_PACKAGES["refurbished_furniture"] + "StoveScreen"
        for mod in ("jei", "powah", "sophisticatedstorage", "ftblibrary", "mousetweaks"):
            if mod not in mods:
                raise RuntimeError("Missing pack mod " + mod)
        client.performance.summary(output)
        client.pack.check_scripts(plan["scenario"], mods)
        required["pack-inventory"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        required["pack-ore"] = required["pack-inventory"]
        if plan["scenario"] == "atm10":
            required["pack-fission-hover"] = required["pack-inventory"]
            required["pack-fission"] = "net.createmod.ponder.foundation.ui.PonderUI"
        for name in ("pack-creative", "creative-tab-search"):
            required[name] = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"
    if "ae2-sky_stone_chest" in plan["blocks"]:
        required["ae2-sky-chest-pickup"] = required["ae2-sky_stone_chest"]
    if plan["scenario"] in ("arsenal", "arsenalnext"):
        required.update(dict.fromkeys(client.arsenal.CHOICES | client.arsenal.ASSEMBLY, client.arsenal.PACKAGE + "ArsenalTableScreen"))
        required.update(dict.fromkeys(client.arsenal.DRAWER, client.arsenal.PACKAGE + "ForgeStorageScreen"))
    if plan["scenario"] == "dyson":
        required.update({name: required[owner] for name, owner in industrial.DYSON_STATES.items()})
        required.update(dict.fromkeys(industrial.DYSON_WORLD, ""))
    if plan["scenario"] == "shell":
        required.update({name: required[owner] for name, owner in client.shell.STATES.items()})
        required.update(dict.fromkeys(client.shell.WORLD, ""))
        if plan["minecraft"] == "26.1.2":
            required.update({name: required[owner] for name, owner in client.shell.MODERN.items()})
    if plan["scenario"] == "waystones":
        if plan["minecraft"] == "26.3" and "fabricloader" in expected:
            required.update(client.waystones.MOD_LIST)
        if plan["minecraft"].startswith("26."):
            required.update(dict.fromkeys(client.waystones.SHOGI_FRAMES, "net.minecraft.client.gui.screens.ChatScreen"))
        if plan["minecraft"] in ("26.2", "26.3"):
            required.update(client.waystones.EDITOR)
        menu = "waystones:waystone_selection" if plan["minecraft"] == "1.20.1" else "waystones:inventory_selection"
        for name, expected in (("waystones-native", "minecraft:inventory"), ("waystones-selection", menu)):
            if report["frames"][name]["menu"] != expected:
                raise RuntimeError(f"Unexpected Waystones menu for {name}: {report['frames'][name]}")
        required["waystones-native"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        prefix = "net.blay09.mods.waystones.client.gui.screen."
        required["waystones-selection"] = prefix + "WaystoneSelectionScreen"
        classic = plan["minecraft"] == "1.20.1"
        required["waystones-editor"] = prefix + ("WaystoneSettingsScreen" if classic else "WaystoneEditScreen")
        editor = report["frames"]["waystones-editor"]
        if editor["menu"] != ("waystones:waystone_settings" if classic else "waystones:waystone") or editor["slots"]:
            raise RuntimeError(f"Unexpected Waystones editor: {editor}")
        if classic:
            for name in ("waystones-plate", "waystones-attuned"):
                required[name] = prefix + "WarpPlateScreen"
                plate = report["frames"][name]
                if (plate["menu"], plate["slots"]) != ("waystones:warp_plate", 41):
                    raise RuntimeError(f"Unexpected Warp Plate: {plate}")
        else:
            required["waystones-modifiers"] = prefix + "WaystoneModifierScreen"
            sockets = report["frames"]["waystones-modifiers"]
            if (sockets["menu"], sockets["slots"]) != ("waystones:waystone_modifiers", 41):
                raise RuntimeError(f"Unexpected Waystones modifier menu: {sockets}")
    if plan["scenario"] == "witchmagic":
        for name, screen in client.witchmagic.PAGES.items():
            frame = report["frames"][name]
            if frame["menu"] or frame["slots"]:
                raise RuntimeError(f"Unexpected container while using {name}: {frame}")
            required[name] = screen
    if plan["scenario"] == "witchtrades":
        for name, (screen, menu, slots) in client.witchtrades.routes(plan["minecraft"]).items():
            frame = report["frames"][name]
            if (frame["menu"], frame["slots"]) != (menu, slots):
                raise RuntimeError(f"Unexpected Witchery trade menu: {frame}")
            required[name] = screen
    if plan["scenario"] == "compactrooms":
        required.update(client.compactrooms.screens(plan["minecraft"]))
        if plan["minecraft"] == "1.21.1":
            for name in ("room-isolated", "room-upgrades"):
                frame = report["frames"][name]
                if (frame["menu"], frame["slots"]) != (client.compactrooms.MENU, 45):
                    raise RuntimeError(f"Unexpected Compact Machines upgrade menu: {frame}")
    if plan["scenario"] == "enderlinks":
        for name, (source, menu) in client.enderlinks.routes(plan["minecraft"]).items():
            frame = report["frames"][name]
            screen, slots = client.enderlinks.SCREENS[menu]
            if (frame["block"], frame["menu"], frame["screen"]) != (source, menu, screen) or frame["slots"] not in slots:
                raise RuntimeError(f"Unexpected Ender storage route for {name}: {frame}")
            required[name] = screen
    if plan["scenario"] in ("crashui", "crashcurios", "crashslots"):
        required.update(client.crashui.SCREENS)
        if plan["minecraft"] == "1.20.1":
            for label in ("cu-open", "cu-guest-open", "cu-guest-open-reopen"):
                required[label] = required["cu-player"]
    if plan["scenario"] == "epitaphs":
        required["ep-fall"] = "net.minecraft.client.gui.screens.DeathScreen"
        required["ep-highlight"] = ""
        marker = report["frames"]["ep-highlight"]
        if (marker["block"], marker["screen"], marker["menu"]) != ("epitaphs:grave", "", "minecraft:inventory"):
            raise RuntimeError("Expected an unobstructed Epitaphs marker")
        required["ep-restored"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        if plan["minecraft"] == "26.1.2":
            required["ep-preview"] = client.epitaphs.PREVIEW
    if "fabricloader" in expected and client.config_file_query(plan["scenario"], plan["minecraft"]):
        required.update(dict.fromkeys(("config-file-query", "config-file-feedback"), "net.minecraft.client.gui.screens.ChatScreen"))
    required["inventory-after-resource-reload"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
    if plan["scenario"] == "villagesprod" and platform == "fabric" and plan["minecraft"].startswith("1."):
        # Published Fabric jars run in the intermediary namespace, including after resource reload.
        intermediary = {"BookEditScreen": 473, "ContainerScreen": 476, "DispenserScreen": 480,
                        "InventoryScreen": 490, "SignEditScreen": 498}
        for label, name in required.items():
            simple = name.removeprefix("net.minecraft.client.gui.screens.inventory.")
            required[label] = "net.minecraft.class_" + str(intermediary[simple])
    if report.get("gatedBlocks", []) != [name for name in plan["blocks"] if name in gated]:
        raise RuntimeError("Incomplete native feature-gate coverage")
    if set(report["frames"]) != set(required) or report["closedBlocks"] != [name for name in plan["blocks"] if name not in gated]:
        raise RuntimeError("Incomplete native menu or close coverage")
    hashes = {}
    for label, prefix in required.items():
        frame = report["frames"][label]
        # Relics 0.8 WindowMixin uses calculateScale(0) for its description only.
        # At 1280×900 that is 3. Relics 0.12 rounds an odd auto-scale down to 2.
        # TBScreen asks for scale 16, clamped to 3 here, and restores 2 on close.
        # Magnets, Rechiseled and Redstone Pen switch to 3, then restore 2 before closing.
        auto_scaled = ((plan["scenario"] == "relics" and label in ("relics-research", "relics-experience")
                        and (plan["minecraft"] == "1.20.1" or expected["relics"] == "0.10.7.6"))
                       or (plan["scenario"] == "tombstone" and label in client.tombstone.PAGES)
                       or (plan["scenario"] == "circuitry" and label in ("pen-large", "pen-last"))
                       or (plan["scenario"] == "aetree" and label == "ae2-tree-scale-3")
                       or (plan["scenario"] == "aenet" and label == "ae2-radio-scale-3")
                       or (plan["scenario"] == "libhooks" and label == "corgi-compact")
                       or (label.startswith(("magnet-", "chisel-")) and label.endswith("-scale-3")))
        if not frame["screen"].startswith(prefix) or frame["guiScale"] != (3 if auto_scaled else 2):
            raise RuntimeError(f"Unexpected native screen or scale for {label}: {frame}")
        if prefix == client.crashui.SCREENS["cu-player"] and (frame["menu"] or frame["slots"] != 82):
            raise RuntimeError("Expected the unregistered dual inventory screen including equipment")
        if label == "ep-preview" and (frame["menu"] != "epitaphs:preview" or frame["slots"] < 36):
            raise RuntimeError(f"Unexpected backup preview {frame}")
        if (label == "transmog-table" or label in client.PANELS["transmog"].TABLE_STATES) and (
                frame["block"], frame["menu"]) != ("transmog:transmogrification_table", "transmog:transmog"):
            raise RuntimeError("Unexpected Transmog table menu")
        if label in client.inherited.SIGNS or label == "copper-jei" or (
                plan["scenario"] in ("vessels", "aether", "uncraft") and label.endswith(("-sign", "-hanging"))):
            if (frame["menu"], frame["slots"]) != ("", 0):
                raise RuntimeError(f"Expected a standalone screen for {label}")
            if plan["scenario"] == "vessels" and label.startswith(("echo-", "bloom-")):
                wood, style = label.split("-")
                control = plan["minecraft"] == "1.21.1" and "fabricloader" in expected
                board = "minecraft:oak" if control else "deeperdarker:" + wood
                if frame["block"] != board + ("_sign" if style == "sign" else "_hanging_sign"):
                    raise RuntimeError("Wrong native sign control for " + label)
        if label.startswith("inherited-"):
            name = label.removesuffix("-ready")
            if (frame["block"] != plan["blocks"][name]
                    or (frame["menu"], frame["slots"]) != client.inherited.MENUS[name]):
                raise RuntimeError(f"Unexpected inherited menu {label}: {frame}")
        if (label.startswith("boats-") or label in ("transmitter-open", "transmitter-return")) and (
                frame["menu"], frame["slots"]) != ("minecraft:generic_9x3", 63):
            raise RuntimeError("Unexpected three-row menu " + label)
        if plan["scenario"] == "spirits" and label.startswith("occult-") and (frame["menu"], frame["slots"]) != ("", 0):
            raise RuntimeError("Unexpected container for standalone Occultism screen " + label)
        if label.startswith("spirits-") and (frame["menu"], frame["slots"]) != client.PANELS["spirits"].menu(label, plan["minecraft"]):
            raise RuntimeError("Unexpected Occultism spirit menu " + label)
        if label in ("toolbelt-storage", "toolbelt-reopened") and (frame["menu"], frame["slots"]) != ("toolbelt:belt_container", 38):
            raise RuntimeError("Unexpected Tool Belt storage " + label)
        if label in ("toolbelt-slot", "toolbelt-slot-worn") and (frame["menu"], frame["slots"]) != ("toolbelt:belt_slot_container", 47):
            raise RuntimeError("Unexpected Tool Belt equipment " + label)
        if label == "toolbelt-radial" and (frame["menu"], frame["slots"]) != ("", 0):
            raise RuntimeError("Tool Belt radial unexpectedly opened a container")
        if label.startswith(("derivative-", "packdata-")) and (frame["menu"], frame["slots"]) != ("minecraft:inventory", 46):
            raise RuntimeError("Generated items require the player inventory")
        if label == "sulfur-tooltip" and (frame["menu"], frame["slots"]) != ("minecraft:inventory", 46):
            raise RuntimeError("Native sulfur tooltip requires the player inventory")
        if plan["scenario"] == "modonomicon" and (label.startswith("book-") or label == "sulfur-jei") and (frame["menu"], frame["slots"]) != ("", 0):
            raise RuntimeError("Native Modonomicon opened an unexpected container " + label)
        if label.startswith("occnet-"):
            fixture = client.PANELS["occnet"]
            route = "occnet-controller" if label in fixture.coverage(plan["minecraft"])[0] else label
            if (frame["menu"], frame["slots"]) != (fixture.ROUTES[route][1], 47):
                raise RuntimeError("Unexpected Occultism terminal " + label)
        if label.startswith("satchel-") and (frame["menu"], frame["slots"]) != client.PANELS["satchels"].menu(label, plan["minecraft"]):
            raise RuntimeError("Unexpected Occultism satchel menu " + label)
        if plan["scenario"] == "occultism" and label.startswith("occult-"):
            fixture = client.PANELS["occultism"]
            name = label.removesuffix("-loaded")
            if frame["block"] != fixture.BLOCKS[name] or (frame["menu"], frame["slots"]) != fixture.MENUS[name]:
                raise RuntimeError("Unexpected Occultism menu " + label)
        if label.startswith("workshop-") and label != "workshop-name":
            kind = {"DoorMatScreen": "door_mat", "ComputerScreen": "computer",
                    "WorkbenchScreen": "workbench", "PostBoxScreen": "post_box"}[client.PANELS["workshop"].SCREENS[label]]
            expected_menu = "refurbished_furniture:" + kind
            if (frame["block"], frame["menu"]) != (expected_menu, expected_menu):
                raise RuntimeError("Incorrect furniture tool or workstation for " + label)
        if label.startswith("appliance-"):
            kind = label.split("-")[1]
            if (frame["block"], frame["menu"]) != (plan["blocks"]["appliance-" + kind], "refurbished_furniture:" + kind):
                raise RuntimeError("Unexpected native appliance menu for " + label)
        if label in plan["blocks"] and frame["block"] != plan["blocks"][label]:
            raise RuntimeError("Wrong fixture block for " + label)
        if label in industrial.DYSON or label in industrial.DYSON_STATES:
            owner = industrial.DYSON_STATES.get(label, label)
            if (frame["block"], frame["menu"]) != (industrial.DYSON[owner], drawers.TITANIUM):
                raise RuntimeError("Wrong Dyson Cube menu for " + label)
        if label.startswith("industrial-"):
            owner = industrial.reference_frames(plan["minecraft"]).get(label, label)
            if frame["menu"] != drawers.TITANIUM or frame["block"] != plan["blocks"][owner]:
                raise RuntimeError("Wrong Industrial Foregoing menu for " + label)
        if label.startswith("eq-"):
            source = client.equipment.routes(plan["minecraft"])[client.equipment.frames(plan["minecraft"]).get(label, label)]
            if (frame["block"], frame["menu"]) != (source, client.equipment.menu(source)):
                raise RuntimeError("Unexpected equipment menu for " + label)
        if label.startswith("ate-"):
            source = plan["blocks"][client.agritech.FRAMES.get(label, label.removesuffix("-jei"))]
            if (frame["block"], frame["menu"]) != (source, client.agritech.menu(source)):
                raise RuntimeError("Unexpected AgriTech menu for " + label)
        if label.startswith("sushi-"):
            if (frame["block"], frame["screen"], frame["menu"]) != (
                    plan["blocks"][client.sushi.reference_frames(plan["minecraft"]).get(label, label)], drawers.ADDON, drawers.TITANIUM):
                raise RuntimeError(f"Wrong Sushi Go Crafting screen {label}: {frame}")
        if label.startswith("drawer-"):
            owner = drawers.frames(plan["minecraft"]).get(label, label)
            menu = drawers.CABINET if owner == "drawer-armory_cabinet" else drawers.TITANIUM
            if frame["menu"] != menu or frame["block"] != plan["blocks"][owner]:
                raise RuntimeError("Wrong drawer menu for " + label)
        item = plan["items"].get(label.removesuffix("-loaded") if plan["scenario"] in (
            "energized", "endfilter", "security", "securitydevices") else label)
        if label in requester:
            item = requester[label]
        if label in sticks.WORN or label == "stick-wheel-crafting":
            item = sticks.ITEMS["stick-crafting_table"]
        if label in sticks.ANVIL:
            item = sticks.ANVIL[label]
        if label == "ae2-requester":
            item = ae2.REQUESTER
        expected_item_menu = ae2.ITEM_MENUS.get(item, sticks.MENUS.get(item, item))
        if plan["scenario"] in ("cc", "ccnext") and item:
            # The same pocket item can open different menus in each hand and on a lectern.
            menu, slots, viewer = {
                "cc-offhand": ("pocket_computer_no_term", 9, "NoTermComputerScreen"),
                "cc-lectern": ("pocket_computer_lectern", 9, "PocketComputerLecternScreen"),
            }.get(label, ("computer", 9, "ComputerScreen") if label in cc.POCKETS else ("printout", 1, "PrintoutScreen"))
            expected_item_menu = "computercraft:" + menu
            if (item, frame["slots"], frame["screen"]) != (
                    cc.ITEMS[label], slots, SCREEN_PACKAGES["computercraft"] + viewer):
                raise RuntimeError(f"Unexpected CC media view for {label}: {frame}")
        if label in client.rftools.TABLETS:
            expected_item_menu = client.rftools.menu(item, label)
        if item in client.circuitry.TOOLS:
            expected_item_menu = client.circuitry.TOOLS[item]
        if plan["scenario"] in ("fieldnet", "fieldchem") and label.removesuffix("-preview") in plan["items"]:
            item = plan["items"][label.removesuffix("-preview")]
            expected_item_menu = client.fieldnet.menu(item)
        if item in client.idnet.TOOLS:
            expected_item_menu = client.idnet.TOOLS[item][0]
        if plan["scenario"] == "automation":
            expected_item_menu = client.automation.menu(label)
        if label.startswith("evil-"):
            if (label == "evil-blood_infuser" or label in client.evil.INFUSION) and frame["slots"] != 43:
                raise RuntimeError(f"Wrong Blood Infuser inventory for {label}")
            source = (client.evil.BLOCKS | client.evil.ITEMS | client.evil.PAGES | client.evil.CRAFTING | client.evil.INFUSION)[label]
            if source in client.evil.ITEMS.values():
                item = source
            expected_item_menu = client.evil.menu(source)
            if (frame["block"], frame["menu"]) != (source, expected_item_menu):
                raise RuntimeError("Wrong EvilCraft menu or source for " + label)
        if plan["scenario"] == "dynamics" and label.startswith("id-"):
            source = (client.dynamics.BLOCKS | client.dynamics.ITEMS | client.dynamics.ACTIONS | client.dynamics.PAGES)[label]
            if source in client.dynamics.ITEMS.values():
                item = source
            expected_item_menu = client.dynamics.menu(source)
            if (frame["block"], frame["menu"]) != (source, expected_item_menu):
                raise RuntimeError("Wrong Integrated Dynamics menu or source for " + label)
        if plan["scenario"] == "modular":
            if label in ("mr-router", *client.modular.ROUTER_STEPS) and (
                    frame["menu"] != client.modular.ROUTER or frame["block"] != client.modular.ROUTER):
                raise RuntimeError("Unexpected Modular Router menu")
            if label in client.modular.DIALOGS:
                owner = client.modular.BASE + "sync_upgrade" if label.startswith("mr-sync") else (
                    client.modular.HELD_FILTERS.get(label.removesuffix("-reopen"), client.modular.ROUTER))
                if (frame["block"], frame["screen"], frame["menu"], frame["slots"]) != (
                        owner, client.modular.DIALOGS[label], "", 0):
                    raise RuntimeError("Incorrect native router dialog " + label)
            if label in (*client.modular.INSTALLED, *client.modular.RETURN) and (
                    frame["menu"] != devices[client.modular.PULLER][0] or frame["block"] != client.modular.ROUTER):
                raise RuntimeError("Incorrect installed module editor")
            if label in client.modular.NESTED and (frame["menu"] != client.modular.BASE + "mod_filter"
                                                   or frame["block"] != client.modular.ROUTER):
                raise RuntimeError("Wrong installed smart filter")
            if label in client.modular.FILTER_STEPS:
                item = client.modular.PULLER
            if label in client.modular.MOD_STEPS:
                item = client.modular.BASE + "mod_filter"
            if label in client.modular.TAG_STEPS:
                item = client.modular.BASE + "tag_filter"
            if label in client.modular.CHEMICAL:
                item = client.modular.CHEMICAL[label]
            if item:
                expected_item_menu = devices[item][0]
        if plan["scenario"] == "bumblezone" and label.startswith("bz-"):
            owner = "-".join(label.split("-")[:2])
            source = (client.bumblezone.BLOCKS | client.bumblezone.ITEMS)[owner]
            if (frame["menu"], frame["block"]) != (client.bumblezone.MENUS[owner], source):
                raise RuntimeError("Unexpected Bumblezone source or menu for " + label)
        if plan["scenario"] == "aetherii" and (label in aetherii.BOOK or label == "aetherii-resumed") and frame["menu"] != "aether_ii:guidebook":
            raise RuntimeError("Wrong Aether II Guidebook menu " + label)
        if plan["scenario"] == "aetherii" and (label in aetherii.CYCLES or label in aetherii.FORGE):
            source = aetherii.CYCLES.get(label, aetherii.BLOCKS["aetherii-arkenium_forge"])
            if (frame["block"], frame["menu"]) != (source, source):
                raise RuntimeError("Incorrect Aether II processing owner " + label)
        if label in client.DUNGEON_STORAGE.get(plan["scenario"], {}):
            if (frame["menu"], frame["slots"], frame["block"]) != (
                    "minecraft:generic_9x3", 63, client.DUNGEON_STORAGE[plan["scenario"]][label]):
                raise RuntimeError("Unexpected dungeon chest " + label)
        if plan["scenario"] == "aether" and label.startswith("aether-"):
            source = client.aether.BLOCKS.get(label, client.aether.CYCLES.get(label, client.aether.BOOK))
            if (frame["menu"], frame["block"]) != (source, source):
                raise RuntimeError("Unexpected Aether source or menu for " + label)
        transport = industrial.reference_transport(plan["minecraft"]).get(label)
        if transport and (frame["block"], frame["menu"]) != (transport, transport):
            raise RuntimeError("Wrong Industrial Foregoing upgrade menu for " + label)
        if label in industrial.PLACED and (frame["block"], frame["menu"]) != (industrial.PLACED[label], drawers.TITANIUM):
            raise RuntimeError("Wrong placed Infinity Backpack menu for " + label)
        if label in industrial.INFINITY or label in industrial.PORTABLE_FRAMES:
            item = industrial.PORTABLE_FRAMES.get(label, item)
            expected_item_menu = drawers.TITANIUM
        if plan["scenario"] == "magica" and label.removesuffix("-loaded") in plan["items"]:
            item = plan["items"][label.removesuffix("-loaded")]
            expected_item_menu = client.magica.BAG if item == client.magica.BAG else client.magica.BOOK
            if frame["slots"] != (52 if item == client.magica.BAG else 76):
                raise RuntimeError(f"Incorrect Ars Magica socket count {label}: {frame}")
        if label.removesuffix("-loaded") in client.ars.ITEMS:
            owner = label.removesuffix("-loaded")
            item = plan["items"][owner]
            expected_item_menu = client.ars.SCREENS[owner][1]
            expected_slots = 61 if owner == "ars-binder" else (
                90 if owner == "ars-caster" and plan["minecraft"] == "1.21.1" else 63)
            if frame["slots"] != expected_slots:
                raise RuntimeError("Wrong Ars slot count for " + label)
        if label in client.artifice.FRAMES:
            source = "artifice-musket" if label == "artifice-bullets" else label.removesuffix("-loaded")
            item = plan["items"][source]
            expected_item_menu = "irons_artifice:gun"
            if frame["slots"] != 41:
                raise RuntimeError("Unexpected modifier socket count for " + label)
        if label.startswith("bhc-"):
            item = plan["items"][label.removesuffix("-loaded")]
            expected_item_menu = item + ("_container" if plan["minecraft"] == "1.20.1" else "")
            if frame["slots"] != (41 if item == "bhc:soul_heart_amulet" else 40):
                raise RuntimeError("Unexpected heart socket count for " + label)
        if label in pocket.ITEMS or label in pocket.FRAMES:
            item = pocket.FRAMES.get(label, item)
            expected_item_menu = pocket.MENU
            if frame["slots"] != 36:
                raise RuntimeError("Unexpected physical Pocket Storage slots for " + label)
        if label.startswith("villager-"):
            if (frame["block"], frame["menu"], frame["slots"]) != (
                    plan["blocks"]["-".join(label.split("-")[:2])], villagers.menu(label), villagers.SLOTS[label.split("-")[1]]):
                raise RuntimeError("Wrong Easy Villagers menu " + label)
        if label.removesuffix("-loaded") in quarry.FILTER_ROWS:
            item = quarry.FILTER
            expected_item_menu = quarry.FILTER_MENU
            if frame["slots"] != quarry.FILTER_ROWS[label.removesuffix("-loaded")] * 9 + 36:
                raise RuntimeError("Wrong filter size")
        if label in client.security.BOOK and (frame["block"], frame["menu"]) != ("securitycraft:reinforced_lectern",) * 2:
            raise RuntimeError(f"Wrong reinforced lectern for {label}")
        if label in ("security-boat", "security-boat-active") and (frame["block"], frame["menu"]) != (
                "securitycraft:oak_security_sea_boat", "securitycraft:customize_entity"):
            raise RuntimeError(f"Wrong sea boat editor for {label}")
        if plan["scenario"] == "keypads" and label.startswith("lock-"):
            if (frame["block"], frame["screen"], frame["menu"], frame["slots"]) != client.security.keypad_frames()[label]:
                raise RuntimeError(f"Unexpected owner dialog or keypad menu {label}: {frame}")
        if plan["scenario"] in ("security", "securitydevices") and label.startswith("sc-"):
            owner = client.security.VISIT_FRAMES.get(label, label.removesuffix("-active"))
            source = item or plan["items"].get(owner) or plan["blocks"][owner]
            expected_item_menu = client.security.menu(source)
            slots = {"sc-storage": 74, "sc-stock": 61, "sc-walls": 92}.get(owner)
            if slots is not None and frame["slots"] != slots:
                raise RuntimeError(f"Wrong Security Craft storage variant {label}: {frame}")
            if (frame["block"], frame["menu"], frame["screen"]) != (
                    source, expected_item_menu, client.security.screen(source)):
                raise RuntimeError(f"Wrong Security Craft route {label}: {frame}")
        if plan["scenario"] == "forcecraft" and label in client.forcecraft.editors(plan["minecraft"]):
            source, screen = client.forcecraft.editors(plan["minecraft"])[label]
            if (frame["block"], frame["menu"], frame["screen"], frame["slots"]) != (source, "", screen, 0):
                raise RuntimeError(f"Wrong ForceCraft standalone route {label}: {frame}")
        elif plan["scenario"] == "forcecraft" and label.startswith("fc-"):
            owner = client.forcecraft.interactions(plan["minecraft"]).get(label, label)
            source = (plan["items"] | plan["blocks"])[owner]
            expected_item_menu = client.forcecraft.menu(source)
            if (frame["block"], frame["menu"], frame["screen"]) != (
                    source, expected_item_menu, client.forcecraft.screen(source, plan["minecraft"])):
                raise RuntimeError(f"Wrong ForceCraft route {label}: {frame}")
        if label.startswith("mgu-"):
            block = plan["blocks"][client.mgu.STATES.get(label, label.removesuffix("-active"))]
            if (frame["block"], frame["menu"], frame["screen"]) != (
                    block, client.mgu.menu(block), client.mgu.screen(block)):
                raise RuntimeError(f"Wrong Mob Grinding Utils machine {label}: {frame}")
        if label.startswith("mb-"):
            states = client.modbees.states(plan["minecraft"], plan["scenario"] == "modbeesplain")
            block = plan["blocks"][states.get(label, label)]
            if (frame["block"], frame["menu"], frame["screen"]) != (
                    block, client.modbees.menu(block), client.modbees.screen(block)):
                raise RuntimeError(f"Wrong Modular Bees machine {label}: {frame}")
        if plan["scenario"] == "productive" and label != "inventory-after-resource-reload":
            source = client.productive.states(plan["minecraft"]).get(label, label)
            block = plan["blocks"][source]
            if (frame["block"], frame["menu"], frame["screen"]) != (
                    block, client.productive.menu(block), client.productive.screen(block)):
                raise RuntimeError(f"Wrong Productive machine {label}: {frame}")
        if label.startswith("silent-"):
            subject = silent_routes[silent_states.get(label, label)]
            if subject.startswith("silentgems:") and frame["slots"] != 63:
                raise RuntimeError(f"Expected 27 bag and 36 player slots for {label}")
            # Stock SgMenuTypes uses getSuperMixer() in the crude factory, despite selecting CrudeMixerScreen.
            expected_item_menu = ("silentgear:super_mixer" if subject == "silentgear:crude_mixer"
                                  else client.silent.menu(subject))
            if (frame["block"], frame["menu"], frame["screen"]) != (
                    subject, expected_item_menu, client.silent.screen(subject, plan["minecraft"])):
                raise RuntimeError(f"Wrong Silent Gear screen {label}: {frame}")
        if label == client.pncwork.ARMOR:
            if frame["block"] != "pneumaticcraft:pneumatic_helmet" or frame["menu"] or frame["slots"]:
                raise RuntimeError("Pneumatic armor options acquired a container")
        elif label.startswith("pnc-") and plan["scenario"] == "pncwork":
            source, expected_item_menu, screen, slots = client.pncwork.page(label, plan["minecraft"])
            if (frame["block"], frame["menu"], frame["screen"]) != (source, expected_item_menu, screen):
                raise RuntimeError(f"Unexpected PneumaticCraft page {label}: {frame}")
            if slots is not None and frame["slots"] != slots:
                raise RuntimeError(f"Unexpected PneumaticCraft slot count {label}: {frame}")
        elif label.startswith("pnc-") and plan["scenario"] == "pnctools":
            source, expected_item_menu, expected_screen = client.pnctools.route(label)
            if (frame["block"], frame["menu"], frame["screen"]) != (source, expected_item_menu, expected_screen):
                raise RuntimeError(f"Wrong PneumaticCraft editor {label}: {frame}")
            if label.endswith("-editor") and frame["slots"] != 45:
                raise RuntimeError("Missing upgrade cells for " + label)
        elif label.startswith("pnc-"):
            block = client.pnc.BLOCKS[client.pnc.FRAMES.get(label, label)]
            if (frame["block"], frame["menu"], frame["screen"]) != (
                    block, client.pnc.menu(block), client.pnc.screen(block, plan["minecraft"])):
                raise RuntimeError(f"Wrong PneumaticCraft machine {label}: {frame}")
        if label.startswith("ln-"):
            owner = client.logistics.FRAMES.get(label, label)
            screen, expected_item_menu, count = client.logistics.route(owner)
            item = client.logistics.ITEMS.get(owner)
            source = client.logistics.BLOCKS.get(owner, item)
            if (frame["block"], frame["menu"], frame["slots"], frame["screen"]) != (source, expected_item_menu, count, screen):
                raise RuntimeError(f"Wrong Logistics Networks editor {label}: {frame}")
        if label.startswith("tl-"):
            owner = client.labels.FRAMES.get(label, label)
            if (frame["block"], frame["menu"], frame["slots"]) != (plan["blocks"][owner], client.labels.MENU, 38):
                raise RuntimeError(f"Wrong Transfer Label {label}: {frame}")
        if label.startswith("classic-"):
            owner = client.classicpipes.FRAMES.get(label, label)
            _, expected_item_menu, count = client.classicpipes.route(owner)
            if (frame["block"], frame["menu"], frame["slots"]) != (plan["blocks"][owner], expected_item_menu, count):
                raise RuntimeError(f"Wrong Classic Pipes editor {label}: {frame}")
        if label in client.dire.COPIER:
            if (frame["block"], frame["menu"], frame["slots"]) != ("justdirethings:machinesettingscopier", "", 0):
                raise RuntimeError(f"Unexpected standalone Just Dire Things copier {label}: {frame}")
        elif label.startswith("dire-"):
            owner = client.dire.FRAMES.get(label, label)
            _, expected_item_menu, count = client.dire.ROUTES[owner]
            item = plan["items"].get(owner, item)
            expected_source = client.dire.BLOCKS.get(owner, item)
            if (frame["block"], frame["menu"], frame["slots"]) != (expected_source, expected_item_menu, count):
                raise RuntimeError(f"Wrong Just Dire Things editor {label}: {frame}")
        if label == "crop-reader" and (frame["block"], frame["menu"], frame["slots"]) != ("", "minecraft:inventory", 46):
            raise RuntimeError(f"Wrong Croptopia guide tooltip inventory: {frame}")
        if label in client.patchouli.PACK_SCREENS or label in client.cropguide.SCREENS:
            screen, source, menu, slots = client.patchouli.PACK_SCREENS.get(label) or client.cropguide.SCREENS[label]
            if (frame["screen"], frame["block"], frame["menu"], frame["slots"]) != (screen, source, menu, slots):
                raise RuntimeError(f"Unexpected Patchouli book state for {label}: {frame}")
        elif label.startswith("laser-"):
            owner = "laser-node" if label in client.laserio.NODE_FRAMES else client.laserio.FRAMES.get(label, label)
            item = plan["items"].get(owner, item)
            editor = "laser-card_item" if label == "laser-node-card" else owner
            expected_item_menu, _, count = client.laserio.route(plan["minecraft"], editor)
            expected_source = client.laserio.BLOCKS.get(owner, item)
            if (frame["block"], frame["menu"], frame["slots"]) != (expected_source, expected_item_menu, count):
                raise RuntimeError(f"Incorrect LaserIO editor {label}: {frame}")
        if label == client.gadgets.FILTER or label in client.gadgets.FILTER_FRAMES:
            item = client.gadgets.LASER
            expected_item_menu = "mininggadgets:filter_container"
            if frame["slots"] != 63:
                raise RuntimeError("Wrong Mining Gadget filter slots")
        if label.startswith("gadget-"):
            name = "-".join(label.split("-")[:2])
            if (frame["block"], frame["menu"], frame["slots"]) != (
                    plan["blocks"][name], *client.gadgets.MENUS[name]):
                raise RuntimeError("Wrong gadget menu " + label)
        if label.startswith("quarry-"):
            name = label.split("-")[1]
            menu = "quarry_module" if label.endswith("-modules") else name
            if (frame["block"], frame["menu"]) != (
                    plan["blocks"]["quarry-" + name], "quarryplus:gui_" + menu):
                raise RuntimeError("Wrong QuarryPlus menu " + label)
        if label.startswith("mystical-"):
            name = "-".join(label.split("-")[:2])
            block = plan["blocks"][name]
            slots = (mystical.AGRICULTURE_SLOTS | mystical.AUTOMATION_SLOTS)[name.split("-")[1]]
            menu = {"mysticalagriculture:inferium_furnace": "minecraft:furnace",
                    "mysticalagriculture:seed_reprocessor": "mysticalagriculture:reprocessor"}.get(block, block)
            if (frame["block"], frame["menu"], frame["slots"]) != (block, menu, slots):
                raise RuntimeError("Wrong Mystical machine " + label)
        if label.startswith("farm-"):
            name = "-".join(label.split("-")[:2])
            owner = plan["blocks"][name]
            if (frame["block"], frame["menu"], frame["slots"]) != (owner, owner, farming.SLOTS[name]):
                raise RuntimeError("Wrong Farming menu " + label)
        if label.startswith(kitchen.BOARD):
            board = "minecraft:crafting" if plan["minecraft"] == "1.21.1" else kitchen.BOARD_ID
            if (frame["block"], frame["menu"], frame["slots"]) != (kitchen.BOARD_ID, board, 46):
                raise RuntimeError("Wrong cutting board source " + label)
        if label in kitchen.CONNECTED_OVEN and (frame["block"], frame["menu"], frame["slots"]) != (
                "cookingforblockheads:black_oven", "cookingforblockheads:oven", 56):
            raise RuntimeError("Wrong connected oven " + label)
        if label.startswith("cookbook-"):
            owner = (kitchen.TABLE | kitchen.BOOKS)["-".join(label.split("-")[:2])]
            expected_item_menu = owner.replace("no_filter_edition", "no_filter_book")
            if (frame["block"], frame["menu"], frame["slots"]) != (owner, expected_item_menu, 57):
                raise RuntimeError("Wrong cooking or recipe book source " + label)
        if plan["scenario"] in ("dank", "atm11") and label.startswith("dank-"):
            docked = label in dank.DOCK_FRAMES or label == dank.AUTO_CLEAR
            item = "dankstorage:dock" if docked else dank.ITEMS.get(label, dank.ITEMS["dank-1"])
            expected_item_menu = dank.ITEMS["dank-1"] if docked else dank.menu(plan["minecraft"], item)
        if plan["scenario"] in ("reborn", "teamchisel") and label.startswith("carving-"):
            fixture = client.PANELS[plan["scenario"]]
            item = client.carving.AUTO.get(label, fixture.item)
            expected_item_menu = client.carving.AUTO.get(label, fixture.menu)
        if plan["scenario"] in ("chisel", "corelib") and (
                label in client.PANELS["chisel"].FRAMES or label.startswith("pack-chipped")):
            fixture = client.PANELS["chisel"]
            item = fixture.ITEM
            expected_item_menu = fixture.MENU
            if (frame["block"], frame["menu"]) != (item, expected_item_menu):
                raise RuntimeError(f"Wrong chisel menu for {label}")
        if plan["scenario"] in ("magnets", "coils", "corelib", "atm10", "atm11") and label.startswith("magnet-"):
            fixture = client.coils if plan["scenario"] == "coils" else client.magnets
            key = label.removesuffix("-changed").removesuffix("-filter").removesuffix("-reopened").removesuffix("-axis")
            key = key.removesuffix("-scale-3")
            expected_item_menu = fixture.MENUS[key]
            if plan["scenario"] in ("atm10", "atm11") and frame["slots"] != 45:
                raise RuntimeError(f"Wrong advanced coil slot count for {label}")
            if (frame["block"], frame["menu"]) != (fixture.BLOCKS.get(key) or fixture.ITEMS[key], expected_item_menu):
                raise RuntimeError(f"Wrong magnet control for {label}")
        if plan["scenario"] == "mekdevices":
            if label in ("mek-module", "mek-options") and frame["menu"] != "mekanism:module_tweaker":
                raise RuntimeError(f"Wrong module selector for {label}")
            if label.startswith("mek-robit") and (frame["block"], frame["menu"]) != (
                    "mekanism:robit", mekanism.ROBIT.get(label, "mekanism:main_robit")):
                raise RuntimeError(f"Wrong Robit page for {label}")
            if label in mekanism.DEVICE_PAGES or label == mekanism.CRAFTING:
                item = "mekanism:portable_qio_dashboard"
                expected_item_menu = mekanism.DEVICE_PAGES.get(label, item)
            elif item in ("mekanism:personal_chest", "mekanism:personal_barrel"):
                expected_item_menu = "mekanism:personal_storage_item"
        if plan["scenario"] == "aeworn" and label in client.aeworn.frames(plan["minecraft"]):
            item = ae2.UNIVERSAL
            expected_item_menu = ae2.CRAFTING_MENU
        if plan["scenario"] == "aenet" and label in aenet.remote(plan["minecraft"]) | aenet.RESIZE:
            item = ae2.BASIC
            expected_item_menu = ae2.BASIC_MENU
        if plan["scenario"] == "aeemc" and label in (plan["blocks"] | plan["items"]):
            source = plan["blocks"].get(label, item)
            expected_item_menu = aeemc.menu(plan["minecraft"], source)
            if (frame["block"], frame["menu"]) != (source, expected_item_menu):
                raise RuntimeError("Unexpected EMC owner for " + label)
        if item == aenet.ANALYSER and plan["minecraft"] == "1.20.1":
            expected_item_menu = "ae2:network_analyser"
        if label in (stick_links.APPLIED_JOB | stick_links.REFINED_JOB) and (
                frame["screen"], frame["menu"]) != ("", "minecraft:inventory"):
            raise RuntimeError("Unexpected screen during linked stick placement " + label)
        if label in (stick_links.APPLIED | stick_links.REFINED) and (
                frame["block"], frame["menu"], frame["slots"]) != (stick_links.ITEM, "", 0):
            raise RuntimeError("Expected standalone Construction Stick options for " + label)
        if label == "ae2-stick-linked" and not frame["block"] == frame["menu"] == aenet.RADIO:
            raise RuntimeError("Stick was linked outside the access point")
        if plan["scenario"] == "aekeys" and label != "inventory-after-resource-reload":
            if label in aekeys.PATTERN:
                item = "ae2:pattern_encoding_terminal"
                expected_item_menu = "ae2:patternterm"
            else:
                source = aekeys.transfers(plan["minecraft"]).get(label, label.removesuffix("-hover"))
                item = plan["items"][source]
                expected_item_menu = aekeys.menus(plan["minecraft"])[source]
        if plan["scenario"] == "aearcane":
            if label == "ae2-essentia-hover":
                item = aearcane.CELL
            if label in aearcane.SCANS:
                item = aearcane.ITEMS["ae2-wireless_arcane_terminal"]
            if label in aearcane.ACTIONS:
                item = aearcane.ACTIONS[label]
            expected_item_menu = aearcane.MENUS.get(item, item)
        if plan["scenario"] == "aeflux":
            source = label.removesuffix("-hover").removesuffix("-clear")
            if source in aeflux.ITEMS:
                item = aeflux.ITEMS[source]
                expected_item_menu = aeflux.menu(item, plan["minecraft"])
        if plan["scenario"] == "steps" and label.startswith("rs-"):
            if label in refined.STEP_GRID:
                owner = "refinedstorage:grid"
            elif label in refined.STEP_ORDER:
                owner = "refinedstorage:crafting_grid"
            elif label in refined.STEP_TASK:
                owner = "stepcrafter:step_crafting_monitor"
            elif label in refined.STEP_NAMES or label in refined.STEP_PATTERN:
                owner = "stepcrafter:step_crafter"
            elif label in refined.STEP_GROUPS:
                owner = refined.STEP_GROUPS[label]
            elif label in refined.STEP_FILTER:
                owner = "stepcrafter:step_requester"
            else:
                owner = refined.STEP_BLOCKS[label]
            if frame["block"] != owner or frame["menu"] != owner:
                raise RuntimeError("Incorrect Step Crafter owner for " + label)
        if plan["scenario"] in ("aeflux", "enderdrives") and label.startswith("ender-"):
            source = (label.removesuffix("-edit").removesuffix("-reopen").removesuffix("-personal")
                      .removesuffix("-team").removesuffix("-handoff"))
            if (frame["block"], frame["menu"], frame["slots"]) != (aeflux.DRIVES[source], "", 0):
                raise RuntimeError("Incorrect native frequency selector for " + label)
        if (plan["scenario"] in ("aeaddons", "aefabric", "aetree", "aerequests", "aeworn") and plan["minecraft"] == "1.20.1" and item
                and item not in (ae2.OMNI, ae2.OMNI_LARGE, ae2.BASIC) and not item.startswith("advanced_ae:")):
            key = item.split(":")[1].removesuffix("_part")
            expected_item_menu = "ae2:" + {"ex_pattern_access": "ex_pattern_access_terminal",
                                           "wireless_universal_terminal": "wireless_crafting_terminal",
                                           "wireless_ex_pat": "u_wireless_ex_pattern_access_terminal"}.get(key, key)
        if plan["scenario"] == "theurgy" and label.startswith("theurgy-"):
            item = plan["items"][label.removesuffix("-loaded")]
            expected_item_menu = client.theurgy.menu(item, plan["minecraft"])
        if plan["scenario"] == "vitae" and item:
            expected_item_menu = client.vitae.route(label)[0]
        if plan["scenario"] == "tempad" and item:
            expected_item_menu = client.tempad.ROUTES[label][1]
        if plan["scenario"] == "stellaris" and item:
            expected_item_menu = client.stellaris.routes(plan["minecraft"])[label][1]
        if plan["scenario"] in ("actual", "enviro", "fluxgrid", "myths", "fishing") and item:
            expected_item_menu = client.PANELS[plan["scenario"]].ROUTES[label][0]
        if plan["scenario"] == "endfilter" and item:
            expected_item_menu = enderio.filter_menu(item, plan["minecraft"])
        if plan["scenario"] == "rsaddons" and label in refined.QUARTZ_FRAMES:
            item = refined.ADDON_ITEMS[refined.QUARTZ_POWERED]
            expected_item_menu = refined.WIRELESS_MENU
        elif plan["scenario"] == "rsaddons" and label in refined.UPGRADE_MENUS:
            item = refined.ADDON_ITEMS["rs-wireless_crafting_grid"]
            expected_item_menu = refined.UPGRADE_MENUS[label]
        elif plan["scenario"] == "rsaddons" and item:
            expected_item_menu = refined.WIRELESS_MENU
        if plan["scenario"] == "rstypes" and label.startswith("rs-type-"):
            source = label.removesuffix("-priority-edit").removesuffix("-gauge")
            menu = "refinedtypes:" + source.removeprefix("rs-type-") + "_storage_block"
            if (frame["block"], frame["menu"], frame["slots"]) != (plan["blocks"][source], menu, 45):
                raise RuntimeError("Wrong Refined Types owner for " + label)
        if plan["scenario"] == "rsgear":
            source = refined.CHEMICAL_ACTIONS.get(label, label)
            if source in refined.CHEMICAL and (frame["block"], frame["menu"], frame["slots"]) != (
                    refined.CHEMICAL[source], refined.CHEMICAL_MENU, 45):
                raise RuntimeError("Wrong Refined Storage chemical block, menu or slots " + label)
            if label in refined.GEAR_MOVES:
                item = expected_item_menu = "refinedstorage:wireless_grid"
            elif item:
                kind = label.removeprefix("rs-worn-").removeprefix("powered-").removeprefix("empty-")
                expected_item_menu = refined.menu(kind)
        if plan["scenario"] == "rstiers" and label.endswith("_upgrade-selected"):
            item = refined.CLASSIC_TIER_ITEMS[label.removesuffix("-selected")]
        if plan["scenario"] == "rstiers" and label in refined.CLASSIC_MODES | refined.CLASSIC_RADIO:
            item = refined.CLASSIC_TIER_ITEMS["rs-classic-wireless_universal_grid"]
            if frame["slots"] != (52 if label.endswith("-crafting") else 42):
                raise RuntimeError("Wrong classic Universal Grid mode layout at " + label)
        if plan["scenario"] == "rstiers" and label in refined.RADIO_FRAMES:
            item = refined.UNIVERSAL["rs-wireless_universal_grid"]
        if plan["scenario"] == "rstiers" and item:
            expected_item_menu = (refined.UNIVERSAL_TABS.get(label, "refinedstorage:wireless_grid")
                                  if plan["minecraft"] != "1.20.1"
                                  else item if item.endswith("_upgrade") else "refinedstorage:grid")
        if plan["scenario"] == "rsclassic" and item:
            expected_item_menu = refined.classic_menu(label.removeprefix("rs-classic-"))
        if plan["scenario"] == "rsroutes" and item:
            expected_item_menu = refined.menu(label.removeprefix("rs-"))
        if plan["scenario"] == "engineering" and item:
            expected_item_menu = client.engineering.ITEM_MENUS[label]
        if item == client.blazeguide.ITEM:
            expected_item_menu = client.blazeguide.MENU
        if item == ae2.HELMET:
            expected_item_menu = "advanced_ae:" + label.removeprefix("ae2-")
        if item and (frame["block"] != item or frame["menu"] != expected_item_menu):
            raise RuntimeError("Wrong held item or menu for " + label)
        if label in wireless and (frame["block"], frame["menu"], frame["screen"]) != wireless[label]:
            raise RuntimeError("Wrong wireless subview or transition for " + label)
        if label in ae2.GIGA_PAGES | {"ae2-giga_pattern_provider"} and (
                frame["block"], frame["menu"], frame["slots"]) != ("expandedae:giga_pattern_provider", "ae2:giga_pattern_provider", 334):
            raise RuntimeError("Wrong Giga Pattern Provider grids for " + label)
        if label in ae2.WORK_AREA and not frame["block"] == frame["menu"] == "extendedae:vacuum_interface":
            raise RuntimeError("Work area left its Vacuum Interface session")
        if label.startswith("learner-") and label.endswith("-hud") and (
                frame["screen"], frame["menu"], frame["block"]) != ("", "minecraft:inventory", "hostilenetworks:deep_learner"):
            raise RuntimeError("Unexpected Deep Learner HUD source")
        if label == "directive-tooltip" and (frame["menu"], frame["block"]) != ("minecraft:inventory", "hostilenetworks:fab_directive"):
            raise RuntimeError("Unexpected Fabrication Directive tooltip owner")
        if label.startswith("kitchen-"):
            owner = "-".join(label.split("-")[:2])
            if (frame["block"], frame["menu"]) != (plan["blocks"][owner], kitchen.MOD + ":" + kitchen.menu(label)):
                raise RuntimeError("Wrong Cooking for Blockheads appliance " + label)
        if label.startswith("neural-"):
            owner = (plan["blocks"] | plan["items"])["-".join(label.split("-")[:2])]
            if (frame["block"], frame["menu"]) != (owner, owner):
                raise RuntimeError("Unexpected Hostile Networks owner for " + label)
        if label.startswith("station-") and (frame["menu"], frame["slots"]) != (client.PANELS["stations"].MENU, 100):
            raise RuntimeError(f"Wrong crafting station menu for {label}: {frame}")
        if label.startswith("loot-") and (frame["menu"], frame["slots"]) != ("minecraft:generic_9x3", 63):
            raise RuntimeError("Wrong Lootr player storage for " + label)
        if label in craftingtweaks.FRAMES and (frame["menu"], frame["block"]) != ("minecraft:crafting", "minecraft:crafting_table"):
            raise RuntimeError("Wrong crafting table for " + label)
        if label in energized.CARTS and not frame["block"] == frame["menu"] == energized.CARTS[label]:
            raise RuntimeError("Wrong battery minecart for " + label)
        if label in energized.BLOCKS and frame["menu"] != "energizedpower:" + label.removeprefix("energy-"):
            raise RuntimeError("Wrong Energized Power menu for " + label)
        if label in ("eio-coordinate", "eio-printout") and frame["menu"] != "enderio:coordinate":
            raise RuntimeError("Coordinate selector did not open its native editor")
        if label.startswith("furniture-"):
            _, menu = furniture[label]
            slots = {"minecraft:smoker": 39, "minecraft:generic_9x1": 45}.get(menu, 63)
            if frame["menu"] != menu or frame["slots"] != slots:
                raise RuntimeError("Unexpected furniture route " + label)
            if menu.startswith("minecraft:") and not frame["screen"].endswith(
                    ".SmokerScreen" if menu == "minecraft:smoker" else ".ContainerScreen"):
                raise RuntimeError("Wrong inherited furniture screen " + label)
        if label in enderio.SIGNALS:
            owner = enderio.SIGNALS[label]
            if (frame["block"], frame["menu"]) != (owner, enderio.filter_menu(owner, plan["minecraft"])):
                raise RuntimeError("Wrong signal editor for " + label)
        if label.startswith("eio-conduit-"):
            owner = enderio.EXTENSIONS.get(label, enderio.BUNDLE.get(label, "enderio:conduit"))
            if (frame["block"], frame["menu"]) != ("enderio:conduit", owner):
                raise RuntimeError("Wrong conduit connection or editor for " + label)
        if label in client.niard.FRAMES and not frame["block"] == frame["menu"] == "enderio:niard":
            raise RuntimeError("Wrong NIARD range owner at " + label)
        if label in enderio.CONTROLS and not frame["block"] == frame["menu"] == "enderio:alloy_smelter":
            raise RuntimeError("Wrong smelter for " + label)
        if label in plan["blocks"] and label.startswith("eio-") and frame["menu"] != "enderio:" + label[4:]:
            raise RuntimeError("Wrong Ender IO route for " + label)
        if label in energized.CONTROLS and not frame["block"] == frame["menu"] == energized.CONTROLS[label]:
            raise RuntimeError("Unexpected Energized Power control owner for " + label)
        if label in energized.PATTERNS and not frame["block"] == frame["menu"] == energized.PATTERNS[label]:
            raise RuntimeError("Unexpected Energized Power recipe owner for " + label)
        if label in ae2.REACTION and not frame["block"] == frame["menu"] == "advanced_ae:reaction_chamber":
            raise RuntimeError("Bucket transfer left its Reaction Chamber session")
        if label in ae2.PATTERN_PAGES:
            modifier = ((plan["items"]["ae2-pattern_modifier"], "ae2:pattern_modifier") if plan["minecraft"] == "1.20.1"
                        else ("extendedae:pattern_modifier", "extendedae:pattern_modifier"))
            if (frame["block"], frame["menu"]) != modifier:
                raise RuntimeError("Page change left its Pattern Modifier session")
        if label == "ae2-void-matter" and not frame["block"] == frame["menu"] == "extendedae:void_cell":
            raise RuntimeError("Mode change left its Void Cell session")
        if label in ae2.ARMOR_STYLE and (frame["block"], frame["menu"]) != (ae2.HELMET, "advanced_ae:quantum_armor_style_config"):
            raise RuntimeError("Wrong armor palette owner for " + label)
        if label in ae2.ARMOR_TOGGLES and (frame["block"], frame["menu"]) != (ae2.HELMET, "advanced_ae:quantum_armor_config"):
            raise RuntimeError("Upgrade toggle left the equipped Quantum Helmet's menu")
        if label in plan["blocks"] and (label.startswith("ae2-exp_") or label == "ae2-giga_pattern_provider"):
            # Both releases register their own factory but construct AE2's
            # IOPortMenu, which passes its own TYPE to the superclass.
            menu = "ae2:ioport" if label == "ae2-exp_io_port" else plan["blocks"][label]
            if plan["minecraft"] == "1.20.1":
                menu = menu.replace("expandedae:", "ae2:")
            if frame["menu"] != menu or frame["screen"] != prefix:
                raise RuntimeError("Wrong Expanded AE menu or screen for " + label)
        if label.startswith("mek-formed-logic-") and label.endswith("-selected"):
            source = label.removesuffix("-selected")
            if (frame["block"], frame["menu"]) != (mekanism.BLOCKS[source], mekanism.menu(source)):
                raise RuntimeError(f"Wrong logic adapter for {label}")
        if label.startswith("mek-"):
            pages = mekanism.pages(plan["minecraft"]) | mekanism.wireless_frames(plan["minecraft"])
            if label in pages and frame["menu"] != pages[label]:
                raise RuntimeError(f"Wrong Mekanism page for {label}: {frame['menu']}")
        if label in mekanism.BLOCKS and frame["menu"] != mekanism.menu(label):
            raise RuntimeError(f"Wrong Mekanism menu for {label}: {frame['menu']}")
        if label in {"rs-amount-edit", "rs-amount-confirm"} and not frame["block"] == frame["menu"] == "cabletiers:elite_interface":
            raise RuntimeError("Wrong Cable Tiers amount owner for " + label)
        if label in refined.ADVANCED_FILTERS:
            source = refined.ADVANCED_FILTERS[label]
            block = plan["blocks"][source]
            expected = report["frames"][source]["screen"]
            slots = 76 if plan["minecraft"] == "1.20.1" else 58
            if (frame["block"], frame["menu"], frame["screen"], frame["slots"]) != (block, block, expected, slots):
                raise RuntimeError("Wrong Extra Storage filter owner for " + label)
        if label in refined.DISK_FRAMES:
            legacy = plan["minecraft"] == "1.20.1"
            source = "rs-classic-cable-elite_disk_manipulator" if legacy else "rs-cable-elite_disk_interface"
            block = plan["blocks"][source]
            if (frame["block"], frame["menu"], frame["slots"]) != (block, refined.native_tier_menu(source, block), 88 if legacy else 64):
                raise RuntimeError("Wrong Cable Tiers disk owner for " + label)
        if label in refined.TAG_FRAMES and not frame["block"] == frame["menu"] == "cabletiers:elite_importer":
            raise RuntimeError("Wrong Cable Tiers editor owner for " + label)
        if plan["scenario"] == "rstiers" and label.endswith("-priority-edit"):
            source = refined.TIER_PRIORITIES[label.removesuffix("-edit")]
            block = plan["blocks"][source]
            if (frame["block"], frame["menu"], frame["slots"]) != (block, refined.native_tier_menu(source, block), 45):
                raise RuntimeError("Wrong priority dialog owner for " + label)
        if plan["scenario"] == "rstiers" and label in plan["blocks"]:
            block = plan["blocks"][label]
            if label in refined.TIERED_CABLES and label.endswith("_disk_interface"):
                expected = "com.ultramega.cabletiers.common.storage.diskinterface.TieredDiskInterfaceScreen"
                if frame["screen"] != expected:
                    raise RuntimeError(f"Wrong disk interface screen for {label}: {frame['screen']}")
            if (frame["block"], frame["menu"]) != (block, refined.native_tier_menu(label, block)):
                raise RuntimeError(f"Wrong tiered storage menu for {label}: {frame['menu']}")
        if plan["scenario"] == "rsaddons" and label in refined.ADDON_BLOCKS and frame["menu"] != refined.ADDON_BLOCKS[label]:
            raise RuntimeError("Wrong Refined Storage addon menu for " + label)
        if label in refined.FLOW_FRAMES | refined.ENERGY_FRAMES:
            base = "rs-flow_grid" if label in refined.FLOW_FRAMES else "rs-network_energizer"
            if not frame["block"] == frame["menu"] == refined.ADDON_BLOCKS[base]:
                raise RuntimeError("Wrong analytics owner for " + label)
        if label == "rs-fluid-pattern" and not frame["block"] == frame["menu"] == "refinedstorage:pattern_grid":
            raise RuntimeError("Wrong owner for the fluid substitution tooltip")
        if label in refined.ALTERNATIVES and not frame["block"] == frame["menu"] == "refinedstorage:pattern_grid":
            raise RuntimeError("Wrong owner for the processing ingredient editor")
        if label == "rs-monitor-preview" and (frame["block"], frame["menu"]) != (
                "refinedstorage:storage_monitor", "refinedstorage:autocrafting_storage_monitor"):
            raise RuntimeError("Unexpected Refined Storage monitor preview")
        if label in refined.CLASSIC and (frame["block"] != refined.CLASSIC[label]
                or frame["menu"] != refined.classic_menu(label.removeprefix("rs-classic-"))):
            raise RuntimeError("Wrong Forge Refined Storage owner for " + label)
        if plan["scenario"] == "rsclassic" and label in refined.CLASSIC_ACTIONS:
            block = refined.CLASSIC_ACTIONS[label]
            if (frame["block"], frame["menu"]) != ("refinedstorage:" + block, refined.classic_menu(block)):
                raise RuntimeError("Wrong Forge Refined Storage action owner for " + label)
        if plan["scenario"] == "rsroutes" and label in refined.ROUTE_BLOCKS and frame["menu"] != refined.ROUTE_BLOCKS[label]:
            raise RuntimeError("Wrong Refined Storage block route for " + label)
        if label in refined.GRID_PREVIEW | refined.GRID_JOB | refined.GRID_PINS and not frame["block"] == frame["menu"] == "refinedstorage:grid":
            raise RuntimeError("Wrong Grid preview owner for " + label)
        if label in refined.CARD_FRAMES and not frame["block"] == frame["menu"] == refined.ITEMS[refined.CARD_FRAMES[label]]:
            raise RuntimeError("Wrong Security Card owner for " + label)
        if label in refined.CLEAR_KEYS or label in refined.CLOSE_MODES:
            if not frame["block"] == frame["menu"] == "refinedstorage:crafting_grid":
                raise RuntimeError("Wrong Crafting Grid shortcut owner for " + label)
        elif label in refined.CRAFTER_NAMES:
            source = refined.CRAFTER_NAMES[label]
            block = plan["blocks"][source]
            if (frame["block"], frame["menu"], frame["screen"]) != (block, block, report["frames"][source]["screen"]):
                raise RuntimeError("Wrong autocrafter editor owner for " + label)
        elif (plan["scenario"] == "refined" and label.startswith("rs-")) or label in refined.PATTERNS:
            block = refined.FRAMES.get(label, label[3:])
            if frame["block"] != "refinedstorage:" + block or frame["menu"] != refined.menu(block):
                raise RuntimeError("Wrong Refined Storage owner for " + label)
        if plan["scenario"] == "powah" and (label in client.POWAH_FRAMES or label in client.POWAH_DRAINS):
            source = client.POWAH_FRAMES.get(label) or client.POWAH_DRAINS[label]
            menu = {"ender_gate": "ender_cell", "thermo_generator": "thermo", "energy_cable": "cable"}.get(source, source)
            if frame["block"] != plan["blocks"]["powah-" + source] or frame["menu"] != "powah:" + menu:
                raise RuntimeError("Wrong active Powah machine for " + label)
        if plan["scenario"] == "tanks" and label != "inventory-after-resource-reload":
            source = "sophisticatedstorage:netherite_tank" if label in tanks.PUMP_FRAMES else "sophisticatedstorage:tank"
            if frame["menu"] != "sophisticatedstorage:tank" or frame["block"] != source:
                raise RuntimeError("Wrong stationary tank menu for " + label)
        if plan["scenario"] in ("mobile", "mobileslot") and label in MOBILE_MENUS:
            source = ("minecraft:donkey" if label.startswith("horse-")
                      else "minecraft:llama" if label.startswith("llama-")
                      else "sophisticatedstorageinmotion:storage_minecart" if label.startswith("moving-")
                      else "sophisticatedstorage:netherite_tank")
            if frame["menu"] != MOBILE_MENUS[label] or frame["block"] != source:
                raise RuntimeError("Wrong mobile storage menu for " + label)
        if plan["scenario"] == "decoration" and label != "inventory-after-resource-reload":
            if label in tanks.BARREL_FRAMES:
                if (frame["block"], frame["menu"], frame["screen"]) != tanks.BARREL_FRAMES[label]:
                    raise RuntimeError("Wrong storage barrel view for " + label)
            elif frame["menu"] != "sophisticatedstorage:decoration_table" or frame["block"] != frame["menu"]:
                raise RuntimeError("Wrong decoration table menu for " + label)
        if label in client.rftools.READOUTS:
            source, screen = client.rftools.READOUTS[label]
            if (frame["block"], frame["screen"], frame["menu"], frame["slots"]) != (source, screen, "", 0):
                raise RuntimeError(f"Wrong RFTools standalone screen for {label}: {frame}")
        elif label.startswith("rf-") and label not in client.rftools.ITEMS:
            owner = ("rf-modular_storage" if label in client.rftools.MANUAL_GRID else client.rftools.STATES.get(
                label, label.removesuffix("-preview").removesuffix("-cleared").removesuffix("-jei")))
            block = plan["items"][owner] if owner in plan["items"] else plan["blocks"][owner]
            if frame["block"] != block or frame["menu"] != client.rftools.menu(block, owner):
                raise RuntimeError(f"Wrong RFTools owner for {label}: {frame}")
        if label in client.xyore.PAGES:
            menu, page, slots = client.xyore.PAGES[label]
            if (frame["block"], frame["menu"], frame["slots"]) != ("xycraft_core:multi_block", menu, slots) or not frame["screen"].endswith("." + page):
                raise RuntimeError(f"Unexpected Ore Tap page {label}: {frame}")
        elif label in client.xytank.FRAMES:
            if (frame["block"], frame["menu"], frame["slots"]) != (
                    client.xytank.BLOCKS["xy-tank"], client.xycraft.MOD + ":tank_menu", 41) or not frame["screen"].endswith(".TankUI"):
                raise RuntimeError(f"Unexpected XyCraft tank {label}: {frame}")
        elif label.startswith("xy-"):
            owner = ("xy-fabricator" if label in client.xycraft.FRAMES
                     else "xy-proto" if label in client.xyexperimental.PREVIEWS else label.removesuffix("-loaded"))
            block = plan["blocks"][owner]
            screen = owner[3:].title().replace("_", "") + "UI"
            if frame["block"] != block or frame["menu"] != block + "_menu" or not frame["screen"].endswith("." + screen):
                raise RuntimeError("Wrong XyCraft machine " + label)
        if plan["scenario"] == "lantern" and label in client.lantern.SETTINGS:
            if frame["block"] != client.lantern.SETTINGS[label] or frame["menu"] or frame["slots"]:
                raise RuntimeError("Expected client-side Torchmaster editor for " + label)
        if plan["scenario"] == "lantern" and label in client.lantern.world(plan["minecraft"]):
            if frame["screen"] or frame["menu"] != "minecraft:inventory":
                raise RuntimeError("Expected world view for " + label)
        if plan["scenario"] == "lantern" and label in client.lantern.LANTERN:
            if frame["block"] != frame["menu"] or frame["menu"] != client.lantern.BLOCKS["torch-lantern"]:
                raise RuntimeError("Wrong Feral Flare Lantern owner " + label)
        if plan["scenario"] in ("framing", "framingae", "uncraft") and label.startswith(("fb-", "tf-")):
            route = ("fb-powered" if label in client.framing.POWERED else
                     "fb-saw" if label in client.framing.STATES else
                     "fb-encoder" if label in client.framingae.STATES else
                     "tf-uncraft" if label in client.uncraft.states(plan["minecraft"]) else label)
            expected_menu, screen, count = {
                "fb-chest": ("framedblocks:framed_chest", "FramedStorageScreen", 63),
                "fb-secret": ("framedblocks:framed_chest", "FramedStorageScreen", 63),
                "fb-double": ("framedblocks:framed_double_chest", "FramedStorageScreen", 90),
                "fb-saw": ("framedblocks:framing_saw", "FramingSawScreen", 41),
                "fb-encoder": ("framedblocks:framing_saw", "FramingSawWithEncoderScreen", 43),
                "fb-powered": ("framedblocks:powered_framing_saw", "PoweredFramingSawScreen", 41),
                "tf-uncraft": ("twilightforest:uncrafting", "UncraftingScreen", 56),
                "tf-casket": ("minecraft:generic_9x5", "ContainerScreen", 81),
                "tf-skull": ("minecraft:generic_9x5", "ContainerScreen", 81),
            }[route]
            if (frame["menu"] != expected_menu or frame["slots"] != count or not frame["screen"].endswith("." + screen)
                    or frame["block"] != plan["blocks"][route]):
                raise RuntimeError(f"Unexpected {label} owner or slot count {frame}")
        if label in client.arsenal.ROUTES:
            menu, screen = client.arsenal.ROUTES[label]
            if (frame["menu"] != client.arsenal.PREFIX + menu or frame["screen"] != client.arsenal.PACKAGE + screen
                    or frame["block"] != client.arsenal.BLOCKS[label] or frame["slots"] < 36):
                raise RuntimeError(f"Unexpected Hephaestus table opening {label}: {frame}")
        if plan["scenario"] == "shell" and label in client.shell.BLOCKS:
            block = client.shell.BLOCKS[label]
            if (frame["menu"] != block or frame["block"] != block or frame["slots"] != client.shell.SLOTS[label]
                    or frame["screen"] != client.shell.PACKAGE + client.shell.SCREENS[label]):
                raise RuntimeError(f"Unexpected Player Shells menu {frame}")
        if plan["scenario"] == "extcraft" and label in client.extcraft.FRAMES:
            owner = client.extcraft.ACTIONS.get(label, label)
            block = client.extcraft.BLOCKS[owner]
            if (frame["menu"] != block or frame["block"] != block
                    or frame["screen"] != client.extcraft.screen(block) or frame["slots"] != client.extcraft.SLOTS[owner]):
                raise RuntimeError(f"Unexpected Extended Crafting machine {frame}")
        if plan["scenario"] == "flow" and label in client.flow.FRAMES | {"pipe-md-jei-applied", "pipe-md-refilled", "pipe-md-fluid-hotbar"}:
            owner = client.flow.STATES.get(label, label if label in client.flow.BLOCKS else
                                           client.flow.EXTRACTORS["pipe-md-fluid"] if label == "pipe-md-fluid-hotbar"
                                           else client.flow.EXTRACTOR)
            kind = owner.split("-")[2]
            if (frame["block"] != client.flow.BLOCKS[owner] or frame["menu"] != f"moderndynamics:{kind}_io"
                    or frame["screen"] != SCREEN_PACKAGES["moderndynamics"] + kind.title() + "AttachedIoScreen"
                    or frame["slots"] != 55):
                raise RuntimeError("Unexpected Modern Dynamics attachment " + label)
        if plan["scenario"] == "pipez" and label in client.pipez.FRAMES | client.pipez.JEI_FRAMES:
            owner = "pipe-item" if label == "pipe-item" else "pipe-universal"
            page = "filter" if label in ("pipe-filter", "pipe-edit", "pipe-typed", "pipe-inspect",
                                         "pipe-editor-shift", "pipe-editor-copy", "pipe-route-edit",
                                         "pipe-route", "pipe-jei-editor", "pipe-jei-applied") else "extract"
            if (frame["block"] != client.pipez.BLOCKS[owner] or frame["menu"] != "pipez:" + page
                    or frame["screen"] != SCREEN_PACKAGES["pipez"] + page.title() + "Screen"):
                raise RuntimeError("Unexpected Pipez menu or screen for " + label)
        if plan["scenario"] == "meter" and label == "meter-guide":
            if (frame["block"], frame["screen"], frame["menu"], frame["slots"]) != (
                    "energymeter:interface.md", "guideme.internal.screen.GuideScreen", "", 0):
                raise RuntimeError("Unexpected energy meter guide page")
        elif plan["scenario"] == "meter" and label.startswith("meter-"):
            base = "meter-monitor" if label == "meter-monitor" else "meter-meter"
            prefix = ("com.github.almostreliable.energymeter.client.gui." if plan["minecraft"] == "1.20.1"
                      else "com.almostreliable.energymeter.client.screen.")
            if (frame["screen"] != prefix + base.removeprefix("meter-").title() + "Screen"
                    or not frame["block"] == frame["menu"] == plan["blocks"][base]):
                raise RuntimeError("Unexpected energy meter owner or menu for " + label)
        if plan["scenario"] == "pylons" and label.startswith("pylon-"):
            base = client.pylons.states(plan["minecraft"]).get(label, label)
            kind = base.removeprefix("pylon-")
            expected_screen = SCREEN_PACKAGES["pylons"] + kind + "." + kind.title() + "PylonScreen"
            if (frame["screen"] != expected_screen or frame["slots"] != 45
                    or not frame["block"] == frame["menu"] == plan["blocks"][base]):
                raise RuntimeError("Unexpected Pylon owner or menu for " + label)
        if plan["scenario"] == "stash" and label in tanks.STASH_CHEST:
            if frame["menu"] != "minecraft:generic_9x3" or frame["block"] != "minecraft:chest" or frame["slots"] != 63:
                raise RuntimeError("Wrong chest for the stash fixture")
        if (plan["scenario"] == "backpack" and label in tanks.PORTABLE_FRAMES) or label in tanks.STASH_BACKPACK:
            if frame["menu"] != "sophisticatedbackpacks:backpack" or frame["block"] != "sophisticatedbackpacks:backpack":
                raise RuntimeError("Wrong portable backpack menu for " + label)
            if frame["slots"] != {"backpack-child": 90, "backpack-tank-installed": 57,
                                  "backpack-tank-filled": 57, "backpack-tank-drained": 57}.get(label, 63):
                raise RuntimeError("Wrong backpack tier for " + label)
        if plan["scenario"] == "mountedpack" and label in tanks.BACKPACK_FRAMES:
            menu = "sophisticatedbackpackscreateintegration:mounted_backpack"
            if label.endswith("-settings"):
                menu += "_settings"
            if frame["menu"] != menu or frame["block"] != "sophisticatedbackpacks:backpack":
                raise RuntimeError("Wrong Create backpack menu for " + label)
        if plan["scenario"] == "mounted" and label in MOUNTED_MENUS:
            source = label.split("-")[1]
            block = "limited_barrel_2" if source == "limited" else source
            if frame["menu"] != MOUNTED_MENUS[label] or frame["block"] != "sophisticatedstorage:" + block:
                raise RuntimeError("Wrong Create storage menu for " + label)
        hashes[label] = framebuffer(output, label)
    return {"frames": hashes, "elapsedMs": report["elapsedMs"]}


def capture_plan(scenario, mc, loader, cable_boundary=False):
    """Keep every Plan field explicit, including Java primitive defaults serialized by Gson."""
    plan = {"scenario": scenario, "minecraft": mc, "blocks": blocks(scenario, mc, cable_boundary, loader),
            "items": {"blaze-guide": client.blazeguide.ITEM} if scenario == "blazeguide" else
                     createfly.sources(createfly.ITEMS) if scenario in ("create", "fly") else
                     cc.ITEMS if scenario in ("cc", "ccnext") else
                     client.biblio.ITEMS if scenario in ("biblio", "biblionext") else
                     ae2.requester_items(mc) if scenario == "aerequests" else
                     ae2.FLOW_TERMINAL if scenario == "aeflow" else
                     ae2.TREE_TERMINAL if scenario == "aetree" else
                     dict.fromkeys(ae2.ARMOR_SCREENS, ae2.HELMET) if scenario == "aearmor" else
                     ae2.items(mc) if scenario == "aeaddons" else ae2.FABRIC_ITEMS if scenario == "aefabric" else
                     client.circuitry.items(loader) if scenario == "circuitry" else
                     client.engineering.ITEMS if scenario == "engineering" else
                     client.fieldnet.items(mc) if scenario == "fieldnet" else
                     aeemc.items(mc) if scenario == "aeemc" else
                     aenet.items(mc) if scenario == "aenet" else
                     aeflux.ITEMS if scenario == "aeflux" else
                     aekeys.items(mc) if scenario == "aekeys" else
                     aearcane.ITEMS if scenario == "aearcane" else
                     dank.ITEMS if scenario == "dank" else
                     industrial.INFINITY if scenario == "infinity" else
                     enderio.filters(mc) if scenario == "endfilter" else
                     client.artifice.ITEMS if scenario in ("artifice", "atm11") else
                     client.magica.items(mc) if scenario == "magica" else
                     client.ars.ITEMS if scenario == "ars" else
                     client.bhearts.items(mc) if scenario == "bhearts" else
                     client.silent.items(mc) if scenario == "silent" else
                     client.theurgy.ITEMS if scenario == "theurgy" else
                     client.forcecraft.items(mc) if scenario == "forcecraft" else
                     client.security.ITEMS if scenario in ("security", "securitydevices") else
                     client.pncwork.ITEMS if scenario == "pncwork" else
                     client.pnctools.ITEMS if scenario == "pnctools" else
                     client.logistics.ITEMS if scenario == "logistics" else
                     client.dire.ITEMS if scenario == "dire" else
                     client.laserio.items(mc) if scenario == "laserio" else
                     {client.gadgets.FILTER: client.gadgets.LASER} if scenario == "gadgets" else
                     quarry.items(mc, loader) if scenario == "quarry" else
                     pocket.ITEMS if scenario == "pocket" else
                     kitchen.BOOKS if scenario == "cookbook" else
                     neural.ITEMS if scenario == "neural" else
                     refined.gear_items(mc) if scenario == "rsgear" else
                     refined.CLASSIC_TIER_ITEMS if scenario == "rstiers" and mc == "1.20.1" else
                     refined.UNIVERSAL if scenario == "rstiers" else
                     refined.ADDON_ITEMS if scenario == "rsaddons" else
                     refined.CLASSIC_ITEMS if scenario == "rsclassic" else
                     refined.ITEMS if scenario == "rsroutes" else
                     client.PANELS[scenario].ITEMS if scenario in ("reborn", "teamchisel") else
                     {"tp-map": client.tempad.MAP, "tp-wallet": client.tempad.WALLET}
                     if scenario == "tempad" and mc == "1.21.1" else
                     client.PANELS[scenario].ITEMS if scenario in ("chisel", "magnets", "corelib", "actual", "enviro", "fluxgrid", "myths", "stellaris", "vitae", "fishing") else
                     sticks.ITEMS if scenario == "sticks" else
                     client.bumblezone.ITEMS if scenario == "bumblezone" else
                     client.aether.ITEMS if scenario == "aether" else
                     client.automation.items(mc) if scenario == "automation" else
                     client.idnet.items(mc) if scenario == "idnet" else
                     client.evil.ITEMS if scenario == "evil" else
                     client.dynamics.ITEMS if scenario == "dynamics" else
                     client.PANELS[scenario].ITEMS if scenario in ("rftools", "rfstorage") else
                     client.modular.held(mc) if scenario == "modular" else
                     mekanism.DEVICES if scenario == "mekdevices" else
                     energized.ITEMS if scenario == "energized" else {}}
    if scenario == "atm11":
        plan["items"] = plan["items"] | {"dank-1": dank.ITEMS["dank-1"]}
    if scenario == "corelib" and loader == "forge":
        plan["items"] = plan["items"] | {"pack-chipped": client.chisel.ITEM}
    plan["refinedStick"] = scenario == "rsroutes" and loader == "neoforge"
    return plan


def launch(profile, cable_boundary=False, *, timing_only=False):
    if timing_only and profile not in ("atm10-client", "atm11-client"):
        raise ValueError("Timing requires a full pack")
    scenario = client.scenario_for(profile)
    if cable_boundary and scenario != "powah":
        raise ValueError("The synthetic cable hit requires a Powah profile")
    directory = Path(os.environ["RUNNER_TEMP"]) / scenario
    client.EVIDENCE.mkdir(parents=True, exist_ok=True)
    receipt = {"sha": os.environ["GITHUB_SHA"], "profile": profile, "mode": "native-timing" if timing_only else "native-reference",
               "status": "started"}
    client.write(client.EVIDENCE / "run.json", receipt)
    # Use identical in-pack add-ons in SIU and native captures.
    staged_profile = profile.replace("mobileslot-", "mobile-").replace("securitydevices-", "security-").replace("milive-", "miaddons-")
    if scenario == "browser":
        mc, fixture, expected = prepare_browser(profile, directory)
    else:
        mc, fixture, expected = client.prepare(staged_profile, directory, reference=True)
    loader = "fabric" if profile in fabric.PROFILES else client.loader_for(mc)
    if loader == "forge":
        staged = forge.native_inputs(directory / "game", fixture)
    if loader == "fabric":
        fabric.native_inputs(directory / "game", fixture)
        if scenario == "modoptions" and mc.startswith("26."):
            receipt["publisherAccess"] = "Registered Tiny Multiblock Lib 4.0.1's bundled access widener"
            print(receipt["publisherAccess"])
            client.write(client.EVIDENCE / "run.json", receipt)
    output = directory / "reference"
    output.mkdir()
    if scenario == "browser":
        plan = {"scenario": scenario, "minecraft": mc, "blocks": {},
                "items": {"provider": profile.removeprefix("browser-")}, "refinedStick": False}
    else:
        plan = capture_plan(scenario, mc, loader, cable_boundary)
    if scenario == "energized" and "jei" in expected:
        plan["energizedJei"] = True
    if timing_only:
        plan.update(timingOnly=True, blocks={}, items={})
    client.write(output / "plan.json", plan)
    run = "reference-" + os.environ["GITHUB_RUN_ID"] + "-" + os.environ["GITHUB_RUN_ATTEMPT"]
    command = [
        "./gradlew", "--no-daemon", "--max-workers=2", "--console=plain", "--no-parallel",
        "-I", "functional-tests/atm-reference/qa.init.gradle", f"-PcompatibilityQaManifest={fixture}",
        *fabric.launch_args(profile),
        f"-PqaMinecraft={mc}", f"-PqaLoader={loader}", f"-PqaScenario={scenario}",
        "-PincludeFunctionalTests=false", "-PsaltsSmokeRun=true", f"-PsaltsSmokeProfile={run}",
        "-PsaltsDesktopRunDiagnostics=false", "-PsaltsDesktopRunTrace=false",
        f":{mc}:{loader}:runAtmReference",
    ]
    log = directory / "launch.log"
    try:
        client.run_client(command, log)
        client.editors.verify_backend(profile, log)
        if profile == client.compasses.SAVED:
            receipt["savedBiomeCosts"] = client.compasses.verify_saved(directory / "game")
        if scenario in ("atm10", "colorwheel") and not timing_only:
            client.verify_colorwheel(log)
        if loader == "forge" and scenario in forge.PRODUCTION:
            client.write(client.EVIDENCE / "forge-production.json", forge.verify_production(staged, directory / "game"))
        elif loader == "forge":
            client.write(client.EVIDENCE / "forge-remap-lineage.json", forge.verify(staged, directory / "game", output))
        receipt.update(status="measured" if timing_only else "passed", expected=expected, **verify(plan, expected, output))
        client.write(client.EVIDENCE / "run.json", receipt)
        print(json.dumps(receipt))
    finally:
        client.collect(output, log, directory / "game")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--profile", required=True, choices=PROFILES)
    parser.add_argument("--cable-boundary", action="store_true",
                        help="Reproduce the isolated, synthetic boundary hit in place of the connected cable")
    args = parser.parse_args()
    launch(args.profile, args.cable_boundary)
