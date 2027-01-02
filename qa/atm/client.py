"""GitHub-only game profiles. Ship neither the driver nor any pack files."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import time

from . import adastra, apothlatest, biblio, cataclysm, catalog, coils, collectors, create, createfly, decor, dummysolo, fabric, hosted, pantry, workbenches, performance, trainingdummy, waystones, thaumaturge

from . import advancements, ae2, aearcane, aeflux, dank, drawers, industrial, aekeys, aeemc, aenet, aeworn, evil, fieldnet, fieldchem, colony, engineering, railcraft, steves, oritech, circuitry, automation, idnet, dynamics, modular, aether, aetherii, attributes, beltslot, cc, cosmetic, craftingtweaks, darkmode, enderio, energized, esm, forge, ftb, fuel, bindings, configured, settinglibs, fzzy, observable, terrain, editors, libhooks, drawlayers, statuslayers, notices, spawnstats, tome, craters, leakcycle, journey, glassbrush, camp, modreports, shrink, carrytools, lobby, memoryprompt, skyedit, oracle, cropguide, moddiff, videopack, worldflow, unified, jeitabs, jeistuff, xpcatalog, worldtabs, harvesttabs, glyphtabs, blazeguide, milltabs, dragonworks, kinetic, mekgear, casting, mewires, packlinks, mekplans, modoptions, displaymods, visualsettings, moonoptions, construction, roots, connector, otherside, frontmenu, enchants, nutrition, essentials, overlays, pack, patchouli, modonomicon, derivatives, packdata, tooltips, jade, transmog, relics, scans, lights, witchery, lootr, fastbench, stations, refoxed, mekanism, villagers, mystical, gadgets, laserio, dire, classicpipes, labels, logistics, pnc, pnctools, pncwork, silent, productive, modbees, mgu, theurgy, forcecraft, security, sushi, agritech, equipment, quarry, farming, kitchen, pocket, neural, refined, sections, categories, starlight, mahou, magnets, chisel, corelib, carving, pylons, meter, pipez, framing, framingae, uncraft, extcraft, shell, epitaphs, enderlinks, compactrooms, witchtrades, witchmagic, crashui, arsenal, arsenalnext, vitae, fishing, tempad, tombstone, miaddons, flow, rftools, xycraft, xyexperimental, niard, xytank, xynegative, xyore, lantern, tabfocus, appliances, workshop, refurbished, occultism, satchels, occnet, spirits, boats, apotheosis, bhearts, jewelry, irontable, artifice, spells, ars, magica, vest, astral, aura, reliq, fa, fapreview, draconic, actual, enviro, reactors, fluxgrid, stellaris, stellarcraft, myths, tamed, galore, furnaces, disposal, disenchant, amendments, fts, stick_links, sticks, tanks, toolbelt, trashslot


from . import bumblezone, cloudglass, entangled, colorwheel, compasses, discoveries, elevators, hamlets, inherited, landmarks, living, macaw, building, catalogitems, itemtabs, minerals, essences, jetpacks, edgelights, glasswands, merry, scriptmenus, scriptponder, artifactgear, mobgear, utilitarian, spellgear, pearls, glassgear, harvestgear, spiritjar, glyphgear, technica, variants, vessels, villages, wearables, yungs

ROOT = Path(__file__).resolve().parents[2]
EVIDENCE = ROOT / "build/ci-reports"
PANELS = {"adastra": adastra, "trainingdummy": trainingdummy, "dummysolo": dummysolo, "hosted": hosted, "pantry": pantry, "workbenches": workbenches, "energized": energized, "biblio": biblio.DEFAULT, "biblionext": biblio.LATEST, "biblioforms": biblio.EDITORS, "bibliowood": biblio.VARIANTS, "decor": decor, "aether": aether, "evil": evil, "fieldnet": fieldnet, "fieldchem": fieldchem, "colony": colony, "engineering": engineering, "iefactory": engineering, "iejobs": engineering, "railcraft": railcraft, "railfleet": railcraft, "railworks": railcraft, "railfilters": railcraft, "steves": steves, "oritech": oritech, "oriparts": oritech, "circuitry": circuitry, "automation": automation, "idnet": idnet, "dynamics": dynamics, "modular": modular, "pocket": pocket, "villagers": villagers, "mystical": mystical, "gadgets": gadgets, "laserio": laserio, "dire": dire, "classicpipes": classicpipes, "labels": labels, "logistics": logistics, "pnc": pnc, "pnctools": pnctools, "pncwork": pncwork, "silent": silent, "productive": productive, "modbees": modbees, "mgu": mgu, "theurgy": theurgy, "forcecraft": forcecraft, "security": security, "keypads": security, "sushi": sushi, "agritech": agritech, "equipment": equipment, "quarry": quarry, "farming": farming, "cookbook": kitchen, "kitchen": kitchen, "neural": neural, "tweaks": craftingtweaks, "advancements": advancements, "attributes": attributes, "darkmode": darkmode, "refoxed": refoxed, "fuel": fuel, "overlays": overlays, "transmog": transmog, "relics": relics, "scans": scans, "lights": lights, "witchery": witchery, "coven": witchery, "lootr": lootr, "fastbench": fastbench, "stations": stations, "tooltips": tooltips, "patchouli": patchouli, "modonomicon": modonomicon, "derivatives": derivatives, "packdata": packdata, "essentials": essentials, "sections": sections, "categories": categories, "starlight": starlight, "mahou": mahou, "appliances": appliances, "workshop": workshop, "refurbished": refurbished, "occultism": occultism, "satchels": satchels, "occnet": occnet, "spirits": spirits, "boats": boats, "apotheosis": apotheosis, "bhearts": bhearts, "jewelry": jewelry, "artifice": artifice, "spells": spells, "ars": ars, "magica": magica, "vest": vest, "astral": astral, "aura": aura, "reliq": reliq, "fa": fa, "fapreview": fapreview, "draconic": draconic, "actual": actual, "enviro": enviro, "reactors": reactors, "fluxgrid": fluxgrid, "stellaris": stellaris, "stellarcraft": stellarcraft, "myths": myths, "tamed": tamed, "galore": galore, "furnaces": furnaces, "disposal": disposal, "disenchant": disenchant, "amendments": amendments, "fts": fts, "magnets": magnets, "coils": coils, "chisel": chisel, "corelib": corelib, "collectors": collectors, "pylons": pylons, "meter": meter, "pipez": pipez, "framing": framing, "framingae": framingae, "uncraft": uncraft, "extcraft": extcraft, "shell": shell, "epitaphs": epitaphs, "enderlinks": enderlinks, "compactrooms": compactrooms, "witchtrades": witchtrades, "witchmagic": witchmagic, "crashui": crashui, "arsenal": arsenal, "arsenalnext": arsenalnext, "vitae": vitae, "fishing": fishing, "tempad": tempad, "tombstone": tombstone, "miaddons": miaddons, "mijei": miaddons, "flow": flow, "rftools": rftools, "xycraft": xycraft, "xyexperimental": xyexperimental, "niard": niard, "xytank": xytank, "xynegative": xynegative, "xyore": xyore, "lantern": lantern, "tabfocus": tabfocus, "tabmanual": tabfocus.Manual, "reborn": carving.REBORN, "teamchisel": carving.TEAM, "toolbelt": toolbelt, "beltslot": beltslot, "esm": esm, "trashslot": trashslot, "sticks": sticks}
PANELS["crashcurios"] = crashui.Curios
PANELS["apothlatest"] = apothlatest
PANELS["thaumaturge"] = thaumaturge
PANELS["thaumgear"] = thaumaturge.Gear
PANELS["thaumcodex"] = thaumaturge.Codex
PANELS["thaumconstruct"] = thaumaturge.Constructs
PANELS["thaumbell"] = thaumaturge.Bell
PANELS["crashslots"] = crashui.Slots
PANELS["modbeesplain"] = modbees.Plain
PANELS["sushiunpaid"] = sushi.Unpaid
PANELS["factory"] = automation.Factory
PANELS["railvoid"] = railcraft.VoidChest
PANELS["railedit"] = railcraft
DUNGEON_STORAGE = {
    "aether": {"treasure-chest": "aether:treasure_chest"},
    "aetherii": {"sentry-crate": "aether_ii:sentry_crate"},
}
PANELS["create"] = create
PANELS["rfstorage"] = rftools.Storage
PANELS["cataclysm"] = cataclysm
PANELS["landmarks"] = landmarks
PANELS["discoveries"] = discoveries
PANELS["villages"] = villages
PANELS["villagesdata"] = villages.Data
PANELS["villagesprod"] = villages.Production
PANELS["hamlets"] = hamlets
PANELS["living"] = living
PANELS["macaw"] = macaw
PANELS["building"] = building
PANELS["catalogitems"] = catalogitems
PANELS["itemtabs"] = itemtabs
PANELS["minerals"] = minerals
PANELS["essences"] = essences
PANELS["jetpacks"] = jetpacks
PANELS["edgelights"] = edgelights
PANELS["glasswands"] = glasswands
PANELS["merry"] = merry
PANELS["scriptmenus"] = scriptmenus
PANELS["scriptponder"] = scriptponder
PANELS["groovymenus"] = scriptmenus.Groovy
PANELS["scriptcells"] = scriptmenus.Cells
PANELS["artifactgear"] = artifactgear
PANELS["mobgear"] = mobgear
PANELS["utilitarian"] = utilitarian
PANELS["glassgear"] = glassgear
PANELS["harvestgear"] = harvestgear
PANELS["spiritjar"] = spiritjar
PANELS["glyphgear"] = glyphgear
PANELS["technica"] = technica
PANELS["spellgear"] = spellgear
PANELS["pearls"] = pearls
PANELS["pearlpack"] = pearls.Pack
PANELS["irontable"] = irontable
PANELS["variants"] = variants
PANELS["bindings"] = bindings
PANELS["configured"] = configured
PANELS["settinglibs"] = settinglibs
PANELS["fzzy"] = fzzy
PANELS["observable"] = observable
PANELS["terrain"] = terrain
PANELS["terrainpack"] = terrain.Pack
PANELS["editors"] = editors
PANELS["libhooks"] = libhooks
PANELS["unified"] = unified
PANELS["unifiedpack"] = unified.Pack
PANELS["jeistuff"] = jeistuff
PANELS["mekgear"] = mekgear
PANELS["mekgearpack"] = mekgear.Pack
PANELS["casting"] = casting
PANELS["castingpack"] = casting.Pack
PANELS["packlinks"] = packlinks
PANELS["mewires"] = mewires
PANELS["mekplans"] = mekplans
PANELS["xpcatalog"] = xpcatalog
PANELS["worldtabs"] = worldtabs
PANELS["harvesttabs"] = harvesttabs
PANELS["glyphtabs"] = glyphtabs
PANELS["milltabs"] = milltabs
PANELS["blazeguide"] = blazeguide
PANELS["kinetic"] = kinetic
PANELS["dragonworks"] = dragonworks
PANELS["dragonpack"] = dragonworks.Pack
PANELS["jeitabs"] = jeitabs
PANELS["worldflow"] = worldflow
PANELS["drawlayers"] = drawlayers
PANELS["statuslayers"] = statuslayers
PANELS["notices"] = notices
PANELS["noticecatalog"] = notices.Catalog
PANELS["craters"] = craters
PANELS["tome"] = tome
PANELS["spawnstats"] = spawnstats
PANELS["leakcycle"] = leakcycle
PANELS["journey"] = journey
PANELS["glassbrush"] = glassbrush
PANELS["camp"] = camp
PANELS["modreports"] = modreports
PANELS["reportpack"] = modreports.Pack
PANELS["shrink"] = shrink
PANELS["carrytools"] = carrytools
PANELS["carrypack"] = carrytools.Pack
PANELS["lobby"] = lobby
PANELS["accounts"] = lobby.Accounts
PANELS["accountpack"] = lobby.PackAccounts
PANELS["memoryprompt"] = memoryprompt
PANELS["skyedit"] = skyedit
PANELS["oracle"] = oracle
PANELS["cropguide"] = cropguide
PANELS["cropfood"] = cropguide.NoReader
PANELS["moddiff"] = moddiff
PANELS["videopack"] = videopack
PANELS["shaderoptions"] = videopack.Settings
PANELS["videomods"] = videopack.Standalone
PANELS["oculus"] = videopack.Oculus
PANELS["sodiumonly"] = videopack.Sodium
PANELS["modoptions"] = modoptions
PANELS["displaymods"] = displaymods
PANELS["visualsettings"] = visualsettings
PANELS["moonoptions"] = moonoptions
PANELS["roots"] = roots
PANELS["connector"] = connector
PANELS["construction"] = construction
PANELS["otherside"] = otherside
PANELS["frontmenu"] = frontmenu
PANELS["enchants"] = enchants
PANELS["nutrition"] = nutrition
PANELS["compasses"] = compasses
PANELS["elevators"] = elevators
PANELS["jade"] = jade
PANELS["colorwheel"] = colorwheel
PANELS["cloudglass"] = cloudglass
PANELS["entangled"] = entangled
PANELS["yungs"] = yungs
PANELS["inherited"] = inherited
PANELS["vessels"] = vessels
PANELS["wearables"] = wearables
PANELS["cloudcurios"] = wearables.Embedded
PANELS["bumblezone"] = bumblezone
LIBRARY_PROFILES = {"connectoraudit-26.1.2": "connector",
                    **dict.fromkeys(sorted(relics.ADDONS), "relics"),
                    **{f"idnetlibs-{mc}": "idnet" for mc in idnet.cyclops.AUDITED},
                    **{f"theurgygui-{mc}": "theurgy" for mc in theurgy.STANDALONE}}
PROFILES = (*fabric.PROFILES, *LIBRARY_PROFILES, editors.OPENGL, "atm10-client", "atm11-client", "mekanism-1.20.1", "mekjei-1.20.1", "mekdevices-1.20.1",
            "mekanism-1.21.1", "mekdevices-1.21.1", "refined-1.21.1", "refined-26.1.2",
            "rsgear-1.21.1", "rsgear-26.1.2", "rstypes-1.21.1", "rstypes-26.1.2",
            "rstiers-1.20.1", "rstiers-1.21.1", "rstiers-26.1.2",
            "rsclassic-1.20.1", "rsroutes-1.21.1", "rsroutes-26.1.2", "rsaddons-1.21.1", "rsaddons-26.1.2",
            "powah-1.20.1", "powah-1.21.1", "powah-26.1.2", "powah-26.2", "powah-26.3",
            "aeemc-1.20.1", "aeemc-1.21.1", *(f"aeworn-{mc}" for mc in aeworn.VERSIONS),
            "aerequests-1.20.1", "aerequests-1.21.1", "aerequests-26.1.2",
            "aeaddons-26.2", "aeaddons-26.3", "aenet-1.20.1", "aenet-1.21.1", "aenet-26.1.2", "aenet-26.2", "aenet-26.3",
            "steps-1.21.1", "steps-26.1.2", "dank-1.20.1", "dank-1.21.1", "dank-26.1.2",
            "drawers-1.20.1", "drawers-1.21.1", "drawers-26.1.2",
            "industrial-1.20.1", "industrial-1.21.1", "industrial-26.1.2", "dyson-1.21.1",
            "infinity-1.20.1", "infinity-1.21.1", "infinity-26.1.2",
            "aeflux-1.20.1", "aeflux-1.21.1", "aeflux-26.1.2", "aekeys-1.20.1", "aekeys-1.21.1", "aekeys-26.1.2",
            "enderdrives-1.20.1", "enderdrives-1.21.1", "enderdrives-26.1.2",
            "aearcane-1.21.1", "aearcane-26.1.2", aearcane.AUDIT_PROFILE,
            *(f"waystones-{mc}" for mc in waystones.PINS), "tanks-1.20.1", "tanks-1.21.1", "tanks-26.1.2", "mounted-1.21.1",
            "mounted-1.20.1", "mountedpack-1.20.1", "mountedpack-1.21.1", *(f"mobile-{mc}" for mc in tanks.PACK_PROFILES | tanks.PORT_PROFILES),
            "backpack-1.20.1", "backpack-1.21.1", "backpack-1.21.11", "backpack-26.1.2", "backpack-26.2", "backpack-26.3",
            "wornpack-1.21.1", "wornpack-26.1.2", *(f"stash-{mc}" for mc in tanks.PACK_PROFILES | tanks.PORT_PROFILES),
            "decoration-1.20.1", "decoration-1.21.1", "decoration-1.21.11", "decoration-26.1.2", "decoration-26.2", "decoration-26.3",
            *(f"ftb-{mc}" for mc in ftb.PROFILES), "tanks-26.2", "tanks-26.3",
            "cosmetic-1.20.1", "cosmetic-1.21.1",
            "aeflow-1.21.1", "aeflow-26.1.2",
            "aetree-1.20.1", "aetree-1.21.1",
            "aearmor-1.20.1", "aearmor-1.21.1", "aearmor-26.1.2",
            "aeaddons-1.20.1", "aeaddons-1.21.1", "aeaddons-26.1.2", *cc.PROFILES, "aetherii-26.1.2", "endfilter-1.20.1", "endfilter-1.21.1", "endfilter-26.1.2", "enderio-1.20.1", "enderio-1.21.1", "enderio-26.1.2",
            "aetherii-1.21.11",
            *(f"{name}-{mc}" for name, panel in PANELS.items() for mc in panel.PROFILES))
POWAH = ("energy_cell", "energy_discharger", "ender_cell", "energy_hopper", "furnator",
         "magmator", "player_transmitter", "solar_panel", "thermo_generator", "ender_gate", "energy_cable", "reactor")
POWAH_DRAINS = {"powah-magmator-drained": "magmator", "powah-thermo-drained": "thermo_generator"}
POWAH_FRAMES = {
    "powah-cable-extract": "energy_cable",
    "powah-card-installed": "player_transmitter", "powah-cell-extended": "ender_cell",
    "powah-cell-redstone": "energy_cell", "powah-cell-channel": "ender_cell", "powah-gate-channel": "ender_gate",
    "powah-furnator-active": "furnator", "powah-magmator-active": "magmator", "powah-thermo-active": "thermo_generator",
    "powah-reactor-auto": "reactor", "powah-reactor-active": "reactor",
}
REDACT = re.compile(r"authorization|password|access[_-]?token|api[_-]?key|secret|sessionid|bearer "
                    r"|github_pat_|gh[pousr]_|--userProperties", re.I)
ERRORS = re.compile(r"Unable to initialize optional integration|Mixin apply.*salts_inventory"
                    r"|Couldn.t load (mod/)?salts_inventory_(update|compat) pack metadata"
                    r"|native template (?:layout declined|callback failed)|AE2 desktop hooks do not match")


def write(path, value):
    path.write_text(json.dumps(value, indent=2) + "\n", encoding="utf-8")


def powah_fixture(version, game):
    if version == "1.20.1":
        powah = (633483, 6828054, "Powah-5.0.11.jar", 2393933,
                 "c9cf605e5598cfeda4392fe546f5cd541be8ac6fc02525cc23b0780aff7b8c40"
                 "bb6a6fa572c70aea94428e7f69ff7cf64a1abded03e311c20c150d2f6c30fe6f")
        files = [dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)
                 for project, file, name, size, digest in (forge.CLOTH_CONFIG, forge.ARCHITECTURY, powah)]
        pin = {"forge": "47.4.0", "powah": "5.0.11", "files": files}
    elif version in ("1.21.1", "26.1.2"):
        source, release = {"1.21.1": ("atm10", "6.2.10"), "26.1.2": ("atm11", "7.0.4-alpha")}[version]
        lock = pack.read_lock(source)
        # Both Powah releases require Cloth Config and GuideME. JEI is optional.
        pins = {item["project"]: item for item in lock["files"]}
        selection = [pins[project] for project in (348521, 633483, 1173950)]
        pin = {"source": source, "neoforge": lock["neoforge"], "powah": release, "files": selection}
    else:
        pin = json.loads(Path(__file__).with_name("powah.json").read_bytes())[version]
    for item in pin["files"]:
        pack.download(item, game)
    write(EVIDENCE / "powah-fixtures.json", pin)
    return pin[loader_for(version)], {"powah": pin["powah"]}, pin["files"]


def loader_for(version):
    return "forge" if version == "1.20.1" else "neoforge"


def scenario_for(profile):
    if profile == editors.OPENGL:
        return "editors"
    if profile in LIBRARY_PROFILES:
        return LIBRARY_PROFILES[profile]
    if profile == compasses.SAVED:
        return "compasses"
    if profile == aearcane.AUDIT_PROFILE:
        return "aearcane"
    # Same routes, independent receipts for the Forge machines with and without JEI.
    return "mekanism" if profile == "mekjei-1.20.1" else profile.partition("-")[0]


def prepare(profile, directory, *, reference=False):
    scenario = scenario_for(profile)
    _, version = profile.removesuffix("-fabric").split("-")
    game = directory / "game"
    loader = "fabric" if profile in fabric.PROFILES else loader_for(version)
    artifacts = []
    staging = directory / "staging.json"
    pack.hosted_paths(game, staging)
    directory.mkdir(parents=True, exist_ok=True)
    if profile == editors.OPENGL:
        # SDL's GLX visual request fails on the hosted Xvfb screen. Keep the
        # normal 26.3 profile independent so it can still exercise Vulkan.
        os.environ["SDL_VIDEO_FORCE_EGL"] = "1"
    if scenario == "scriptponder":
        scriptponder.configure(game)
    if scenario == "advancements":
        advancements.configure(game, loader)
    if scenario == "patchouli":
        patchouli.configure(game, loader)
    if scenario in ("derivatives", "packdata"):
        PANELS[scenario].configure(version, game)
    if scenario == "memoryprompt":
        memoryprompt.configure(game)
    if scenario == "oracle":
        oracle.configure(directory)
    if scenario == "waystones":
        mode = waystones.configure(version, loader, game)
    if scenario == "ftb":
        ftb.configure(version, game)
    if loader == "fabric":
        data, expected = fabric.stage(version, scenario, directory)
        if scenario == "videomods":
            data["shaderpacks"] = videopack.shaders(game)
        if scenario == "catalogitems":
            data["packMetadata"] = catalogitems.configure(version, game)
        if scenario == "bindings":
            data["configuredKeys"] = bindings.configure(game)
            data["frontLayout"] = frontmenu.configure_port(version, game)
        if profile == compasses.SAVED:
            data["savedCompass"] = compasses.configure_saved(game)
        if scenario == "villagesdata":
            data["resources"] = villages.Data.extract(version, game)
        fixture = directory / "fixture.json"
        write(fixture, data)
        write(EVIDENCE / "fabric-fixtures.json", data)
        return version, fixture, expected
    if scenario in pack.LOCKS:
        subprocess.run(["bash", ".github/ci/atm-stage.sh", scenario], check=True)
        record = json.loads(staging.read_bytes())
        mc, runtime, expected = record["minecraft"], record["neoforge"], record["expectedModules"]
        expected[villagers.MOD] = villagers.PACKS[mc][1]
        expected[evil.MOD] = evil.cyclops.PACKS[mc][1][evil.MOD]
    elif scenario == "waystones":
        mc = version
        destination = directory / "forge-inputs" if loader == "forge" else game
        runtime, expected, receipt = waystones.stage(version, loader, destination)
        if loader == "forge":
            (game / "mods").mkdir(parents=True)
            artifacts = receipt["artifacts"]
        write(EVIDENCE / "waystones-fixtures.json", {**receipt, "mode": mode})
    elif scenario == "aetherii":
        mc = version
        runtime, expected, receipt = aetherii.stage(version, game)
        write(EVIDENCE / f"{scenario}-fixtures.json", receipt)
    elif scenario in PANELS:
        mc = version
        fixture = PANELS[scenario]
        destination = directory / "forge-inputs" if loader == "forge" else game
        if profile in relics.ADDONS:
            runtime, expected, receipt = relics.addon(profile, destination)
        elif profile in LIBRARY_PROFILES:
            runtime, expected, receipt = fixture.stage(version, destination, audited=True)
        elif scenario == "villagers":
            runtime, expected, receipt = fixture.stage(version, destination, reference=reference)
        elif scenario == "mijei":
            runtime, expected, receipt = fixture.stage(version, destination, jei_only=True)
        elif scenario == "fastbench":
            runtime, expected, receipt = fixture.stage(version, destination, recipe_patches=True)
        else:
            runtime, expected, receipt = fixture.stage(version, destination)
        if scenario == "oculus":
            # The mods go through Forge remapping. Shader ZIPs belong in the launch directory.
            receipt["shaderpacks"] = videopack.shaders(game)
        if scenario == "refoxed" and version != "1.21.1":
            receipt["config"] = refoxed.configure_overrides(game)
        if scenario == "catalogitems":
            receipt["packMetadata"] = catalogitems.configure(version, game)
        if scenario == "bindings":
            receipt["configuredKeys"] = bindings.configure(game)
            if "keybindbundles" in expected:
                receipt["bundle"] = bindings.bundle(game, version)
        if (scenario == "bindings" and "fancymenu" in expected) or (scenario == "frontmenu" and loader == "forge"):
            receipt["frontLayout"] = frontmenu.configure_port(version, game)
        if scenario == "enderlinks" and version in enderlinks.CHESTS:
            receipt["config"] = enderlinks.configure(version, game)
        if scenario == "reactors" or (scenario == "galore" and not reference):
            battery_runtime, modules, files = powah_fixture(version, destination)
            if battery_runtime != runtime:
                raise ValueError(f"{scenario} and Powah require different test runtimes")
            expected.update(modules)
            receipt["files"].extend(files)
        disposal_catalog = scenario == "disposal" and version in ("1.21.1", "26.1.2")
        desktop_catalog = not reference and (
            (scenario == "security" and version in security.JEI)
            or (version == "1.21.1" and scenario in ("chisel", "workbenches", "framing"))
            or (scenario == "wearables" and version in ("1.21.1", "26.1.2"))
            or (scenario == "forcecraft" and version in ("1.20.1", "1.21.1"))
            or scenario == "darkmode"
        )
        # Compare published Code Defined GUI releases with matching JEI inputs on both sides.
        # The base Theurgy profiles retain their independent no-JEI reference.
        theurgy_catalog = (scenario == "theurgy" and version in theurgy.CATALOG
                           and (not reference or profile in LIBRARY_PROFILES))
        if (scenario in ("colony", "iejobs", "oriparts", "laserio", "fieldnet") or disposal_catalog or desktop_catalog or theurgy_catalog
                or (scenario == "energized" and version in energized.CATALOG)
                or (scenario == "agritech" and version in agritech.JEI)
                or (scenario == "lights" and version in ("1.21.1", "26.1.2"))
                or scenario in ("modbees", "vitae", "mijei", "dire")
                or (scenario == "mystical" and version != "1.20.1")
                or (scenario == "flow" and version in flow.PROFILES)
                or (scenario == "pipez" and version in pipez.JEI)
                or (not reference and scenario == "railfilters")):
            catalog.stage(version, destination, expected, receipt)
        if loader == "forge":
            (game / "mods").mkdir(parents=True)
            artifacts = receipt["artifacts"] if "artifacts" in receipt else forge.artifacts(destination, receipt["files"])
        write(EVIDENCE / f"{scenario}-fixtures.json", receipt)
    elif scenario == "cosmetic":
        mc = version
        destination = directory / "forge-inputs" if loader == "forge" else game
        runtime, expected, receipt = cosmetic.stage(version, destination)
        if loader == "forge":
            (game / "mods").mkdir(parents=True)
            artifacts = forge.artifacts(destination, receipt["files"])
        write(EVIDENCE / "cosmetic-fixtures.json", receipt)
    elif scenario in ("cc", "ccnext"):
        mc = version
        if profile == "cc-1.21.1":
            runtime, expected, receipt = cc.stage(game)
        else:
            destination = directory / "forge-inputs" if loader == "forge" else game
            runtime, expected, receipt = cc.release(mc, loader, destination)
            if profile in ("cc-1.20.1", "ccnext-1.21.1", "cc-26.1.2"):
                sort_runtime, modules, sorter = refoxed.stage(mc, destination)
                if sort_runtime != runtime:
                    raise ValueError("CC and ReFoxed require different test runtimes")
                expected.update(modules)
                receipt["refoxed"] = sorter
                if loader == "forge":
                    receipt["artifacts"].extend(forge.artifacts(destination, sorter["files"]))
            if loader == "forge":
                (game / "mods").mkdir(parents=True)
                artifacts = receipt["artifacts"]
        write(EVIDENCE / "cc-fixtures.json", receipt)
    elif scenario in ("aeaddons", "aearmor", "aeflow", "aetree", "aerequests", "aeemc", "aenet", "aeworn", "aeflux", "enderdrives", "aekeys", "aearcane", "enderio", "endfilter"):
        mc = version
        destination = directory / "forge-inputs" if loader == "forge" else game
        if scenario in ("aeaddons", "aearmor", "aetree", "aeflow"):
            runtime, expected, receipt = ae2.stage(version, destination)
        elif scenario == "aerequests":
            runtime, expected, receipt = ae2.stage_requesters(version, destination)
        elif scenario == "aeemc":
            runtime, expected, receipt = aeemc.stage(version, destination)
        elif scenario == "aeworn":
            runtime, expected, receipt = aeworn.stage(version, destination)
        elif scenario == "aenet":
            runtime, expected, receipt = aenet.stage(version, destination)
        elif scenario in ("aeflux", "enderdrives"):
            runtime, expected, receipt = aeflux.stage(version, destination, teams=scenario == "enderdrives")
            if scenario == "aeflux":
                receipt["energyImport"] = aeflux.enable_import(version, game)
        elif scenario == "aearcane":
            runtime, expected, receipt = aearcane.stage(version, destination, stable=profile == aearcane.AUDIT_PROFILE)
        elif scenario == "aekeys":
            runtime, expected, receipt = aekeys.stage(version, destination)
        else:
            runtime, expected, receipt = enderio.stage(version, destination, with_filters=scenario == "endfilter")
        if loader == "forge":
            (game / "mods").mkdir(parents=True)
            artifacts = forge.artifacts(destination, receipt["files"]) + receipt.get("artifacts", [])
        if scenario == "aeaddons" and "jei" not in expected:
            # Keep the base network, tree and armor fixtures independent of the JEI catalog.
            expected = expected.copy()
            if loader == "forge":
                receipt["artifacts"] = artifacts
            catalog.stage(version, destination, expected, receipt)
        write(EVIDENCE / f"{scenario}-fixtures.json", receipt)
    elif scenario == "ftb":
        mc = version
        destination = directory / "forge-inputs" if loader == "forge" else game
        runtime, expected, receipt = ftb.stage(version, destination, sidebar=True)
        if loader == "neoforge" and version in appliances.PROFILES:
            # Match the machine and inventory widgets in both control and desktop
            # captures. Different mod sets invalidate the sidebar comparison.
            expected = expected.copy()
            for module in [appliances, fastbench] + ([darkmode, refoxed] if version == "1.21.1" else []):
                target, mods, staged = module.stage(version, destination)
                if target != runtime or mods.keys() & expected.keys():
                    raise ValueError("Inconsistent player-control fixture")
                expected.update(mods)
                receipt["files"].extend(staged["files"])
        if loader == "forge":
            (game / "mods").mkdir(parents=True)
            artifacts = forge.artifacts(destination, receipt["files"])
        write(EVIDENCE / "ftb-fixtures.json", receipt)
    elif scenario in ("tanks", "mounted", "mountedpack", "mobile", "backpack", "wornpack", "stash", "decoration"):
        mc = version
        destination = directory / "forge-inputs" if loader == "forge" else game
        runtime, expected, receipt = tanks.stage(version, destination, mounted=scenario == "mounted",
                                                 mobile=scenario == "mobile", backpack=scenario == "mountedpack",
                                                 portable=scenario in ("backpack", "wornpack", "stash"), worn=scenario == "wornpack",
                                                 decoration=scenario == "decoration")
        if loader == "forge":
            (game / "mods").mkdir(parents=True)
            artifacts = forge.artifacts(destination, receipt["files"])
        write(EVIDENCE / "tank-fixtures.json", receipt)
    elif scenario == "dyson":
        mc = version
        runtime, expected, receipt = industrial.stage_dyson(game)
        write(EVIDENCE / "dyson-fixtures.json", receipt)
    elif scenario in ("dank", "drawers", "industrial", "infinity"):
        mc = version
        destination = directory / "forge-inputs" if loader == "forge" else game
        fixture = {"dank": dank, "drawers": drawers, "industrial": industrial, "infinity": industrial}[scenario]
        stage = industrial.stage_machines if scenario == "industrial" else fixture.stage
        runtime, expected, receipt = stage(version, destination)
        if loader == "forge":
            (game / "mods").mkdir(parents=True)
            artifacts = forge.artifacts(destination, receipt["files"])
        write(EVIDENCE / f"{scenario}-fixtures.json", receipt)
    elif scenario == "steps":
        mc = version
        runtime, expected, receipt = refined.stage_steps(version, game)
        write(EVIDENCE / "steps-fixtures.json", receipt)
    elif scenario == "rstypes":
        mc = version
        runtime, expected, receipt = refined.stage_types(version, game)
        write(EVIDENCE / "rstypes-fixtures.json", receipt)
    elif scenario == "rsgear":
        mc = version
        runtime, expected, receipt = refined.stage_gear(version, game)
        write(EVIDENCE / "rsgear-fixtures.json", receipt)
    elif scenario == "rstiers":
        mc = version
        destination = directory / "forge-inputs" if loader == "forge" else game
        runtime, expected, receipt = refined.stage_tiers(version, destination)
        if loader == "forge":
            (game / "mods").mkdir(parents=True)
            artifacts = forge.artifacts(destination, receipt["files"])
        write(EVIDENCE / "rstiers-fixtures.json", receipt)
    elif scenario == "rsaddons":
        mc = version
        runtime, expected, receipt = refined.stage_addons(version, game)
        write(EVIDENCE / "rsaddons-fixtures.json", receipt)
    elif scenario == "rsclassic":
        mc = version
        destination = directory / "forge-inputs"
        runtime, expected, receipt = refined.stage(version, destination)
        (game / "mods").mkdir(parents=True)
        artifacts = forge.artifacts(destination, receipt["files"])
        write(EVIDENCE / "rsclassic-fixtures.json", receipt)
    elif scenario in ("mekanism", "mekdevices"):
        mc = version
        devices = scenario == "mekdevices"
        if loader == "forge":
            (game / "mods").mkdir(parents=True)
            runtime, expected, artifacts = mekanism.stage_forge(
                directory / "forge-inputs", devices, include_jei=reference or profile == "mekjei-1.20.1")
            receipt = {"source": "forge", "artifacts": artifacts}
        else:
            runtime, expected, receipt = mekanism.stage(version, game, devices=devices)
        write(EVIDENCE / f"{scenario}-fixtures.json", receipt)
    elif scenario in ("refined", "rsroutes"):
        mc = version
        stage = {"refined": refined.stage, "rsroutes": refined.stage_routes}[scenario]
        runtime, expected, receipt = stage(version, game)
        write(EVIDENCE / f"{scenario}-fixtures.json", receipt)
    elif scenario == "powah":
        mc = version
        destination = directory / "forge-inputs" if loader == "forge" else game
        runtime, expected, files = powah_fixture(version, destination)
        if loader == "forge":
            (game / "mods").mkdir(parents=True)
            artifacts = forge.artifacts(destination, files)
    else:
        raise ValueError(f"Unknown packaged game profile {profile}")
    fixture = directory / "fixture.json"
    write(fixture, {"minecraft": mc, "loader": loader, "runtime": {loader: runtime},
                    "scenario": scenario, "artifacts": artifacts})
    return mc, fixture, {loader: runtime, **expected}


def furniture(minecraft):
    routes = {"furniture-macaw": ("mcwfurnitures:oak_drawer_counter", "minecraft:generic_9x3")}
    if minecraft == "1.21.1":
        routes.update({
            "furniture-handcrafted": ("handcrafted:oak_drawer", "minecraft:generic_9x3"),
            "furniture-oven": ("handcrafted:oven", "minecraft:smoker"),
            "furniture-cabinet": ("storagedelight:glass_oak_cabinet", "minecraft:generic_9x3"),
            "furniture-delight": ("storagedelight:oak_drawer", "minecraft:generic_9x3"),
        })
    return routes


def config_file_query(scenario, mc):
    return ((scenario == "dank" and mc == "1.20.1")
            or (scenario == "elevators" and mc in ("1.21.1", "1.21.11"))
            or (scenario == "building" and mc.startswith("26.")))


def gameplay_checks(scenario, mc, loader, expected, report, output, game, tab_sample=()):
    if (report["scenario"] != scenario or report["minecraft"] != mc or report["loader"] != loader
            or report["failures"] or any(r["status"] == "FAIL" for r in report["results"])):
        raise RuntimeError("Wrong or failing gameplay report")
    loaded = report["loadedMods"]
    if scenario == "villagesdata":
        villages.Data.verify(loaded)
    for mod, version in expected.items():
        if loaded.get(mod) != version:
            raise RuntimeError(f"Expected {mod} {version}, observed {loaded.get(mod)}")
    if scenario in ("cc", "ccnext", "atm10"):
        cc.verify_source(report, mc, loader)
    staged = json.loads((output / "staged-artifacts.json").read_bytes())["artifacts"]
    if loader == "forge" and scenario in forge.PRODUCTION:
        write(EVIDENCE / "forge-production.json", forge.verify_production(staged, game))
    elif loader == "forge":
        write(EVIDENCE / "forge-remap-lineage.json", forge.verify(staged, game, output))
    if loader == "fabric":
        write(EVIDENCE / "fabric-code-sources.json", fabric.verify(staged, game, report))
    for family, key in [("core", "coreCodeSource"), ("compatibility", "compatibilityCodeSource")]:
        entry, = [r for r in staged if r["family"] == family]
        if loader == "neoforge":
            with (game / "mods" / entry["filename"]).open("rb") as stream:
                if hashlib.file_digest(stream, "sha256").hexdigest() != entry["sha256"]:
                    raise RuntimeError("Changed runtime JAR for " + family)
        if loader != "fabric" and entry["filename"] not in report[key]:
            raise RuntimeError("Wrong code source for " + family)
    required = {"integrated-server-connected", "authenticated-desktop-ready", "extension-present",
                "desktop-ready-after-resource-reload", "inventory-after-resource-reload", "final-state-and-save"}
    frames = {"inventory-after-resource-reload"}
    if tab_sample:
        for label in tab_sample:
            required.update(label + "-" + step for step in (
                "captured-session", "tabs-folded", "tabs-restored", "tabs-hidden-input",
                "tabs-geometry", "tabs-rim-hover", "session-closed"))
            frames.update((label, label + "-tabs-folded", label + "-tabs-restored"))
        return verify_frames(report, output, staged, required, frames)
    if mc == "1.21.1" and loader == "neoforge":
        linked = {"workbenches": "bench-mason_table", "refined": "rs-grid", "powah": "powah-furnator",
                  "mekanism": "mek-energized_smelter", "create": "fly-cannon"}.get(scenario)
        if linked:
            required.update(linked + "-link-" + check for check in ("paired", "fresh", "restored", "unpaired", "live"))
    if loader == "fabric" and config_file_query(scenario, mc):
        frames.update({"config-file-query", "config-file-feedback"})
        required.update("config-file-" + action for action in ("open", "query", "submit", "feedback", "close"))
    if scenario in pack.LOCKS or (scenario == "villagers" and mc in villagers.MOUSE_TWEAKS):
        frames.add("villager-auto_trader-sold-out")
        required.update(villagers.MOUSE_CHECKS)
    scenes = set(createfly.ponder_scenes(scenario, mc, loader))
    if scenario in createfly.PAGES:
        scenes.add("fly-catalog")
        required.update(("fly-catalog-clearance", "fly-catalog-close"))
    for scene in scenes:
        frames.update((scene, scene + "-hover"))
        required.update(scene + "-" + step for step in ("hover", "press", "hold", "play", "back", "resumed",
                                                       "stationary", "server", "walk", "released"))
    if scenario == "mekdevices":
        menus = set(mekanism.DEVICES)
        frames.update(mekanism.DEVICE_PAGES)
        frames.update({mekanism.CRAFTING, "mek-portable-jei", "mek-portable-filled"})
        required.update({"mek-portable-grid-closed", "mek-portable-grid-selected", "mek-portable-jei-target",
                         "mek-portable-clearance", "mek-portable-filled-server", "mek-portable-result", "mek-portable-conserved"})
        required.update(name + suffix for name in menus for suffix in (
            "-menu-type", "-client-lock", "-server-lock", "-released"))
        required.update(name + suffix for name in mekanism.DEVICE_PAGES for suffix in (
            "-replaced", "-authority", "-retained"))
        menus.update({"mek-robit", "mek-module"})
        frames.add("mek-options")
        required.update({"mek-module-menu", "mek-module-select-only"})
        frames.update(mekanism.ROBIT)
        frames.add("mek-robit-drop")
        required.update({"mek-robit-menu", "mek-robit-drop-server"})
        required.update(name + suffix for name in mekanism.ROBIT for suffix in ("-replaced", "-authority"))
    elif scenario == "mekanism":
        menus = set(mekanism.blocks(mc))
        required.update(name + suffix for name in ("mek-personal_barrel", "mek-personal_chest")
                        for suffix in ("-open-lid", "-open-server", "-closed-lid", "-closed-server"))
        frames.update(mekanism.pages(mc))
        frames.update(mekanism.wireless_frames(mc))
        required.update(name + "-authority" for name in mekanism.wireless_edits(mc))
        required.update(name + "-formed" for name in mekanism.STRUCTURES)
        for name in mekanism.STRUCTURES:
            if name.startswith("mek-formed-logic-"):
                required.add(name + "-authority")
                frames.add(name + "-selected")
        frames.update({"mek-qio-snapshot", "mek-qio-take", "mek-qio-return", "mek-qio-search",
                       "mek-qio-expand", "mek-qio-shrink"})
        required.update({"mek-qio-expand-preserved", "mek-qio-shrink-preserved"})
        required.update({"mek-qio-all-types", "mek-qio-take-balance", "mek-qio-return-balance"})
        required.update(name + check for name in mekanism.pages(mc) for check in ("-replaced", "-authority"))
        frames.update({"mek-smelter-redstone", "mek-smelter-panel", "mek-smelter-installed"})
        if mc == "1.21.1":
            frames.update({"mek-infuser-configuration", "mek-infuser-transporter"})
            required.update({"mek-infuser-floating", "mek-infuser-drag-owner", "mek-infuser-two-panels",
                             "mek-infuser-slot-covered", "mek-infuser-owner-stable", "mek-infuser-sibling-survives",
                             "mek-infuser-inactive-title"})
        required.update({"mek-upgrade-window", "mek-upgrade-take-balance", "mek-upgrade-return-balance",
                         "mek-upgrade-untracked"})
        frames.update({"mek-separator-dumpLeft", "mek-separator-dumpRight", "mek-sort-toggle", "mek-sort-restore"})
        required.update({"mek-separator-dumpLeft-authority", "mek-separator-dumpRight-authority",
                         "mek-separator-dumpLeft-text", "mek-separator-dumpRight-text"})
        required.update({"mek-smelter-pickup-balance", "mek-smelter-return-balance", "mek-smelter-redstone-server"})
        required.update(name + check for name in menus for check in ("-menu-type", "-layout"))
    elif scenario == "infinity":
        menus = set(industrial.INFINITY)
        frames.update(industrial.PORTABLE_FRAMES)
        required.update(key + "-server" for key in industrial.CHARGING)
        if mc != "1.20.1":
            frames.update(industrial.PLACED)
            required.update({"infinity-placed-menu-type", "infinity-placed-source", "infinity-placed-paused-server",
                             "infinity-placed-restored-server", "close-infinity-placed"})
        required.update("infinity-backpack-" + action for action in (
            "pickup", "insert", "stored", "extract", "return", "restocked"))
        required.update(name + suffix for name in menus for suffix in (
                        "-menu-type", "-client-lock", "-server-lock", "-released"))
        menus.update(industrial.TRANSPORT)
        required.update(name + suffix for name in industrial.TRANSPORT for suffix in ("-menu-type", "-selected"))
        if mc == "26.1.2":
            required.update({"transporter-item-replaced", "transporter-item-removed"})
        frames.update(industrial.TRANSPORT_CONTROLS)
        frames.update(industrial.transport_help(mc))
        required.update(name + "-server" for name in industrial.TRANSPORT_CONTROLS)
    elif scenario == "dyson":
        menus = set(industrial.DYSON)
        frames.update(industrial.DYSON_STATES)
        frames.update(industrial.DYSON_WORLD)
        frames.update(name + "-player" for name in menus)
        required.update(name + "-inventory" for name in menus)
        required.update(("dyson-pick", "dyson-load", "dyson-launch", "dyson-charging",
                         "dyson-ejector-power", "dyson-receiver-power", "dyson-sky"))
        required.update(name + action + suffix for name in menus for action in ("-subscribe", "-unsubscribe")
                        for suffix in ("-layout", "-server"))
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition"))
    elif scenario == "industrial":
        menus = set(industrial.blocks(mc))
        required.add("industrial-mycelial_furnace-tint")
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition"))
        frames.update(industrial.frames(mc))
        required.update(name + "-server" for name in industrial.production(mc))
        if mc == "1.20.1":
            required.update(name + "-server" for name in industrial.DISPLAY_CONTROLS)
        if mc != "26.1.2":
            required.update(industrial.CHAMBER + "-mifa-" + suffix for suffix in ("pickup", "upgraded", "upgrade-server", "tooltip"))
        required.update(industrial.CHAMBER + suffix for suffix in ("-baseline", "-redstone-server", "-sides",
                        "-top-server", "-close-sides", "-pickup", "-upgraded", "-upgrade-server"))
    elif scenario == "drawers":
        menus = set(drawers.blocks(mc))
        required.update(name + "-menu-type" for name in menus)
        frames.update(drawers.frames(mc))
        required.update({"drawer-oak_1-pickup", "drawer-oak_1-upgraded", "drawer-oak_1-upgrade-server",
                         "drawer-oak_1-fresh", "drawer-oak_1-persisted-server", "drawer-oak_1-refund-server"})
        if mc != "1.20.1":
            required.update("drawer-armory_cabinet-wheel-" + point + "-server"
                            for point in ("outside", "first", "top-clamp", "top-left", "bottom-right", "last", "bottom-clamp"))
            required.update({"drawer-oak_1-priority-server", "drawer-armory_cabinet-view-server",
                             "drawer-armory_cabinet-pickup-server", "drawer-armory_cabinet-return",
                             "drawer-armory_cabinet-withdrawn-server", "drawer-armory_cabinet-clear-server",
                             "drawer-armory_cabinet-focus", "drawer-armory_cabinet-fresh", "drawer-armory_cabinet-persisted-server"})
    elif scenario == "dank":
        menus = set(dank.ITEMS)
        frames.update(dank.frames(mc))
        required.update(dank.checks(mc, loader))
        required.update({"dank-live-lock", "dank-disconnected", "dank-reconnected", "dank-reconnected-server"})
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-locked", "-released"))
    elif scenario == "steps":
        menus = set(refined.STEP_BLOCKS)
        frames.update(refined.STEP_GRID | refined.STEP_FILTER | refined.STEP_PATTERN
                      | refined.STEP_NAMES | refined.STEP_ORDER | refined.STEP_TASK | set(refined.STEP_GROUPS))
        required.update({"rs-step-server", "rs-step-owned", "rs-step-name-server",
                         "rs-step_crafter-resume", "rs-step_crafter_manager-resume",
                         "rs-step-batch-grid-owned", "rs-step-batch-queued-server",
                         "rs-step-crafted-server", "rs-step-inventory-clear", "rs-step-delivered-server",
                         "rs-step-grid-owned", "rs-step-dismiss-server", "rs-step-queued-server", "rs-step-cancel-server",
                         "rs-step-clean-server", "rs-step-persist-server", "rs-step-disconnected", "rs-step-disk-order",
                         "rs-step-reconnected", "rs-step-restored-server",
                         "rs-step-pattern-server", "rs-step-pattern-owned", "rs-step-editor-batchSizeField"})
        required.update(prefix + "-editor-" + field for prefix in ("rs-step", "rs-step-pattern")
                        for field in ("minAmountField", "maxAmountField"))
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition"))
        required.update(name + "-server" for name in refined.STEP_GRID)
    elif scenario == "bhearts":
        menus = set(bhearts.items(mc))
        frames.update("worn-" + name for name in bhearts.AMULETS)
        frames.update(bhearts.combat(mc))
        required.update(name + "-server" for name in bhearts.combat(mc))
        required.update(name + suffix for name in bhearts.AMULETS for suffix in ("-wear-server", "-remove-server"))
        if mc == "26.3":
            required.update(("bhc-air-target", "bhc-real-punch", "bhc-attack-owner"))
        required.update({"bhc-sentinel-clean", "hud-server-bhc-stone", "hud-server-bhc-blade"} if mc == "1.20.1"
                        else {"bhc-offhand-client", "bhc-offhand-server", "bhc-offhand-released"})
        frames.update(name + "-loaded" for name in menus)
        required.update(name + "-" + suffix for name in menus for suffix in
                        ("client-lock", "server-lock", "released", "menu-type", "api-definition",
                         "all-sockets", "wrong-tier", "restored", "server-restored", "session-closed"))
    elif scenario == "pocket":
        menus = set(pocket.ITEMS)
        frames.update(pocket.FRAMES)
        frames.add("pocket-live")
        required.update({"pocket-1-delivery", "pocket-4-delivery", "pocket-1-quick-server",
                         "pocket-offhand-lock", "pocket-peer-visible", "pocket-revoked",
                         "pocket-no-source", "pocket-saved-lock", "pocket-balance", "pocket-free"})
        if mc == "1.21.1":
            required.update({"pocket-drop", "pocket-inspection-reused"})
        required.update(name + "-" + suffix for name in menus for suffix in
                        ("client-lock", "server-lock", "released", "menu-type", "api-definition"))
    elif scenario == "villagers":
        menus = set(villagers.blocks(mc)) - {villagers.TRADER}
        frames.update((villagers.TRADER, villagers.TRADER + "-key"))
        frames.update(frame for name in villagers.blocks(mc) for frame in villagers.frames(name))
        for name in (villagers.TRADER, "villager-auto_trader"):
            required.update(name + suffix for suffix in ("-composter-installed", "-villager-installed"))
        for name in villagers.PRODUCTION:
            required.update(name + suffix for suffix in ("-output-locked", "-output-server"))
        for name in menus - villagers.PRODUCTION:
            if villagers.frames(name):
                required.add(name + "-server")
        required.update("villager-auto_trader" + suffix for suffix in ("-next-server", "-previous-server"))
        required.update(villagers.TRADER + "-" + suffix for suffix in
                        ("cycle-server", "key-held", "key-server", "text-focus", "active-lock", "trade-server"))
        required.add("villager-barterer-rejected")
        required.update(name + "-menu-type" for name in villagers.blocks(mc))
        required.update(villagers.TRADER + "-" + suffix for suffix in
                        ("captured-session", "window-size-positive", "merchant", "session-closed"))
    elif scenario in ("sushi", "sushiunpaid"):
        menus = set(sushi.BLOCKS)
        cycles = sushi.unpaid_frames(mc) if scenario == "sushiunpaid" else sushi.frames(mc)
        frames.update(cycles)
        required.update(frame + "-server" for frame in cycles)
        required.update(label + "-" + suffix for label in sushi.BLOCKS
                        for suffix in ("menu-type", "api-definition", "session-closed"))
    elif scenario == "equipment":
        menus = set(equipment.routes(mc))
        frames.update(equipment.frames(mc))
        if mc in equipment.NETWORK:
            required.update("eq-dimensional_chest-" + suffix for suffix in
                            ("public-server", "private-server", "revoked", "denied-server", "restored-server"))
            required.add("eq-dimensional_tank-drained-server")
            required.update("eq-dimensional_tablet-" + suffix for suffix in
                            ("remote-lock", "remote-balance", "travel-release", "travel-server"))
            for device in ("chest", "tank"):
                for scale in (3, 2):
                    frame = f"eq-dimensional_{device}-scale-{scale}"
                    frames.add(frame)
                    required.add(frame + "-retained")
        if "eq-dimensional_tablet" in menus:
            frames.add("eq-dimensional_tablet")
            required.add("eq-dimensional_tank-detached")
            required.add("eq-dimensional_tank-water-server")
            required.update(f"eq-dimensional_tank-channel-{channel}-{action}"
                            for channel in (42, 1) for action in ("replacement", "server"))
            required.update("eq-dimensional_tablet-" + suffix for suffix in (
                "bind", "client-lock", "server-lock", "layout", "released", "stored"))
        frames.add("eq-tackle_box-sorted")
        if "eq-charging_station" in menus:
            required.update("eq-charging_station-" + action + "-server" for action in ("empty", "laser", "charge"))
        required.add("eq-tackle_box-distinct-storage")
        required.update("eq-tackle_box-" + action + "-server"
                        for action in ("hook", "sort", "move", "rig", "hidden", "rod"))
        required.update(label + "-" + suffix for label in menus if label != "eq-dimensional_tank"
                        for suffix in ("client", "server"))
        required.update(label + "-" + suffix for label in equipment.blocks(mc) if label.startswith("eq-dimensional_")
                        for suffix in ("replacement", "settings-server"))
        required.update(label + "-" + suffix for label in menus
                        for suffix in ("menu-type", "api-definition", "session-closed"))
    elif scenario == "agritech":
        menus = set(agritech.BLOCKS)
        frames.update(agritech.FRAMES)
        if mc in agritech.JEI:
            frames.update(agritech.RECIPES)
            required.update(frame + suffix for frame in agritech.RECIPES for suffix in ("-category", "-returned"))
        required.update(("ate-silo-output-protected", "ate-silo-module-retained"))
        required.update(name + "-cycle-server" for name in agritech.CYCLES)
        required.update(name + "-quick-server" for name in agritech.HARVESTS)
        if mc in ("1.20.1", "1.21.1"):
            required.add("ate-silo-identity")
        required.update(label + "-" + side for label in agritech.ACTIVE.values() for side in ("server", "client"))
        required.update(label + "-" + suffix for label in menus
                        for suffix in ("menu-type", "api-definition", "session-closed"))
    elif scenario == "keypads":
        menus = set(security.KEYPADS)
        frames.update(security.keypad_frames())
        required.update(label + "-" + step for label in menus
                        for step in ("setup", "confirm", "menu", "player-menu", "layout", "insert", "server", "released"))
        required.update(("lock-briefcase-locked", "lock-briefcase-reopen"))
        required.update("lock-keypad_furnace-resize-owner-" + scale for scale in ("2", "3"))
        for label in menus - {"lock-briefcase"}:
            required.update(label + "-" + step for step in ("book-open", "book-close", "book-owner", "cooked"))
            frames.add(label + "-book")
            frames.update(label + "-" + step for step in ("challenge", "passcode", "allowed"))
            required.update(label + "-" + step for step in security.PEER_CHECKS)
    elif scenario == "security":
        menus = set(security.BLOCKS) | set(security.ITEMS)
        frames.update(security.BOOK)
        required.update(("security-book-native", "security-book-server"))
        frames.update({"security-boat", "security-boat-active", "sc-held-disguise_module-loaded"})
        required.update("sc-held-disguise_module-" + suffix
                        for suffix in ("restored", "server-restored", "state-restored"))
        required.update({"security-boat-menu-type", "security-boat-server", "security-boat-client",
                         "security-boat-close", "security-boat-remove"})
        required.update(("security-boat-reopen", "security-boat-release", "sc-keycard_reader-guest-allowed",
                         "sc-keycard_reader-revoked",
                         "sc-keycard_reader-returned", "sc-projector-detached"))
        required.update(("sc-storage-stored", "sc-storage-revoked", "sc-stock-revoked", "sc-walls-revoked"))
        required.update(("sc-walls-sort-server", "sc-walls-move-server"))
        required.update(("sc-walls-materials-deposited", "sc-walls-materials-returned"))
        frames.add("sc-walls-sorted")
        frames.update(label + "-active" for label in security.ACTIVE)
        frames.update(security.VISIT_FRAMES)
        frames.add("sc-keycard_reader-allowed")
        required.add("sc-keycard_reader-unlisted-blocked")
        required.update("sc-keycard_reader-" + step for step in security.PEER_CHECKS)
        frames.update(("disguise-scale-3", "disguise-scale-2"))
        required.update(("disguise-scale-3-retained", "disguise-scale-2-retained",
                         "disguise-restored", "disguise-server", "scanner-field-server"))
        if mc in security.JEI:
            frames.update(("scanner-sample-drag", "scanner-sample-applied"))
            required.update(("scanner-sample-cancelled", "scanner-sample-server", "scanner-sample-click"))
        required.update(label + "-server" for label in security.ACTIVE)
        required.update(label + "-client" for label in security.TRANSFERS)
        required.update(label + "-" + suffix for label in menus
                        for suffix in ("menu-type", "api-definition", "session-closed"))
        required.update(label + "-" + suffix for label in security.ITEMS
                        for suffix in ("server-lock", "client-lock", "released"))
    elif scenario == "forcecraft":
        menus = set(forcecraft.blocks(mc)) | set(forcecraft.items(mc))
        actions = forcecraft.interactions(mc)
        editors = forcecraft.editors(mc)
        frames.update(actions)
        frames.update(editors)
        required.update(label + "-server" for label in editors)
        required.update(label + "-" + suffix for action, label in actions.items() if action.endswith("-loaded")
                        for suffix in ("restored", "server-restored"))
        required.update(label + "-" + side for label in ("fc-furnace", "fc-engine") for side in ("client", "server"))
        required.update({"fc-smelted-server", "fc-pack-rows", "fc-pack-preserved",
                         "fc-full-restored", "fc-full-server-restored"})
        if "jei" in expected:
            frames.update({"fc-card-jei", "fc-card-jei-preview", "fc-card-iron-loaded"})
            required.update({"fc-card-jei-target", "fc-card-jei-server", "fc-card-jei-stale",
                             "fc-card-iron-restored", "fc-card-iron-server-restored"})
        if "fc-infuser-guide" in actions:
            required.update({"fc-infuser-guide-server", "fc-smooth-server"})
        required.update(label + "-" + suffix for label in menus
                        for suffix in ("menu-type", "api-definition", "session-closed"))
        required.update(label + "-" + suffix for label in forcecraft.items(mc)
                        for suffix in ("server-lock", "client-lock", "released"))
    elif scenario == "theurgy":
        menus = set(theurgy.ITEMS)
        frames.update({"filter-tab", "wand-hud", "wand-inventory", "wand-away"})
        required.update({"wand-inventory-owner", "wand-server"})
        required.update("filter-tab-" + item.split(":")[1] for item in theurgy.ITEMS.values())
        if mc != "1.21.1":
            required.add("filter-tab-the_hermetica")
        if mc in theurgy.CATALOG:
            frames.update(label + "-catalog-" + action for label in menus for action in ("drag", "applied"))
            required.update(label + "-catalog-" + action for label in menus for action in ("clearance", "cancelled", "server", "click"))
        frames.update(label + "-loaded" for label in menus)
        required.update(label + "-" + suffix for label in menus
                        for suffix in ("menu-type", "api-definition", "server-lock", "client-lock", "released",
                                       "server-edit", "restored", "server-restored"))
    elif scenario == "mgu":
        menus = set(mgu.blocks(mc))
        frames.update(mgu.STATES)
        required.update(("mgu-xpsolidifier-pour", "mgu-output-reject", "mgu-jelly-server",
                         "mgu-blade-returned", "mgu-exported-server", "mgu-reject-baby", "mgu-loaded-server"))
        frames.update(label + "-active" for label in menus)
        required.update(label + "-" + suffix for label in menus
                        for suffix in ("menu-type", "api-definition", "session-closed", "server"))
    elif scenario in ("modbees", "modbeesplain"):
        menus = set(PANELS[scenario].blocks(mc))
        frames.update(modbees.states(mc, scenario == "modbeesplain"))
        required.update(modbees.checks(mc, scenario == "modbeesplain"))
        if scenario == "modbees":
            frames.add("mb-jei-drag")
            required.update(("mb-jei-cancelled", "mb-jei-server", "mb-jei-click", "mb-jei-clear-server"))
        required.update(label + "-" + suffix for label in menus
                        for suffix in ("menu-type", "api-definition", "session-closed", "full-title"))
    elif scenario == "productive":
        menus = set(productive.blocks(mc)) - productive.inactive(mc)
        required.update(label + "-inactive" for label in productive.inactive(mc))
        frames.update(productive.states(mc))
        required.update(("pb-simulation-server", "pb-recover-simulator-server", "pt-recover-axe-server"))
        if mc == "1.20.1":
            required.update(("pb-cryo_stasis-reject-server", "pb-frozen-server"))
        if mc == "1.21.1":
            required.add("pf-farm_controller-reject-server")
        required.update(label + "-full-title" for label in menus)
        required.update(label + "-" + phase + "-server" for label in productive.transfers(mc)
                        for phase in ("ready", "collected"))
        if mc != "1.20.1":
            required.update(("pm-priority-server", "pm-drag-release"))
        required.update(label + "-" + suffix for label in menus
                        for suffix in ("menu-type", "api-definition", "session-closed"))
    elif scenario == "silent":
        menus = set(silent.blocks(mc)) | set(silent.items(mc))
        frames.update(silent.states(mc))
        required.add("silent-starlight_charger-no-charge")
        required.update(label + suffix for label in silent.WORK for suffix in ("-produced", "-collected"))
        required.add(silent.BOOK + "-selected-server")
        if mc != "1.20.1":
            required.update(("silent-starlight_charger-structure", "gems-description"))
            frames.add("gems-flavor")
        else:
            for label in silent.items(mc).keys() - {silent.BOOK}:
                required.update((label + "-restored", label + "-server-restored"))
            required.update(("silent-material_grader-title", "silent-salvager-title"))
            frames.update(("nbt-entity", "nbt-scroll"))
            required.update(("nbt-entity", "nbt-entity-native", "nbt-scroll", "nbt-scroll-native", "nbt-close"))
        required.update(label + "-" + action + "-authority" for label in silent.controls(mc)
                        for action in ("off", "restore"))
        required.update(label + "-menu-type" for label in menus)
        required.update(label + "-" + suffix for label in silent.items(mc)
                        for suffix in ("layout", "client-lock", "server-lock", "released"))
    elif scenario == "pncwork":
        menus = {pncwork.PUZZLE}
        frames.update(pncwork.PAGES)
        frames.add(pncwork.ARMOR)
        required.update(("pnc-helmet-native", "pnc-helmet-released"))
        required.update(name + "-" + suffix for name in pncwork.NATIVE for suffix in ("server", "released"))
        required.update(name + "-menu-type" for name in pncwork.PAGES)
        required.update(("pnc-programmer-returned", "pnc-board-server", "pnc-board-cleared",
                         "pnc-practice-repeat", "pnc-workspace-closed", "pnc-range-retained", "pnc-replacement-invalid",
                         "pnc-range-release", "pnc-no-late-return", "pnc-station-reusable"))
    elif scenario == "pnctools":
        menus = set(pnctools.BLOCKS) | set(pnctools.ITEMS)
        frames.update(pnctools.FRAMES | pnctools.FILTERED | set(pnctools.PICKERS))
        required.add("pnc-filters-stored")
        required.update(label + "-menu-type" for label in menus)
        required.update(label + "-" + suffix for label in pnctools.ITEMS
                        for suffix in ("layout", "client-lock", "server-lock", "released"))
        required.update(label + "-layout" for label in pnctools.FRAMES)
        required.update(label + "-preserved" for label in pnctools.BLOCKS)
    elif scenario == "pnc":
        menus = set(pnc.BLOCKS)
        frames.update(pnc.FRAMES)
        required.update((pnc.STATION + "-server", pnc.STATION + "-tooltip",
                         pnc.CHEST + "-item-tooltip", pnc.CHEST + "-leave-tooltip"))
        required.update(name + "-" + suffix for name in menus for suffix in ("menu-type", "api-definition"))
    elif scenario == "logistics":
        native = (set(logistics.BLOCKS) - {logistics.NODE}) | {"ln-mass_placement"}
        frames.update(logistics.FRAMES)
        required.update(name + "-server" for name in (*logistics.EDITS, *logistics.ROUTING))
        required.update(("ln-node-blocked-server", "ln-node-partial-server"))
        menus = set(logistics.ITEMS) - native
        frames.add(logistics.NODE)
        required.update(logistics.NODE + "-" + suffix for suffix in ("menu-type", "api-definition", "server"))
        frames.update(native)
        required.update(name + "-" + suffix for name in menus
                        for suffix in ("menu-type", "layout", "client-lock", "server-lock", "released"))
        required.update(name + "-" + suffix for name in native for suffix in ("menu-type", "server", "released"))
    elif scenario == "labels":
        menus = set(labels.BLOCKS)
        frames.update(labels.FRAMES)
        required.update(name + suffix for name in labels.BLOCKS for suffix in ("-server", "-persisted", "-persisted-server"))
        required.update(name + "-regulated" for name in labels.BLOCKS)
        required.update(name + "-amount" for name in labels.BLOCKS if name.startswith("tl-fluidstack-"))
        required.update(("tl-fluidstack-extract-invalidated", "tl-fluidstack-extract-returned"))
        required.update(name + "-" + check for name in menus for check in ("menu-type", "mounted", "provider"))
    elif scenario == "classicpipes":
        menus = set(classicpipes.BLOCKS)
        frames.update(classicpipes.FRAMES)
        required.update(("classic-request-list", "classic-provider-server", "classic-request-server",
                         "classic-request-sort", "classic-request-return", "classic-request-carpet-server",
                         "classic-request-submitted", "classic-request-quantity-server"))
        if loader == "neoforge" and mc in ("1.21.1", "26.1.2"):
            frames.update(("classic-jei", "classic-jei-preview", "classic-ghost-drag", "classic-ghost-applied"))
            required.update(("classic-jei-target", "classic-jei-server", "classic-jei-stale",
                             "classic-ghost-cancelled", "classic-ghost-server", "classic-ghost-click"))
        required.update(name + "-menu-type" for name in menus)
    elif scenario == "dire":
        menus = set(dire.BLOCKS) | set(dire.ITEMS)
        frames.update(dire.FRAMES)
        frames.update(dire.COPIER)
        required.update(name + "-standalone" for name in dire.COPIER)
        required.update(name + "-server" for name in dire.FRAMES)
        required.update(name + suffix for name in dire.PORTABLE for suffix in ("-held", "-gauge"))
        required.update(("dire-fuel-accounted", "dire-fuel-focus", "dire-fuel-quick-accounted"))
        required.add("dire-sensor-properties")
        required.update(name + "-menu-type" for name in menus)
        required.update(name + "-" + suffix for name in dire.ITEMS
                        for suffix in ("client-lock", "server-lock", "released"))
    elif scenario == "laserio":
        menus = set(laserio.BLOCKS) | set(laserio.items(mc))
        frames.update(laserio.FRAMES)
        frames.update(laserio.NODE_FRAMES)
        required.update(("laser-node-saved", "laser-node-return-server", "laser-node-east-owner",
                         "laser-node-north-owner", "laser-node-card-owner", "laser-node-return-owner"))
        required.update(("laser-node-copy-server", "laser-node-paste-server", "laser-cloner-server"))
        required.update(("laser-holder-server", "laser-holder-released", "laser-holder-protected"))
        frames.add("laser-holder-card")
        required.update(("laser-holder-card-owner", "laser-holder-card-server", "laser-holder-back-server"))
        frames.add("laser-filter_tag-invalid")
        required.update(("laser-filter_tag-invalid-enter", "laser-filter_tag-invalid-add", "laser-filter_tag-correct"))
        for label in ("laser-filter_count", "laser-card-count"):
            frames.update(label + "-" + step for step in ("sample", "raise", "lower"))
            required.update(label + "-" + step + "-server" for step in ("sample", "raise", "lower", "ack-5", "ack-4"))
        required.update(("laser-card_item-mode-pixels", "laser-filter_basic-mode-pixels"))
        required.update(("laser-card_item-saved", "laser-filter_basic-saved", "laser-filter_basic-sample-server",
                         "laser-filter_basic-clear-server"))
        required.update(label + "-" + action for label in ("laser-filter_tag", "laser-filter_nbt")
                        for action in ("stale_remove", "down", "up", "down_again", "up_again", "saved", "reopened"))
        required.update(name + "-menu-type" for name in menus)
        required.update(name + "-" + suffix for name in laserio.items(mc)
                        for suffix in ("client-lock", "server-lock", "released"))
    elif scenario == "gadgets":
        menus = set(gadgets.BLOCKS) | {gadgets.FILTER}
        frames.update(gadgets.FILTER_FRAMES)
        required.update(gadgets.FILTER + "-" + suffix for suffix in
                        ("client-lock", "server-lock", "menu-type", "sample-server", "clear-server", "released"))
        for name, actions in gadgets.ACTIONS.items():
            frames.update(name + "-" + action for action in actions)
            required.add(name + "-menu-type")
            for scale in (3, 2):
                frames.add(f"{name}-scale-{scale}")
                required.add(f"{name}-scale-{scale}-retained")
        frames.update(("gadget-template-renamed", "gadget-template-both", "gadget-template-designs"))
        required.update("gadget-template-" + suffix for suffix in
                        ("clipboard-server", "stable", "independent", "isolated", "designs-server", "intact"))
        required.update(("gadget-table-server", "gadget-template-renamed-server", "gadget-template-server"))
    elif scenario == "quarry":
        menus = set(quarry.blocks(mc, loader)) | set(quarry.items(mc, loader))
        for item in quarry.items(mc, loader):
            frames.add(item + "-loaded")
            required.update(item + "-" + suffix for suffix in
                            ("client-lock", "server-lock", "released", "restored", "server-restored", "unique", "all-items"))
        if "quarry-mover" in menus:
            frames.update(("quarry-mover-ready", "quarry-mover-moved"))
            required.add("quarry-mover-moved-server")
        if "quarry-debug_storage" in menus:
            frames.update(("quarry-debug_storage-refresh", "quarry-debug_storage-scroll"))
            required.update(f"quarry-{control}-controls-{scale}"
                            for control in ("flexible_marker", "adv_quarry") for scale in (3, 2))
        pages = quarry.module_pages(mc, loader)
        frames.update(pages)
        required.update(page + suffix for page in pages for suffix in ("-replaced", "-authority"))
        required.update(name + "-api-definition" for name in quarry.blocks(mc, loader))
        states = quarry.changes(mc, loader)
        frames.update(states)
        required.update(frame + "-server" for frame in states)
        required.update(name + "-menu-type" for name in menus)
    elif scenario == "mystical":
        menus = set(mystical.blocks(mc))
        required.update(("mystical-enchanter-replaced-closed", "mystical-harvester-removed-closed"))
        required.update(name + "-full-title" for name in menus - {mystical.LEGACY})
        if mc != "1.20.1":
            required.update(("mystical-farmer-replaced-closed", "mystical-fertilizer-removed-closed",
                             "mystical-crafter-jei-target"))
            frames.update(("mystical-crafter-jei", "mystical-crafter-drag", "mystical-crafter-split"))
            required.add("mystical-crafter-split-server")
            patterns = ["mystical-" + name + "-" + state
                        for name in ("crafter", "infusion_altarnator", "awakening_altarnator", "enchanternator")
                        for state in ("loaded", "cleared")]
            required.update(label + "-inputs-" + side for label in (*patterns, "mystical-crafter-jei")
                            for side in ("server", "client"))
        states = {frame for name in menus for frame in mystical.frames(name)}
        frames.update(states)
        required.update(frame + "-server" for frame in states)
        required.update(name + "-menu-type" for name in menus)
        if mystical.LEGACY in menus:
            menus.remove(mystical.LEGACY)
            frames.add(mystical.LEGACY)
            required.update(mystical.LEGACY + "-" + suffix for suffix in
                            ("captured-session", "window-size-positive", "vanilla-furnace", "session-closed"))
    elif scenario == "farming":
        menus = set(farming.blocks(mc))
        frames.update(frame for name in menus for frame in farming.frames(name))
        frames.update({"market-both-paid", "market-refund"})
        required.update({"market-independent", "market-rail-clear", "market-both-server", "market-refund-server"})
        required.update(name + "-" + suffix for name in menus for suffix in ("menu-type", "api-definition", "server"))
        required.update(name + "-server-" + suffix for name in menus - {"farm-market"} for suffix in ("output", "delivery"))
        if mc == "1.21.11" or mc.startswith("26."):
            frames.add("farm-market-unpaid")
            required.update("farm-market-" + suffix for suffix in ("payment-hints", "server-unpaid", "hints-cleared"))
        if mc == "26.3":
            required.update(("farm-balloon-rise", "farm-balloon-popped", "farm-crate-land", "farm-landing-server"))
    elif scenario == "cookbook":
        menus = set(kitchen.TABLE | kitchen.BOOKS)
        frames.update(name + "-search" for name in menus)
        frames.update(name + "-selected" for name in menus)
        frames.update(name + "-crafted" for name in kitchen.CRAFTING)
        required.update(name + "-" + suffix for name in menus for suffix in ("menu-type", "api-definition"))
        required.update(name + "-" + suffix for name in kitchen.BOOKS for suffix in ("client-lock", "server-lock", "released"))
        required.update(name + "-server-bread" for name in kitchen.CRAFTING)
        required.add("cookbook-table-replaced-closed")
        if mc in kitchen.PACKS:
            frames.update(kitchen.QUEUE | kitchen.CONNECTED_OVEN | kitchen.PREFERENCES)
            required.update(name + "-server-preferences" for name in kitchen.CRAFTING)
            frames.update(kitchen.navigation(mc))
            required.add("cookbook-no_filter_edition-server-history")
            required.update({"cookbook-table-queued-server", "connected-oven-menu", "connected-oven-server"})
        required.update(name + "-localized-title" for name in menus)
        frames.add("cookbook-offhand")
        required.update("cookbook-offhand-" + suffix for suffix in ("client", "server", "released"))
        if mc != "1.20.1":
            frames.update({kitchen.BOARD, kitchen.BOARD + "-result"})
            required.update(kitchen.BOARD + "-" + key for key in ("captured-session", "menu-type", "window-size-positive",
                                                                    "delivery", "session-closed",
                                                                    "vanilla-table" if mc == "1.21.1" else "api-definition"))
        if mc.startswith("1.21."):
            required.update(name + "-server-cursor" for name in kitchen.CRAFTING)
    elif scenario == "kitchen":
        menus = set(kitchen.blocks(mc))
        frames.update(name + "-loaded" for name in menus)
        frames.add(kitchen.ENERGY)
        frames.update(kitchen.OVEN_FRAMES)
        frames.update(label + "-reopened" for label in kitchen.PERSISTENT)
        required.update(label + "-persisted" for label in kitchen.PERSISTENT)
        required.add("kitchen-oven-server-output")
        if mc in kitchen.PACKS:
            frames.update(kitchen.POWERED)
            required.add("kitchen-electric_oven-server-power")
        required.update(name + "-" + suffix for name in menus for suffix in ("menu-type", "server-transfer"))
    elif scenario == "neural":
        menus = set(neural.blocks(mc)) | set(neural.ITEMS)
        frames.update(name + "-loaded" for name in menus)
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-state"))
        required.update("neural-deep_learner-" + suffix for suffix in ("client-lock", "server-lock", "released", "preview", "offhand-preview"))
        if mc != "1.20.1":
            frames.update(("neural-deep_learner-worn", "learner-worn-hud", "directive-tooltip"))
            frames.update(neural.CYCLE)
            required.update(label + "-server" for label in neural.CYCLE)
            required.update(("directive-copy-item", "directive-paste-server"))
            required.update("neural-deep_learner-worn-" + suffix for suffix in ("preserved", "locked", "released", "preview"))
        frames.update(("neural-sim_chamber-energy", "neural-deep_learner-offhand", "learner-held-hud", "learner-offhand-hud"))
        required.update("learner-offhand-" + check for check in ("client", "server", "released"))
        for key, _, server in neural.actions(mc):
            frames.add(key)
            if key.endswith("-bezoar"):
                required.add(key + "-last-page")
            required.add(key + "-owner")
            if server:
                required.add(key + "-server")
    elif scenario == "rstypes":
        menus = set(refined.type_blocks(mc))
        for label in menus:
            frames.update((label + "-title", label + "-gauge", label + "-priority-edit"))
            required.update(label + suffix for suffix in ("-menu-type", "-api-definition", "-network-stored", "-capacity",
                                                         "-localized", "-title-full", "-title-exclusions",
                                                         "-priority-owned", "-priority-edit-server"))
    elif scenario == "rsgear":
        worn = set(refined.gear_items(mc))
        menus = worn | (set(refined.CHEMICAL) if mc == "1.21.1" else set())
        if mc == "1.21.1":
            frames.update(refined.CHEMICAL_ACTIONS)
            frames.update(label + "-title" for label in refined.CHEMICAL)
            required.update(label + suffix for label in refined.CHEMICAL
                            for suffix in ("-network-stored", "-capacity", "-title-full", "-title-exclusions",
                                           "-filter-no-title", "-filter-server", "-clear-server"))
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition"))
        required.update(name + suffix for name in worn for suffix in ("-equipped", "-locked", "-released", "-retained"))
        required.update(name + "-bound" for name in worn if "wireless" in name)
        required.update(name + "-debited" for name in worn if name.startswith("rs-worn-powered-"))
        if mc == "1.21.1" and loader == "neoforge":
            required.update({"rs-worn-powered-portable_grid_item-repeat-reused", "rs-worn-powered-wireless_grid-repeat-reused"})
        required.update({"rs-worn-empty-wireless_grid-uncharged", "rs-swapped-closed", "rs-swapped-released"})
        frames.update(refined.GEAR_MOVES)
        frames.update({"rs-hint-idle", "rs-hint-cover", "rs-hint-drag"})
        required.update("rs-hint-" + state for state in (
            "visible", "move", "covered", "return", "position", "restored", "drag-hidden", "recovered", "mixed-rejected"))
        required.update(name + "-server" for name in refined.GEAR_MOVES)
    elif scenario == "rstiers":
        menus = set(refined.tier_blocks(loader)) | set(refined.CLASSIC_TIER_ITEMS if loader == "forge" else refined.UNIVERSAL)
        required.update(name + "-menu-type" for name in menus)
        frames.update(refined.DISK_FRAMES)
        required.update(label + "-server" for label in refined.DISK_FRAMES)
        for probe, label in refined.ADVANCED_FILTERS.items():
            if label in menus:
                frames.add(probe)
                required.add(probe + "-server")
        for probe, label in refined.TIER_PRIORITIES.items():
            if label in menus:
                frames.add(probe + "-edit")
                required.update((probe + "-owned", probe + "-edit-server"))
        if loader == "forge":
            required.add("rs-classic-wireless_universal_grid-bound")
            required.update(("rs-classic-pair", "hud-server-rs-classic-select-2", "hud-server-rs-classic-select-1",
                             "rs-classic-wireless_universal_grid-retained"))
            frames.update(refined.CLASSIC_MODES | refined.CLASSIC_RADIO)
            required.update(label + "-server" for label in refined.CLASSIC_MODES | refined.CLASSIC_RADIO)
            required.update({"rs-classic-radio-refused", "rs-classic-radio-offline-server", "rs-radio-home"})
            frames.update({"rs-amount-edit", "rs-amount-confirm"})
            required.update({"rs-amount-server", "rs-amount-owned"})
            for label in refined.CLASSIC_TIER_ITEMS:
                if label.endswith("_upgrade"):
                    frames.add(label + "-selected")
                    required.add(label + "-server")
            required.update(label + key for label in refined.CLASSIC_TIER_ITEMS for key in ("-retained", "-locked"))
        else:
            frames.update(refined.TAG_FRAMES)
            frames.update(refined.RADIO_FRAMES)
            required.update(label + "-server" for label in refined.RADIO_FRAMES)
            required.update(label + "-source" for label in refined.RADIO_FRAMES if label.startswith("rs-universal-"))
            required.add("rs-radio-home")
            frames.update({"rs-transmitter-high", "rs-transmitter-low"})
            required.update({"rs-transmitter-high-server", "rs-transmitter-low-server"})
            required.update({"rs-wireless_universal_grid-bound", "rs-wireless_universal_grid-retained",
                             "rs-tag-owned", "rs-tag-server"})
            required.update({"rs-cable-elite_autocrafter-resume", "rs-cable-elite_interface-resume",
                             "rs-cable-elite_interface-range", "rs-cable-elite_interface-allowed",
                             "rs-cable-elite_interface-denied", "rs-cable-elite_interface-replaced",
                             "rs-cable-elite_interface-reject", "rs-cable-elite_interface-fresh"})
            if "rs-extra-gold_crafter" in menus:
                required.add("rs-extra-gold_crafter-resume")
    elif scenario == "rsaddons":
        menus = set(refined.addon_blocks(loader)) | set(refined.ADDON_ITEMS)
        frames.update(refined.FLOW_FRAMES)
        required.update({"rs-flow-server", "rs-flow_grid-resume", "rs-flow_monitor-resume"})
        frames.update(refined.QUARTZ_FRAMES)
        required.update({"rs-quartz-server", refined.QUARTZ_POWERED + "-bound", refined.QUARTZ_POWERED + "-debited"})
        required.update({"rs-quartz-swapped-closed", "rs-quartz-released"})
        if "rs-network_energizer" in menus:
            frames.update(refined.ENERGY_FRAMES)
            required.add("rs-network_energizer-resume")
            required.update(name + "-server" for name in refined.ENERGY_FRAMES)
        frames.update(refined.PATTERNS)
        frames.update(refined.ALTERNATIVES)
        required.update(name + suffix for name in refined.ALTERNATIVES
                        for suffix in ("-owner", "-client", "-amount-server", "-tags-server", "-cursor-server"))
        frames.add("rs-fluid-pattern")
        required.add("rs-fluid-pattern-server")
        required.update(name + "-server" for name in refined.PATTERNS)
        required.update(name + "-menu-type" for name in menus)
        required.update(name + "-retained" for name in refined.ADDON_ITEMS)
        required.update({"rs-wireless_crafting_grid-bound", "rs-pattern-grid-authority", "rs-flow-initial-snapshot"})
        required.update(action + suffix for action in refined.UPGRADE_ACTIONS
                        for suffix in ("-owned", "-install", "-editor-hit", "-editor-lock", "-select", "-return", "-server"))
        required.update({"rs-magnet-toggle-hit", "rs-jei-source-protected", "rs-block_picker-editor-hit",
                         "rs-block_picker-owned", "rs-block_picker-server"})
        frames.update(refined.UPGRADE_MENUS)
        required.add("rs-jei-peer-empty")
        required.update(("rs-jei-ctrl-target", "rs-jei-ctrl-owner", "rs-jei-ctrl-server"))
        frames.update(("rs-jei-ctrl", "rs-jei-ctrl-preview"))
        for action in ("rs-jei-peer-cancel", "rs-jei-peer-fill"):
            required.update((action + "-target", action + "-server"))
            frames.add(action)
        for action in ("rs-jei-pattern", "rs-jei-crafting", "rs-jei-processing", "rs-jei-stonecutter", "rs-jei-smithing",
                       "rs-jei-fluid"):
            required.update((action + "-target", action + "-server", action + "-clearance"))
            frames.update((action + "-hover", action))
    elif scenario == "rsclassic":
        menus = set(refined.CLASSIC) | set(refined.CLASSIC_ITEMS)
        frames.update(refined.CLASSIC_ACTIONS)
        required.update(name + suffix for name in refined.CLASSIC_ITEMS for suffix in ("-retained", "-locked"))
        required.update(name + "-bound" for name in refined.CLASSIC_ITEMS if name.startswith("rs-classic-wireless_"))
        required.update(name + "-menu-type" for name in menus)
        required.update(name + "-server" for name in refined.CLASSIC_ACTIONS)
        for block in refined.CLASSIC_MATRICES:
            required.update(f"rs-classic-{block}-{stage}" for stage in ("focus", "unfocus", "loaded-hold", "cleared-hold"))
        required.update({"rs-classic-crafter_manager-focus", "rs-classic-crafter_manager-unfocus"})
        required.update({"rs-priority-owned", "rs-priority-isolated", "rs-grid-plain-wheel-restored",
                         "rs-grid-focused-wheel", "rs-grid-covered-server"})
        required.update(f"rs-grid-{action}-hotbar-server" for action in ("stow", "wheel-send", "wheel-take", "repick"))
        frames.add("rs-priority-isolated")
    elif scenario == "rsroutes":
        menus = set(refined.ROUTE_BLOCKS) | set(refined.ITEMS)
        if mc == "1.21.1" and loader == "neoforge":
            required.update({"rs-portable_grid_item-repeat-reused", "rs-wireless_grid-repeat-reused",
                             "rs-wireless_autocrafting_monitor-repeat-reused"})
        required.update(name + "-menu-type" for name in menus)
        required.update(name + "-retained" for name in refined.ITEMS)
        required.update({"rs-wireless_grid-bound", "rs-wireless_autocrafting_monitor-bound",
                         "rs-monitor-preview-native", "rs-monitor-preview-server", "rs-monitor-preview-close"})
        frames.add("rs-monitor-preview")
        frames.update(refined.GRID_PREVIEW | refined.GRID_JOB)
        frames.add("rs-job-adjacent")
        if mc == "26.1.2":
            frames.update(refined.GRID_PINS)
        required.update(("rs-preview-server", "rs-job-output-server", "rs-job-delivered-server"))
        frames.update(refined.CARD_FRAMES)
        required.update(name + "-server" for name in refined.CARD_FRAMES)
        required.update(name + "-all-options" for name in refined.CARD_FRAMES if name.endswith(("-saved", "-restored")))
        if loader == "neoforge":
            frames.update(stick_links.REFINED | stick_links.REFINED_JOB)
            required.update({"rs-stick-place-server", "rs-stick-undo-server"})
            required.update({"rs-stick-tooltip", "rs-stick-authority", "rs-stick-native", "rs-stick-persisted"})
    elif scenario == "refined":
        menus = set(refined.BLOCKS)
        frames.update(refined.FRAMES)
        required.update(label + suffix for label in ("rs-crafting_grid", "rs-autocrafter_manager")
                        for suffix in ("-keys", "-focus", "-unfocus"))
        frames.update(refined.CLOSE_MODES)
        required.update(label + "-server" for label in refined.CLOSE_MODES)
        required.update({"rs-close-network-x-hidden-server", "rs-close-inventory-x-pending",
                         "rs-close-inventory-x-deferred", "rs-close-reset"})
        required.update({"rs-portable_grid-resume", "rs-autocrafter-resume", "rs-disk_drive-resume",
                         "rs-disk_drive-allowed", "rs-disk_drive-denied", "rs-disk_drive-replaced",
                         "rs-disk_drive-reject", "rs-disk_drive-fresh"})
        if loader == "neoforge":
            frames.update(refined.CLEAR_KEYS)
            required.update(label + "-server" for label in refined.CLEAR_KEYS)
        required.update(("rs-grid-plain-wheel-restored", "rs-grid-focused-wheel", "rs-grid-covered-server"))
        required.update(f"rs-grid-{action}-hotbar-server" for action in ("stow", "wheel-send", "wheel-take", "repick"))
        required.update(name + "-menu-type" for name in menus)
        required.update(name + "-server" for name in refined.FRAMES)
        required.add("rs-pattern-grid-authority")
    elif scenario == "powah":
        menus = {"powah-" + name for name in POWAH}
        required.update({"powah-energy_cable-arm-hit", "powah-energy_cable-south-arm", "powah-reactor-assembled",
                         "powah-reactor-consumed"})
        frames.update(POWAH_FRAMES)
        frames.update({"powah-card-reopened", "powah-reactor-left", "powah-reactor-right"})
        required.update({"powah-card-persisted", "powah-card-returned-bound", "powah-reactor-reload",
                         "powah-reactor-restore"})
        required.update(f"powah-reactor-{edge}-{detail}" for edge in ("left", "right")
                        for detail in ("title", "bounds", "server"))
        if mc != "1.20.1":
            frames.update(POWAH_DRAINS)
            required.update(name + suffix for name in POWAH_DRAINS for suffix in ("-extract", "-server"))
        else:
            required.update("powah-" + name + "-active-" + step for name in ("magmator", "thermo")
                            for step in ("equip", "fill", "store", "reopened"))
        required.update(name + suffix for name in POWAH_FRAMES for suffix in ("-initial", "-authority", "-server"))
    elif scenario == "endfilter":
        menus = set(enderio.filters(mc))
        frames.update({"eio-coordinate", "eio-printout"})
        required.update({"eio-sheet-source", "eio-sheet-release", "eio-sheet-balance"})
        required.update({"eio-coordinate-source", "eio-coordinate-server", "eio-coordinate-balance", "eio-coordinate-release"})
        if mc == "1.20.1":
            required.add("eio-location-server")
        if mc == "1.21.1":
            frames.update(enderio.EXTENSIONS)
            required.update({"eio-conduit-chemical-server", "eio-conduit-heat-server"})
        frames.update(enderio.SIGNALS)
        required.update(name + "-server" for name in enderio.SIGNALS)
        frames.update(name + "-loaded" for name in enderio.edited_filters(mc))
        required.update(name + suffix for name in enderio.edited_filters(mc) for suffix in (
            "-cursor-intact", "-server-restored", "-back-closed"))
        required.update(name + suffix for name in menus for suffix in (
            "-menu-type", "-client-lock", "-server-lock", "-released"))
    elif scenario == "enderio":
        menus = set(enderio.blocks(mc))
        frames.update(enderio.controls(mc))
        required.update({"eio-tab-server-Item", "eio-tab-server-Energy", "eio-bundle-authority", "eio-bundle-retained"})
        if mc == "1.20.1":
            required.add("eio-filter-installed")
        else:
            required.update({"eio-endergy-powered", "eio-endergy-restored",
                             "eio-control-mode-server", "eio-control-redstone-server",
                             "eio-control-io-scene", "eio-picked-server", "eio-owner-retained", "eio-bundle-return"})
        required.update({"eio-control-io-extent", "eio-control-io-closed-extent"})
        required.update(name + "-menu-type" for name in menus)
    elif scenario == "energized":
        menus = set(energized.blocks(mc) | energized.carts(mc) | energized.ITEMS)
        required.update(name + suffix for name in energized.ITEMS for suffix in (
            "-client-lock", "-server-lock", "-restored", "-server-restored", "-released"))
        frames.update(name + "-loaded" for name in energized.ITEMS)
        frames.update(energized.controls(mc))
        frames.update(energized.GUIDE)
        required.update(("energy-book-return", "energy-lectern-server"))
        if "jei" in expected:
            for case in (menu + "-jei" for menu in menus if menu.endswith("auto_crafter")):
                frames.update((case, case + "-preview"))
                required.update((case + "-target", case + "-server"))
        required.update(name + "-server" for name in energized.controls(mc))
        frames.update(menus)
        required.update(name + "-menu-type" for name in menus)
    elif scenario == "circuitry":
        menus = set(circuitry.blocks(mc, loader)) | set(circuitry.items(loader))
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition", "-layout"))
        if "pen-box" in menus:
            frames.update(circuitry.PEN_FRAMES)
            required.update(name + "-server" for name in circuitry.PEN_FRAMES)
        if "logic-table" in menus:
            frames.update(circuitry.LOGIC_FRAMES)
            required.update(name + "-server" for name in circuitry.NOTE_FRAMES)
            required.update({"logic-array-restored", "logic-array-server-restored", "logic-board-server",
                             "logic-saved-mode", "logic-mode-server", "logic-native-notes", "logic-notes-server",
                             "logic-close-notes"})
            required.update(name + suffix for name in circuitry.items(loader) for suffix in ("-client-lock", "-server-lock"))
    elif scenario == "oriparts":
        menus = set(oritech.peripherals(mc)) - oritech.NATIVE
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition", "-layout"))
        frames.update(oritech.NATIVE)
        required.update(name + suffix for name in oritech.NATIVE for suffix in ("-native", "-closed"))
        frames.update(("ori-physical", "ori-sample-drag", "ori-sample-applied"))
        required.update(("ori-physical-server", "ori-cleared-server", "ori-sample-cancelled", "ori-sample-server", "ori-sample-click"))
    elif scenario == "oritech":
        menus = set(oritech.routes(mc))
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition", "-layout"))
        frames.update(("ori-unpowered", "ori-smelted"))
        required.update(("ori-output-protected-server", "ori-unpowered-server", "ori-smelted-server", "ori-withdrawn-server"))
        frames.update(("ori-filled", "ori-drained", "ori-addons", "ori-equipped"))
        required.update(("ori-filled-server", "ori-drained-server", "ori-bucket-back", "ori-dismissed",
                         "ori-equipped-server", "ori-removed-server", "ori-helmet-return"))
        if mc == "26.1.2":
            frames.add("ori-history")
            required.add("ori-history-restored")
    elif scenario == "steves":
        menus = (set(steves.ROUTES) - steves.DASHBOARDS) | {steves.CART, steves.FREIGHT}
        frames.update(steves.DASHBOARDS | steves.TRIP)
        required.update(steves.TRIP | {"sc-hidden", "sc-freight-server", "sc-freight-session-closed"})
        frames.add("sc-grouped")
        required.add("sc-grouped-server")
        required.update(name + suffix for name in steves.DASHBOARDS for suffix in ("-native", "-closed"))
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition", "-layout"))
    elif scenario == "railedit":
        menus = set()
        frames.update(railcraft.editor_frames(mc))
        required.update(name + "-standalone" for name in railcraft.editor_frames(mc))
        required.update({"edit-golden_ticket-cancel", "edit-golden_ticket-unchanged",
                         "edit-routing_table_book-name-server", "edit-routing_table_book-revision-server",
                         "edit-routing_table_book-retitle", "edit-routing_table_book-final"})
        required.update("edit-" + name + "-" + step for name in railcraft.editors(mc)
                        for step in ("open", "edit", "save", "server", "reopen", "closed", "persist"))
    elif scenario == "railvoid":
        menus = set()
        frames.update(railcraft.VoidChest.BLOCKS)
        required.update(name + "-" + step for name in railcraft.VoidChest.BLOCKS for step in (
            "captured-session", "session-closed", "window-size-positive", "menu-type",
            "sort-role", "sort-client", "sort-server", "request-sent", "request-client", "request-server",
            "directed-sent", "directed-server", "manual-server"))
        required.update(("void-control-release", "void-chest-lid", "void-chest-closed", "void-chest-released"))
    elif scenario == "railfleet":
        menus = set(railcraft.carts(mc))
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition", "-layout"))
    elif scenario in ("railcraft", "railworks", "railfilters"):
        menus = set(railcraft.routes(mc, scenario))
        if scenario == "railfilters":
            frames.update(("rail-sample-drag", "rail-sample-applied"))
            required.update(("rail-sample-cancelled", "rail-sample-server", "rail-sample-click"))
        elif scenario == "railcraft":
            frames.update(("rail-filter", "rail-water"))
            required.update(("rail-filter-server", "rail-water-server"))
        else:
            required.update(name + "-formed" for name in menus)
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition", "-layout", "-ready"))
    elif scenario in ("iefactory", "iejobs"):
        menus = set(engineering.machines(mc, scenario))
        frames.update(engineering.toggles(mc, scenario))
        required.update(name + "-server" for name in engineering.toggles(mc, scenario))
        if "ie-formed-alloy_smelter" in menus:
            frames.update(engineering.ALLOY)
            required.add("ie-alloy-authority")
        if "ie-formed-shelf" in menus:
            required.add("ie-crate-visible")
        if scenario == "iejobs":
            if mc == "1.20.1":
                required.update(jeitabs.PREFERENCES)
                frames.add("desktop-saved-recipe")
            required.update(("ie-jei-target", "ie-jei-server", "ie-jei-stale", "ie-ghost-cancelled", "ie-ghost-server", "ie-ghost-click"))
            frames.update(("ie-jei", "ie-jei-preview", "ie-ghost-drag", "ie-ghost-applied"))
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition", "-layout", "-formed"))
    elif scenario == "engineering":
        menus = set(engineering.MENUS) | set(engineering.ITEMS)
        required.update(name + suffix for name in engineering.ITEMS for suffix in ("-client-lock", "-server-lock"))
        required.update(("ie-cylinders-client", "ie-cylinders-server", "ie-both-released"))
        frames.update(engineering.CONTROLS)
        frames.update(("ie-charge", "ie-cart"))
        required.update(("ie-cart-menu", "ie-cart-layout", "ie-cart-invalidated"))
        required.update(("ie-server-settings", "ie-addressed-only"))
        if mc == "1.21.1":
            frames.update(("ie-rename", "ie-cart-edit", "ie-cart-reopen"))
            required.update(("ie-rename-server", "ie-cart-no-initial-write", "ie-cart-rename-server", "ie-cart-retained"))
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition", "-layout"))
    elif scenario == "colony":
        menus = set(colony.MENUS) | set(colony.SETTLEMENT)
        frames.update(colony.BLOCK_UI)
        frames.update(("colony-variant", "colony-gate", "colony-result"))
        for owner in ("colony-rack", "colony-grave", "colony-building", "colony-citizen"):
            frames.add(owner + "-stored")
            required.update((owner + "-stored-server", owner + "-returned-server"))
        required.update(("colony-preview-server", "colony-cut", "colony-shift-cut", "colony-count-server"))
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition", "-layout"))
        required.update(("colony-selected", "colony-piston-saved", "colony-return", "colony-shape-server"))
        required.update(("colony-voices", "colony-picker-return", "colony-cancel", "colony-picker-server"))
        required.update(("colony-tooltip", "colony-tooltip-released", "colony-samples"))
        required.update(("colony-untaught", "colony-done", "colony-learned"))
        for case in ("colony-jei-crafting", "colony-jei-hay", "colony-jei-smelting"):
            frames.update((case, case + "-preview"))
            required.update((case + "-target", case + "-server"))
    elif scenario in ("fieldnet", "fieldchem"):
        menus = set(PANELS[scenario].blocks(mc))
        if scenario == "fieldnet":
            menus.update(fieldnet.items(mc))
            required.update(name + suffix for name in fieldnet.items(mc)
                            for suffix in ("-client-lock", "-server-lock", "-preview-only" if mc == "1.21.11" else "-saved"))
            if mc == "1.21.11":
                required.update(name + suffix for name in fieldnet.items(mc) for suffix in ("-invalid-ink", "-preview-ink"))
            required.update("mffs-" + name + "-personal" for name in fieldnet.MACHINES)
            required.update(("mffs-enabled-server", "mffs-disabled-server"))
            if mc == "1.20.1":
                required.add("mffs-charge-exact")
            required.update({"mffs-mode-server", "mffs-charging-server", "mffs-return-server",
                             "mffs-sample-server", "mffs-clear-server", "mffs-jei-cancelled",
                             "mffs-jei-server", "mffs-jei-click"})
            frames.update(("mffs-enabled", "mffs-disabled"))
            frames.update(fieldnet.CONSOLES)
            frames.update(("mffs-jei-drag", "mffs-jei-applied"))
            frames.update(fieldnet.frames(mc))
            frames.update(fieldnet.selectors(mc))
            required.update(name + "-standalone" for name in fieldnet.selectors(mc))
            required.update(name + suffix for name in fieldnet.selectors(mc) if name.count("-") == 1
                            for suffix in ("-plain", "-select", "-server", "-exit"))
        else:
            frames.update(fieldnet.pages(mc))
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition", "-layout"))
        required.update(name + suffix for name in fieldnet.pages(mc) for suffix in ("-replaced", "-authority"))
        if mc == "1.21.1":
            for name in (*fieldnet.pages(mc), *menus):
                if name.endswith(("_block", "-page")):
                    required.add(name + "-fluid")
                    if scenario == "fieldchem":
                        required.add(name + "-chemical")
        if mc in ("1.21.11", "26.1.2"):
            required.add("bbl-installed")
        if mc == "26.1.2":
            required.update(("bbl-importing", "bbl-live-chart", "bbl-switched-replaced", "bbl-switched-authority"))
    elif scenario in ("automation", "factory"):
        menus = set(PANELS[scenario].blocks(mc)) - {"sfm-manager", "sfm-tunnel"}
        frames.update(("sfm-manager", "sfm-tunnel", "sfm-take", "sfm-label", *automation.PAGES, *automation.PROGRAM))
        required.update(("sfm-transfer-server", "sfm-reopened"))
        required.update(label + suffix for label in ("sfm-manager", "sfm-tunnel") for suffix in ("-owner", "-return"))
        required.update(label + suffix for label in automation.PAGES for suffix in ("-owner", "-restored"))
        required.update(("sfm-subscribed", "sfm-unsubscribed", "sfm-restored", "sfm-labelled"))
        if "ap-inventory" in menus:
            frames.update(automation.CARD_STATES)
            required.update(automation.CARD_CHECKS)
        if automation.items(mc):
            frames.update(("ap-glasses", *automation.GLASSES_STATES, *automation.KEYBOARD_STATES))
            required.update(("ap-module-server", "ap-speaker-server", "ap-glasses-saved", "ap-glasses-released"))
            required.update(("ap-glasses-echo", "ap-glasses-return", "ap-computer-echo", "ap-computer-return",
                             "ap-keyboard-live", "ap-keyboard-return", "ap-echo-return"))
    elif scenario == "idnet":
        menus = set(idnet.routes(mc)) | set(idnet.items(mc))
        required.update(name + suffix for name in idnet.items(mc) for suffix in ("-server-lock", "-client-lock"))
        required.add("idnet-tool-linked")
        frames.update(idnet.pages(mc))
        frames.update(idnet.interactions(mc))
        required.update({"idnet-extracted-server", "idnet-crafting-server", "idnet-result-server",
                         "idnet-selected-slots", "idnet-crafting-slots", "idnet-scaley-slots",
                         "idnet-scalex-slots", "idnet-compact-slots", "idnet-clear"})
        required.update({"idnet-created-server", "idnet-last-edit", "idnet-saved-server"})
        required.update({"idnet-valid", "idnet-delivered-server", "idnet-queued", "idnet-cancelled-server"})
        required.update(name + suffix for name in idnet.pages(mc) for suffix in ("-replaced", "-authority"))
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition", "-layout"))
    elif scenario == "evil":
        menus = set(evil.BLOCKS) | set(evil.ITEMS)
        if mc == "1.21.1":
            menus.remove("evil-item-origins_of_darkness")
            frames.update(("evil-item-origins_of_darkness", "evil-chest-gauge"))
            required.update({"evil-reader-native", "evil-reader-return", "evil-gauge-name", "evil-gauge-amount",
                             "evil-chest-material"})
        frames.update(evil.PAGES)
        frames.update(evil.CRAFTING)
        frames.update(evil.INFUSION)
        required.update({"evil-infuse-server", "evil-infuse-glass", "evil-return-server"})
        required.update({"evil-parchment", "evil-contents", "evil-clear", "evil-result-server"})
        required.update(name + "-sockets" for name in evil.BLOCKS if name != "evil-blood_chest")
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition", "-layout"))
        required.update(name + suffix for name in evil.ITEMS if name in menus for suffix in ("-server-lock", "-client-lock"))
    elif scenario == "dynamics":
        menus = set(dynamics.BLOCKS) | set(dynamics.ITEMS)
        if mc == "26.2":
            required.update({"id-observer-initial", "id-observer-unloaded", "id-observer-same-pool", "id-observer-restarted"})
        frames.update(dynamics.ACTIONS)
        frames.update(dynamics.PAGES)
        required.update({"id-parchment", "id-contents"})
        required.update({"id-mechanical_drying_basin-glass", "id-mechanical_squeezer-glass"})
        required.update(label + "-server" for label in dynamics.ACTIONS)
        required.update(name + suffix for name in menus for suffix in ("-menu-type", "-api-definition", "-layout"))
        required.update(name + suffix for name in dynamics.ITEMS for suffix in ("-server-lock", "-client-lock"))
    elif scenario == "modular":
        menus = set(modular.BLOCKS) | set(modular.held(mc))
        frames.update(modular.FRAMES)
        frames.add("mr-tag-bottom")
        required.update(("mr-tag-reachable", "mr-tag-server"))
        if mc != "1.20.1":
            frames.update(("mr-tag-full", "mr-tag-delete", "mr-tag-replaced", "mr-regex-capacity", "mr-mod-capacity-blocked"))
            required.update(("mr-tag-disabled", "mr-tag-full-server", "mr-tag-last-deleted", "mr-tag-replaced-server",
                             "mr-regex-capacity-server", "mr-mod-capacity-server"))
            frames.update(("mr-inspect-overflow", "mr-inspect-scroll", "mr-inspect-six"))
            required.update(("mr-inspect-seven-server", "mr-inspect-six-server"))
        if mc.startswith("26."):
            required.add("mr-tag-overflow")
        frames.update(modular.DIALOGS)
        frames.update(modular.RETURN)
        required.update(label + suffix for label in modular.EDITS
                        for suffix in ("-dragged", "-parent", "-server"))
        required.add("mr-sync-server")
        required.update(label + "-server" for label in modular.HELD_FILTERS)
        required.add("mr-inventory-clear")
        required.update(("mr-nested-caption", "mr-nested-reopen-caption"))
        if mc.startswith("26."):
            frames.add("mr-installed-tag-options")
            for name in ("mr-installed-tag", "mr-installed-bulk"):
                frames.update(name + suffix for suffix in ("", "-added", "-added-owner", "-reopen", "-removed", "-removed-owner"))
                required.update(name + suffix for suffix in ("-caption", "-reopen-caption", "-added-server", "-removed-server"))
        if mc == "26.2":
            frames.add("mr-speed")
            required.update(("mr-speed-rejected", "mr-speed-server"))
        if mc == "1.21.1":
            frames.update(modular.CHEMICAL)
            required.update(name + "-server" for name in modular.CHEMICAL)
        required.update(name + "-server" for name in modular.MOD_STEPS)
        required.update(name + "-menu-type" for name in menus)
        required.update(name + "-layout" for name in menus)
        required.update({"mr-eco-server", "mr-child-replaced", "mr-back-replaced", "mr-installed-server",
                         "mr-nested-replaced", "mr-parent-replaced", "mr-nested-server", "mr-installed-caption",
                         "mr-nested-reopen-replaced", "mr-parent-cleared-replaced", "mr-nested-cleared-server",
                         "mr-toggle-server", "mr-ghost-server", "mr-ghost-conserved", "mr-help-outside"})
        required.update(name + suffix for name in modular.held(mc)
                        for suffix in ("-server-lock", "-client-lock"))
    elif scenario == "bumblezone":
        menus = set(bumblezone.MENUS)
        frames.update(bumblezone.FRAMES)
        frames.update(bumblezone.ESSENCE)
        if loader == "neoforge":
            frames.update(bumblezone.TRAVEL)
            required.add("hive-transition")
        required.update(bumblezone.CHECKS)
        required.update(name + "-menu-type" for name in menus)
    elif scenario == "aether":
        menus = set(aether.BLOCKS) | set(aether.ITEMS)
        frames.update(aether.libraries(mc))
        required.add("nitrogen-ability-owned")
        frames.update(aether.PAGES)
        frames.update(aether.CYCLES)
        frames.update(vessels.native(mc, ("skyroot",)))
        required.update(vessels.checks(mc, ("skyroot",)))
        required.update(name + suffix for name in aether.BLOCKS for suffix in ("-recipe-server", "-cycle-server"))
        frames.update({"cloud-inventory", "cloud-open", "cloud-ring"})
        required.update({"cloud-embedded", "cloud-owned", "cloud-conserved"})
        if loader == "forge":
            required.update({"cloud-private", "cloud-private-retained"})
        else:
            frames.add("cloud-provider")
            required.update({"cloud-provider-shared" if mc == "1.20.1" else "cloud-provider-private", "cloud-return"})
            if mc == "1.21.1":
                required.add("cloud-provider-server")
        if loader == "fabric" and mc == "1.20.1":
            required.add("wearables-renderer")
        required.update(name + "-menu-type" for name in menus)
        required.update({"aether-lore-insert-server", "aether-lore-conserved"})
    elif scenario == "aetherii":
        menus = set(aetherii.BLOCKS)
        frames.update(aether.libraries(mc))
        required.add("nitrogen-ability-owned")
        frames.update(aetherii.CYCLES)
        frames.update(aetherii.FORGE)
        frames.update(aetherii.BOOK)
        required.update({"aetherii-equip-server", "aetherii-return-server", "aetherii-forge-tier-server", "aetherii-forge-lock-server",
                         "aetherii-forge-server", "aetherii-guidebook-server"})
        required.update(name + suffix for name in aetherii.PROCESSING for suffix in ("-recipe-server", "-cycle-server"))
        frames.update({"aetherii-bench-choices", "aetherii-bench-result"})
        required.add("aetherii-bench-crafted")
        frames.update({"aetherii-inventory", "aetherii-forge-name", "aetherii-forge-applied",
                       "crafting-output", "furnace-output"})
        required.update({"aetherii-forge-renamed", "crafting-consumes-four-planks", "furnace-server-result"})
        required.update({"aetherii-guidebook-real-menu", "aetherii-button-drag", "aetherii-guidebook-close"})
        frames.update({"aetherii-block-carry", "aetherii-button-hover", "aetherii-resumed", "aetherii-info", "aetherii-back"})
        frames.update({"aetherii-reopen-inventory", "aetherii-loaded-back"})
        required.update({"aetherii-disabled", "aetherii-no-drop", "aetherii-hovered", "aetherii-info-hovered",
                         "aetherii-return-screen", "aetherii-back-server", "aetherii-loaded-native",
                         "aetherii-loaded-server", "aetherii-stored-server"})
    elif scenario in createfly.PAGES:
        menus = set()
        if scenario == "flycolor" and mc == "1.21.11":
            required.update(("fly-jei-first", "fly-ponder-singleton"))
        if scenario == "flyjei":
            frames.update(("fly-drain", "fly-goggles"))
            required.update(("fly-drain-apply", "fly-drain-server", "fly-goggles-equip", "fly-goggles-leave", "fly-goggles-server"))
        frames.update(createfly.PAGES[scenario])
        for label in createfly.PAGES[scenario]:
            required.update(label + "-" + step for step in ("lookup", "tab", "recipe", "clearance", "back", "server"))
    elif scenario in ("create", "fly"):
        menus = set(createfly.BLOCKS) | set(createfly.ITEMS)
        for label in ("fly-toolbox", "fly-post", "fly-frog"):
            required.update({label + "-present-server", label + "-released-server"})
        required.update({"fly-toolbox-present-lid", "fly-toolbox-released-lid"})
        frames.add("fly-toolbox-open")
        for label in ("fly-post", "fly-frog"):
            required.update(label + "-" + role for role in ("reject", "insert-server", "withdraw-server"))
            frames.add(label + "-insert")
        required.update({"fly-stock-network", "fly-stock-search", "fly-stock-order", "fly-stock-adjust",
                         "fly-stock-submit", "fly-stock-package", "fly-stock-next", "fly-stock-repeat-submit",
                         "fly-stock-repeat-package", "fly-stock-saved"})
        frames.update({"fly-stock-filled", "fly-stock-search", "fly-stock-address", "fly-stock-sent",
                       "fly-stock-repeat-sent"})
        required.update({"fly-request-server", "fly-request-amount", "fly-request-saved", "fly-package-saved",
                         "fly-controller-server", "fly-controller-saved", "fly-attribute-server",
                         "fly-attribute-rule-server", "fly-attribute-clear-server"})
        frames.update({"fly-attribute-filled", "fly-attribute-rule", "fly-attribute-clear", "fly-controller-filled",
                       "fly-package-address", "fly-request-filled", "fly-request-address", "fly-request-policy"})
        required.update({"fly-filter-server", "fly-filter-cleared", "fly-schedule-saved"})
        if mc == "1.21.1":
            required.add("fly-filter-kept-sample")
        frames.update({"fly-schedule-editor", "fly-schedule-named", "fly-schedule-entry", "fly-cannon-settings",
                       "fly-gauge-filled", "fly-blueprint-filled", "fly-frog-address", "fly-post-address"})
        frames.update({"fly-categories-editor", "fly-categories-filled"})
        required.add("fly-categories-saved")
        required.update({"fly-cannon-authority", "fly-gauge-server", "fly-blueprint-server",
                         "fly-frog-saved", "fly-post-saved"})
        required.update({"fly-toolbox-deposit-server", "fly-toolbox-withdraw-server"})
        required.update(label + "-artwork" for label in menus)
        frames.update({"fly-filter-deny", "fly-toolbox-deposit", "fly-toolbox-withdraw"})
        required.update(label + "-" + suffix for label in menus
                        for suffix in ("menu-type", "layout", "publisher"))
        required.update(label + "-" + suffix for label in createfly.ITEMS
                        for suffix in ("client-lock", "server-lock", "released"))
    elif scenario == "coven":
        menus = set()
        frames.update(witchery.MACHINES)
        frames.update(witchery.ACTIVE)
        required.update(("cov-altar-native", "cov-altar-closed", "cov-ash-server"))
        required.update(name + "-" + state for name in witchery.POWERED for state in ("power", "collected"))
        required.update(name + "-" + suffix for name in witchery.MACHINES if name != "cov-altar"
                        for suffix in ("menu-type", "api-definition", "layout", "inventory", "session-closed", "client", "server"))
    elif scenario == "mijei":
        menus = set()
        frames.update(miaddons.JEI_DESKTOP)
        required.update(key + suffix for key in miaddons.JEI_DESKTOP
                        for suffix in ("-menu-type", "-api-definition", "-inventory", "-layout", "-session-closed"))
        frames.update(("mi-lock-drag", "mi-lock-applied", "mi-wire-preview", "mi-wire", "mi-wire-locked"))
        required.update(("mi-lock-cancelled", "mi-lock-server", "mi-lock-click", "mi-wire-target",
                         "mi-wire-empty", "mi-wire-server", "mi-copper-cancelled", "mi-copper-server",
                         "mi-copper-click", "mi-relock-target", "mi-relock-prefilled", "mi-relock-server"))
        frames.update(("mi-copper-drag", "mi-copper-applied", "mi-relock-preview", "mi-relock", "mi-relock-locked"))
    elif scenario == "miaddons":
        menus = set()
        frames.update(miaddons.blocks(mc))
        required.update(miaddons.checks(mc))
        frames.update(miaddons.PIPES)
        frames.update(miaddons.CRAFTING)
        required.update(key + suffix for key in miaddons.CRAFTING for suffix in ("-layout", "-inventory"))
        required.update(miaddons.CONTROL_CHECKS)
        required.update(miaddons.PIPE_CHECKS)
        shapes = miaddons.REACTOR | (miaddons.SHAPE_FRAMES if mc == "1.21.1" else {})
        frames.update(shapes)
        required.update(key + suffix for key in shapes for suffix in ("-layout", "-inventory"))
        required.update(key + suffix for key in set(shapes.values())
                        for suffix in ("-form", "-interrupt", "-repair", "-restore"))
        required.update(miaddons.REACTOR.keys() - {"mi-reactor-formed", "mi-reactor-broken", "mi-reactor-repaired"})
        frames.update(miaddons.WATER)
        required.update(key + suffix for key in miaddons.WATER for suffix in ("-layout", "-inventory"))
        required.update(("mi-tank-expanded", "mi-tank-larger", "mi-tank-smaller", "mi-tank-folded"))
        required.update(("mi-reactor-reset", "mi-reactor-fill", "mi-tank-form", "mi-tank-fill", "mi-tank-restore",
                         "mi-bronze-fill-server", "mi-bronze-drain-server"))
        if mc == "1.21.1":
            required.update(("mi-array-paid", "mi-beacon-charge", "mi-beacon-paid", "mi-multi-rejected", "mi-multi-paid"))
            frames.update(miaddons.COIL)
            required.update(miaddons.COIL)
            required.update(key + suffix for key in miaddons.COIL for suffix in ("-layout", "-inventory"))
            required.update(f"mi-tesla-{action}-{index}" for action in ("color", "restored") for index in range(3))
            frames.update(miaddons.EDITOR_FRAMES)
            required.update(key + "-owner" for key in miaddons.EDITOR_FRAMES)
            required.update(key + suffix for key in miaddons.EDITORS for suffix in ("-initialized", "-server"))
            frames.update(label + "-adjusted" for label in miaddons.HATCHES)
            for name in ("mi-item-input", "mi-fluid-input"):
                frames.add(name + "-configured")
                required.update((name + "-sized", name + "-cleared"))
            required.update(label + suffix for label in miaddons.HATCHES for suffix in ("-priority", "-server"))
    elif scenario in PANELS or scenario == "tidetabs":
        menus = set()
        fixture = milltabs if scenario == "tidetabs" else PANELS[scenario]
        frames.update(fixture.FRAMES)
        if scenario == "kinetic":
            samples, actions = kinetic.catalog(loader != "fabric")
            frames.update(samples)
            required.update(actions)
        if scenario in ("milltabs", "tidetabs", "dragonworks", "dragonpack", "casting", "castingpack", "packlinks"):
            views = (packlinks.views(mc) if scenario == "packlinks"
                     else casting.views(mc) if scenario in ("casting", "castingpack")
                     else dragonworks.views(loader) if scenario in ("dragonworks", "dragonpack")
                     else milltabs.views(mc, loader, scenario))
            frames.update(views)
            required.update(page + suffix for page in views if not page.endswith("-tip")
                            for suffix in ("-recipe", "-clearance", "-server"))
        if scenario in ("worldtabs", "harvesttabs", "glyphtabs"):
            frames.update(fixture.views(mc))
            required.update(fixture.checks(mc))
        if scenario == "overlays" and ((loader == "fabric" and mc != "26.3") or mc == "1.21.1"):
            frames.add("overlays-disabled")
            required.update(("overlays-disabled", "overlays-inactive", "overlays-restored"))
            if mc == "1.21.1":
                required.update(("overlays-hotbar-tint", "overlays-both-saved", "overlays-right-saved"))
                if loader == "neoforge":
                    frames.update(("overlays-barrel-before", "overlays-barrel-after"))
                    required.add("overlays-barrel-tint")
        if scenario == "shell" and mc == "26.1.2":
            frames.update(shell.MODERN)
            required.update(shell.MODERN)
            required.add("shell-name-server")
        if scenario == "configured" and mc == "26.2" and loader == "neoforge":
            frames.add("configured-modlist")
            required.update(("configured-modlist", "configured-modlist-native", "configured-modlist-close"))
        if scenario == "settinglibs":
            frames.update(settinglibs.screens(mc, loader == "fabric"))
            required.update(settinglibs.checks(mc, loader == "fabric"))
        if scenario in ("terrain", "terrainpack"):
            frames.update(terrain.screens(mc, loader == "fabric"))
            required.update(terrain.checks(mc, loader == "fabric"))
        if scenario == "editors":
            frames.update(fixture.screens(mc, loader == "fabric"))
            required.update(fixture.checks(mc, loader == "fabric"))
        if scenario == "moonoptions":
            views = moonoptions.screens(mc, loader == "fabric")
            frames.update(views)
            required.update(views)
            required.update(name + "-native" for name in views)
            required.update(("moon-dummy-return", "moon-dummy-close"))
            if "moon-files" in views:
                required.add("moon-files-return")
            required.add("moon-dummy-files-return")
            if "moon-echo" in views:
                required.update(("moon-echo-return", "moon-echo-close"))
        if scenario == "visualsettings":
            views = visualsettings.screens(mc, loader == "fabric")
            frames.update(views)
            required.update(views)
            required.update(name + "-native" for name in views)
            if "visual-modern" in views:
                required.update(("visual-back", "visual-done"))
            if "visual-weather" in views:
                required.update(("visual-return", "visual-rain-back", "visual-snow-back"))
            if "visual-files" in views:
                required.add("visual-files-return")
        if scenario == "displaymods":
            views = displaymods.screens(mc, loader == "fabric", True)
            frames.update(views)
            required.update(views)
            required.update(name + "-native" for name in views)
            if "display-model" in views:
                required.update(("display-model-search", "display-model-return"))
            if "display-border" in views:
                required.update(("display-cancel", "display-reopen", "display-reset", "display-resize",
                                 "display-cancel-resized", "display-original", "display-edit", "display-escape",
                                 "display-recover", "display-apply", "display-persist", "display-resize-inverse",
                                 "display-cancel-inverse", "display-reopen-inverse", "display-restore", "display-restored"))
        if scenario == "modoptions":
            frames.update(modoptions.PREVIEWS)
            if modoptions.has_tiny_screen(mc, loader == "fabric"):
                frames.add("options-tiny")
                required.update(("options-tiny", "options-tiny-native", "options-tiny-return"))
            else:
                required.add("options-tiny-absent")
            if "options-drops" in modoptions.screens(mc, loader == "fabric"):
                frames.add("options-drops")
                required.update(("options-drops", "options-drops-native", "options-drops-return"))
                if loader == "fabric" and mc.startswith("1."):
                    required.add("options-drops-title")
            else:
                required.add("options-drops-absent")
        if scenario == "journey" and loader == "fabric" and mc in ("1.20.1", "1.21.1"):
            required.update(("journey-distinct", "journey-custom", "journey-custom-cancel"))
        if scenario in ("videopack", "videomods", "oculus", "sodiumonly"):
            required.update(name + "-native" for name in fixture.FRAMES if name != "video-inventory")
        if scenario == "oracle":
            required.update(name + "-native" for name in oracle.FRAMES if name != "oracle-inventory")
        if scenario == "skyedit":
            views = skyedit.screens(mc)
            frames.update(views)
            required.update(views)
            required.update(name + "-native" for name, screen in views.items() if screen and name != "sky-inventory")
            if mc != "1.21.1":
                required.update(("sky-pause", "sky-parent", "sky-back"))
            if mc.startswith("26."):
                required.add("sky-exit")
        if scenario in ("lobby", "accounts", "accountpack"):
            views = lobby.screens(mc, loader, scenario != "lobby")
            frames.update(views)
            required.update(views)
        if scenario in ("carrytools", "carrypack"):
            screens, checks = carrytools.coverage(mc, loader)
            frames.update(screens)
            required.update(checks)
        if scenario == "shrink":
            required.update(name + "-native" for name in shrink.FRAMES)
        if scenario in ("modreports", "reportpack"):
            screens, checks = modreports.coverage(mc, loader)
            frames.update(screens)
            required.update(checks)
        if scenario == "camp" and mc != "26.3":
            frames.update(camp.SLEEP)
            required.update(camp.EXTRA)
        if scenario == "glassbrush":
            screens, checks = glassbrush.coverage(loader == "fabric")
            frames.update(screens)
            required.update(checks)
        if scenario == "statuslayers":
            pages = statuslayers.screens(mc)
            frames.update(pages)
            required.update(pages)
            required.update({"effects-applied", "effects-removed"})
            if "effects-colors" in pages:
                required.update(f"effects-{kind}-{step}" for kind in ("health", "absorption")
                                for step in ("focus", "invalid", "restore", "close"))
        if scenario in ("jeitabs", "jeistuff"):
            pin = "tabs-craft-pin" if scenario == "jeitabs" else "tabs-firework-pin"
            frames.update((pin, pin + "-hover", pin + "-select"))
            required.update((pin, pin + "-hover", pin + "-cancel", pin + "-select"))
        if scenario == "jeitabs":
            views = jeitabs.views(mc, loader)
            frames.update(("tabs-adjust", "tabs-grow", "tabs-craft", "desktop-saved-recipe"))
            required.update(("tabs-craft-recipe", "tabs-craft-clearance", "tabs-craft-server"))
            frames.update(views)
            required.update(key + suffix for key in views for suffix in ("-recipe", "-clearance", "-server"))
            if "tabs-template" in views:
                frames.add("tabs-trimmed")
                required.update(f"tabs-trim-{i}-{action}" for i in range(5) for action in ("next", "back"))
            if "tabs-share" in views:
                frames.update(("tabs-sent", "tabs-received"))
                required.update(("tabs-cancel", "tabs-delivered", "tabs-chat", "tabs-received",
                                 "tabs-chat-return", "tabs-chat-close"))
        if scenario == "libhooks":
            frames.update(libhooks.screens(mc, loader == "fabric"))
            required.update(libhooks.checks(mc, loader == "fabric"))
            if "corgi-inventory" in frames:
                frames.add("corgi-covered")
                required.update(("corgi-covered-click", "corgi-carry", "corgi-conserved"))
        if scenario == "building":
            extra_frames, extra_checks = building.additional(expected)
            frames.update(extra_frames)
            frames.update(building.CONTROLS)
            required.update(extra_checks)
            settings, options = building.settings(mc, expected, True)
            frames.update(settings)
            required.update(options)
            if mc.startswith("26."):
                required.update(("lights-title", "lights-editor-clear"))
            if mc in ("26.2", "26.3"):
                required.update(("lights-extra-tab", "lights-paged", "lights-page-clear", "operator-restore"))
        if scenario == "catalogitems":
            extra_frames, extra_checks = catalogitems.additional(expected)
            frames.update(extra_frames)
            required.update(extra_checks)
            if mc == "1.20.1":
                required.update({"catalog-immediate", "catalog-immediate-pickup", "catalog-immediate-server"})
        if scenario == "spellgear":
            frames.update(spellgear.VIEWS)
            if mc == "1.21.1":
                frames.update(spellgear.BOOK_FRAMES | spellgear.BOOKS.keys())
                required.update(spellgear.BOOK_CHECKS | spellgear.BOOKS.keys())
                required.update(("wardrobe-book-return", "wardrobe-radial-return"))
        if scenario in ("pearls", "pearlpack"):
            frames.update(pearls.VIEWS)
        if scenario in ("harvestgear", "spiritjar", "glyphgear", "technica"):
            views, checks = PANELS[scenario].coverage(mc)
            frames.update(views)
            required.update(checks)
        if scenario == "glassgear":
            frames.update(glassgear.screens(mc))
            required.update(glassgear.screens(mc))
            required.update({"ctm-file"} if mc == "1.20.1" else {"ctm-restored", "ctm-close"})
        if scenario == "utilitarian":
            frames.update(utilitarian.screens(mc))
            required.update(utilitarian.screens(mc))
            required.add("utilitarian-return")
            if mc == "26.1.2":
                required.add("utilitarian-release")
        if scenario == "mobgear":
            frames.update(mobgear.screens(mc, expected))
            required.update(mobgear.checks(mc, expected))
            if "endermanoverhaul" in expected:
                frames.add("ender-ordinary")
        if scenario == "merry":
            views, checks = merry.coverage(mc)
            frames.update(views)
            required.update(checks)
        if scenario == "artifactgear":
            frames.update(artifactgear.VIEWS)
            required.update((*artifactgear.VIEWS, "artifact-server", "artifact-return", "artifact-resume"))
        if scenario == "glasswands":
            controls = glasswands.controls(mc)
            frames.update(controls)
            required.update(controls)
            required.add("wand-clean")
            if mc == "1.20.1":
                required.update({"wand-creative-light-server", "wand-character", "wand-back"})
        if scenario in ("edgelights", "glasswands"):
            if "luminax" in expected:
                extra_frames, extra_checks = catalogitems.transfers(("luminax",))
                frames.update(extra_frames)
                required.update(extra_checks)
            if scenario == "edgelights" and mc == "1.21.1":
                frames.update(edgelights.EDITOR)
                required.update(edgelights.EDITOR | {"edge-server", "edge-clean"})
        if scenario == "essences" and mc in mystical.PROFILES:
            extra_frames, extra_checks = catalogitems.transfers(essences.ADDONS.values())
            frames.update(extra_frames)
            required.update(extra_checks)
        if scenario == "minerals" and mc in minerals.CAMOL:
            extra_frames, extra_checks = catalogitems.transfers(("camol",))
            frames.update(minerals.PADS)
            required.update(minerals.PADS | {"pad-clean"})
            frames.update(extra_frames)
            required.update(extra_checks)
        if scenario in ("itemtabs", "variants"):
            extra_frames, extra_checks = fixture.additional(mc)
            frames.update(extra_frames)
            required.update(extra_checks)
            editor, checks = fixture.controls(mc)
            frames.update(editor)
            required.update(checks)
            if scenario == "variants":
                required.update({"variant-right-alt", "variant-right-release", "variant-empty",
                                 "variant-free-alt", "variant-free-release", "variant-restore"})
            if scenario == "variants" and mc in ("1.20.1", "1.21.1"):
                frames.add("variant-two")
                required.update({"variant-invalid", "variant-invalid-sent", "variant-two", "variant-dismiss",
                                 "variant-retired", "variant-two-server", "variant-done"})
            if scenario == "variants" and mc == "26.1.2":
                required.update({"variant-rebound-equipment", "variant-rebound-separate", "variant-rebound-picker",
                                 "variant-defaults"})
        if scenario == "bindings":
            frames.update(bindings.DESKTOP)
            required.update(bindings.DESKTOP)
            if "mcjtylib" in expected:
                frames.update(bindings.MANUAL)
                required.update(bindings.MANUAL)
            if "rebind_narrator" in expected:
                frames.update(bindings.NARRATOR)
                required.update(bindings.NARRATOR | {"bind-narrator-save", "bind-narrator-restore"})
            if "fancymenu" in expected:
                frames.update(frontmenu.FRAMES)
                required.update(frontmenu.CHECKS - {"front-joined"})
            if "keybindspurger" in expected:
                frames.update(bindings.PURGE)
                required.update(bindings.PURGE)
            if "keybindbundles" in expected:
                frames.update(bindings.BUNDLE)
                required.update(bindings.BUNDLE)
                required.update(("bind-assign", "bind-save", "bind-radial-release", "bind-radial-restored-release"))
                required.update(("bind-bookmark-sprint", "bind-bookmark-release"))
                required.update(("bind-camera-release", "bind-hotbar-authority", "bind-survival", "bind-alt", "bind-alt-release"))
        if scenario == "enchants" and enchants.chest(mc, expected):
            frames.add("ench-chest")
            required.update(("ench-chest-owned", "ench-move", "ench-authority"))
        if scenario == "enchants" and mc == "1.21.11":
            required.add("ench-rendered")
        if scenario == "enchants" and mc == "26.3":
            required.update(("ench-framework-render", "ench-framework-close"))
        if scenario == "enchants" and "libtooltips" in expected:
            frames.update(enchants.LIBRARY)
            required.update(name + "-owned" for name in enchants.LIBRARY)
        if scenario == "enchants" and "bookshelf" in expected:
            frames.update(enchants.COMMAND)
            required.update(("ench-equip", "ench-hand-submit"))
        if scenario == "nutrition":
            extra = set()
            if "solcarrot" in expected:
                extra.update(nutrition.BOOK)
            if "overloadedarmorbar" in expected:
                extra.add("food-armor")
            if "jade" in expected:
                extra.add("food-creative")
                required.update({"tooltips-bound", "creative-tab-search-matches-hit", "food-search-result"})
            frames.update(extra)
            required.update(name + "-owned" for name in extra)
        if scenario == "compasses" and mc.startswith("26."):
            frames.add("compass-character")
            required.add("compass-character-owned")
        if scenario == "compasses" and compasses.village_actions(mc, expected):
            for step in compasses.VILLAGE_ACTIONS:
                frames.add("compass-structure-" + step)
                required.add("compass-structure-" + step + "-owned")
        if scenario == "fuel" and mc == "1.21.1":
            frames.update(fuel.IRON_FRAMES)
            required.update(fuel.IRON_CHECKS)
        if scenario in ("jade", "tooltips"):
            screens = jade.screens(mc, with_bat=scenario == "tooltips")
            if scenario == "tooltips" and mc == "26.3":
                required.add("tooltips-patched-defaults")
            frames.update(screens)
            required.update(jade.HUD_CHECKS)
            if "jade-inventory" in screens:
                required.update(("jade-inventory-open", "jade-inventory-switched-open", "jade-inventory-return"))
            if "jade-pin" in screens:
                required.update(("jade-pin", "jade-unpin"))
        if scenario == "uncraft":
            frames.update(uncraft.states(mc))
            required.update(uncraft.GRID_CHECKS if mc == "1.20.1" else uncraft.BOOK_CHECKS)
            if mc == "1.21.1" and loader == "fabric":
                frames.update(vessels.native(mc, ("canopy",)))
                required.update(vessels.checks(mc, ("canopy",)))
        if scenario == "trashslot" and mc not in ("1.20.1", "1.21.1"):
            frames.add("trashslot-hosted")
            required.add("trashslot-host-hint")
        if scenario == "decor":
            surfaces = decor.routes(mc, loader)
            frames.update(surfaces)
            required.update(label + "-door-" + state for label, (block, _) in surfaces.items()
                            if block.startswith("storagedelight:") for state in ("open", "closed"))
            required.update(label + "-" + action for label in surfaces for action in (
                "route", "captured-session", "window-size-positive", "pickup-balance", "return-balance", "session-closed"))
            if "furniture-oven" in surfaces:
                frames.add("decor-cooked")
                required.add("decor-cooked-server")
        if scenario == "workbenches":
            if mc == "1.21.1":
                required.update(("saw-rapid-output", "saw-paid-hotbar", "saw-shift-output", "saw-output-conserved",
                                 "saw-partial-0-conserved", "saw-partial-1-conserved", "saw-collect-kept-preview"))
            surfaces = workbenches.routes(mc, loader)
            frames.add("host-sawmill-scroll")
            required.update({"saw-down-input", "saw-up-input"})
            if mc == "26.1.2":
                frames.add("host-sawmill-filter")
                required.add("saw-filter-kept-input")
            frames.update(surfaces)
            required.update(label + "-" + check for label in surfaces for check in (
                "captured-session", "window-size-positive", "session-closed"))
            if workbenches.MASON in surfaces:
                required.update(label + "-bench" for label in surfaces if label.startswith("bench-"))
                frames.update("mason-" + name for name in ("picker", "variants", "scrolled", "chosen", "crafted"))
                frames.update(("mason-none", "mason-bottom", "mason-all"))
                required.update(("mason-owned", "mason-paid-server", "mason-mode", "mason-no-focus",
                                 "mason-focus-return", "mason-last-hit", "mason-invalidated", "mason-all-server",
                                 "mason-source-closed"))
        if scenario == "pantry":
            surfaces = pantry.routes(mc, loader)
            pantry.shared_evidence(surfaces, frames, required)
            frames.update(surfaces)
            notice = "host-supp-notice_board"
            actions = set(surfaces) - {"host-rice", notice}
            if notice in surfaces:
                frames.add(notice + "-product")
                required.update((notice + "-placed-server", notice + "-claimed-server"))
            if "host-cabinet" in surfaces:
                frames.add("cabinet-tooltip")
                required.update({"cabinet-open", "cabinet-description", "cabinet-closed"})
            if "host-supp-safe" in surfaces:
                frames.update(("red-merchant", "red-merchant-pay", "cannon-power"))
                frames.update(pantry.EDITORS)
                required.update(label + suffix for label in pantry.EDITORS for suffix in ("-native", "-saved"))
                required.update(("cannon-saved", "host-supp-trapped_present-kept-inventory",
                                 "host-supp-trapped_present-packed-server"))
                if mc == "26.1.2":
                    required.add("supp-slot-icons")
                required.update("red-merchant-" + key for key in (
                    "bridge", "label", "down", "up", "next", "row", "cost", "take", "store", "close", "server"))
            frames.update(label + "-action" for label in actions)
            required.update(label + "-" + step for label in actions for step in ("placed-server", "conserved-server"))
            if "host-rice" in surfaces:
                required.add("pot-bowl-layer")
                if mc not in ("1.20.1", "1.21.1"):
                    frames.update({"soup-book-open", "soup-book-ghost"})
                    required.update({"soup-book-query", "soup-book-select", "soup-book-empty", "soup-book-close"})
                frames.update(pantry.CANVAS)
                frames.update({"host-effects-hud", "host-effects-inventory"})
                required.update({"host-effects-equipped", "host-effects-cleared"})
                required.update(sign + suffix for sign in pantry.CANVAS for suffix in ("-native", "-saved"))
            frames.update(label + "-player" for label in surfaces)
            required.update(label + "-" + check for label in surfaces for check in (
                "menu-type", "inventory", "targets", "captured-session", "window-size-positive", "session-closed"))
        if scenario == "hosted":
            surfaces = hosted.routes(mc, loader)
            for name in surfaces:
                if products := hosted.product_frames(name):
                    frames.update(products)
                    required.add(name + "-claimed-server")
            frames.update(surfaces)
            frames.update(label + "-player" for label in surfaces)
            transfers = set(surfaces) - {"host-solder", "host-collect"}
            frames.update(label + "-action" for label in transfers)
            required.update(label + "-placed-server" for label in transfers)
            required.update(label + "-conserved-server" for label in transfers - {"host-loader"})
            for label in transfers & {"host-filter", "host-multi", "host-loader", "host-mill"}:
                frames.add(label + "-shift")
                required.update((label + "-roles", label + "-shift-server"))
                if label in ("host-filter", "host-multi"):
                    required.add(label + "-reserved-server")
            if "host-cold" in surfaces:
                required.add("host-cold-description")
            if "host-cheese" in surfaces:
                frames.update(hosted.GUIDE_FRAMES)
                required.update(name + "-reader" for name in hosted.GUIDE_FRAMES)
                required.update({"host-guide-revisit-reader", "host-guide-unmark-reader", "host-guide-retained"})
            if "host-infuser" in surfaces or mc == "1.20.1" and loader == "forge":
                frames.update({"host-effects-hud", "host-effects-inventory"})
                required.update({"host-effects-equipped", "host-effects-cleared"})
            if "host-infuser" in surfaces:
                frames.update(hosted.infuser_frames(mc))
                required.update({"infuser-book-open", "infuser-book-query", "infuser-book-empty", "infuser-book-close",
                                 "infuser-catalyst-layer", "host-totem-claimed-server"})
            if "host-solder" in surfaces:
                frames.update({"solder-result", "solder-scrolled", "solder-unpaid", "solder-bulk"})
                required.update({"solder-reserve-server", "solder-refused-server", "solder-bulk-server"})
                required.update({"solder-wheel", "solder-top"})
                if mc in ("1.21.11", "26.1.2"):
                    frames.add("solder-empty")
                    required.update({"solder-search", "solder-clear"})
                required.update({"solder-preview-server", "solder-cost-server", "solder-return"})
            required.update(label + "-" + action for label in surfaces for action in (
                "menu-type", "inventory", "targets", "captured-session", "window-size-positive", "session-closed"))
        if scenario == "galore":
            frames.update(galore.routes(mc))
            required.update(label + "-route" for label in galore.routes(mc))
        if scenario == "tempad" and mc == "1.21.1":
            frames.update(tempad.ROUTES)
            frames.update({"tp-lock", "tp-wallet-loaded"} | tempad.STATION | tempad.CARD | tempad.COLORS)
            required.update(f"{name}-standalone" for name in tempad.STATION | tempad.CARD | tempad.COLORS)
            required.update({"tp-lock-server", "tp-wallet-restored", "tp-wallet-server-restored"})
            required.update({"tp-metronome-menu-type", "tp-metronome-layout", "tp-wallet-layout",
                             "tp-wallet-client-lock", "tp-wallet-server-lock", "tp-wallet-released"})
        if scenario == "stellarcraft":
            variants = set(stellarcraft.vehicles(mc)) - stellarcraft.FRAMES
            frames.update(variants)
            required.update(stellarcraft.checks(variants))
        if scenario == "stellaris":
            frames.update(stellaris.routes(mc))
            frames.update(stellaris.tabs(mc))
            frames.update(stellaris.tablet(mc))
            frames.update(stellaris.production(mc))
            required.update(label + "-server" for label in stellaris.production(mc) if label.endswith("-output"))
            if mc == "26.1.2":
                required.update(("st-wiki-owner", "st-planets-owner", "st-stats-owner", "st-reader-owner", "st-reader-server",
                                 "st-return-server", "st-research-blocked", "st-research-overlap-server", "st-research-ready",
                                 "st-research-recovered-server"))
            else:
                required.update(label + "-owner" for label in stellaris.tablet(mc))
            required.update(label + "-route" for label in stellaris.routes(mc) | stellaris.tabs(mc))
            required.update(label + "-server" for label in stellaris.tabs(mc))
        if scenario == "disposal" and loader == "neoforge" and mc in ("1.21.1", "26.1.2"):
            for label in ("bin-jei-item", "bin-jei-lava"):
                required.update(label + "-" + phase for phase in ("cancelled", "server", "click", "clear"))
                frames.update((label + "-drag", label + "-applied"))
        if scenario == "witchtrades":
            traders = {"deal-villager", *witchtrades.routes(mc)}
            frames.update(traders)
            required.update(label + suffix for label in ("deal-villager", "deal-hobgoblin")
                            for suffix in ("-heading", "-controller"))
            required.update(label + suffix for label in traders
                            for suffix in ("-route", "-server", "-return"))
        if scenario == "compactrooms":
            frames.update(compactrooms.screens(mc))
            if mc == "1.21.1":
                required.update(("room-isolated-route", "room-isolated-standalone", "room-isolated-close",
                                 "room-upgrades-route", "room-upgrades-released", "room-upgrades-server", "room-invalid",
                                 "room-back", "room-reopen-released", "room-persisted", "room-uninstall", "room-return-server"))
                required.update({"room-travel-route", "room-disconnected", "room-backup-prompt", "room-reconnected", "room-restored-released",
                                 "room-instance-retained", "room-distance-closed", "room-returned", "room-source-closed"})
                frames.update({"room-back", "room-saved"})
            else:
                required.add("room-guide-close")
        if scenario == "enderlinks":
            frames.update(enderlinks.routes(mc))
            required.update(label + suffix for label in enderlinks.routes(mc) if label not in ("link-code", "link-set")
                            for suffix in ("-route", "-server", "-size", "-clear", "-close"))
            if mc.startswith("1."):
                required.update(("link-pouch-caption", "link-owned-caption", "link-chest-caption", "link-retuned-caption",
                                 "link-chest-retune", "link-chest-stable"))
                if mc == "1.20.1":
                    required.update(label + "-identity" for label in ("link-chest", "link-retuned", "link-pouch", "link-owned"))
        if scenario == "epitaphs" and mc == "26.1.2":
            frames.add("ep-preview")
            required.add("ep-preview-native")
        if scenario == "framing":
            blocks = framing.blocks(mc)
            frames.update(blocks)
            required.update(framing.checks(blocks))
        if scenario in ("apotheosis", "apothlatest"):
            for name in apotheosis.routes(mc):
                frames.update((name, name + "-loaded"))
                frames.update(apotheosis.transaction_frames(name))
                if name.endswith("library"):
                    required.update(name + "-" + suffix for suffix in ("level-1-server", "level-2-server", "book-server"))
                if name in ("apoth-vanilla", "apoth-table", "apoth-raven"):
                    required.update((name + "-unpaid", name + "-paid-server"))
                required.update(name + "-" + suffix for suffix in ("menu-type", "api-definition", "captured-session",
                                                                    "session-closed", "native-layout", "restored"))
                if name in ("apoth-salvaging_table", "apoth-raven"):
                    frames.add(name + "-operated")
                    required.add(name + "-applied")
                if name == "apoth-gem_case":
                    frames.add(name + "-selected")
                    required.update((name + "-unselected", name + "-same-gem"))
                if name == "apoth-vanilla":
                    frames.add(name + "-info")
                    required.add(name + "-returned")
                    if mc == "1.21.1":
                        required.update(name + i for i in ("-native-info", "-move-info", "-info-offer"))
        if scenario == "niard":
            menus.update(niard.BLOCKS)
        if scenario in ("xycraft", "xyexperimental"):
            if scenario == "xyexperimental":
                for label in xyexperimental.devices(mc):
                    frames.add(label + "-loaded")
                    required.update(label + "-" + action for action in ("machine-slots", "reject", "return-server",
                                                                          "loaded-server", "shift-server"))
            if scenario == "xyexperimental" and mc == "1.21.1":
                required.update(label + "-preview" for label in xyexperimental.PREVIEWS)
                frames.update(xyexperimental.PREVIEWS)
            gated = xycraft.experimental(mc) if scenario == "xycraft" else set()
            required.update(label + "-disabled" for label in gated)
            if scenario == "xycraft" and mc == "1.21.1":
                frames.update(("xy-search-fabricator", "creative-tab-search", "xy-search-type",
                               "xy-search-transfer", "xy-search-return"))
                required.update(("xy-search-manual", "xy-search-blur", "xy-search-server", "xy-search-refocus",
                                 "creative-tab-search-matches-hit", "xy-search-fabricator-menu-type",
                                 "xy-search-fabricator-api-definition", "xy-search-fabricator-captured-session",
                                 "xy-search-fabricator-session-closed"))
            if scenario == "xycraft" and mc == "26.1.2":
                required.add("xy-build-tool-disabled")
            for label in fixture.blocks(mc).keys() - gated:
                frames.add(label)
                required.update(label + "-" + phase for phase in (
                    "menu-type", "api-definition", "captured-session", "session-closed"))
        if scenario == "flow" and mc in flow.PROFILES:
            frames.update({"pipe-md-jei-drag", "pipe-md-jei-applied"})
            if mc.startswith("26."):
                frames.add("pipe-md-fluid-upgrades")
                required.add("pipe-md-fluid-returned")
            required.update({"pipe-md-jei-cancelled", "pipe-md-jei-server", "pipe-md-jei-click"})
        elif scenario == "flow":
            frames.add("pipe-md-refilled")
        if scenario == "pipez" and mc in pipez.JEI:
            frames.update(pipez.JEI_FRAMES | {"pipe-jei-drag"})
            required.update({"pipe-jei-editor-replaced", "pipe-jei-cancelled", "pipe-jei-server",
                             "pipe-jei-click", "pipe-jei-saved-replaced", "pipe-jei-submitted"})
        if scenario == "meter":
            for name in meter.blocks(mc):
                frames.add(name)
                required.update(name + "-" + suffix for suffix in ("menu-type", "captured-session", "session-closed"))
            if mc == "1.20.1":
                frames.add("meter-interval")
                required.update({"meter-connect", "meter-supply", "meter-25-fe"})
                required.update("meter-" + control + "-server" for control in
                                ("long", "short", "interval", "exact", "left", "right", "bottom",
                                 "back-off", "bottom-off", "right-off", "disarm"))
            else:
                required.update({"meter-monitor-formed", "meter-consume-server", "meter-left-server", "meter-right-server",
                                 "meter-bottom-server", "meter-625-fe", "meter-return", "meter-reset-server"})
                required.update("meter-" + control + "-server" for control in
                                ("pause", "resume", "analog", "log", "invert", "normal", "linear", "threshold",
                                 "control", "off", "smoothed", "instant", "limit", "unlimited"))
                frames.update(meter.TABS | {"meter-guide"})
        if scenario == "lantern":
            frames.update(lantern.world(mc))
            required.update(lantern.world(mc))
            if mc == "1.21.1":
                frames.update(lantern.LANTERN | lantern.SETTINGS.keys())
                required.update(lantern.CONTROLS | lantern.SETTINGS.keys())
                required.update(f"torch-{name}-done" for name in lantern.LIGHTS)
            else:
                required.update(f"torch-{name}-stand" for name in lantern.LIGHTS)
        if scenario == "pylons":
            frames.update(pylons.states(mc))
            for name in pylons.blocks(mc):
                frames.add(name)
                required.update(name + "-" + suffix for suffix in ("menu-type", "captured-session", "session-closed",
                                                                   "tray", "disable", "authority", "enable",
                                                                   "visitor-denied", "range-control", "work-restored", "owner"))
                if name != "pylon-harvester":
                    required.add(name + "-replaced-closed")
                if name != "pylon-infusion":
                    required.add(name + "-range")
        if scenario in ("reborn", "teamchisel"):
            frames.add("carving-resume-loaded")
            required.update({"carving-resume-restored", "carving-resume-server-restored"})
        if scenario == "reborn":
            required.add("carving-variant-count")
        if scenario == "teamchisel":
            frames.update(carving.AUTO)
            frames.add("carving-bulk")
            frames.add("carving-offhand")
            required.update({"carving-offhand-client", "carving-offhand-server", "carving-offhand-released"})
            required.update({"carving-bulk-different", "carving-bulk-locked", "carving-bulk-refused", "carving-bulk-server"})
            frames.update({"carving-preview", "carving-scroll", "carving-filter"})
            required.update({"carving-mode", "carving-zoom", "carving-rotation", "carving-scroll-server",
                             "carving-filter-server", "carving-clear-server"})
            required.update(f"carving-{control}-{step}" for control in ("rotate", "scroll")
                            for step in ("secondary", "pressed", "released"))
            frames.update({"carving-picker", "carving-template", "carving-narrow-search", "carving-resize-open"})
            required.update({"carving-picker-visible", "carving-secondary-ignored", "carving-template-server", "carving-narrow-visible",
                             "carving-narrow-search", "carving-resize-open", "carving-resize-balance"})
            required.update({"carving-auto-captured-session", "carving-auto-menu-type", "carving-auto-session-closed"})
        if scenario == "darkmode":
            if loader != "fabric":
                required.update(("darkmode-search-focused", "darkmode-search-suspended", "darkmode-search-resumed"))
                for theme in ("dark", "light"):
                    label = "darkmode-empty-" + theme
                    for state in (label, label + "-query", label + "-selected"):
                        frames.add(state)
                        required.add(state + "-search-contrast")
                    required.update(label + "-" + role for role in ("favorites", "contrast", "clear", "close", "pin", "bookmark", "recent"))
            if mc == "1.20.1":
                required.add("darkmode-always-visible")
            else:
                required.update(("darkmode-hidden", "darkmode-shown"))
        if scenario == "wearables":
            for provider in {"accessories", "curios"}.intersection(expected):
                label = "wearables-persistent-" + provider
                frames.add(label)
                required.update({label + "-retained", label + "-same-session", label + "-dock-clear"})
            if loader == "fabric" and mc == "1.20.1":
                required.add("wearables-renderer")
            if "curios" in expected:
                frames.update(wearables.CURIO_FRAMES)
                required.update(wearables.CURIO_CHECKS)
            if "accessories" in expected:
                frames.update(wearables.ACCESSORY_FRAMES)
                required.update(wearables.ACCESSORY_CHECKS)
                if "curios" in expected:
                    frames.update(wearables.PAIRED)
                    required.update({"wearables-position-moved", "wearables-position-kept"})
                    required.update(label + "-single" for label in wearables.PAIRED)
        if scenario == "vessels":
            woods = vessels.WOODS[mc, loader]
            frames.update(vessels.native(mc, woods))
            required.update(vessels.checks(mc, woods, loader))
            vessel_tabs, vessel_controls = vessels.catalog(mc, loader)
            frames.update(vessel_tabs)
            required.update(vessel_controls)
        if scenario == "inherited":
            if "everythingcopper" in expected:
                frames.add("copper-jei")
                required.update({"copper-clearance", "copper-recipe", "copper-server"})
            for name in inherited.blocks(mc, loader):
                frames.update((name, name + "-ready"))
                required.update(name + "-" + suffix for suffix in (
                    "captured-session", "menu-type", "slot-count", "inventory", "provider", "server", "session-closed"))
        if scenario == "stations":
            frames.update(stations.TRANSFER_FRAMES)
            if "craftingtweaks" in expected:
                frames.update(stations.TWEAK_FRAMES)
                required.update(name + "-server" for name in stations.TWEAK_FRAMES)
        if scenario == "modonomicon" and loader == "forge":
            frames.update(modonomicon.MATERIAL_FRAMES)
            required.update(modonomicon.MATERIAL_CHECKS)
        if scenario == "derivatives" or (scenario == "modonomicon" and loader == "forge"):
            names = ("sulfur",) if scenario == "modonomicon" else ("derivative-sulfur", "derivative-niter")
            for name in names:
                for modifier in ("shift", "control"):
                    frame = name + "-" + modifier
                    frames.add(frame)
                    required.update((frame + "-visible", frame + "-released"))
        if scenario in ("occultism", "occnet", "satchels", "sticks", "modonomicon"):
            captures, checks = fixture.coverage(mc)
            frames.update(captures)
            required.update(checks)
        if scenario == "sticks":
            if loader != "fabric":
                frames.update(sticks.WORN)
                required.update(sticks.WORN_CHECKS)
            if mc != "1.20.1":
                required.add("stick-swapped-spill")
            frames.update(sticks.ANVIL)
            required.update(label + "-server" for label in sticks.ANVIL)
            pairs = {"stick-hand-pair"}
            if loader != "fabric":
                pairs.add("stick-gear-pair")
            frames.update(pairs)
            required.update(label + suffix for label in pairs for suffix in ("-server", "-released"))
        if scenario == "spirits":
            screens = spirits.guides(mc)
            frames.update(screens)
            required.update(label + "-" + action for label in screens for action in ("native", "return"))
        if scenario == "furnaces":
            extra = {"if-factory-emptied", "if-factory-sorted" if mc == "1.20.1" else "if-factory-stacked"}
            if mc.startswith("1."):
                extra.update(furnaces.LEGACY)
            frames.update(extra)
            required.update(label + "-server" for label in extra)
            required.update({"if-factory-controls", "if-factory-hidden", "if-generator-hidden"})
        if mc == "1.21.1" and scenario in ("chisel", "workbenches", "framing"):
            required.update(("nested-jei-bookmark", "nested-jei-native-screen", "nested-jei-hosted-isolated"))
        if scenario == "corelib" and loader == "fabric" and mc in ("1.21.1", "26.3"):
            frames.update(chisel.FRAMES)
            required.update(chisel.CHECKS)
        if scenario == "corelib" and loader == "forge":
            pictures, checks = corelib.addon_evidence("pack-chipped")
            frames.update(pictures)
            required.update(checks)
        if scenario in ("corelib", "magnets", "coils"):
            for panel in (("magnet-basic",) if scenario == "coils" else ("magnet-held", "magnet-advanced")):
                required.update(panel + "-scale-" + scale + "-visible" for scale in ("2", "3"))
        if scenario == "fts" and mc == "1.20.1":
            required.add("fts-fresh-draft")
        if scenario == "disenchant":
            if mc.startswith("1."):
                frames.add("det-auto")
                required.update({"det-auto-route", "det-auto-captured-session", "det-auto-session-closed"})
            else:
                frames.update({"det-mode-AUTO", "det-mode-MANUAL"})
                required.update({"det-mode-AUTO-server", "det-mode-MANUAL-server", "det-pending-protected"})
        if scenario == "amendments" and mc != "1.20.1":
            required.update(("amendments-protected", "amendments-released"))
            if mc == "26.1.2":
                required.update(("amendments-bundle-released", "amendments-fresh-native", "amendments-fresh-signed"))
            if loader == "neoforge":
                required.add("amendments-pair-released")
        if scenario == "draconic":
            frames.add("de-generator-charged")
            required.update(("de-generator-synced", "de-generator-pixels", "de-generator-charged-pixels"))
            for name in ("de-generator", "de-energy_transfuser", "de-disenchanter", "de-crafting_core"):
                required.update(name + "-" + phase for phase in ("layout", "captured-session", "session-closed"))
                if name in ("de-generator", "de-energy_transfuser"):
                    required.update((name + "-preserved", name + "-conserved"))
            controls = {"de-mode-click", "de-mode-reverse", "de-redstone-click",
                        "de-north-click", "de-north-reverse", "de-balancedMode-click"}
            for name in ("de-flux_gate", "de-fluid_gate"):
                required.update(name + "-" + phase for phase in ("layout", "captured-session", "session-closed"))
                controls.update((name + "-minFlow", name + "-maxFlow"))
            for name in ("de-grinder", "de-entity_detector", "de-entity_detector_advanced"):
                required.update(name + "-" + phase for phase in ("layout", "captured-session", "session-closed", "restored"))
                frames.add(name + "-expanded")
                controls.add(name + "-match")
                if name == "de-grinder":
                    controls.update(name + "-" + key for key in ("area", "items", "xp"))
                    required.update(("de-grinder-blocked", "de-grinder-weapon"))
                else:
                    controls.update((name + "-range", name + "-signal"))
                    required.add(name + "-blocked")
            required.update(label + "-authority" for label in draconic.GEAR)
            required.update(("de-toolConfig-selector", "de-hud-return", "de-chest-placed"))
            frames.update(("de-toolConfig-select", "de-toolConfig-pick", "de-modules-install", "de-modules-shovel",
                           "de-modules-pick", "de-hud-editor", "de-dislocator-fuel", "de-dislocator-blink"))
            required.add("de-sky-server")
            frames.update(("de-sky-time", "de-sky-panel", "de-sky-mode", "de-sky-weather"))
            required.update("de-reactor_stabilizer-" + phase for phase in ("layout", "captured-session", "session-closed"))
            required.update(("de-reactor-virtual", "de-reactor-recovered", "de-reactor-locked",
                             "de-reactor-only-owner", "de-reactor-restored"))
            controls.update(("de-reactor-charge", "de-reactor-safety", "de-reactor-mode"))
            frames.update(("de-reactor-one", "de-reactor-fueled", "de-reactor-panel"))
            required.update("de-draconium_chest-" + phase for phase in ("layout", "captured-session", "session-closed"))
            required.update(("de-chest-store", "de-chest-shift", "de-chest-no-partial", "de-chest-result",
                             "de-chest-jei", "de-chest-conserved"))
            if mc == "1.21.1":
                required.add("de-hidden-result")
            frames.update(("de-chest-palette", "de-chest-feed", "de-chest-craft", "de-chest-full", "de-chest-recipe"))
            controls.update(("de-chest-rs", "de-chest-mode", "de-chest-colour"))
            required.update("de-energy_core-" + phase for phase in ("layout", "captured-session", "session-closed"))
            required.update(("de-palette", "de-palette-restored"))
            frames.add("de-palette")
            controls.update("de-" + key for key in ("tier-up", "guide", "guide-off", "tier-down", "legacy",
                                                    "legacy-off", "colours", "frame", "inner", "effect"))
            required.update(("de-jei-tabs", "de-fusion-tab", "de-jei-target", "de-rollback", "de-conserved", "de-crafting-server"))
            required.update(("de-fusion-power", "de-fusion-full", "de-fusion-consumed"))
            frames.update(("de-anvil-tab", "de-weapon", "de-jei", *draconic.FUSION))
            frames.update(controls | {"de-fueled", "de-choose", "de-extracted", "de-redstone-tip"})
            required.update(name + "-server" for name in controls)
            required.add("de-disenchanter-consumed")
        if scenario == "fa":
            frames.add("fa-enhancer")
            required.update(("fa-forge-locked-3", "fa-tier-open-menu", "fa-tier-unlocked",
                             "fa-enhancer-server", "fa-enhancer-returned"))
            for label in fa.blocks(mc):
                if label in ("fa-research", "fa-wand"):
                    required.add(label + "-disabled")
                    continue
                frames.add(label)
                required.update(label + "-" + suffix for suffix in ("menu-type", "layout", "captured-session", "session-closed"))
                frames.add(label + "-loaded")
                required.update((label + "-stored", label + "-recovered"))
            if mc != "1.20.1":
                frames.add("fa-materials")
                required.add("fa-synced")
            if mc.startswith("26."):
                frames.update(("fa-select", "fa-depleted", "fa-bottom", "fa-alloy", "fa-reopened", "fa-tip"))
                required.update(("fa-select-server", "fa-deselect-server", "fa-depleted-server", "fa-alloy-server", "fa-alloy-restored",
                                 "fa-browser-open-menu", "fa-alloy-open-menu", "fa-alloy-drag", "fa-released", "fa-alloy-tip", "fa-drag-server"))
            if mc == "26.1.2":
                frames.update(("fa-folded", "fa-unfolded"))
                required.update(("fa-fold-layout", "fa-fold-selection", "fa-unfold-layout", "fa-unfold-server"))
        if scenario == "hamlets":
            pictures, checks = hamlets.extra(mc, loader == "fabric")
            frames.update(pictures)
            required.update(checks)
        if scenario == "living" and "caelus" in expected:
            frames.update(living.GEAR_FRAMES)
            required.update(living.GEAR_CHECKS)
        if scenario == "elevators" and "dyenamics" in expected:
            frames.update(elevators.AMBER_FRAMES)
            required.update(elevators.AMBER_CHECKS)
        if scenario == "yungs" and loader == "fabric":
            frames.update(yungs.settings(mc))
            required.update(name + "-return" for name in yungs.settings(mc))
        if scenario == "villagesprod" or (scenario == "villages" and mc == "1.21.11" and loader == "neoforge"):
            required.add("village-production")
        if scenario in ("villages", "villagesdata", "villagesprod"):
            for name in villages.sites(mc, loader == "fabric"):
                frames.add(name)
                required.update(name + "-" + step for step in ("place", "open", "pick", "close", "server"))
                if name != "beach-cache":
                    required.add(name + "-return")
            if mc in villages.TRIALS:
                frames.update(("trial-diary", "trial-diary-next"))
                required.update(("trial-diary-next", "trial-diary-saved"))
        if scenario == "discoveries":
            for name, block in discoveries.sites(mc).items():
                frames.add(name)
                steps = ("take",) if block == "lectern" else ("pick", "return", "close")
                required.update(name + "-" + step for step in ("place", "open", *steps, "server"))
        required.update(fixture.CHECKS)
        if scenario == "reactors" and mc == "1.21.1":
            required.update(("er-decoder-identity", "er-decoder-released"))
        if scenario in ("rftools", "rfstorage") and loader != "fabric" and mc in rftools.GRID_JEI:
            for grid in rftools.GRIDS:
                frames.update((grid + "-jei", grid + "-jei-preview", grid + "-jei-cleared"))
                required.update(grid + "-jei-" + check for check in ("target", "server", "clear-server", "stale"))
        elif scenario in ("rftools", "rfstorage"):
            frames.update(rftools.MANUAL_GRID)
            required.update(name + "-server" for name in rftools.MANUAL_GRID)
        if scenario == "lootr" and mc == "1.21.1":
            required.add("loot-book-components")
        if scenario == "mahou" and mc == "1.20.1":
            required.update(("mahou-copy-server", "mahou-copy-client"))
        if scenario == "refurbished":
            if loader == "fabric":
                required.update(name + "-fabric-screen" for name in appliances.BOOKS)
            else:
                frames.update(appliances.BOOK_FRAMES)
                required.update(appliances.BOOK_CHECKS)
        if scenario == "advancements":
            if loader == "neoforge":
                frames.update(("advancements-joined", "advancements-no-tab"))
                required.update(("advancements-joined-fit", "advancements-joined-moved", "advancements-hide-gap",
                                 "advancements-show-gap", "advancements-joined-close", "advancements-joined-reopen"))
            if mc == "1.20.1" and loader == "fabric":
                required.add("advancements-native-missing")
            else:
                required.update(("advancements-native-button", "advancements-native-hover"))
        if scenario == "categories" and mc == "1.21.1":
            frames.update(categories.STAR_FRAMES)
            frames.add("categories-section-shift")
            required.update(categories.STAR_CHECKS)
        if scenario == "relics" and expected["relics"] == "0.12.14":
            frames.update(relics.SATCHEL_FRAMES)
            frames.add("relics-astral")
            required.update(relics.SATCHEL_CHECKS)
            required.update(("relics-chest-one", "relics-chest-stack", "relics-chest-deposited"))
        if scenario == "essentials":
            required.update(essentials.extra_checks(mc, loader))
        if scenario == "extcraft":
            frames.update("ec-" + name + "-rotate" for name in extcraft.TABLES)
        if scenario == "tweaks":
            frames.update(craftingtweaks.DESKTOP_FRAMES)
            if "ae2" in expected:
                frames.update(craftingtweaks.TERMINALS)
                frames.update(craftingtweaks.TERMINAL_CONTROLS)
                required.update(label + mode + "-" + check for label in craftingtweaks.TERMINALS
                                for mode in ("", "-enabled") for check in ("full-title", "native-heading", "title-clearance"))
                required.update(label + "-enabled-" + action for label in craftingtweaks.TERMINALS
                                for action in ("grid", "title", "moved", "closed"))
                required.update(label + "-" + check for label in craftingtweaks.TERMINAL_CONTROLS
                                if not label.endswith("-enabled") for check in ("hit", "server"))
                required.update(("table-ae-enable", "table-ae-restore", "table-ae-wireless-enabled-conserved",
                                 "table-ae-wireless-enabled-reopen-server",
                                 "table-ae-wireless-enabled-disabled-server",
                                 "table-ae-wireless-enabled-locked-server", "table-ae-wireless-enabled-transfer-server"))
                required.update(label + "-" + action for label in craftingtweaks.TERMINALS
                                for action in ("grid", "default", "title", "moved", "closed", "player-split-server", "player-server"))
                required.update("table-ae-wireless-" + action for action in
                                ("player-drive", "network-split-server", "network-server", "network-drive"))
            if mc == "1.20.1":
                required.add("table-refill-reopened-server")
        if scenario == "magica":
            if mc == "1.20.1":
                frames.add("magica-lit")
                required.update(("magica-reject", "magica-fuel-server"))
            for label in magica.items(mc):
                frames.update((label, label + "-loaded"))
                required.update(label + "-" + phase for phase in magica.ITEM_PHASES)
            for label in magica.blocks(mc):
                frames.add(label)
                required.update(label + "-" + phase for phase in
                                ("captured-session", "menu-type", "window-size-positive", "session-closed"))
        if scenario == "ars" and mc == "1.20.1":
            required.update(("ars-four-down", "ars-four-up"))
        if scenario == "ars" and mc == "1.21.1":
            frames.update(("ars-altar", "ars-altar-stored"))
            required.update(("ars-altar-saved-server", "ars-altar-returned-server"))
            required.update("ars-altar-" + phase for phase in
                            ("captured-session", "menu-type", "window-size-positive", "session-closed"))
        if scenario == "artifice":
            frames.update({"artifice-chest", "artifice-stored"})
        if scenario == "artifice" and mc.startswith("26."):
            required.update(("artifice-vanilla-wheel-server", "artifice-vanilla-wheel-restored"))
        if scenario == "refoxed" and mc == "1.21.1":
            frames.update({"refoxed-settings", "refoxed-player-siu-buttons", "refoxed-storage-siu-buttons"})
            required.update({"refoxed-siu-synced", "refoxed-alternating-synced",
                             "refoxed-siu-again-synced", "refoxed-shared-catalog", "refoxed-opt-in",
                             "refoxed-setting-visible", "refoxed-setting-saved", "refoxed-player-hidden",
                             "refoxed-player-buttons-restored", "refoxed-storage-hidden", "refoxed-storage-buttons-restored"})
        if scenario == "refoxed" and mc != "1.21.1":
            frames.update(menu + "-result" for menu in refoxed.OVERRIDE_MENUS)
            required.update(refoxed.OVERRIDE_CHECKS)
        if scenario == "refoxed" and mc != "1.20.1":
            frames.add("refoxed-quick-stacked")
            frames.update(grid + "-ready" for grid in refoxed.GRIDS)
            required.update(refoxed.QUICK_STACK_CHECKS)
    elif scenario == "cosmetic":
        menus = {"cosmetic-armor"}
        frames.update(cosmetic.FRAMES)
        required.update(cosmetic.CHECKS)
        if mc == "1.21.1":
            required.update({"cosmetic-toggle-closed", "cosmetic-toggle-reopen-captured-session",
                             "cosmetic-cloud-maximized", "cosmetic-cloud-back-maximized",
                             "cosmetic-cloud-return", "cosmetic-cloud-server-return"})
            frames.add("cosmetic-native-equipment")
            frames.update(("cosmetic-cloud", "cosmetic-curios"))
            required.update(("cosmetic-cloud-controls", "cosmetic-curios-controls"))
    elif scenario in ("cc", "ccnext"):
        menus = {"cc-printer", "cc-disk"}
        frames.update(cc.FRAMES)
        required.update(cc.CHECKS)
        if "invtweaks" in expected:
            required.update({"cc-turtle-player-buttons", "cc-basic-turtle-player-buttons"})
            frames.update({"cc-turtle-occupied", "cc-basic-turtle-occupied"})
    elif scenario == "aeemc":
        menus = set(aeemc.blocks(mc)) | set(aeemc.items(mc))
        required.update(name + "-item-menu" for name in aeemc.items(mc))
        required.update(name + suffix for name in menus for suffix in ("-emc-name", "-full-title", "-title-clearance"))
        ae2.require_panels(menus, frames, required)
    elif scenario == "aeworn":
        menus = set()
        frames.update(aeworn.frames(mc) | set(aeworn.switches(mc)))
        required.update(aeworn.checks(mc))
    elif scenario == "aenet":
        menus = set(aenet.BLOCKS)
        frames.update(set(aenet.actions(mc)) | set(aenet.items(mc)) | {"ae2-sky-chest-pickup"})
        required.update(aenet.checks(mc))
    elif scenario == "aeflux":
        menus = {"ae2-flux-provider", *aeflux.ITEMS}
        frames.update(aeflux.actions(mc))
        required.update(aeflux.checks(mc))
    elif scenario == "enderdrives":
        menus = set()
        frames.update(aeflux.disk_actions(teams=True))
        required.update(aeflux.disk_checks(teams=True))
    elif scenario == "aekeys":
        menus = set(aekeys.items(mc))
        frames.update(name + "-hover" for name in menus)
        frames.update(aekeys.transfers(mc))
        required.update(aekeys.checks(mc))
        if "ae2-chemical" in menus:
            frames.update(aekeys.PATTERN)
    elif scenario == "aearcane":
        menus = set(aearcane.BLOCKS) | set(aearcane.ITEMS)
        frames.update(("ae2-essentia-hover", "ae2-arcane-primal", "ae2-arcane-available"))
        frames.update(aearcane.SCANS)
        frames.update(aearcane.ACTIONS)
        required.update(aearcane.CHECKS)
    elif scenario == "aerequests":
        terminals = ae2.requester_items(mc)
        menus = {"ae2-requester", *terminals}
        required.add("ae2-survival")
        required.update(name + "-item-menu" for name in terminals)
        frames.update(ae2.requester_actions(mc))
        frames.update(ae2.REQUESTER_CHANGES)
        required.add("ae2-request-reconnect-authority")
        required.update(name + suffix for name in terminals for suffix in ("-title-clearance", "-full-title", "-search-clearance"))
        required.update(name + "-authority" for name in ae2.requester_actions(mc))
    elif scenario == "aefabric":
        menus = set(ae2.FABRIC_BLOCKS) | set(ae2.FABRIC_ITEMS)
        required.update(name + "-item-menu" for name in ae2.FABRIC_ITEMS)
        required.update(ae2.FABRIC_CHECKS)
        ae2.require_panels(menus, frames, required)
        frames.update(ae2.FORGE_PAGES | ae2.JEI_FRAMES | set(ae2.FABRIC_ACTIONS) | set(ae2.requester_actions(mc)))
    elif scenario == "aeflow":
        menus = set(ae2.FLOW_TERMINAL)
        frames.update(ae2.FLOW_HISTORY)
        required.update(("ae2-survival", "ae2-part-flow_terminal-item-menu", "ae2-part-flow_terminal-snapshot",
                         "ae2-flow-history", "ae2-flow-banner", "ae2-flow-longer-hit", "ae2-flow-longer-authority",
                         "ae2-flow-one-session", "ae2-flow-resume-list"))
    elif scenario == "aetree":
        menus = set(ae2.TREE_TERMINAL)
        required.update(name + "-item-menu" for name in menus)
        required.update(("ae2-tree-authority", "ae2-tree-settings-tab"))
        frames.update(ae2.TREE_ACTIONS | ae2.TREE_INSPECTION)
    elif scenario == "aearmor":
        menus = set(ae2.ARMOR_SCREENS)
        required.update(name + "-item-menu" for name in menus)
        required.update(ae2.ARMOR_CHECKS)
        frames.update(ae2.ARMOR_STYLE | ae2.ARMOR_TOGGLES)
    elif scenario == "aeaddons":
        menus = set(ae2.blocks(mc)) | set(ae2.items(mc))
        if mc not in ae2.PORTABLE_RUNTIME:
            menus.add("ae2-reaction-action")
        required.update(name + "-item-menu" for name in ae2.items(mc))
        frames.update(ae2.frames(mc))
        required.update(ae2.checks(mc))
        ae2.require_panels(menus, frames, required)
    elif scenario == "ftb":
        if loaded.get("ftbranks") != ftb.RANKS[mc]:
            raise RuntimeError("Unexpected FTB Ranks release")
        if loaded.get("ftbxmodcompat") != ftb.XMOD[mc]:
            raise RuntimeError("Unexpected FTB XMod Compat release")
        menus = set()
        captures, checks = ftb.evidence(mc, loader)
        frames.update(captures)
        required.update(checks)
        if loader == "neoforge" and mc in appliances.PROFILES:
            frames.update(appliances.PACK_FRAMES)
            required.update(appliances.PACK_CHECKS)
    elif scenario == "mobile":
        menus = set()
        vehicle_frames, vehicle_checks = tanks.mobile_evidence(mc)
        frames.update(vehicle_frames)
        required.update(vehicle_checks | {"tank-survival"})
        if loader == "neoforge":
            required.update({"storage-reject-server", "storage-reject-client"})
    elif scenario == "decoration":
        menus = {"sophisticated-decoration", *tanks.BARRELS}
        if mc == "1.21.1":
            frames.update(label + "-siu-buttons" for label in tanks.BARRELS)
            required.update(label + "-hidden-" + button for label in tanks.BARRELS
                            for button in ("transferToStorage", "transferToInventory"))
            required.update({"sophisticated-placed-hidden-sort", "sophisticated-placed-hidden-sortMode"})
        frames.update(tanks.DECORATION_FRAMES)
        frames.update(tanks.BARREL_FRAMES)
        required.update(label + "-" + check for label in tanks.BARRELS for check in (
            "menu-type", "settings-hosted", "returned-hosted", "authority", "restored",
            "transferToStorage-authority", "transferToInventory-authority"))
        required.update({"sophisticated-placed-sort-authority", "sophisticated-placed-sortMode-authority",
                         "sophisticated-placed-filtered-hit", "sophisticated-placed-restored-hit"})
        required.update({"decoration-survival", "decoration-workspace", "decoration-tint-authority", "decoration-toggle-authority",
                         "decoration-picker-masks-barrel", "decoration-picker-escape", "decoration-restore-authority",
                         "decoration-output", "decoration-recipe-authority"})
    elif scenario == "backpack":
        menus = set()
        frames.update(tanks.PORTABLE_SIU_FRAMES)
        required.update(tanks.PORTABLE_CHECKS)
        if mc == "1.21.1" and loader == "neoforge":
            required.update(("backpack-from-world", "backpack-alone-close", "backpack-default-open",
                             "backpack-hover-close", "backpack-specific-open", "backpack-specific-released",
                             "backpack-book-no-shortcuts", "backpack-identity-original-owner",
                             "backpack-identity-replacement-owner", "backpack-identity-moved-owner",
                             "backpack-selector-no-pickup", "backpack-selector-keyboard-released"))
    elif scenario == "stash":
        menus = set()
        frames.update(tanks.STASH_FRAMES | {"stash-hosted-hover", "stash-overlap"})
        required.update(tanks.STASH_CHECKS)
        required.update({"stash-chest-captured-session", "stash-chest-geometry", "stash-chest-deposit",
                         "stash-chest-server-empty", "stash-chest-session-closed", "stash-chest-contents-hosted",
                         "stash-chest-server-contents", "stash-front-owner", "stash-overlap-authority"})
    elif scenario == "wornpack":
        menus = set()
        frames.update({"wornpack-equipped", "wornpack", "wornpack-locked", "wornpack-released", "wornpack-reopened"})
        required.update({"wornpack-survival", "wornpack-hosted", "wornpack-source", "wornpack-click",
                         "wornpack-server-lock", "wornpack-release", "wornpack-server-release",
                         "wornpack-replacement", "wornpack-cleanup"})
    elif scenario == "mountedpack":
        menus = set()
        frames.update(tanks.BACKPACK_FRAMES | {"mounted-backpack-pair"})
        required.update(tanks.BACKPACK_CHECKS)
        required.update("mounted-backpack-" + suffix for suffix in (
            "pair", "pair-authority", "portable-released", "pair-retained"))
    elif scenario == "mounted":
        menus = set()
        frames.update(tanks.MOUNTED_FRAMES)
        required.update(tanks.MOUNTED_CHECKS)
    elif scenario == "tanks":
        menus = {"sophisticated-tank"}
        frames.update(tanks.FRAMES | {"tank-resized"})
        required.update(tanks.CHECKS)
        required.update("tank-resize-" + scale + "-" + check for scale in ("3", "2") for check in ("cells", "retained"))
        if loader == "neoforge":
            required.update({"storage-reject-server", "storage-reject-client"})
        if mc in tanks.PACK_PROFILES or mc == "1.20.1":
            vehicle_frames, vehicle_checks = tanks.mobile_evidence(mc)
            frames.update(vehicle_frames)
            required.update(vehicle_checks)
    elif scenario == "waystones":
        menus = set()
        if mc == "26.3" and loader == "fabric":
            frames.update(waystones.MOD_LIST)
            required.update(waystones.MOD_LIST)
            required.update(("balm-return", "balm-back", "balm-resume"))
        if mc.startswith("26."):
            frames.update(waystones.SHOGI_FRAMES)
            required.update(f"{label}-{step}" for label in waystones.SHOGI
                            for step in ("open", "query", "submit", "feedback", "close", "server"))
        if mc in ("26.2", "26.3"):
            frames.update(waystones.EDITOR)
            required.update(waystones.EDITOR_CHECKS)
        frames.update({"waystones-native", "waystones-character", "waystones-selection", "waystones-creative",
                       "waystones-named", "waystones-nearest", "waystones-cooldown"})
        required.update({"waystones-activated", "waystones-destination", "waystones-reopen-after-cancel",
                         "waystones-uncharged", "waystones-charged", "waystones-cooldown",
                         "waystones-expiry", "waystones-recovered", "waystones-finish"})
        frames.update({"waystones-editor", "waystones-insert"})
        required.update({"waystones-editor-native", "waystones-editor-close", "waystones-sockets",
                         "waystones-server-socket", "waystones-remove", "waystones-conserved",
                         "waystones-editor-title", "waystones-rename", "waystones-server-rename"})
        if mc == "1.20.1":
            frames.update({"waystones-plate", "waystones-attuned"})
            required.update({"waystones-plate-place", "waystones-attuned"})
            required.update(f"waystones-{path}-{step}" for path in ("barrel", "balm")
                            for step in ("native-cursor", "target", "server-handoff", "client-handoff", "close", "clear-hand"))
            if loader == "forge":
                required.update(f"waystones-shared-{step}" for step in ("open", "server", "client", "clear", "close"))
        else:
            frames.add("waystones-modifiers")
            required.update({"waystones-native-cursor", "waystones-server-handoff", "waystones-client-handoff",
                             "waystones-clear-hand"})
        required.update(f"waystones-{mode}-{phase}" for mode in ("named", "nearest")
                        for phase in ("button", "target", "action", "position"))
        required.update({"waystones-native-hover", "waystones-launcher-position", "waystones-launcher-hover",
                         "waystones-restore-native-widget", "waystones-right-click-ignored", "waystones-native-menu",
                         "waystones-server-menu", "waystones-dismiss", "waystones-creative-offset",
                         "waystones-disabled", "waystones-reenabled", "waystones-survival"})
    else:
        menus = {"ae2-sky_stone_chest", "ae2-drive", "sophisticated-barrel", "powah-furnator", "quarry-mover"}
        menus.add("sophisticated-tank")
        frames.update(tanks.NATIVE_FRAMES)
        required.update(tanks.BUCKET_CHECKS | {"tank-pack-conserved"})
        tanks.check_pack_backpack(loaded, report["minecraft"])
        frames.update(tanks.STASH_INVENTORY | {"stash-contents"})
        required.update(tanks.STASH_CHECKS | {"stash-pack-locked", "stash-pack-released", "stash-pack-conserved"})
        if loaded.get(quarry.MOD) != quarry.PACK_RELEASES[scenario]:
            raise RuntimeError("Unexpected pack QuarryPlus release")
        frames.update({"quarry-mover-ready", "quarry-mover-moved"})
        required.update({"quarry-mover-menu-type", "quarry-mover-moved-server"})
        if loaded.get("ftbfiltersystem") != fts.PROFILES[mc][1]["ftbfiltersystem"]:
            raise RuntimeError("Unexpected FTB Filter System release")
        frames.update(fts.FRAMES)
        required.update(fts.CHECKS)
        patchouli.check_pack(mc, loaded)
        frames.update(patchouli.PACK_SCREENS)
        required.update(patchouli.PACK_CHECKS)
        if scenario == "atm11":
            frames.update({"trees-guide-book", "trees-guide-tooltip", "trees-guide-entry"})
            required.update({"trees-guide-default", "trees-guide-entry-id", "trees-guide-return", "trees-guide-server"})
        magnets.check_pack(loaded)
        frames.update(magnets.PACK_FRAMES)
        required.update(magnets.PACK_CHECKS | {"magnet-advanced-scale-2-visible", "magnet-advanced-scale-3-visible",
                                              "magnet-advanced-slot-count", "magnet-advanced-layout"})
        menus.update({"villager-auto_trader", "evil-blood_infuser", magnets.PACK_COIL})
        frames.update(villagers.frames("villager-auto_trader"))
        frames.update(evil.INFUSION)
        required.update("villager-auto_trader-" + suffix for suffix in (
            "villager-installed", "composter-installed", "menu-type", "slot-count", "next-server",
            "previous-server", "output-locked", "output-server"))
        required.update("evil-blood_infuser-" + suffix for suffix in ("menu-type", "slot-count", "layout", "sockets"))
        required.update({"evil-infuse-server", "evil-infuse-glass"})
        frames.update(appliances.PACK_FRAMES)
        required.update(appliances.PACK_CHECKS)
        pack.check_scripts(scenario, loaded)
        frames.update({"pack-inventory", "pack-ore", "pack-character", "pack-jei", "pack-jei-filter", "ae2-sky-chest-pickup"})
        required.update({"pack-ore", "pack-ore-restore"})
        if "mysticalcustomization" not in loaded:
            raise RuntimeError("Missing Mystical Customization in pack")
        menus.add(mystical.REPROCESSOR)
        required.update(mystical.REPROCESSOR + "-" + step for step in ("menu-type", "full-title", "api-definition"))
        frames.update(mystical.frames(mystical.REPROCESSOR))
        required.update(frame + "-server" for frame in mystical.frames(mystical.REPROCESSOR))
        frames.update({"pack-entro-seeds", "pack-entro-essence"})
        required.update({"pack-entro-seeds", "pack-entro-essence"})
        if scenario == "atm10":
            pack.check_overlay_mods(loaded)
            frames.update({"pack-fission-hover", "pack-fission"})
            required.update("pack-fission-" + stage for stage in
                            ("hover", "press", "play", "resumed", "stationary", "server", "walk", "released"))
            frames.update({"pack-debug", "pack-quest"})
            required.update({"pack-debug", "pack-debug-close", "pack-quest-hover", "pack-quest",
                             "pack-quest-restored", "pack-quest-clear"})
            if "occultism_kubejs" not in loaded:
                raise RuntimeError("Missing Occultism KubeJS in ATM10")
            for metal in ("draconium", "awakened_draconium"):
                frames.add("pack-crush-" + metal)
                required.update("pack-crush-" + metal + step for step in ("", "-server", "-ingredients", "-close"))
            for label in ("pack-infuser-conversion", "pack-infuser-armor"):
                frames.add(label)
                required.update({label, label + "-close"})
            frames.update(colorwheel.FRAMES)
            required.update(colorwheel.CHECKS)
            if loaded.get("botanypotsmystical") != "21.1.12":
                raise RuntimeError("Unexpected Mystical Agriculture crop provider")
            if loaded.get("amendments") != amendments.PROFILES[mc][1]:
                raise RuntimeError("Unexpected Amendments lectern release")
            frames.update(amendments.FRAMES)
            required.update(amendments.CHECKS | {"amendments-cursor-empty", "amendments-released"})
            pantry.check_pack(loaded)
            pantry.shared_evidence(pantry.PACK, frames, required)
            menus.update(pantry.PACK)
            frames.update(label + "-player" for label in pantry.PACK)
            frames.add("host-supp-present-action")
            required.update(label + "-" + step for label in pantry.PACK for step in ("menu-type", "inventory", "targets"))
            required.update(("host-supp-present-placed-server", "host-supp-present-conserved-server"))
            menus.add("host-inferium")
            frames.update({"host-inferium-player", "host-inferium-product", "host-inferium-preview"})
            required.update("host-inferium-" + step for step in (
                "menu-type", "inventory", "targets", "accepted", "recipe-server", "claimed-server"))
            if loaded.get("advancedperipherals") != automation.PACK_RELEASE:
                raise RuntimeError("Unexpected Advanced Peripherals release")
            menus.update({"cc-printer", "cc-disk", "ap-inventory"})
            frames.update(automation.CARD_STATES)
            required.update(automation.CARD_CHECKS)
            frames.update(cc.PACK_BLOCKS.keys() | cc.TURTLE_FRAMES | cc.PRINTER_FRAMES)
            required.update(cc.PACK_CHECKS)
            required.add("cc-turtle-player-buttons")
            frames.add("cc-turtle-occupied")
            for tool in ("pack-chipped", "pack-create"):
                pictures, checks = corelib.addon_evidence(tool)
                frames.update(pictures)
                required.update(checks)
        # These storage blocks can inherit a built-in window without an API definition.
        frames.update(furniture(mc))
        required.update(name + "-" + suffix for name in furniture(mc) for suffix in (
            "route", "captured-session", "window-size-positive", "pickup-balance", "return-balance", "session-closed"))
        frames.update({"pack-creative", "creative-tab-search", "pack-creative-filter"})
        required.update({"pack-creative-clear-tabs", "pack-creative-bottom-hit"})
        if scenario == "atm11":
            if loaded.get("dankstorage") != dank.PACK_RELEASE or loaded.get("energizedpower") != energized.PACK_RELEASE:
                raise RuntimeError("Unexpected ATM11 Dank Storage or Energized Power release")
            menus.update({energized.FURNACE, "dank-1"})
            frames.update(energized.FURNACE_CONTROLS | dank.frames(mc))
            required.update(name + "-server" for name in energized.FURNACE_CONTROLS)
            required.update(dank.checks(mc, loader))
            required.update({energized.FURNACE + "-menu-type", "dank-1-menu-type", "dank-1-locked", "dank-1-released"})
            if loaded.get("irons_artifice") != "26.1.2-1.2.0":
                raise RuntimeError("Unexpected Artifice release")
            frames.update(artifice.FRAMES | {"artifice-chest", "artifice-stored"})
            required.update(artifice.CHECKS | {"artifice-vanilla-wheel-server", "artifice-vanilla-wheel-restored"})
            required.update({"pack-theurgy-list_filter", "pack-theurgy-attribute_filter", "pack-theurgy-the_hermetica"})
        required.update({"creative-tab-search-matches-hit", "pack-creative-manual-focus", "pack-creative-result",
                         "pack-creative-right-click", "pack-mode-survival"})
        performance.summary(output)
        required.update({"pack-world-timing", "pack-inventory-timing"})
        required.update({"pack-menus", "pack-character-inventory", "pack-jei-provider", "pack-jei-filter", "pack-jei-restore"})
        required.update({"pack-inventory", "pack-close"} | aenet.CHEST_CHECKS)
        frames.add("pack-mouse-split")
        required.update(f"pack-mouse-{action}-server"
                        for action in ("wheel-out", "wheel-back", "split", "deposit", "collect"))
        for mod in ("jei", "powah", "sophisticatedstorage", "ftblibrary", "mousetweaks"):
            if mod not in loaded:
                raise RuntimeError("Missing pack mod " + mod)
    if scenario in ("atm10", "atm11") or (scenario == "wearables" and "jei" in expected):
        panels = {"tabs-curios"}
        if scenario == "atm10" or "accessories" in expected:
            panels.update({"tabs-accessories", "tabs-back"})
        frames.update(panels | {"pack-character", "pack-jei", "pack-jei-filter"})
        required.update(label + suffix for label in panels
                        for suffix in ("-joined", "-clearance", "-dock-clear", "-inventory-clearance"))
        required.update({"pack-jei-provider", "pack-jei-default-tab", "pack-jei-filter", "pack-jei-restore",
                         "tabs-type-g", "tabs-type-h", "tabs-input-isolated",
                         "tabs-button-close", "tabs-independent", "tabs-hide-only", "tabs-show-only"})
    if scenario in ("refined", "rstiers"):
        for probe, label in refined.CRAFTER_NAMES.items():
            if label in menus:
                frames.add(probe)
                if not probe.endswith("-draft"):
                    required.add(probe + "-server")
    if scenario in DUNGEON_STORAGE or scenario == "uncraft":
        chests = uncraft.storage(mc) if scenario == "uncraft" else DUNGEON_STORAGE[scenario]
        frames.update(chests)
        required.update(name + "-" + check for name in chests for check in (
            "menu-type", "captured-session", "pickup", "move", "open-lid", "open-server",
            "session-closed", "closed-lid", "closed-server"))
    if hosted.guide_book(scenario, mc, expected):
        frames.update(hosted.GUIDEME)
        required.update(label + "-reader" for label in hosted.GUIDEME)
        required.add("guideme-retained")
    if scenario == "atm10" or (scenario in ("cc", "ccnext") and "invtweaks" in expected):
        tray = {"cc-printer-sorted", "cc-printer-emptied"}
        if mc != "1.20.1":
            tray.add("cc-printer-stacked")
        frames.update(tray)
        required.update(label + "-server" for label in tray)
    if scenario in ("laserio", "dire"):
        required.update(("catalog-sample-cancelled", "catalog-sample-server", "catalog-sample-click"))
        frames.update(("catalog-sample-drag", "catalog-sample-applied"))
    for name in menus:
        required.update(name + "-" + suffix for suffix in (
            "captured-session", "window-size-positive", "api-definition", "session-closed"))
    verify_frames(report, output, staged, required, menus | frames)


def verify_frames(report, output, staged, required, frames):
    passed = {r["name"] for r in report["results"] if r["status"] == "PASS"}
    if required - passed:
        raise RuntimeError(f"Missing gameplay checks {sorted(required - passed)}")
    for name in frames:
        png = output / "screenshots" / (name + ".png")
        if png.is_symlink() or not png.is_file() or png.stat().st_size < 1000:
            raise RuntimeError("Missing framebuffer capture " + name)
    write(EVIDENCE / "subjects.json", staged)


def collect(output, log, game):
    # A native JVM exit can occur after the last gameplay assertion. Preserve
    # only stack frames, never hs_err's environment, arguments or memory dumps.
    for crash in game.glob("hs_err_pid*.log"):
        if crash.is_symlink() or not crash.is_file():
            continue
        with crash.open("rb") as stream:
            header = stream.read(128 * 1024).decode("utf-8", errors="replace")
        frames = []
        in_stack = False
        for line in header.splitlines():
            if line.startswith(("Native frames:", "Java frames:")):
                in_stack = True
                frames.append(line.split(":", 1)[0])
            elif in_stack and re.match(r"^[CjJVv]\s+", line):
                frames.append("[redacted]" if REDACT.search(line) else line[:512])
            else:
                in_stack = False
            if len(frames) >= 96:
                break
        if frames:
            (EVIDENCE / "jvm-frames.log").write_text("\n".join(frames), encoding="utf-8")
            break
    # Parallel mod failures can precede a secondary startup crash by many
    # megabytes of resource-loading messages. Keep bounded, redacted context.
    if log.is_file() and not log.is_symlink():
        with log.open(encoding="utf-8", errors="replace") as stream, (EVIDENCE / "startup.log").open("w", encoding="utf-8") as out:
            following = 0
            for line in stream:
                if re.search(r"/(?:ERROR|FATAL)\]|^Caused by:|Exception in thread|ModLoadingException|SIU_GAMEPLAY", line):
                    following = 12
                if following > 0:
                    out.write("[redacted]\n" if REDACT.search(line) else line[:2000])
                    following -= 1
                if out.tell() > 1_000_000:
                    break
    for source in (log, log.with_name("configuration.log"), game / "logs/latest.log"):
        if not source.is_file() or source.is_symlink():
            continue
        with source.open("rb") as stream:
            stream.seek(max(0, source.stat().st_size - 1_000_000))
            lines = stream.read().decode("utf8", errors="replace").splitlines()
        (EVIDENCE / source.name).write_text("\n".join(
            "[redacted]" if REDACT.search(line) else line for line in lines), encoding="utf-8")
    for filename in ("results.json", "pack-menus.json", "pack-capabilities.json", "pack-frames.json"):
        report = output / filename
        if report.is_file() and not report.is_symlink():
            shutil.copyfile(report, EVIDENCE / report.name)
    for path in output.glob("pack-stall-[1-4].log"):
        if path.is_file() and not path.is_symlink():
            lines = path.read_text(encoding="utf-8", errors="replace").splitlines()
            (EVIDENCE / path.name).write_text("\n".join(
                "[redacted]" if REDACT.search(line) else line for line in lines), encoding="utf-8")
    for path in (output / "screenshots").glob("*.png"):
        if not path.is_symlink() and path.is_file() and path.stat().st_size < 12_000_000:
            shutil.copyfile(path, EVIDENCE / path.name)


def verify_colorwheel(log):
    # Require actual translated client command feedback. Either pack setting is valid.
    with log.open(encoding="utf8", errors="replace") as stream:
        if not any("[CHAT]" in line and "Incompatible shader pack alert is " in line
                   and ("enabled" in line or "disabled" in line) for line in stream):
            raise RuntimeError("Missing Colorwheel alert setting in client chat")


def run_client(command, log):
    try:
        _run_gradle(command, log)
    except subprocess.CalledProcessError as failure:
        # Prism evaluates Fabric projects even for Forge and NeoForge clients.
        # Only retry a transient download failure before any task has started.
        if failure.returncode != 1 or log.stat().st_size > 1_000_000:
            raise
        output = log.read_text(encoding="utf-8", errors="replace")
        if ("> Task " in output or "A problem occurred configuring project" not in output or
                not re.search(r"Could not (?:GET|HEAD) 'https://maven\.fabricmc\.net/[^'\n]+'"
                              r"\.(?: Received status code (?:502|503|504)\b|\n[ \t]*> Read timed out\b)", output)):
            raise
        print("Fabric Maven unavailable during Gradle configuration. Retrying once in 15 seconds.", flush=True)
        log.rename(log.with_name("configuration.log"))
        time.sleep(15)
        _run_gradle(command, log)


def _run_gradle(command, log):
    # Crash Assistant can keep the process alive long after Minecraft writes
    # its final crash report. Keep that report in the bounded diagnostics and
    # stop the failed Gradle invocation without waiting for the whole timeout.
    with log.open("xb") as writer, log.open("rb") as reader, subprocess.Popen(
            ["timeout", "--kill-after=30s", "29m", *command],
            stdout=writer, stderr=subprocess.STDOUT) as process:
        # A failed Forge lifecycle can leave a modal error open. SIU also logs
        # driver setup errors and continues to the title screen without a test.
        harness = (b"Functional test harness failed to initialize",
                   b"Functional tests requested, but test sources were not included.")
        fatal = (*harness, b"#@!@# Game crashed!", b"java.lang.Exception: Mod Loading has failed",
                 b"-- Mod loading issue for: ", b"Failed to start FML: net.neoforged.fml.ModLoadingException:",
                 b"ModLoader/LOADING]: Failed to complete lifecycle event")
        overlap = max(map(len, fatal)) - 1
        tail = b""
        while True:
            try:
                code = process.wait(timeout=5)
            except subprocess.TimeoutExpired:
                chunk = tail + reader.read(4 * 1024 * 1024)
                if any(marker in chunk for marker in fatal):
                    process.terminate()
                    process.wait()
                    if any(marker in chunk for marker in harness):
                        raise RuntimeError("Functional test harness unavailable. See launch.log.")
                    raise RuntimeError("Minecraft crashed. See startup.log and launch.log.")
                tail = chunk[-overlap:]
                continue
            if code:
                raise subprocess.CalledProcessError(code, command)
            return


# Two distinct windows per family, drawn once and pinned for repeatable hover regressions.
# Sophisticated uses its existing capture profile and dedicated hosted-screen probes.
TAB_SAMPLES = {
    "tabs-mekanism-1.21.1": ("mek-chemical_oxidizer", "mek-isotopic_centrifuge"),
    "tabs-pnc-1.21.1": ("pnc-pressure_chamber_interface", "pnc-pressurized_spawner"),
    "tabs-powah-1.21.1": ("powah-solar_panel", "powah-player_transmitter"),
    "tabs-industrial-1.21.1": ("industrial-infinity_charger", "industrial-resourceful_furnace"),
    "tabs-rftools-1.21.1": ("rf-shield_block1", "rf-blazing_generator"),
    "tabs-refined-1.21.1": ("rs-autocrafter", "rs-grid"),
    "tabs-oritech-1.21.1": ("ori-powered_furnace_block", "ori-placer_block"),
    "tabs-neural-1.21.1": ("neural-data_center", "neural-loot_fabricator"),
    "tabs-actual-1.21.1": ("aa-powered_furnace", "aa-coffee_machine"),
}


def launch(profile):
    tab_sample = TAB_SAMPLES.get(profile, ())
    requested = profile
    if tab_sample:
        profile = profile.removeprefix("tabs-")
    scenario = scenario_for(profile)
    directory = Path(os.environ["RUNNER_TEMP"]) / scenario
    EVIDENCE.mkdir(parents=True, exist_ok=True)
    run = "ci-" + os.environ["GITHUB_RUN_ID"] + "-" + os.environ["GITHUB_RUN_ATTEMPT"]
    receipt = {"sha": os.environ["GITHUB_SHA"], "profile": requested, "status": "started"}
    write(EVIDENCE / "run.json", receipt)
    mc, manifest_path, expected = prepare(profile, directory)
    if scenario in ("biblio", "biblionext", "bibliowood"):
        os.environ["SIU_QA_STATIONS"] = ",".join(f"{label}={source}={menu}={count}"
            for label, source, menu, count, _ in biblio.routes(mc, scenario))
    if scenario == "decor":
        platform = "fabric" if profile in fabric.PROFILES else loader_for(mc)
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={menu}={39 if menu == decor.SMOKER else 63}"
            for label, (block, menu) in decor.routes(mc, platform).items())
    if scenario == "circuitry":
        platform = "fabric" if profile in fabric.PROFILES else loader_for(mc)
        os.environ["SIU_QA_STATIONS"] = ",".join(f"{label}={source}={circuitry.menu(source)}"
            for label, source in (circuitry.blocks(mc, platform) | circuitry.items(platform)).items())
    if scenario in ("oritech", "oriparts"):
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={menu}" for label, (block, menu) in oritech.routes(mc, scenario).items())
    if scenario == "steves":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={menu}" for label, (block, menu) in steves.ROUTES.items())
    if scenario in ("railcraft", "railworks", "railfilters"):
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={menu}" for label, (block, menu) in railcraft.routes(mc, scenario).items())
    if scenario in ("iefactory", "iejobs"):
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={menu}" for label, (block, menu) in engineering.machines(mc, scenario).items())
    if scenario == "engineering":
        menus = engineering.MENUS | engineering.ITEM_MENUS
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={source}={menus[label]}" for label, source in (engineering.BLOCKS | engineering.ITEMS).items())
    if scenario == "colony":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={source}={colony.MENUS[label]}" for label, source in colony.BLOCKS.items())
    if scenario in ("fieldnet", "fieldchem"):
        devices = PANELS[scenario].blocks(mc)
        if scenario == "fieldnet":
            devices.update(fieldnet.items(mc))
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={source}={fieldnet.menu(source)}"
            for label, source in devices.items())
    if scenario == "idnet":
        stations = [f"{label}={block}={menu}" for label, (block, menu, _) in idnet.routes(mc).items()]
        stations.extend(f"{label}={item}={idnet.TOOLS[item][0]}" for label, item in idnet.items(mc).items())
        os.environ["SIU_QA_STATIONS"] = ",".join(stations)
    if scenario in ("create", "fly"):
        prefix = "create:" if scenario == "create" else "salts_inventory_compat:create_fly/"
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}=create:{source}={prefix}{menu}={kind}"
            for kind, routes in (("block", createfly.BLOCKS), ("item", createfly.ITEMS))
            for label, (source, menu, _) in routes.items())
    if scenario == "coven":
        platform = "fabric" if profile in fabric.PROFILES else loader_for(mc)
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={menu}" for label, (block, menu, _) in witchery.machines(platform).items())
    if scenario in ("miaddons", "mijei"):
        machines = miaddons.JEI_DESKTOP if scenario == "mijei" else miaddons.blocks(mc)
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={miaddons.menu(label)}" for label, block in machines.items())
    if scenario == "stellaris":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={source}={menu}={slots}" for label, (source, menu, _, slots) in stellaris.routes(mc).items())
    if scenario in ("hosted", "pantry", "workbenches"):
        platform = "fabric" if profile in fabric.PROFILES else loader_for(mc)
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={menu}" for label, (block, menu, _) in PANELS[scenario].routes(mc, platform).items())
    if scenario == "galore":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={source}={menu}={slots}" for label, (source, menu, slots) in galore.routes(mc).items())
    if scenario in ("actual", "enviro", "reactors", "fluxgrid", "myths", "furnaces", "fishing"):
        fixture = PANELS[scenario]
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={source}={menu}={slots}" for label, source in {**fixture.BLOCKS, **fixture.ITEMS}.items()
            for menu, _, slots in [fishing.route(label, mc) if scenario == "fishing" else fixture.ROUTES[label]])
    if scenario == "draconic":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={source}={menu}={slots}" for label, source in draconic.BLOCKS.items()
            for menu, slots in [draconic.menu(label, mc)])
    if scenario == "extcraft":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{block}={extcraft.SLOTS[name]}" for name, block in extcraft.BLOCKS.items())
    if scenario == "theurgy":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={subject}={theurgy.menu(subject, mc)}" for label, subject in theurgy.ITEMS.items())
    if scenario in ("sushi", "sushiunpaid"):
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={drawers.TITANIUM}" for label, block in sushi.BLOCKS.items())
    if scenario == "equipment":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={equipment.menu(block)}" for label, block in equipment.blocks(mc).items())
    if scenario == "agritech":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={agritech.menu(block)}" for label, block in agritech.BLOCKS.items())
    if scenario == "security":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={subject}={security.menu(subject)}"
            for label, subject in (security.BLOCKS | security.ITEMS).items())
    if scenario == "forcecraft":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={subject}={forcecraft.menu(subject)}"
            for label, subject in (forcecraft.blocks(mc) | forcecraft.items(mc)).items())
    if scenario in ("modbees", "modbeesplain", "mgu"):
        fixture = PANELS[scenario]
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={fixture.menu(block)}" for label, block in fixture.blocks(mc).items())
    if scenario == "productive":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={productive.menu(block)}" for label, block in productive.blocks(mc).items())
    if scenario == "silent":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={subject}={silent.menu(subject)}" for label, subject in
            (silent.blocks(mc) | silent.items(mc)).items())
    if scenario == "pncwork":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            "=".join((label, source, menu, screen, str(slots))) for label in pncwork.PAGES
            for source, menu, screen, slots in (pncwork.page(label, mc),))
    if scenario == "pnctools":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={subject}={pnctools.route(label)[1]}" for label, subject in
            (pnctools.BLOCKS | pnctools.ITEMS).items())
    if scenario == "pnc":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={pnc.menu(block)}" for label, block in pnc.BLOCKS.items())
    if scenario in ("dynamics", "evil"):
        entries = PANELS[scenario]
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={source}={entries.menu(source)}" for label, source in (entries.BLOCKS | entries.ITEMS).items())
    if scenario == "modular":
        routes = modular.items(mc)
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{name}={item}={routes[item][0]}" for name, item in modular.held(mc).items())
    if scenario == "thaumaturge":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={menu}={slots}" for label, block in thaumaturge.BLOCKS.items()
            for menu, _, slots in [thaumaturge.route(block)])
    if scenario == "adastra":
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={adastra.menu(block)}={adastra.SLOTS[label]}" for label, block in adastra.BLOCKS.items())
    if scenario in ("energized", "enderio", "endfilter", "mekanism", "mekdevices", "industrial", "dyson", "infinity", "rftools", "rfstorage"):
        stations = (PANELS[scenario].BLOCKS | PANELS[scenario].ITEMS if scenario in ("rftools", "rfstorage") else
                    mekanism.DEVICES if scenario == "mekdevices" else
                    industrial.DYSON if scenario == "dyson" else
                    industrial.blocks(mc) if scenario == "industrial" else
                    industrial.INFINITY | industrial.TRANSPORT if scenario == "infinity" else
                    mekanism.blocks(mc) if scenario == "mekanism" else
                    enderio.filters(mc) if scenario == "endfilter" else
                    enderio.blocks(mc) if scenario == "enderio" else energized.blocks(mc))
        # Both presentations must match the same publisher menu ID. A casing
        # block can open a differently named menu, especially for multiblocks.
        os.environ["SIU_QA_STATIONS"] = ",".join(
            f"{label}={block}={mekanism.menu(label)}" if scenario == "mekanism" else
            f"{label}={block}={rftools.menu(block, label)}" if scenario in ("rftools", "rfstorage") else f"{label}={block}"
            for label, block in stations.items())
    loader = "fabric" if profile in fabric.PROFILES else loader_for(mc)
    if tab_sample:
        # Select only the sampled block fixtures, preserving the normal menu and slot metadata.
        stations = {entry.split("=")[0]: entry for entry in os.environ.get("SIU_QA_STATIONS", "").split(",")}
        for label in tab_sample:
            path = label.split("-", 1)[1]
            if scenario == "powah":
                stations[label] = f"{label}=powah:{path}_basic"
            elif scenario == "refined":
                stations[label] = f"{label}=refinedstorage:{path}"
            elif scenario == "neural":
                stations[label] = f"{label}={neural.blocks(mc)[label]}"
        os.environ["SIU_QA_TAB_SAMPLE"] = ",".join(stations[label] for label in tab_sample)
        receipt["tabSample"] = tab_sample
    output = ROOT / "build/gameplay-qa/packaged-native" / f"{mc}-{loader}-{run}"
    game, log = directory / "game", directory / "launch.log"
    print(f"Launching {scenario} {mc} with {expected}", flush=True)
    command = [
        "./gradlew", "--no-daemon", "--max-workers=2", "--console=plain", "--no-parallel",
        "-I", "functional-tests/chest-close-qa.init.gradle", f"-PcompatibilityQaManifest={manifest_path}",
        *fabric.launch_args(profile),
        "-PqaUseBuiltCore=true", "-PqaFullGameplay=true", f"-PqaMinecraft={mc}", f"-PqaLoader={loader}",
        f"-PqaScenario={scenario}", f"-PqaRunId={run}", "-PqaIntegrationOnly=true",
        "-PincludeFunctionalTests=false", "-PsaltsSmokeRun=true", f"-PsaltsSmokeProfile={run}",
        "-PsaltsDesktopRunDiagnostics=false", "-PsaltsDesktopRunTrace=false",
        f":{mc}:{loader}:runFullGameplayQa",
    ]
    try:
        run_client(command, log)
        editors.verify_backend(profile, log)
        with log.open(encoding="utf8", errors="replace") as stream:
            complete = False
            for line in stream:
                if error := ERRORS.search(line):
                    raise RuntimeError("Optional integration failed, see launch.log for " + error[0])
                if scenario == "atm11" and ("Missing item model for location productivetrees:book" in line
                                            or "Error loading and compiling book productivetrees:guide" in line):
                    raise RuntimeError("The Big Book of Trees failed to load its model or entries")
                if scenario == "atm10" and "Caught an error from mod plugin:" in line and "undergarden:jei" in line:
                    raise RuntimeError("JEI rejected the Undergarden plugin")
                if profile == "glyphtabs-1.20.1" and "jei:textures/jei/gui/gui_vanilla.png" in line:
                    raise RuntimeError("Fluid Sourcelink still requests JEI's retired arrow sheet")
                complete |= "SIU_GAMEPLAY_SUMMARY status=PASS" in line
        if not complete:
            raise RuntimeError("No successful in-world summary")
        report = json.loads((output / "results.json").read_bytes())
        gameplay_checks(scenario, mc, loader, expected, report, output, game, tab_sample)
        if profile == compasses.SAVED:
            receipt["savedBiomeCosts"] = compasses.verify_saved(game)
        if scenario in ("atm10", "colorwheel"):
            verify_colorwheel(log)
        if profile in ("atm10-client", "atm11-client") and not os.environ.get("SIU_PACK_PROFILE"):
            pack.retain_siu(mc, game / "mods", json.loads((EVIDENCE / "subjects.json").read_bytes()),
                            ROOT / "build/atm-delivery")
        receipt.update(status="passed", expected=expected, elapsedMs=report["elapsedMs"])
        print(json.dumps(receipt))
        write(EVIDENCE / "run.json", receipt)
    finally:
        collect(output, log, game)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("profile", choices=(*PROFILES, *TAB_SAMPLES))
    launch(parser.parse_args().profile)
