"""Check isolated Fabric fixture selection, original inputs and loaded code sources."""
import io
import json
from pathlib import Path
import tempfile
import tomllib
import unittest
from unittest.mock import patch
from zipfile import ZipFile

from qa.atm import client, fabric, reference, refined


def write_jar(path, mod, version="1.0"):
    with ZipFile(path, "w") as archive:
        archive.writestr("fabric.mod.json", json.dumps({"id": mod, "version": version}))


class FabricFixtureTests(unittest.TestCase):
    def test_storage_delight_matches_fabric_loader_date_format(self):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp) / "decor.jar"
            for declared, loaded in (("26.07.01-1.21.11-fabric", "26.7.1-1.21.11-fabric"),
                                     ("26.10.05-26.3-fabric", "26.10.5-26.3-fabric")):
                write_jar(path, "storagedelight", declared)
                self.assertEqual(fabric.metadata(path), ("storagedelight", loaded))

    def test_narrator_matches_fabric_loader_release_date(self):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp) / "narrator.jar"
            write_jar(path, "rebind_narrator", "2026.08.31")
            self.assertEqual(fabric.metadata(path), ("rebind_narrator", "2026.8.31"))
            write_jar(path, "unrelated", "2026.08.31")
            self.assertEqual(fabric.metadata(path), ("unrelated", "2026.08.31"))

    def test_muffler_matches_fabric_loader_minor_version(self):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp) / "muffler.jar"
            for declared, loaded in (("4.06", "4.6"), ("4.07", "4.7"), ("3.51", "3.51")):
                write_jar(path, "extremesoundmuffler", declared)
                self.assertEqual(fabric.metadata(path), ("extremesoundmuffler", loaded))

    def test_trashslot_21115_uses_published_file_and_shared_balm(self):
        from qa.atm import kitchen, trashslot
        _, files = fabric.selection("1.21.11", "trashslot")
        self.assertEqual(files[0]["version_id"], "7772322")
        self.assertTrue(files[0]["curseforge"])
        self.assertEqual(files[1], kitchen.balm("1.21.11", "fabric"))
        with tempfile.TemporaryDirectory() as temp, patch.object(fabric, "download"):
            _, expected, receipt = trashslot.stage("1.21.11", Path(temp))
        self.assertEqual(expected, {"trashslot": "21.11.5", "balm": "21.11.9.1"})
        mod, dependency = receipt["artifacts"]
        self.assertEqual(mod["coordinate"], "curseforge:235577:7772332")
        self.assertTrue(dependency["coordinate"].startswith("maven.modrinth:MBAkmtvl:"))

    def test_infinity_booster_uses_modrinth_release_filename(self):
        _, files = fabric.selection("1.20.1", "aenet")
        booster, = [pin for pin in files if pin["project_id"] == "VQhDBNs8"]
        with patch.object(fabric, "urlopen", side_effect=OSError("captured")) as request:
            with self.assertRaisesRegex(OSError, "captured"):
                fabric.download(booster, Path("unused"))
        self.assertEqual(request.call_args.args[0].full_url,
                         "https://cdn.modrinth.com/data/VQhDBNs8/versions/ydaPp966/"
                         "aeinfinitybooster-fabric-2.1.2%2Bmc1.20.1.jar")

    def test_original_disk_interfaces_report_the_publisher_client_type_only(self):
        for tier in ("elite", "ultra", "mega", "creative"):
            label = f"rs-cable-{tier}_disk_interface"
            block = refined.TIERED_CABLES[label]
            self.assertEqual(block, f"cabletiers:{tier}_disk_interface")
            self.assertEqual(refined.native_tier_menu(label, block), f"cabletiers:{tier}_destructor")
            normal = f"rs-cable-{tier}_interface"
            self.assertEqual(refined.native_tier_menu(normal, refined.TIERED_CABLES[normal]),
                             f"cabletiers:{tier}_interface")

    def test_every_tiered_capture_has_an_original_screen_owner(self):
        for loader in ("forge", "neoforge", "fabric"):
            for block in refined.tier_blocks(loader).values():
                self.assertIn(block.split(":")[0], reference.SCREEN_PACKAGES, block)

    def test_refined_fabric_targets_have_pack_equivalent_releases(self):
        for scenario in ("refined", "rsroutes", "rsaddons", "rstiers", "steps"):
            self.assertEqual({p for p in fabric.PROFILES if p.startswith(scenario + "-")},
                             {f"{scenario}-{v}-fabric" for v in ("1.21.1", "26.1.2")})
            with self.assertRaises(ValueError):
                fabric.selection("1.20.1", scenario)
        for mc in ("1.21.1", "26.1.2"):
            neo = reference.blocks("rsaddons", mc, loader="neoforge")
            ports = reference.blocks("rsaddons", mc, loader="fabric")
            self.assertEqual(set(neo) - set(ports), {"rs-network_energizer"})
            self.assertEqual(len(ports), 4)
            tiers = reference.blocks("rstiers", mc, loader="fabric")
            self.assertEqual(len(tiers), 29)
            self.assertEqual(len(reference.blocks("rstiers", mc, loader="neoforge")), 39)
            self.assertEqual(tiers["rs-interdimensional"], "interdimensionalwirelesstransmitter:interdimensional_wireless_transmitter")
            self.assertEqual({k: v for k, v in tiers.items() if k != "rs-interdimensional"}, refined.TIERED_CABLES)

    def test_only_required_port_and_its_dependencies_are_staged(self):
        for profile in fabric.PROFILES:
            with self.subTest(profile=profile), tempfile.TemporaryDirectory() as temp:
                root = Path(temp)
                self.assertIn(profile, client.PROFILES)
                self.assertIn(profile, reference.PROFILES)
                fixture_mod = "sophisticatedbackpacks" if profile.startswith(("backpack-", "stash-")) else "sophisticatedstorage"
                ae = {"XxWD5pD3": "ae2", "JiOqfoFM": "extendedae", "UhW5uCKw": "glodium", "E6BFl96N": "merequester",
                      "jjuIRIVr": "megacells", "9s6osm5g": "cloth-config", "pNabrMMw": "ae2wtlib"}

                def stage(pin, path):
                    self.assertEqual(len(pin["sha512"]), 128)
                    mod = "forgeconfigapiport" if pin["project_id"] in ("ohNO6lps", "547434") else path.name.split("-")[0]
                    if profile.startswith("discoveries-"):
                        mod = {"967466": "mns", "892382": "mes", "656977": "mvs", "1040210": "mss",
                               "570354": "nullscape", "1337167": "moogs_structures"}[pin["project_id"]]
                    if pin["project_id"] == "324717":
                        # Every Jade-*.jar declares the lowercase ID in fabric.mod.json.
                        mod = "jade"
                    if profile.startswith("landmarks-"):
                        mod = {"698309": "explorify", "636540": "structory", "aKCwCJlY": "structory",
                               "783522": "structory_towers", "j3FONRYr": "structory_towers",
                               "1091632": "illagerwarship", "tUpIHo95": "illagerwarship"}[pin["project_id"]]
                    if profile.startswith("adastra-"):
                        mod = {"635042": "ad_astra", "714958": "ad_astra_giselle_addon",
                               "1028211": "common_storage_lib"}.get(pin["project_id"], mod)
                    names = {**ae, "gu7yAYhd": "computercraft", "359540": "mcwfurnitures", "1040076": "iceandfire", "1294777": "exoconfig", "943925": "ftbfiltersystem", "438495": "ftblibrary",
                             "472657": "ftbchunks", "410811": "ftbessentials", "438496": "ftbquests",
                             "438497": "ftbteams", "448231": "ftbultimine", "472659": "ftbranks",
                             "889915": "ftbxmodcompat",
                             "5IIKsxiL": "extremesoundmuffler", "XaT8sLP6": "trinkets_updated",
                             "353928": "botanypots", "411357": "botanytrees", "228525": "bookshelf", "1023259": "prickle",
                             "Ha28R6CL": "fabric-language-kotlin", "1125946": "witchery",
                             "Xbc0uyRg": "create", "dKvj0eNn": "create", "1216624": "create_dragons_plus", "688768": "create_enchantment_industry",
                             "405388": "modern_industrialization", "552758": "moderndynamics", "KZO4S4DO": "powah", "lhGA9TYQ": "architectury",
                             "gnwGOmBf": "refinedstorage_quartz_arsenal", "60kmgb0W": "rsinsertexportupgrade",
                             "jhxX1zVW": "quarryplus", "zr0QMQMo": "kotori_scala", "fLArsyMM": "kotori316_version_checker",
                             "VzR5wiLo": "refinedstorage_jei_integration",
                             "574123": "darkmodeeverywhere", "577850": "crafting_on_a_stick", "1080592": "eternal_starlight", "nU0bVIaL": "patchouli", "EltpO5cN": "lootr", "272515": "betteradvancements", "VQhDBNs8": "aeinfinitybooster", "961856": "ae2netanalyser"}
                    if profile.startswith("workbenches-"):
                        names.update({"964817": "sawmill", "499980": "moonlight", "456956": "chipped",
                                      "841890": "athena", "570073": "resourcefullib"})
                    if profile.startswith("yungs-"):
                        names["Ua7DFN59"] = "yungsapi"
                        mod = pin.get("mod", mod)
                    if profile.startswith("hamlets-"):
                        mod = pin.get("mod", mod)
                    if profile.startswith(("villages-", "villagesdata-", "villagesprod-")):
                        names["rOUBggPv"] = "supermartijn642corelib"
                        names.update({"626761": "t_and_t", "856996": "cristellib", "915115": "formations",
                                      "915324": "formationsoverworld", "918840": "formationsnether",
                                      "915531": "villagesandpillages", "1414295": "hellish_trials",
                                      "419699": "architectury", "Ua7DFN59": "yungsapi", "ZYgyPyfq": "yungsextras"})
                    if profile.startswith("pantry-"):
                        names.update({"993166": "farmersdelight", "499980": "moonlight", "412082": "supplementaries"})
                    if profile.startswith("inherited-"):
                        names.update({"1070751": "biomeswevegone", "693313": "corgilib", "962544": "ohthetreesyoullgrow",
                                      "388172": "geckolib", "kkmrDlKT": "terrablender"})
                    if profile.startswith("vessels-"):
                        names.update({"kkmrDlKT": "terrablender", "Tkikq67H": "regions_unexplored",
                                      "XaDC71GB": "lithostitched", "ccKDOlHs": "owo", "419699": "architectury",
                                      "227639": "twilightforest", "1294777": "exoconfig"})
                    if profile.startswith(("compasses-", "compasssaved-")):
                        names.update({"252848": "naturescompass", "491794": "explorerscompass", "419699": "architectury"})
                    if profile.startswith(("scriptmenus-", "macaw-", "building-", "catalogitems-", "configured-", "settinglibs-", "fzzy-", "terrain-", "editors-", "libhooks-", "worldflow-", "drawlayers-", "statuslayers-", "journey-", "glassbrush-", "camp-", "modreports-", "shrink-", "carrytools-", "lobby-", "memoryprompt-", "skyedit-", "cropguide-", "cropfood-", "moddiff-", "videomods-", "sodiumonly-", "oracle-", "displaymods-", "visualsettings-", "moonoptions-", "modoptions-")):
                        mod = pin["mod"]
                    if profile.startswith(("scriptponder-", "unified-", "jeitabs-", "milltabs-", "kinetic-", "tidetabs-", "artifactgear-", "mobgear-", "observable-", "jetpacks-", "edgelights-")) and "mod" in pin:
                        mod = pin["mod"]
                    if profile.startswith("bindings-"):
                        names.update({"250398": "controlling", "858542": "searchables",
                                      "367706": "fancymenu", "511770": "drippyloadingscreen", "938643": "melody",
                                      "561885": "justzoom", "410295": "konkrete", "J81TRJWm": "konkrete",
                                      "232131": "defaultoptions", "1099143": "keybindspurger",
                                      "296996": "rebind_narrator"})
                    if profile.startswith("enchants-"):
                        names.update({"250419": "enchdesc", "5faXoLqX": "iceberg", "1OE8wbN0": "prism",
                                      "549225": "framework"})
                    if pin["filename"] == "ponderjs-1.20.1-1.3.1.jar":
                        write_jar(path, "ponderjs", "1.3.1")
                    else:
                        write_jar(path, names.get(pin["project_id"], mod))
                    if profile == "videomods-1.21.1-fabric" and mod == "iris":
                        with ZipFile(path, "a") as jar:
                            jar.writestr("META-INF/MANIFEST.MF", "Fabric-Loom-Mixin-Remap-Type: static\r\n")
                            jar.writestr("mixins.iris.json", '{"refmap":"iris.refmap.json","client":["MixinLevelRenderer"]}')
                            mappings = {}
                            for owner, selector in fabric.IRIS_SELECTORS.items():
                                mappings[owner] = {"render": selector + "(I)V"}
                                jar.writestr(owner + ".class", fabric.selector_constant(selector))
                            jar.writestr("iris.refmap.json", json.dumps({"mappings": mappings}))
                    if profile.startswith("villagesdata-") and pin["version_id"] in client.villages.Data.RESOURCES:
                        with ZipFile(path, "a") as jar:
                            for name in client.villages.Data.RESOURCES[pin["version_id"]]:
                                jar.writestr(name, pin["version_id"])

                with (patch.object(client.pack, "hosted_paths"), patch.object(fabric, "download", stage),
                      patch.object(client.frontmenu, "configure") as layout,
                      patch.object(client, "EVIDENCE", root)):
                    mc, fixture, expected = client.prepare(profile, root)
                data = json.loads(fixture.read_bytes())
                self.assertEqual(data["loader"], "fabric")
                self.assertEqual(data["minecraft"], mc)
                self.assertEqual(data["scenario"], "compasses" if profile == "compasssaved-1.21.11-fabric"
                                 else profile.split("-")[0])
                self.assertEqual(data["runtime"]["fabric_loader"], expected["fabricloader"])
                self.assertEqual(data["runtime"]["fabric_api"], expected["fabric-api"])
                if mc == "26.1.2" and "balm" in expected:
                    self.assertEqual(expected["fabric-api"], "0.155.3+26.1.2")
                if profile.startswith("aefabric-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "jei", "mezz_config", *ae.values()})
                elif profile.startswith("aerequests-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "ae2", "merequester"})
                elif profile.startswith("create-"):
                    self.assertEqual(set(expected), {"create", "fabric-api", "fabricloader"})
                    self.assertEqual(fabric.createfly.ponder_scenes("create", mc), {"fly-press": "create:mechanical_press"})
                    plan = reference.capture_plan("create", mc, "fabric")
                    self.assertEqual((len(plan["blocks"]), len(plan["items"])), (10, 5))
                    self.assertEqual(plan["blocks"]["fly-post"], "create:red_postbox")
                elif profile.startswith("flycolor-"):
                    self.assertEqual(set(expected), {"create", "fabric-api", "fabricloader", "create_dragons_plus",
                                                     "jei", "mezz_config"})
                    release = {"1.21.11": "8799614", "26.1.2": "8799605"}[mc]
                    self.assertEqual(data["artifacts"][1]["coordinate"], "curseforge:1216624:" + release)
                    self.assertEqual(reference.blocks("flycolor", mc, loader="fabric"), {})
                    self.assertEqual(set(fabric.createfly.ponder_scenes("flycolor", mc)), {"fly-breath"})
                    self.assertEqual(set(fabric.createfly.PAGES["flycolor"]) - set(fabric.createfly.PAGES["flyjei"]),
                                     {"fly-jei-automated"})
                elif profile.startswith("flyjei-"):
                    self.assertEqual(set(expected), {"create", "fabric-api", "fabricloader", "create_dragons_plus",
                                                     "create_enchantment_industry", "jei", "mezz_config"})
                    self.assertEqual(reference.blocks("flyjei", mc, loader="fabric"), {})
                    _, base = fabric.selection(mc, "fly")
                    _, files = fabric.selection(mc, "flyjei")
                    self.assertEqual(files[:len(base)], base)
                elif profile.startswith("fly-"):
                    mods = {"create", "fabric-api", "fabricloader"}
                    scenes = {"fly-press"}
                    if mc in ("1.21.11", "26.1.2"):
                        mods.update(("create_dragons_plus", "create_enchantment_industry"))
                        scenes.update(("fly-breath", "fly-grind"))
                        self.assertEqual(fabric.createfly.PINS[mc][1]["version_id"],
                                         {"1.21.11": "8580405", "26.1.2": "8673541"}[mc])
                    self.assertEqual(set(fabric.createfly.ponder_scenes("fly", mc)), scenes)
                    self.assertEqual(set(expected), mods)
                    plan = reference.capture_plan("fly", mc, "fabric")
                    self.assertEqual(plan["items"]["fly-controller"], "create:linked_controller")
                    self.assertEqual(plan["blocks"]["fly-frog"], "create:package_frogport")
                elif profile.startswith("coven-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "witchery", "modonomicon",
                                                     "architectury", "fabric-language-kotlin", "trinkets"})
                    self.assertEqual(len(reference.blocks("coven", mc, loader="fabric")), 4)
                elif profile.startswith("mijei-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "modern_industrialization",
                                                     "cloth-config", "jei", "mezz_config"})
                    self.assertEqual(set(reference.blocks("mijei", mc, loader="fabric")), {"mi-ghost", "mi-wiremill"})
                elif profile.startswith("miaddons-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "modern_industrialization", "cloth-config",
                                                     *client.ftb.PROFILES[mc][1]})
                    self.assertEqual(set(reference.blocks("miaddons", mc, loader="fabric")),
                                     {"mi-hammer", "mi-furnace", "mi-bronze", "mi-reactor", "mi-tank"})
                elif profile.startswith("energized-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "energizedpower"})
                    blocks = reference.blocks("energized", mc, loader="fabric")
                    self.assertEqual(len(blocks), 87 if mc in ("1.20.1", "1.21.11") else 107)
                    self.assertEqual(blocks["energy-mv_transformer_1_to_n"], "energizedpower:transformer_1_to_n")
                elif profile.startswith("waystones-"):
                    extras = {"shogi"} if mc.startswith("26.") else set()
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "waystones", "balm", *extras})
                    self.assertEqual(reference.blocks("waystones", mc, loader="fabric"), {})
                    config = tomllib.loads((root / "game/config/waystones-common.toml").read_text())["inventoryButton"]
                    mode = "ANY" if mc in ("1.20.1", "1.21.1") else "any"
                    key = "warpButton" if mc == "1.20.1" else "inventoryButton"
                    self.assertEqual((config["inventoryButton"], config[key + "X"], config[key + "Y"]), (mode, 58, 60))
                elif profile.startswith("tempad-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "tempad", "resourcefullib",
                                                     "resourcefulconfig"})
                    self.assertEqual(reference.blocks("tempad", mc, loader="fabric"), {})
                elif profile.startswith(("myths-", "tamed-")):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "iceandfire", "jupiter", "uranus"})
                    if profile.startswith("myths-"):
                        self.assertEqual(reference.blocks("myths", mc, loader="fabric"), client.myths.BLOCKS)
                    else:
                        self.assertEqual(reference.blocks("tamed", mc, loader="fabric"), {})
                        self.assertEqual(len(client.tamed.mounts(mc)), 5)
                elif profile.startswith(("stellaris-", "stellarcraft-")):
                    extras = {"exoconfig"} if mc == "26.1.2" else set()
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "stellaris", "architectury",
                                                     "sky_aesthetics", "potentials", *extras})
                    if profile.startswith("stellarcraft-"):
                        self.assertEqual(reference.blocks("stellarcraft", mc, loader="fabric"), {})
                        pages = client.stellarcraft.vehicles(mc)
                        vehicles = {"st-rover", "st-lander", "st-rocket"}
                        if mc == "26.1.2":
                            for name in ("st-rover", "st-rocket"):
                                vehicles.add(name + "-cargo")
                                self.assertEqual(pages[name][-1], 47)
                                self.assertEqual(pages[name + "-cargo"], (*pages[name][:2], 65))
                        self.assertEqual(set(pages), vehicles)
                    else:
                        self.assertEqual(reference.blocks("stellaris", mc, loader="fabric")["st-antenna"], "stellaris:antenna")
                elif profile.startswith(("oritech-", "oriparts-")):
                    extras = {"jei", "mezz_config"} if profile.startswith("oriparts-") else set()
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "oritech", "athena",
                                                     "geckolib", "architectury", "forgeconfigapiport", *extras})
                    if profile.startswith("oriparts-"):
                        routes = reference.capture_plan("oriparts", mc, "fabric")
                        self.assertEqual(routes["blocks"]["ori-modifier"], "oritech:augment_application_block")
                        self.assertEqual(routes["blocks"]["ori-filter"], "oritech:item_filter_block")
                    else:
                        routes = reference.capture_plan("oritech", mc, "fabric")
                        self.assertEqual(routes["blocks"]["ori-fragment_forge_block"], "oritech:fragment_forge_block")
                elif profile.startswith("circuitry-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "redstonepen"})
                    self.assertTrue(data["artifacts"][0]["coordinate"].startswith("curseforge:461710:"))
                elif profile.startswith("bumblezone-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "the_bumblezone", "midnightlib"})
                    self.assertTrue(data["artifacts"][0]["coordinate"].startswith("curseforge:363949:"))
                    if mc == "26.1.2":
                        self.assertEqual(expected["fabric-api"], fabric.MCJTY_API[mc])
                elif profile.startswith("aether-"):
                    extras = {"accessories", "cloth-config", "sodium", "indium"} if mc == "1.20.1" else {"owo"}
                    self.assertEqual(bool(fabric.launch_args(profile)), mc == "1.20.1")
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "aether", *extras})
                    self.assertTrue(data["artifacts"][0]["coordinate"].startswith("curseforge:255308:"))
                elif profile.startswith("dank-"):
                    required = {"fabric-api", "fabricloader", "dankstorage"}
                    if mc == "1.21.1":
                        required.add("cloth-config")
                    if mc in ("1.20.1", "26.1.2"):
                        required.add("forgeconfigapiport")
                    self.assertEqual(set(expected), required)
                    self.assertTrue(data["artifacts"][0]["coordinate"].startswith("curseforge:335673:"))
                elif profile.startswith("aeworn-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "ae2", "cloth-config", "ae2wtlib", "trinkets"})
                    self.assertEqual(client.aeworn.frames(mc), {"ae2-worn-open", "ae2-wt-withdraw", "ae2-wt-deposit"})
                    self.assertIn("ae2-worn-reopened-authority", client.aeworn.checks(mc))
                    self.assertEqual(set(client.aeworn.switches(mc)),
                                     {"ae2-wut-crafting", "ae2-wut-encoding", "ae2-wut-access"})
                elif profile.startswith("aenet-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "ae2", "glodium", "cloth-config",
                                                     "aeinfinitybooster", "ae2netanalyser"})
                    self.assertEqual(data["artifacts"][-1]["coordinate"], "curseforge:961856:5266839")
                elif profile.startswith(("refined-", "rsroutes-", "rsaddons-", "rstiers-", "steps-")):
                    required = {"fabric-api", "fabricloader", "refinedstorage"}
                    if profile.startswith("steps-"):
                        required.update({"stepcrafter", "cloth-config"})
                        self.assertEqual(data["artifacts"][-1]["coordinate"], "curseforge:1398054:" + fabric.STEP_CRAFTER[mc][0])
                    if profile.startswith("rstiers-"):
                        required.update({"refinedstorage_quartz_arsenal", "cloth-config", "cabletiers", "universalgrid",
                                         "interdimensionalwirelesstransmitter"})
                    if profile.startswith("rsaddons-"):
                        required.update({"refinedstorage_quartz_arsenal", "refinedflowanalytics", "cloth-config",
                                         "refinedfluidsubstitution", "rsinsertexportupgrade", "jei", "mezz_config",
                                         "refinedstorage_jei_integration"})
                    self.assertEqual(set(expected), required)
                    release = {"1.21.1": "PMoDGaFz", "26.1.2": "kRu67Bk2"}[mc]
                    self.assertEqual(data["artifacts"][0]["coordinate"], f"maven.modrinth:KDvYkUg3:{release}")
                elif profile.startswith("reborn-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "chisel", "cryonicconfig", "architectury"})
                    self.assertTrue(all(entry["coordinate"].startswith("curseforge:") for entry in data["artifacts"]))
                elif profile.startswith("transmog-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "transmog"})
                    self.assertEqual(reference.blocks("transmog", mc, loader="fabric"),
                                     {"transmog-table": "transmog:transmogrification_table"})
                    self.assertEqual(len(data["artifacts"]), 1)
                    self.assertTrue(data["artifacts"][0]["coordinate"].startswith("curseforge:848032:"))
                    if mc == "26.3":
                        self.assertEqual(expected["fabricloader"], "0.20.1")
                elif profile.startswith("adastra-"):
                    storage = "botarium" if mc == "1.20.1" else "common_storage_lib"
                    self.assertEqual(set(expected), {"ad_astra", "ad_astra_giselle_addon", storage,
                                                     "resourcefulconfig", "resourcefullib", "fabricloader", "fabric-api"})
                    routes = reference.capture_plan("adastra", mc, "fabric")
                    self.assertEqual(len(routes["blocks"]), 15)
                    self.assertEqual(routes["blocks"]["gis-rocket_sensor"], "ad_astra_giselle_addon:rocket_sensor")
                elif profile.startswith("rftools-"):
                    self.assertEqual(set(expected), {"rftoolsbase", "rftoolspower", "rftoolsstorage",
                                                     "rftoolsutility", "rftoolsbuilder", "xnet", "mcjtylib",
                                                     "fabric-api", "fabricloader", "forgeconfigapiport"})
                    self.assertEqual(expected["fabric-api"], fabric.MCJTY_API[mc])
                    routes = reference.capture_plan("rftools", mc, "fabric")
                    self.assertEqual(routes["blocks"]["rf-advanced_connector"], "xnet:advanced_connector")
                    self.assertEqual(routes["blocks"]["rf-screen"], "rftoolsutility:screen")
                elif profile.startswith("amendments-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "amendments", "moonlight"})
                elif profile.startswith("ftb-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "ftbranks", "ftbxmodcompat",
                                                     "jei", "mezz_config", *client.ftb.PROFILES[mc][1]})
                    self.assertEqual(sum(pin["filename"] == f"ftb-xmod-compat-fabric-{client.ftb.XMOD[mc]}.jar"
                                         for pin in data["artifacts"]), 1)
                    self.assertEqual(sum(pin["filename"] == f"ftb-ranks-fabric-{client.ftb.RANKS[mc]}.jar"
                                         for pin in data["artifacts"]), 1)
                elif profile.startswith("fts-"):
                    required = {"fabric-api", "fabricloader", "ftbfiltersystem", "jei", "mezz_config"}
                    if mc != "1.20.1":
                        required.add("ftblibrary")
                    if mc != "26.1.2":
                        required.add("architectury")
                    self.assertEqual(set(expected), required)
                elif profile.startswith("flow-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "moderndynamics"})
                    self.assertEqual(data["artifacts"][0]["coordinate"], "curseforge:552758:4760048")
                elif profile.startswith("uncraft-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "twilightforest"})
                    self.assertEqual(len(data["artifacts"]), 1)
                    self.assertTrue(data["artifacts"][0]["coordinate"].startswith("curseforge:227639:"))
                    plan = reference.capture_plan("uncraft", mc, "fabric")
                    self.assertEqual(plan["blocks"], {
                        "tf-uncraft": "twilightforest:uncrafting_table",
                        "tf-casket": "twilightforest:keepsake_casket",
                        "tf-skull": "twilightforest:skull_chest",
                    })
                elif profile.startswith("classicpipes-"):
                    self.assertEqual(set(expected), {"classicpipes", "fabric-api", "fabricloader"})
                    routes = reference.capture_plan("classicpipes", mc, "fabric")
                    self.assertEqual(len(routes["blocks"]), 11)
                    self.assertEqual(routes["blocks"]["classic-request"], "classicpipes:request_pipe")
                elif profile.startswith("workbenches-"):
                    provided = {"fabric-api", "fabricloader", "sawmill", "moonlight"}
                    if mc != "26.1.2":
                        provided.update(("chipped", "athena", "resourcefullib"))
                    self.assertEqual(set(expected), provided)
                    routes = reference.blocks("workbenches", mc, loader="fabric")
                    self.assertEqual(routes["host-sawmill"], "sawmill:sawmill")
                    self.assertEqual(len(routes), 8 if "chipped" in provided else 1)
                elif profile.startswith("pantry-"):
                    required = {"fabric-api", "fabricloader", "farmersdelight"}
                    if mc in ("1.20.1", "1.21.1", "26.1.2"):
                        required.update({"supplementaries", "moonlight"})
                    self.assertEqual(set(expected), required)
                    mapped = [artifact["loomMod"] for artifact in data["artifacts"] if "loomMod" in artifact]
                    self.assertEqual(mapped, ["farmersdelight"] if mc in ("1.21.1", "1.21.11") else [])
                    routes = reference.blocks("pantry", mc, loader="fabric")
                    self.assertEqual(routes["host-rice"], "farmersdelight:cooking_pot")
                    self.assertEqual("host-supp-cannon" in routes, "supplementaries" in required)
                elif profile.startswith("hosted-"):
                    required = {"fabric-api", "fabricloader", "botanypots", "botanytrees", "bookshelf"}
                    if mc == "1.21.1":
                        required.add("prickle")
                    self.assertEqual(set(expected), required)
                    self.assertEqual(set(reference.blocks("hosted", mc, loader="fabric")), {"host-pot", "host-hopper", "host-oak"})
                    self.assertEqual(client.hosted.slots("host-hopper", mc), 50 if mc == "1.20.1" else 51)
                    self.assertEqual(client.hosted.slots("host-oak", mc), 50 if mc == "1.20.1" else 51)
                elif profile.startswith("quarry-"):
                    required = {"quarryplus", "fabric-api", "fabricloader", "kotori_scala", "kotori316_version_checker"}
                    if mc == "1.20.1":
                        required.add("cloth-config")
                    self.assertEqual(set(expected), required)
                    routes = reference.capture_plan("quarry", mc, "fabric")
                    self.assertIn("quarry-quarry", routes["blocks"])
                    self.assertNotIn("quarry-quarry_module", routes["blocks"])
                    self.assertEqual(bool(routes["items"]), mc != "1.20.1")
                elif profile.startswith("esm-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "extremesoundmuffler"})
                elif profile.startswith("trashslot-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "trashslot", "balm"})
                elif profile.startswith("tweaks-"):
                    mods = {"fabric-api", "fabricloader", "craftingtweaks", "balm"}
                    if mc == "1.20.1":
                        mods.add("ae2")
                    self.assertEqual(set(expected), mods)
                    self.assertEqual(reference.blocks("tweaks", mc, loader="fabric"),
                                     {"table-workbench": "minecraft:crafting_table"})
                elif profile.startswith("essentials-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "inventoryessentials", "balm"})
                    self.assertEqual(reference.blocks("essentials", mc, loader="fabric"), {"essentials-chest": "minecraft:chest"})
                elif profile.startswith("refurbished-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "refurbished_furniture", "framework"})
                    plan = reference.capture_plan("refurbished", mc, "fabric")
                    self.assertEqual(plan["blocks"], client.appliances.BLOCKS | client.workshop.BLOCKS
                                     | {name: block for name, (block, _) in client.refurbished.STORAGE.items()})
                    self.assertEqual(client.refurbished.STORAGE["furniture-oak_mail_box"][1], "minecraft:generic_9x1")
                    self.assertEqual(client.refurbished.STORAGE["furniture-light_fridge"][1], "minecraft:generic_9x3")
                    self.assertIn("categories-reload", client.refurbished.CHECKS)
                    self.assertNotIn("appliance-stove-book", client.refurbished.FRAMES)
                elif profile.startswith(("farming-", "kitchen-", "cookbook-")):
                    target = "farmingforblockheads" if profile.startswith("farming-") else "cookingforblockheads"
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", target, "balm"})
                elif profile.startswith("lantern-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "torchmaster", "owo"})
                elif profile.startswith("colorwheel-"):
                    self.assertEqual(bool(fabric.launch_args(profile)), mc == "1.20.1")
                    mods = {"fabric-api", "fabricloader", "flywheel", "colorwheel", "iris", "sodium"}
                    if mc == "1.20.1":
                        mods.add("indium")
                    self.assertEqual(set(expected), mods)
                elif profile.startswith("yungs-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "cloth-config", "yungsapi",
                                     "betterdeserttemples", "betterdungeons", "betterendisland", "betterjungletemples",
                                     "bettermineshafts", "betterfortresses", "betteroceanmonuments", "betterstrongholds",
                                     "betterwitchhuts"})
                elif profile.startswith("living-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "livingthings"})
                elif profile.startswith("jade-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "jade"})
                    self.assertEqual("jade-pin" in client.jade.screens(mc), mc not in ("1.20.1", "1.21.1"))
                elif profile.startswith("fzzy-"):
                    components = {"fabric-api", "fabricloader", "fzzy_config", "fabric-language-kotlin"}
                    if mc.startswith("1."):
                        components.update(("blue_endless_jankson", "net_peanuuutz_tomlkt_tomlkt-jvm",
                                           "fabric-permissions-api-v0"))
                        self.assertEqual(expected["fabric-permissions-api-v0"], "0.6.1" if mc == "1.21.11" else "0.3.1")
                    self.assertEqual(set(expected), components)
                    mapped = [artifact["loomMod"] for artifact in data["artifacts"] if "loomMod" in artifact]
                    self.assertEqual(mapped, ["fzzy_config"] if mc.startswith("1.") else [])
                    self.assertEqual(fabric.launch_args(profile),
                                     ["-Pkotlin.stdlib.default.dependency=false"] if mapped else [])
                elif profile.startswith("artifactgear-"):
                    modules = {"fabric-api", "fabricloader", "modmenu", "artifacts", "cloth-config"}
                    if mc == "1.20.1":
                        modules.update(("trinkets", "architectury"))
                    elif mc == "1.21.1":
                        modules.update(("accessories", "owo"))
                    self.assertEqual(set(expected), modules)
                elif profile.startswith("observable-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "architectury", "observable",
                                                     "fabric-language-kotlin"})
                elif profile.startswith("mobgear-"):
                    modules = {"fabric-api", "fabricloader", "modmenu", "creeperoverhaul",
                               "geckolib", "resourcefulconfig", "resourcefullib"}
                    if mc == "1.20.1":
                        modules.add("endermanoverhaul")
                    self.assertEqual(set(expected), modules)
                elif profile.startswith("jetpacks-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "iron-jetpacks",
                                                     "architectury", "autoconfig1u", "cloth-config"})
                elif profile.startswith("edgelights-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "simplylight"})
                elif profile.startswith("moonoptions-"):
                    modules = {"fabric-api", "fabricloader", "modmenu", "moonlight", "dummmmmmy"}
                    if mc.startswith("1."):
                        modules.update(("deeperdarker", "owo"))
                    if mc == "1.20.1":
                        modules.add("cloth-config")
                    self.assertEqual(set(expected), modules)
                    self.assertEqual(reference.blocks("moonoptions", mc, loader="fabric"), {})
                elif profile.startswith("visualsettings-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "modernfix", "modmenu"})
                    self.assertEqual(reference.blocks("visualsettings", mc, loader="fabric"), {})
                elif profile.startswith("displaymods-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "modelfix", "modmenu",
                                                     "yet_another_config_lib_v3"})
                    self.assertEqual(reference.blocks("displaymods", mc, loader="fabric"), {})
                elif profile.startswith("modoptions-"):
                    modules = {"fabric-api", "fabricloader", "modmenu", "getittogetherdrops",
                               "variantsandventures", "yet_another_config_lib_v3", "tinymultiblocklib"}
                    if mc.startswith("1."):
                        modules.add("cloth-config")
                    if mc != "1.21.11":
                        modules.add("forgeconfigapiport")
                    self.assertEqual(set(expected), modules)
                    self.assertEqual(reference.blocks("modoptions", mc, loader="fabric"), {})
                elif profile.startswith("unified-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "jei", "mezz_config", "almostunified"})
                    self.assertEqual(reference.blocks("unified", mc, loader="fabric"), {})
                elif profile.startswith("tidetabs-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "create", "jei", "mezz_config",
                                                     "create_aquatic_ambitions"})
                    self.assertIn("h2HgGyvA", {pin["version_id"] for pin in fabric.selection(mc, "tidetabs")[1]})
                    self.assertEqual(reference.blocks("tidetabs", mc, loader="fabric"), {})
                elif profile.startswith("dragonworks-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "create", "jei", "mezz_config",
                                                     "create_dragons_plus", "create_enchantment_industry"})
                    self.assertEqual(reference.blocks("dragonworks", mc, loader="fabric"), {})
                elif profile.startswith("kinetic-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "create", "jei", "mezz_config",
                                                     "supermartijn642corelib", "supermartijn642configlib", "fusion",
                                                     "rechiseled", "rechiseledcreate", "copycats", "bellsandwhistles"})
                    self.assertEqual(reference.blocks("kinetic", mc, loader="fabric"), {})
                elif profile.startswith("milltabs-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "create", "jei", "mezz_config",
                                                     "createaddition"})
                    self.assertEqual(reference.blocks("milltabs", mc, loader="fabric"), {})
                elif profile.startswith("jeitabs-"):
                    components = {"fabric-api", "fabricloader", "jei", "mezz_config", "justenoughprofessions",
                                  "justenoughbreeding"}
                    if mc in ("1.21.1", "26.1.2", "26.2"):
                        components.update(("justenoughrecipesharing", "cloth-config"))
                    self.assertEqual(set(expected), components)
                    self.assertEqual(reference.blocks("jeitabs", mc, loader="fabric"), {})
                elif profile.startswith("memoryprompt-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "memorysettings", "cupboard"})
                    self.assertEqual(reference.blocks("memoryprompt", mc, loader="fabric"), {})
                elif profile.startswith("oracle-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "oracle_index", "architectury"})
                    self.assertEqual(reference.blocks("oracle", mc, loader="fabric"), {})
                elif profile.startswith("moddiff-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "crash_assistant"})
                    self.assertEqual(reference.blocks("moddiff", mc, loader="fabric"), {})
                elif profile.startswith("cropfood-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "croptopia", "epherolib"})
                    self.assertEqual(reference.blocks("cropfood", mc, loader="fabric"), {})
                elif profile.startswith("cropguide-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "croptopia", "epherolib", "patchouli"})
                    self.assertEqual(reference.blocks("cropguide", mc, loader="fabric"), {})
                elif profile.startswith("sodiumonly-"):
                    self.assertEqual(expected["fabricloader"], "0.20.1")
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "sodium", "sodium-extra"})
                    self.assertEqual(reference.blocks("sodiumonly", mc, loader="fabric"), {})
                elif profile.startswith("videomods-"):
                    self.assertEqual(bool(fabric.launch_args(profile)), mc == "1.20.1")
                    self.assertEqual(expected["fabricloader"], "0.20.1")
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "sodium", "sodium-extra",
                                                     "iris", "iris_search", "euphoria_patcher"})
                    self.assertEqual(reference.blocks("videomods", mc, loader="fabric"), {})
                    if mc == "1.21.1":
                        iris, = (pin for pin in data["artifacts"] if pin.get("loomMod") == "iris")
                        with ZipFile(iris["path"]) as raw, ZipFile(iris["loomInput"]) as prepared:
                            self.assertEqual(raw.namelist(), prepared.namelist())
                            for member in raw.namelist():
                                expected_bytes = raw.read(member)
                                if member.endswith(".class"):
                                    expected_bytes = fabric.selector_constant(fabric.IRIS_SELECTORS[member[:-6]] + "(I)V")
                                self.assertEqual(prepared.read(member), expected_bytes)
                elif profile.startswith("skyedit-"):
                    modules = {"fabric-api", "fabricloader", "sky_aesthetics"}
                    if mc != "1.21.1":
                        modules.update(("modmenu", "exoconfig"))
                    self.assertEqual(set(expected), modules)
                    self.assertEqual(reference.blocks("skyedit", mc, loader="fabric"), {})
                elif profile.startswith("lobby-"):
                    modules = {"fabric-api", "fabricloader", "authme", "bcc"}
                    if mc == "1.21.1":
                        modules.add("forgeconfigapiport")
                    modules.update({"cloth-config"} if mc == "1.20.1" else {"resourcefulconfig", "resourcefullib"})
                    self.assertEqual(set(expected), modules)
                    self.assertEqual(reference.blocks("lobby", mc, loader="fabric"), {})
                elif profile.startswith("carrytools-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "tiab"})
                    self.assertEqual(reference.blocks("carrytools", mc, loader="fabric"), {})
                elif profile.startswith("shrink-"):
                    modules = {"fabric-api", "fabricloader", "shrink", "polylib"}
                    if mc.startswith("1."):
                        modules.add("architectury")
                    self.assertEqual(set(expected), modules)
                    self.assertEqual(reference.blocks("shrink", mc, loader="fabric"), {})
                elif profile.startswith("modreports-"):
                    modules = {"fabric-api", "fabricloader", "spark", "connectivity", "cupboard"}
                    if mc in ("1.20.1", "1.21.1"):
                        modules.update(("bwncr", "cloth-config"))
                    if mc not in ("1.20.1", "1.21.11"):
                        modules.add("incontrol")
                    self.assertEqual(set(expected), modules)
                    if mc == "1.21.1":
                        self.assertEqual(expected["fabric-api"], "0.116.14+1.21.1")
                    if mc in fabric.MCJTY_API:
                        self.assertEqual(expected["fabric-api"], fabric.MCJTY_API[mc])
                    self.assertEqual(reference.blocks("modreports", mc, loader="fabric"), {})
                elif profile.startswith("camp-"):
                    modules = {"fabric-api", "fabricloader", "repurposed_structures", "midnightlib", "modmenu"}
                    if mc != "26.3":
                        modules.add("comforts")
                    self.assertEqual(set(expected), modules)
                    if mc == "1.21.1":
                        self.assertEqual(expected["fabric-api"], "0.116.14+1.21.1")
                    self.assertEqual(reference.blocks("camp", mc, loader="fabric"), {})
                elif profile.startswith("glassbrush-"):
                    self.assertEqual(mc, "1.21.1")
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "glassential", "fusion"})
                    self.assertEqual(reference.blocks("glassbrush", mc, loader="fabric"), {})
                elif profile.startswith("journey-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "journeymap"})
                    self.assertEqual(reference.blocks("journey", mc, loader="fabric"), {})
                elif profile.startswith("statuslayers-"):
                    components = {"fabric-api", "fabricloader", "modmenu"}
                    if mc == "1.21.11":
                        # Require re-evaluation on any new publisher release.
                        broken, = client.statuslayers.catalogfiles.inputs(mc, "fabric", {"spider-overhaul": "spider-overhaul"},
                                                             {"1Utnq2NN": "SpiderOverhaul-0.1.0-Fabric-v1.21.jar"}, ("Native",))
                        self.assertEqual(broken["version_id"], "1Utnq2NN")
                    else:
                        components.update(("spider-overhaul", "cloth-config"))
                    if mc != "26.3":
                        components.add("colorfulhearts")
                    self.assertEqual(set(expected), components)
                    self.assertEqual(reference.blocks("statuslayers", mc, loader="fabric"), {})
                elif profile.startswith("drawlayers-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "modmenu", "geckolib",
                                                     "immediatelyfast", "notenoughanimations"})
                    self.assertEqual(reference.blocks("drawlayers", mc, loader="fabric"), {})
                elif profile.startswith("worldflow-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "terrablender", "lmft", "yeetusexperimentus"})
                    self.assertEqual(reference.blocks("worldflow", mc, loader="fabric"), {})
                elif profile.startswith("libhooks-"):
                    components = {"fabric-api", "fabricloader", "polylib",
                                  "octolib" if mc in ("1.20.1", "1.21.1") else "shatterlib"}
                    if mc.startswith("1."):
                        components.update(("architectury", "corgilib"))
                    if mc != "26.2":
                        components.add("monolib")
                    self.assertEqual(set(expected), components)
                    self.assertEqual(set(reference.blocks("libhooks", mc, loader="fabric")), set())
                elif profile.startswith("terrain-"):
                    components = {"fabric-api", "fabricloader", "tectonic", "terralith", "lithostitched",
                                  "underground_villages", "modmenu",
                                  "cloth-config" if mc.startswith("1.") else "forgeconfigapiport"}
                    if mc in ("26.1.2", "26.3"):
                        components.add("underwater_village")
                    if mc in ("1.21.1", "26.1.2", "26.2"):
                        components.add("apollib")
                    if mc in ("1.21.1", "26.1.2"):
                        components.add("regions_unexplored")
                    self.assertEqual(set(expected), components)
                    self.assertEqual(set(reference.blocks("terrain", mc, loader="fabric")), set())
                elif profile.startswith("scriptponder-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "create", "ponderjs", "kubejs",
                                                     "rhino", "architectury"})
                    self.assertEqual(expected["ponderjs"], "1.3.1")
                    self.assertIn("ponderjs-1.20.1-1.3.1.jar", {pin["filename"] for pin in data["artifacts"]})
                    self.assertTrue((root / "game/kubejs/client_scripts/siu.js").is_file())
                    self.assertEqual(reference.blocks("scriptponder", mc, loader="fabric"), {})
                elif profile.startswith("scriptmenus-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "kubejs", "rhino", "architectury"})
                    self.assertEqual(reference.blocks("scriptmenus", mc, loader="fabric"), {})
                elif profile.startswith("editors-"):
                    if mc in ("26.2", "26.3"):
                        self.assertEqual(expected["fabricloader"], "0.20.1")
                    components = {"fabric-api", "fabricloader", "cristellib", "t_and_t", "modmenu",
                                  "cobweb", "valhelsia_core"}
                    if mc != "1.21.11":
                        components.add("epherolib")
                    if mc != "1.20.1":
                        components.update(("cyclopscore", "cloth-config"))
                    else:
                        components.add("valkyrielib")
                    if mc != "1.21.11":
                        components.add("jupiter")
                    self.assertEqual(set(expected), components)
                elif profile.startswith("settinglibs-"):
                    components = {"fabric-api", "fabricloader", "resourcefullib", "resourcefulconfig",
                                  "cupboard", "modmenu", "tempad" if mc == "1.20.1" else "exoconfig"}
                    if mc != "1.21.11":
                        components.add("clickadv")
                    self.assertEqual(set(expected), components)
                elif profile.startswith("configured-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "configured", "framework",
                                                     "refurbished_furniture", "modmenu"})
                elif profile.startswith("bindings-"):
                    components = {"fabric-api", "fabricloader", "controlling", "searchables", "balm", "defaultoptions",
                                  "justzoom", "konkrete", "fancymenu", "drippyloadingscreen", "melody"}
                    lock = client.pack.read_lock("atm10" if mc.startswith("1.") else "atm11")
                    layout.assert_called_once_with(lock, root / "game")
                    self.assertEqual(data["frontLayout"], lock["export"])
                    if mc in ("1.20.1", "1.21.1", "26.1.2"):
                        components.add("keybindspurger")
                    if mc == "1.21.1":
                        components.update(("mcjtylib", "forgeconfigapiport"))
                        self.assertEqual(expected["fabric-api"], "0.116.6+1.21.1")
                    if mc in ("1.20.1", "1.21.1", "1.21.11", "26.1.2"):
                        components.add("rebind_narrator")
                    self.assertEqual(set(expected), components)
                    config = root / "game/config/defaultoptions/keybindings.txt"
                    self.assertEqual(config.read_text(), "key_key.jump:key.keyboard.j\n")
                    self.assertEqual(data["configuredKeys"], config.read_text())
                elif profile.startswith("enchants-"):
                    components = {"fabric-api", "fabricloader", "enchdesc", "prism", "iceberg"}
                    if mc != "1.21.11":
                        components.add("bookshelf")
                    if mc != "1.20.1":
                        components.add("prickle")
                    if mc == "26.3":
                        components.add("framework")
                    self.assertEqual(set(expected), components)
                elif profile.startswith("nutrition-"):
                    components = {"fabric-api", "fabricloader", "appleskin"}
                    if mc == "1.20.1":
                        components.update({"overloadedarmorbar", "jade"})
                    self.assertEqual(set(expected), components)
                elif profile.startswith(("compasses-", "compasssaved-")):
                    components = {"fabric-api", "fabricloader", "naturescompass", "explorerscompass"}
                    config = root / "game/config/naturescompass.json"
                    if profile.startswith("compasssaved-"):
                        self.assertEqual(json.loads(config.read_bytes()), data["savedCompass"])
                        self.assertEqual(client.compasses.verify_saved(root / "game"),
                                         {"minecraft:desert": 2, "minecraft:*caves": 3})
                    else:
                        self.assertFalse(config.exists())
                    if mc.startswith("26."):
                        components.add("architectury")
                    self.assertEqual(set(expected), components)
                elif profile.startswith("elevators-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "elevatorid", "forgeconfigapiport"})
                elif profile.startswith("hamlets-"):
                    mods = {"fabric-api", "fabricloader", "ctov", "lithostitched", "wits"}
                    if mc == "26.3":
                        self.assertEqual(expected["fabric-api"], "0.170.0+26.3")
                    if mc.startswith("26."):
                        mods.add("cloth-config")
                    if mc in ("1.21.1", "26.3"):
                        mods.add("architectury")
                    if mc in ("1.20.1", "1.21.1", "26.3"):
                        mods.add("mostructures")
                    if mc in ("1.20.1", "1.21.1"):
                        mods.add("dungeons_arise")
                    self.assertEqual(set(expected), mods)
                elif profile.startswith("villagesdata-"):
                    mods = {"fabric-api", "fabricloader", "t_and_t", "cristellib", "villagesandpillages"}
                    if mc == "26.1.2":
                        mods.update({"yungsapi", "yungsextras", "cloth-config", "hellish_trials"})
                    self.assertEqual(set(expected), mods)
                    self.assertEqual(len(data["resources"]), 3)
                    for entry in data["resources"]:
                        self.assertEqual((root / "game/village-data" / entry["path"]).read_text(), entry["file"])
                elif profile.startswith(("villages-", "villagesprod-")):
                    if profile.startswith("villagesprod-"):
                        runtime, release = fabric.selection(mc, "villagesprod")
                        baseline, dev = fabric.selection(mc, "villages")
                        self.assertEqual(runtime, baseline)
                        if mc == "1.20.1":
                            self.assertIn(client.villages.PINS["4862075"], dev)
                            dev = [client.villages.PINS["6789355"] if pin["version_id"] == "4862075" else pin
                                   for pin in dev]
                        self.assertEqual(release, dev)
                    mods = {"fabric-api", "fabricloader", "t_and_t", "cristellib", "formations",
                            "formationsoverworld", "formationsnether", "villagesandpillages", "supermartijn642corelib"}
                    if mc in ("1.20.1", "1.21.1", "26.1.2"):
                        mods.update({"yungsapi", "yungsextras", "cloth-config", "hellish_trials"})
                    if mc == "1.21.1":
                        mods.add("architectury")
                        self.assertEqual(expected["fabric-api"], "0.116.14+1.21.1")
                    self.assertEqual(set(expected), mods)
                    self.assertNotIn("crawl-treasure", client.villages.sites(mc, True))
                elif profile.startswith("discoveries-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "moogs_structures", "mns",
                                                     "mes", "mss", "mvs", "nullscape"})
                elif profile.startswith("landmarks-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "explorify", "structory",
                                                     "structory_towers", "illagerwarship"})
                elif profile.startswith("disenchant-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "disenchanting_table", "monolib"})
                    self.assertEqual(reference.blocks("disenchant", mc, loader="fabric"), client.disenchant.blocks(mc))
                elif profile.startswith("cc-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "computercraft"})
                    self.assertEqual(reference.blocks("cc", mc, loader="fabric"), client.cc.BLOCKS)
                    pin = client.cc.PINS[mc]["fabric"]
                    self.assertEqual(data["artifacts"][0]["coordinate"], f"maven.modrinth:gu7yAYhd:{pin['version_id']}")
                elif profile.startswith("decor-"):
                    mods = {"fabric-api", "fabricloader", "mcwfurnitures", "storagedelight"}
                    if mc in ("1.20.1", "1.21.1"):
                        mods.update({"handcrafted", "resourcefullib"})
                    self.assertEqual(set(expected), mods)
                    blocks = reference.blocks("decor", mc, loader="fabric")
                    self.assertEqual(blocks["furniture-macaw"], "mcwfurnitures:oak_drawer_counter")
                    self.assertEqual("furniture-oven" in blocks, "handcrafted" in mods)
                    self.assertEqual(blocks["furniture-delight"], "storagedelight:oak_drawer")
                    self.assertEqual("furniture-delight-pale" in blocks, mc not in ("1.20.1", "1.21.1"))
                elif profile.startswith("disposal-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "supermartijn642corelib",
                                                     "supermartijn642configlib", "trashcans", "wirelesschargers"})
                    self.assertEqual(reference.blocks("disposal", mc, loader="fabric"), client.disposal.BLOCKS)
                elif profile.startswith("darkmode-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "darkmodeeverywhere"})
                    self.assertFalse((root / "game/config/darkmodeeverywhere-client.toml").exists())
                elif profile.startswith("sticks-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "crafting_on_a_stick"})
                    self.assertIn("stick-wheel", client.sticks.coverage(mc)[0])
                    self.assertIn("stick-exact-grid-restored", client.sticks.coverage(mc)[1])
                    self.assertIn("stick-grid-returned", client.sticks.coverage("1.20.1")[1])
                    self.assertNotIn("stick-wheel", client.sticks.coverage("1.20.1")[0])
                elif profile.startswith("starlight-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "eternal_starlight"})
                    self.assertEqual(data["runtime"]["fabric_api"], "0.116.6+1.21.1")
                    self.assertEqual(reference.blocks("starlight", mc, loader="fabric"), client.starlight.BLOCKS)
                elif profile.startswith("wearables-"):
                    self.assertFalse(fabric.launch_args(profile))
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "accessories",
                                                     "cloth-config" if mc == "1.20.1" else "owo"})
                    release = "mee7rWXz" if mc == "1.20.1" else "YZ9RWTNl"
                    self.assertEqual(data["artifacts"][0]["coordinate"], "maven.modrinth:jtmvUHXj:" + release)
                    self.assertEqual(reference.blocks("wearables", mc, loader="fabric"), {})
                    self.assertNotIn("wearables-curios", client.wearables.native(mc, expected))
                elif profile.startswith("building-"):
                    modules = {"fabric-api", "fabricloader", "measurements", "bridgingmod", "yet_another_config_lib_v3", "modmenu",
                               "cloth-config"}
                    if mc.startswith("26."):
                        modules.add("forgeconfigapiport")
                    release = client.building.MOD_MENU[mc][1]
                    self.assertIn(f"modmenu-{release}.jar", {file["filename"] for file in data["artifacts"]})
                    if mc == "26.1.2":
                        self.assertEqual(release, "18.0.2")
                    if mc != "1.20.1":
                        modules.add("additional_lights")
                    self.assertEqual(set(expected), modules)
                    self.assertEqual(reference.blocks("building", mc, loader="fabric"), {})
                elif profile.startswith("catalogitems-"):
                    modules = {"fabric-api", "fabricloader", "supermartijn642corelib", "deimos", "fusion",
                               "connectedglass", "factory_blocks", "laserbridges"}
                    if mc == "26.2":
                        self.assertEqual(expected["fabricloader"], "0.20.1")
                    if mc not in ("1.20.1", "1.21.11"):
                        modules.add("repeatable_trial_vaults")
                    if mc in ("1.20.1", "1.21.1"):
                        modules.add("architectury")
                    self.assertEqual(set(expected), modules)
                    self.assertEqual(reference.blocks("catalogitems", mc, loader="fabric"), {})
                    pack = root / "game/resourcepacks/siu-fusion-check/pack.mcmeta"
                    self.assertEqual(json.loads(pack.read_bytes()), data["packMetadata"])
                    self.assertEqual(data["packMetadata"]["fusion"], {"minimum_version": "99.0.0"})
                elif profile.startswith("macaw-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", *client.macaw.PROJECTS.values()})
                    self.assertEqual(len(data["artifacts"]), 10)
                    self.assertEqual(reference.blocks("macaw", mc, loader="fabric"), {})
                elif profile.startswith("vessels-"):
                    dependencies = {
                        "1.20.1": {"deeperdarker", "regions_unexplored", "terrablender", "owo", "forgeconfigapiport"},
                        "1.21.1": {"deeperdarker", "regions_unexplored", "lithostitched", "owo",
                                   "witchery", "eternal_starlight", "fabric-language-kotlin", "trinkets", "architectury",
                                   "modonomicon"},
                        "26.1.2": {"regions_unexplored", "lithostitched", "twilightforest", "stellaris",
                                   "architectury", "sky_aesthetics", "potentials", "exoconfig"},
                        "26.2": {"twilightforest"},
                    }
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader"} | dependencies[mc])
                    woods = client.vessels.WOODS[mc, "fabric"]
                    catalog, required = client.vessels.catalog(mc, "fabric")
                    self.assertNotIn("baobab-filter", catalog)
                    self.assertEqual("regions_unexplored-editor" in required, "regions_unexplored" in expected)
                    frames = client.vessels.native(mc, woods)
                    if mc == "1.21.1":
                        self.assertNotIn("canopy", woods)
                        self.assertEqual(frames["alder-hanging"], "net.minecraft.client.gui.screens.inventory.SignEditScreen")
                        frames.update(client.vessels.native(mc, ("canopy",)))
                    self.assertEqual("transmitter-return" in frames, "deeperdarker" in expected)
                    self.assertEqual(len(frames), {"1.20.1": 14, "1.21.1": 31, "26.1.2": 15, "26.2": 5}[mc])
                    checks = client.vessels.checks(mc, woods, "fabric")
                    self.assertEqual("boats-alder-plain" in checks, mc == "1.21.1")
                    self.assertEqual("transmitter-distance" in checks, "deeperdarker" in expected)
                    self.assertEqual("transmitter-independent" in checks, mc == "1.21.1")
                    self.assertNotIn("transmitter-close-released", checks)
                    self.assertNotIn("transmitter-revoked-released", checks)
                    self.assertEqual(reference.blocks("vessels", mc, loader="fabric"), {})
                elif profile.startswith("inherited-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "biomeswevegone", "corgilib",
                                                     "ohthetreesyoullgrow", "geckolib", "terrablender"})
                    self.assertEqual(reference.blocks("inherited", mc, loader="fabric"),
                                     {"inherited-aspen": "biomeswevegone:aspen_crafting_table"})
                    release = {"1.20.1": "9875252", "1.21.1": "9839877", "1.21.11": "9871063"}
                    self.assertEqual(data["artifacts"][0]["coordinate"], "curseforge:1070751:" + release[mc])
                elif profile.startswith("stations-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "justenoughcraftingtables", "jei", "mezz_config"})
                    self.assertEqual(expected["fabricloader"], "0.20.1")
                    self.assertEqual(expected["fabric-api"], f"{client.stations.FABRIC_API[mc]}+{mc}")
                    self.assertEqual(reference.blocks("stations", mc, loader="fabric"), client.stations.BLOCKS)
                    release = {"1.20.1": "10416097", "1.21.1": "10416080", "26.1.2": "10416065", "26.3": "10416074"}
                    self.assertEqual(data["artifacts"][0]["coordinate"], "curseforge:1757848:" + release[mc])
                elif profile.startswith("modonomicon-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "modonomicon"})
                    release = {"1.20.1": "7446145", "1.21.1": "10412326", "1.21.11": "7925577",
                               "26.1.2": "10525658", "26.2": "8806207", "26.3": "10120982"}
                    self.assertEqual(data["artifacts"][0]["coordinate"], "curseforge:538392:" + release[mc])
                    self.assertEqual(reference.blocks("modonomicon", mc, loader="fabric"), {})
                elif profile.startswith("patchouli-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "patchouli"})
                    config = json.loads((root / "game/config/patchouli.json5").read_bytes())
                    self.assertEqual(config["inventoryButtonBook"], "patchouli:workshop")
                    self.assertTrue(config["useShiftForQuickLookup"])
                    entry = root / "game/patchouli_books/workshop/en_us/entries/workbench.json"
                    self.assertEqual(json.loads(entry.read_bytes())["extra_recipe_mappings"], {"minecraft:crafting_table": 0})
                elif profile.startswith("overlays-"):
                    mods = {"fabric-api", "fabricloader", "jei", "mezz_config", "moreoverlays"}
                    if mc in ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2"):
                        mods.add("owo")
                    self.assertEqual(set(expected), mods)
                elif profile.startswith("lootr-"):
                    mods = {"fabric-api", "fabricloader", "lootr"}
                    if mc in ("1.20.1", "1.21.1", "1.21.11"):
                        mods.add("cloth-config")
                    self.assertEqual(set(expected), mods)
                    prefix = "lootr:lootr_" if mc.startswith("1.") else "lootr:"
                    self.assertEqual(reference.blocks("lootr", mc, loader="fabric"),
                                     {"loot-chest": prefix + "chest", "loot-barrel": prefix + "barrel",
                                      "loot-trapped_chest": prefix + "trapped_chest",
                                      "loot-shulker": "lootr:lootr_shulker" if mc.startswith("1.") else "lootr:shulker_box"})
                elif profile.startswith("advancements-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "betteradvancements"})
                    self.assertEqual(json.loads((root / "game/config/betteradvancements.json").read_bytes()),
                                     {"addInventoryButton": True})
                    self.assertEqual(reference.blocks("advancements", mc, loader="fabric"), {})
                elif profile.startswith("collectors-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "supermartijn642corelib",
                                                     "supermartijn642configlib", "itemcollectors"})
                    self.assertEqual(reference.blocks("collectors", mc, loader="fabric"), client.collectors.BLOCKS)
                elif profile.startswith("entangled-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "supermartijn642corelib",
                                                     "supermartijn642configlib", "entangled"})
                    self.assertEqual(reference.blocks("entangled", mc, loader="fabric"), {})
                elif profile.startswith("corelib-"):
                    gear = {"1.21.1": {"trinkets"}, "26.3": {"trinkets_updated"}}
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "supermartijn642corelib",
                                                     "supermartijn642configlib", "fusion", "simplemagnets", "rechiseled"}
                                     | gear.get(mc, set()))
                elif profile.startswith("powah-"):
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "powah", "architectury", "cloth-config"})
                else:
                    self.assertEqual(set(expected), {"fabric-api", "fabricloader", "forgeconfigapiport",
                                                     "sophisticatedcore", fixture_mod})
                self.assertFalse(list((root / "game/mods").iterdir()))
                with self.assertRaisesRegex(RuntimeError, "Changed native Fabric input"):
                    fabric.native_inputs(root / "game", fixture)

    def test_powah_fabric_is_only_pinned_for_1_20_1(self):
        self.assertIn("powah-1.20.1-fabric", fabric.PROFILES)
        with self.assertRaisesRegex(ValueError, "1.20.1"):
            fabric.selection("1.21.1", "powah")

    def test_ae_fabric_releases_only_apply_to_the_legacy_port(self):
        self.assertIn("aefabric-1.20.1-fabric", fabric.PROFILES)
        self.assertNotIn("aefabric-1.21.1-fabric", fabric.PROFILES)
        with self.assertRaisesRegex(ValueError, "1.20.1"):
            fabric.selection("1.21.1", "aefabric")

    def test_changed_download_is_never_written(self):
        with tempfile.TemporaryDirectory() as temp, patch.object(fabric, "urlopen", return_value=io.BytesIO(b"wrong")):
            pin = fabric.selection("1.21.1", "decoration")[1][0]
            target = Path(temp) / pin["filename"]
            with self.assertRaisesRegex(RuntimeError, "Unverified Fabric archive"):
                fabric.download(pin, target)
            self.assertFalse(target.exists())

    def test_fzzy_requires_named_kotlin_metadata(self):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp, "mapped.jar")
            for suffix in (b"net/minecraft/class_3222", b""):
                with ZipFile(path, "w") as archive:
                    archive.writestr("me/fzzyhmstrs/fzzy_config/config/Config.class",
                                     b"kotlin/Metadata\0net/minecraft/server/level/ServerPlayer\0" + suffix)
                if suffix:
                    with self.assertRaisesRegex(RuntimeError, "Missing named Fzzy"):
                        fabric.verify_named_archive("fzzy_config", "1.21.1", path)
                else:
                    fabric.verify_named_archive("fzzy_config", "1.21.1", path)
                with self.assertRaisesRegex(RuntimeError, "Unexpected Loom"):
                    fabric.verify_named_archive("fzzy_config", "26.1.2", path)

    def test_cooking_book_requires_all_mapped_enum_extensions(self):
        with tempfile.TemporaryDirectory() as temp:
            game = Path(temp).resolve()
            (game / "mods").mkdir()
            original = game / "upstream.jar"
            mapped = game / "named.jar"
            write_jar(original, "farmersdelight")
            entry = {"family": "upstream", "filename": original.name, "file": str(original),
                     "sha256": fabric.sha256(original), "loomRuntime": str(mapped)}
            report = {"minecraft": "1.21.11", "loadedMods": {"farmersdelight": "1.0"}}
            write_jar(mapped, "farmersdelight")
            with ZipFile(mapped, "a") as archive:
                archive.writestr("farmersdelight.classtweaker",
                                 "classTweaker v2 named\ntransitive-extend-enum A FARMERSDELIGHT_COOKING\n")
            for mc in ("1.21.1", "1.21.11"):
                report["minecraft"] = mc
                with self.assertRaisesRegex(RuntimeError, "Missing named cooking book"):
                    fabric.verify([entry], game, report)
            write_jar(game / "mods" / original.name, "farmersdelight")
            with self.assertRaisesRegex(RuntimeError, "unexpected or missing mods"):
                fabric.verify([entry], game, report)

    def test_real_sources_are_required_from_the_isolated_loader(self):
        with tempfile.TemporaryDirectory() as temp:
            game = Path(temp).resolve()
            runtime = game / ".fabric/processedMods"
            runtime.mkdir(parents=True)
            (game / "mods").mkdir()
            staged = []
            report = {"loadedMods": {}}
            for family, mod in [("core", "salts_inventory_update"), ("compatibility", "salts_inventory_compat")]:
                archive = game / "mods" / (family + ".jar")
                write_jar(archive, mod)
                staged.append({"family": family, "filename": archive.name, "file": str(archive),
                               "sha256": fabric.sha256(archive)})
                mapped = runtime / (mod + "-1.0-mapped.jar")
                write_jar(mapped, mod)
                report[family + "CodeSource"] = mapped.as_uri()
                report["loadedMods"][mod] = "1.0"
            self.assertEqual(set(fabric.verify(staged, game, report)), {"core", "compatibility"})
            write_jar(mapped, "salts_inventory_compat", "1.1")
            with self.assertRaisesRegex(RuntimeError, "Wrong Fabric code source"):
                fabric.verify(staged, game, report)
            report["compatibilityCodeSource"] = archive.as_uri()
            with self.assertRaisesRegex(RuntimeError, "Unexpected remap location"):
                fabric.verify(staged, game, report)
            report["minecraft"] = "26.1.2"
            with self.assertRaisesRegex(RuntimeError, "Unexpected unmapped code source"):
                fabric.verify(staged, game, report)
            report["coreCodeSource"] = (game / "mods/core.jar").as_uri()
            self.assertEqual(fabric.verify(staged, game, report)["core"]["loadedSha256"], staged[0]["sha256"])
            for version in ("26.2", "26.3", "1.20.1", "1.21.11"):
                with self.subTest(version=version):
                    report["minecraft"] = version
                    if version.startswith("1."):
                        report["scenario"] = "villagesprod"
                    sources = fabric.verify(staged, game, report)
                    for entry in staged:
                        self.assertEqual(sources[entry["family"]]["loadedSha256"], entry["sha256"])
                    report["compatibilityCodeSource"] = mapped.as_uri()
                    with self.assertRaisesRegex(RuntimeError, "Unexpected unmapped code source"):
                        fabric.verify(staged, game, report)
                    report["compatibilityCodeSource"] = archive.as_uri()
