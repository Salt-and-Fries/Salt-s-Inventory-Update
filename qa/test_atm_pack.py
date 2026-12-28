"""Hosted pack staging tests. Tiny in-memory exports exercise real extraction and hashing."""
from collections import Counter
import hashlib
from io import BytesIO
import json
import os
from pathlib import Path
import stat
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch
from urllib.error import HTTPError
from urllib.parse import unquote, urlsplit
from zipfile import ZipFile, ZipInfo

sys.path.insert(0, str(Path(__file__).resolve().parent))
from atm import client, embedded, pack, reference


def pin(fid, path, data):
    return {"file": fid, "path": path, "size": len(data),
            "sha512": hashlib.sha512(data).hexdigest()}


class PackDelivery(unittest.TestCase):
    def setUp(self):
        root = tempfile.TemporaryDirectory()
        self.addCleanup(root.cleanup)
        self.mods = Path(root.name) / "mods"
        self.mods.mkdir()
        self.delivery = self.mods.parent / "delivery"
        self.subjects = []
        for family, artifact in (("core", "salts_inventory_update"), ("compatibility", "salts_inventory_compat"),
                                 ("mod", "pack_dependency"), ("driver", "test_driver")):
            name = f"{artifact}-1.21.1-NeoForge-0.1.7.jar"
            data = family.encode()
            (self.mods / name).write_bytes(data)
            self.subjects.append(dict(family=family, filename=name, sha256=hashlib.sha256(data).hexdigest()))

    def test_retains_only_the_tested_pair(self):
        pack.retain_siu("1.21.1", self.mods, self.subjects, self.delivery)
        pair = self.subjects[:2]
        self.assertEqual({path.name for path in self.delivery.iterdir()},
                         {"SHA256SUMS", *(item["filename"] for item in pair)})
        self.assertEqual((self.delivery / "SHA256SUMS").read_text().splitlines(),
                         [item["sha256"] + "  " + item["filename"] for item in pair])

    def test_rejects_changes_after_staging(self):
        (self.mods / self.subjects[1]["filename"]).write_bytes(b"changed")
        with self.assertRaisesRegex(pack.StageError, "Changed SIU"):
            pack.retain_siu("1.21.1", self.mods, self.subjects, self.delivery)

    def test_rejects_substitution_and_wrong_target(self):
        for name in (self.subjects[2]["filename"], "../wrong.jar", "salts_inventory_update-26.1.2-NeoForge-0.1.7.jar"):
            with self.subTest(name=name), self.assertRaisesRegex(pack.StageError, "Unexpected SIU"):
                entries = [dict(self.subjects[0], filename=name), *self.subjects[1:]]
                pack.retain_siu("1.21.1", self.mods, entries, self.mods.parent / name.split("/")[-1])


class EmbeddedReferences(unittest.TestCase):
    def test_separates_definitions_from_nested_callers_and_pack_scripts(self):
        with tempfile.TemporaryDirectory() as root:
            game = Path(root)
            (game / "mods").mkdir()
            (game / "kubejs").mkdir()
            usage = embedded.REFERENCES["schematic"] + b"AreaCaptureHandler"
            nested = BytesIO()
            with ZipFile(nested, "w") as lib:
                lib.writestr("com/hollingsworth/nuggets/client/area_capture/AreaCaptureHandler.class", usage)
                lib.writestr("example/Tool.class", usage)
            with ZipFile(game / "mods/provider.jar", "w") as jar:
                jar.writestr("META-INF/jarjar/tools.jar", nested.getvalue())
                jar.writestr("data/consumer/recipe/belt.json", '{"type":"sauce:armor_upgrade"}')
            (game / "kubejs/consumer.js").write_bytes(usage.replace(b"/", b"."))
            result = embedded.inspect(game)
            self.assertEqual(result["jars"], {"mods": 1, "nested": 1})
            self.assertEqual(result["references"]["schematic"],
                             ["provider.jar!/META-INF/jarjar/tools.jar!/example/Tool.class", "kubejs/consumer.js"])
            self.assertEqual(result["references"]["armor"], ["provider.jar!/data/consumer/recipe/belt.json"])
            self.assertEqual(result["references"]["charm"], [])


class ClientPreparation(unittest.TestCase):
    GATEWAY = ("A problem occurred configuring project ':1.21.11:fabric'.\n"
               "> Could not GET 'https://maven.fabricmc.net/net/fabricmc/foo.pom'. "
               "Received status code 502 from server: Bad Gateway\n")

    def test_machine_sidebar_uses_the_same_ftb_releases_as_atm10(self):
        with patch.object(pack, "download") as download:
            version, expected, receipt = client.miaddons.stage("1.21.1", Path("game"))
        self.assertEqual(version, pack.read_lock("atm10")["neoforge"])
        self.assertTrue(client.ftb.PROFILES["1.21.1"][1].items() <= expected.items())
        self.assertNotIn("ftbranks", expected)
        self.assertNotIn("ftbxmodcompat", expected)
        self.assertEqual(len({pin["project"] for pin in receipt["files"]}), download.call_count)
        self.assertTrue({label + "-no-sidebar" for label in client.miaddons.BLOCKS}
                        <= client.miaddons.checks("1.21.1"))

    def test_frontmenu_versions_come_from_the_two_actual_exports(self):
        for version, name in (("1.21.1", "atm10"), ("26.1.2", "atm11")):
            with self.subTest(version=version), patch.object(pack, "download"), patch.object(client.frontmenu, "configure"):
                runtime, expected, receipt = client.frontmenu.stage(version, Path("game"))
                lock = pack.read_lock(name)
                self.assertEqual((runtime, receipt["export"]), (lock["neoforge"], lock["export"]))
                self.assertEqual(set(expected), {"melody", "konkrete", "fancymenu", "drippyloadingscreen"})
                self.assertEqual((expected["fancymenu"], expected["drippyloadingscreen"]), ("3.11.2", "3.2.1"))
                self.assertEqual(len({item["file"] for item in receipt["artifacts"]}), 4)
                self.assertEqual(reference.blocks("frontmenu", version), {})

    def test_frontmenu_ports_use_the_game_config_and_separate_forge_inputs(self):
        for version in ("1.20.1", "1.21.11", "26.2", "26.3"):
            legacy = version == "1.20.1"
            profile = ("frontmenu-" if legacy else "bindings-") + version
            with (self.subTest(version=version), tempfile.TemporaryDirectory() as tmp,
                  patch.object(pack, "hosted_paths"), patch.object(client.fabric, "download"),
                  patch.object(client.frontmenu, "configure") as configure, patch.object(client, "EVIDENCE", Path(tmp))):
                root = Path(tmp)
                mc, fixture, expected = client.prepare(profile, root)
                lock = pack.read_lock("atm10" if mc.startswith("1.") else "atm11")
                configure.assert_called_once_with(lock, root / "game")
                self.assertTrue(client.frontmenu.MODULES.keys() <= expected.keys())
                self.assertNotIn("keybindbundles", expected)
                if legacy:
                    artifacts = json.loads(fixture.read_bytes())["artifacts"]
                    self.assertEqual(len(artifacts), 4)
                    self.assertTrue(all(Path(item["path"]).parent == root / "forge-inputs/mods" for item in artifacts))

    def test_ftb_combines_both_atm10_player_configs_from_one_download(self):
        configs = {"darkmodeeverywhere-client.toml": b"offset=4", "invtweaks-client.toml": b"button=true"}
        data = BytesIO()
        with ZipFile(data, "w") as archive:
            for name, payload in configs.items():
                archive.writestr("overrides/config/" + name, payload)
        lock = pack.read_lock("atm10")
        lock["export"] = pin(99, "settings.zip", data.getvalue())
        downloads = []

        def download(record, root):
            if record == lock["export"]:
                downloads.append(record)
                root.mkdir(parents=True, exist_ok=True)
                (root / record["path"]).write_bytes(data.getvalue())

        pins = []
        for original in (False, True):
            downloads.clear()
            with (tempfile.TemporaryDirectory() as root, patch.object(pack, "hosted_paths"),
                  patch.object(pack, "read_lock", return_value=lock), patch.object(pack, "download", download),
                  patch.object(client, "EVIDENCE", Path(root))):
                _, _, expected = client.prepare("ftb-1.21.1", Path(root), reference=original)
                self.assertEqual(expected["ftbranks"], "2101.1.5")
                self.assertEqual(expected["ftbxmodcompat"], "21.1.15")
                self.assertEqual(expected["jade"], "15.11.0+neoforge")
                self.assertEqual(expected["jei"], "19.76.1.484")
                self.assertTrue((Path(root) / "game/config/ftbquests/quests/chapters/expedition.snbt").is_file())
                self.assertEqual(downloads, [lock["export"]])
                self.assertTrue({"darkmodeeverywhere", "invtweaks", "ftblibrary", "fastbench"} <= expected.keys())
                for name, payload in configs.items():
                    self.assertEqual((Path(root) / "game" / "config" / name).read_bytes(), payload)
                pins.append(expected)
        self.assertEqual(pins[0], pins[1])

    def test_ftb_2111_chapter_serializes_the_inherited_shape(self):
        with tempfile.TemporaryDirectory() as root:
            client.ftb.configure("1.21.11", Path(root))
            path = Path(root) / "config/ftbquests/quests/chapters/expedition.snbt"
            chapter = json.loads(path.read_text(encoding="utf8"))
            self.assertEqual(chapter["default_quest_shape"], "")
            self.assertEqual(chapter["quests"][0]["id"], "6156500000000002")

    def test_ftb_atm11_sidebar_control_uses_same_pack_files(self):
        pins = []
        for original in (False, True):
            with (tempfile.TemporaryDirectory() as root, patch.object(pack, "hosted_paths"),
                  patch.object(pack, "download") as download, patch.object(client, "EVIDENCE", Path(root))):
                _, _, expected = client.prepare("ftb-26.1.2", Path(root), reference=original)
                self.assertTrue({"ftbranks", "ftblibrary", "fastbench", "refurbished_furniture"} <= expected.keys())
                self.assertEqual(expected["ftbxmodcompat"], "26.1.2.6")
                self.assertEqual(expected["jade"], "26.1.12+neoforge")
                self.assertEqual(expected["jei"], "29.54.0.123")
                self.assertTrue((Path(root) / "game/config/ftbquests/quests/reward_tables/expedition.json5").is_file())
                book = Path(root) / "game/config/ftbquests/quests/data.json5"
                defaults = json.loads(book.read_text(encoding="utf8"))
                self.assertEqual(defaults["default_quest_shape"], "circle")
                self.assertEqual(defaults["default_autoclaim_rewards"], "disabled")
                for flag in ("default_reward_team", "default_consume_items", "default_quest_disable_jei", "drop_loot_crates"):
                    self.assertIs(defaults[flag], False)
                pins.append((expected, [call.args[0]["file"] for call in download.call_args_list]))
        self.assertEqual(pins[0], pins[1])

    def test_ftb_jei_extras_replaces_extendedae_categories_on_atm10_only(self):
        for version in ("1.21.1", "26.1.2"):
            with self.subTest(version=version), patch.object(pack, "download"):
                _, expected, receipt = client.ae2.stage(version, Path("game"))
                extras = [f["file"] for f in receipt["files"] if f["project"] == 1103259]
                self.assertEqual(extras, [6695679] if version == "1.21.1" else [])
                self.assertEqual("ftbjeiextras" in expected, bool(extras))
                self.assertEqual(client.ae2.frames(version) & client.ae2.JEI_EXTRAS,
                                 client.ae2.JEI_EXTRAS if extras else set())

    def test_theurgy_catalog_only_on_desktops_with_filter_ghost_handlers(self):
        releases = {"26.1.2": {9751901, 10459384}, "26.3": {9885462, 10459388}}
        for mc in client.PANELS["theurgy"].PROFILES:
            for original in (False, True):
                with (self.subTest(mc=mc, original=original), tempfile.TemporaryDirectory() as root,
                      patch.object(pack, "hosted_paths"), patch.object(pack, "download") as download,
                      patch.object(client, "EVIDENCE", Path(root))):
                    _, _, expected = client.prepare(f"theurgy-{mc}", Path(root), reference=original)
                    catalogs = {call.args[0]["file"] for call in download.call_args_list
                                if call.args[0]["project"] in (238222, 1689768)}
                    self.assertEqual(catalogs, set() if original else releases.get(mc, set()))
                    self.assertEqual("jei" in expected, bool(catalogs))
                    self.assertEqual("mezz_config" in expected, bool(catalogs))

    def test_published_filter_library_pairs_have_same_browser_and_version(self):
        for mc, release in (("26.1.2", "1.15.0"), ("26.3", "1.17.0")):
            inputs = []
            for original in (False, True):
                with (self.subTest(mc=mc, original=original), tempfile.TemporaryDirectory() as root,
                      patch.object(pack, "hosted_paths"), patch.object(pack, "download"),
                      patch.object(client, "EVIDENCE", Path(root))):
                    _, _, expected = client.prepare(f"theurgygui-{mc}", Path(root), reference=original)
                    self.assertEqual(expected["codedefinedgui"], release)
                    self.assertIn("jei", expected)
                    self.assertIn("mezz_config", expected)
                    inputs.append(expected)
            self.assertEqual(inputs[0], inputs[1])

    def test_advancement_tab_shares_character_with_both_pack_panels(self):
        for mc, files, versions in (
                ("1.21.1", (5850587, 9153039, 9806453, 9006294),
                 {"neoforge": "21.1.268", "betteradvancements": "0.4.3.21", "curios": "9.6.1+1.21.1",
                  "apothic_attributes": "2.11.0", "placebo": "9.9.4"}),
                ("26.1.2", (8569736, 8502256, 10293228, 9076588),
                 {"neoforge": "26.1.2.130", "betteradvancements": "0.6.0.76", "curios": "15.0.1+26.1.2",
                  "apothic_attributes": "3.1.0", "placebo": "10.0.2"})):
            for original in (True, False):
                with (self.subTest(mc=mc, original=original), tempfile.TemporaryDirectory() as root,
                      patch.object(pack, "hosted_paths"), patch.object(pack, "download") as download,
                      patch.object(client, "EVIDENCE", Path(root))):
                    _, _, expected = client.prepare(f"advancements-{mc}", Path(root), reference=original)
                    self.assertCountEqual([call.args[0]["file"] for call in download.call_args_list], files)
                    self.assertEqual(expected, versions)
                    config = Path(root) / "game/config/betteradvancements-client.toml"
                    self.assertEqual(config.read_text(encoding="utf-8"), "addInventoryButton = true\n")

    def test_advancement_tab_reserves_curios_space_without_attributes(self):
        for mc, files, versions in (
                ("1.21.11", (7831337, 7642217),
                 {"neoforge": "21.11.42", "betteradvancements": "0.4.8.54", "curios": "14.0.0+1.21.11"}),
                ("26.2", (8542934, 10294098),
                 {"neoforge": "26.2.0.90", "betteradvancements": "0.6.0.72", "curios": "16.0.1+26.2"}),
                ("26.3", (9300838, 9822276),
                 {"neoforge": "26.3.0.100", "betteradvancements": "0.6.0.81", "curios": "17.0.2+26.3"})):
            with (self.subTest(mc=mc), tempfile.TemporaryDirectory() as root,
                  patch.object(pack, "hosted_paths"), patch.object(pack, "download") as download,
                  patch.object(client, "EVIDENCE", Path(root))):
                _, _, expected = client.prepare(f"advancements-{mc}", Path(root))
                self.assertEqual([call.args[0]["file"] for call in download.call_args_list], list(files))
                self.assertEqual(expected, versions)

    def test_wearables_pin_the_curios_provider_and_only_overlapping_accessories(self):
        for mc, release in (("1.20.1", 6418456), ("1.21.1", 9806453), ("1.21.11", 7642217),
                            ("26.1.2", 10293228), ("26.2", 10294098), ("26.3", 9822276)):
            with (self.subTest(mc=mc), tempfile.TemporaryDirectory() as root,
                  patch.object(pack, "hosted_paths"), patch.object(pack, "download") as download,
                  patch.object(client.fabric, "download") as modrinth, patch.object(client, "EVIDENCE", Path(root))):
                _, _, expected = client.prepare(f"wearables-{mc}", Path(root))
                browser = {"1.21.1": [9882346, 10413293], "26.1.2": [9751901, 10459384]}.get(mc, [])
                self.assertEqual([call.args[0]["file"] for call in download.call_args_list], [release, *browser])
                self.assertEqual("jei" in expected, bool(browser))
                self.assertIn("curios", expected)
                paired = mc in ("1.20.1", "1.21.1")
                self.assertEqual("accessories" in expected, paired)
                self.assertEqual(modrinth.call_count, 2 if paired else 0)
                screen = "CuriosScreenV2" if mc == "1.20.1" else "CuriosScreen"
                self.assertEqual(client.wearables.native(mc, expected)["wearables-curios"].split(".")[-1], screen)

    def test_cloudcurios_uses_only_the_provider_inside_aether(self):
        with (tempfile.TemporaryDirectory() as root, patch.object(pack, "hosted_paths"),
              patch.object(pack, "download") as download, patch.object(client, "EVIDENCE", Path(root))):
            _, _, expected = client.prepare("cloudcurios-1.20.1", Path(root))
            self.assertEqual([call.args[0]["file"] for call in download.call_args_list], [6134920])
            self.assertEqual(expected["curios"], "5.6.1+1.20.1")
            self.assertEqual(client.wearables.native("1.20.1", expected)["wearables-curios"],
                             "top.theillusivec4.curios.client.gui.CuriosScreen")

    def test_macaw_shared_archive_selection(self):
        catalog = client.macaw
        for mc in catalog.PROFILES:
            for loader in ("fabric", client.loader_for(mc)):
                with self.subTest(mc=mc, loader=loader):
                    files = catalog.inputs(mc, loader)
                    self.assertCountEqual([pin["mod"] for pin in files], catalog.PROJECTS.values())
                    self.assertEqual(len({pin["sha512"] for pin in files}), 10)
                    for pin in files:
                        self.assertTrue(pin["filename"].endswith(loader + ".jar"))
                        self.assertRegex(pin["sha512"], "^[0-9a-f]{128}$")
            with patch.object(catalog.fabric, "artifact", side_effect=lambda pin, game: pin):
                _, expected, receipt = catalog.stage(mc, None)
            self.assertEqual(set(expected), set(catalog.PROJECTS.values()))
            self.assertEqual(len(receipt["artifacts"]), 10)
            if mc in ("26.2", "26.3"):
                roofs, = (pin for pin in receipt["artifacts"] if pin["mod"] == "mcwroofs")
                self.assertEqual(roofs["filename"], f"mcw-roofs-2.3.3-mc{mc}neoforge.jar")
                self.assertEqual(expected["mcwroofs"], "2.3.2")
            for release in expected.values():
                self.assertRegex(release, r"^\d+\.\d+\.\d+$")

    def test_chest_vessels_match_available_wood_sets(self):
        for mc, count in (("1.20.1", 5), ("1.21.1", 8), ("26.1.2", 7), ("26.2", 2), ("26.3", 4)):
            with (self.subTest(mc=mc), tempfile.TemporaryDirectory() as root,
                  patch.object(pack, "hosted_paths"), patch.object(pack, "download") as download,
                  patch.object(client.fabric, "download"), patch.object(client, "EVIDENCE", Path(root))):
                _, _, expected = client.prepare(f"vessels-{mc}", Path(root))
                files = [call.args[0]["file"] for call in download.call_args_list]
                self.assertEqual(len(files), len(set(files)))
                self.assertEqual("forbidden_arcanus" in expected, mc in ("1.20.1", "1.21.1", "26.3"))
                self.assertEqual("occultism" in expected, mc.startswith("26."))
                self.assertIn("twilightforest", expected)
                self.assertEqual("deeperdarker" in expected, mc in ("1.20.1", "1.21.1"))
                self.assertEqual("witchery" in expected, mc in ("1.21.1", "26.1.2"))
                self.assertEqual("regions_unexplored" in expected, mc in ("1.20.1", "1.21.1", "26.1.2"))
                woods = client.vessels.WOODS[mc, client.loader_for(mc)]
                catalog, required = client.vessels.catalog(mc, client.loader_for(mc))
                self.assertEqual("baobab-filter" in catalog, mc in ("1.20.1", "1.21.1"))
                self.assertEqual("deeperdarker-editor" in required, "deeperdarker" in expected)
                frames = client.vessels.native(mc, woods)
                signless = 2 * len(set(woods) & {"aurum", "edelwood"})
                self.assertEqual("boats-edelwood-sneak" in frames, mc == "26.3")
                self.assertEqual("transmitter-return" in frames, "deeperdarker" in expected)
                self.assertEqual(len(frames), count * 5 - signless - (3 if mc == "1.21.1" else 0)
                                 + (4 if "deeperdarker" in expected else 0))
                checks = client.vessels.checks(mc, woods, client.loader_for(mc))
                self.assertEqual("boats-alder-plain" in checks, mc == "1.21.1")
                self.assertEqual("transmitter-distance" in checks, "deeperdarker" in expected)
                self.assertEqual("transmitter-independent" in checks, "deeperdarker" in expected)
                self.assertEqual("transmitter-close-released" in checks, mc == "1.21.1")
                self.assertEqual("transmitter-revoked-released" in checks, mc == "1.21.1")
                self.assertEqual("boats-alder-return" in frames, mc == "26.1.2")
                self.assertEqual("boats-jinglestem-return" in frames, "eternal_starlight" in expected)
                self.assertEqual("lunar-hanging" in frames, "stellaris" in expected)
                self.assertEqual("witchwood-sign" in frames, "arsmagicalegacy" in expected)

    def test_inherited_menus_select_only_available_providers(self):
        for mc, bwg, copper in (("1.20.1", "1.8.3", "1.20.1-2.3.4"), ("1.21.1", "2.6.4", "1.21.1-2.4.5"),
                                ("1.21.11", "4.4.3", None)):
            with (self.subTest(mc=mc), tempfile.TemporaryDirectory() as root,
                  patch.object(pack, "hosted_paths"), patch.object(pack, "download") as download,
                  patch.object(client.fabric, "download"), patch.object(client, "EVIDENCE", Path(root))):
                _, _, expected = client.prepare(f"inherited-{mc}", Path(root))
                self.assertEqual(expected["biomeswevegone"], bwg)
                self.assertEqual(expected.get("everythingcopper"), copper)
                self.assertEqual("jei" in expected, bool(copper))
                self.assertEqual("inherited-copper" in client.inherited.blocks(mc, client.loader_for(mc)), bool(copper))
                if mc == "1.21.1":
                    self.assertEqual([call.args[0]["file"] for call in download.call_args_list
                                      if call.args[0]["project"] not in (238222, 1689768)],
                                     [9839882, 9113612, 9467823, 9939003, 6054947, 6958511])

    def test_auto_trader_desktop_exercises_pack_mouse_tweaks(self):
        for mc, mod_version, release in (("1.21.1", "2.26.1", 5637846), ("26.1.2", "2.31", 7840778)):
            for original in (False, True):
                with (self.subTest(mc=mc, original=original), tempfile.TemporaryDirectory() as root,
                      patch.object(pack, "hosted_paths"), patch.object(pack, "download") as download,
                      patch.object(client.fabric, "download"), patch.object(client, "EVIDENCE", Path(root))):
                    _, _, expected = client.prepare(f"villagers-{mc}", Path(root), reference=original)
                    mouse = [call.args[0]["file"] for call in download.call_args_list if call.args[0]["project"] == 60089]
                    self.assertEqual(mouse, [] if original else [release])
                    self.assertEqual(expected.get("mousetweaks"), None if original else mod_version)
                    self.assertIn("easy_villagers", expected)
                    self.assertIn("easy_piglins", expected)

    def test_gateway_error_keeps_initial_log_and_retries_only_once(self):
        with tempfile.TemporaryDirectory() as directory, patch.object(client, "_run_gradle") as run, \
                patch.object(client.time, "sleep"):
            log = Path(directory) / "launch.log"
            log.write_text(self.GATEWAY)
            run.side_effect = subprocess.CalledProcessError(1, ["gradlew"])
            with self.assertRaises(subprocess.CalledProcessError):
                client.run_client(["gradlew"], log)
            self.assertEqual(2, run.call_count)
            self.assertEqual(self.GATEWAY, log.with_name("configuration.log").read_text())

    def test_fabric_pom_read_timeout_before_task_execution(self):
        with tempfile.TemporaryDirectory() as directory, patch.object(client, "_run_gradle") as run, \
                patch.object(client.time, "sleep"):
            log = Path(directory) / "launch.log"
            timeout = self.GATEWAY.split(". Received")[0] + ".\n               > Read timed out\n"
            log.write_text(timeout)
            run.side_effect = [subprocess.CalledProcessError(1, ["gradlew"]), None]
            client.run_client(["gradlew"], log)
            self.assertEqual(2, run.call_count)
            self.assertEqual(timeout, log.with_name("configuration.log").read_text())

    def test_no_retry_after_task_start_or_on_missing_artifacts(self):
        for text in ("> Task :runClient\n" + self.GATEWAY, self.GATEWAY.replace("502", "404"),
                     self.GATEWAY.replace("fabricmc.net", "other.example")):
            with self.subTest(text=text), tempfile.TemporaryDirectory() as directory, \
                    patch.object(client, "_run_gradle") as run:
                log = Path(directory) / "launch.log"
                log.write_text(text)
                run.side_effect = subprocess.CalledProcessError(1, ["gradlew"])
                with self.assertRaises(subprocess.CalledProcessError):
                    client.run_client(["gradlew"], log)
                run.assert_called_once()


class BookPins(unittest.TestCase):
    def test_packdata_uses_the_release_builder_and_a_disposable_crop(self):
        scenario = client.PANELS["packdata"]
        for mc, addon in (("1.20.1", 5154371), ("26.1.2", 8759621)):
            with self.subTest(mc=mc), tempfile.TemporaryDirectory() as temp, patch.object(pack, "download") as download:
                root = Path(temp)
                self.assertIn("packdata-" + mc, reference.PROFILES)
                _, mods, receipt = scenario.stage(mc, root)
                ids = [call.args[0]["file"] for call in download.call_args_list]
                self.assertCountEqual(ids, [pin["file"] for pin in receipt["files"]])
                self.assertEqual(len(ids), len(set(ids)))
                self.assertIn(addon, ids)
                self.assertIn("occultism_kubejs", mods)
                self.assertNotIn("theurgy_kubejs", mods)
                self.assertEqual(mc == "1.20.1", 6880327 in ids)
                scenario.configure(mc, root)
                data = (root / "kubejs/startup_scripts/siu_ritual.js").read_text()
                self.assertIn("occultism:ritual_dummy", data)
                self.assertEqual(mc == "26.1.2", ".ritualTooltip(" in data)
                crop = root / "config/mysticalcustomization/crops/sunstone.json"
                self.assertEqual(mc == "1.20.1", crop.is_file())
                if mc == "1.20.1":
                    self.assertEqual("Sunstone", json.loads(crop.read_text())["name"])
                with self.assertRaises(FileExistsError):
                    scenario.configure(mc, root)

    def test_theurgy_derivatives_stay_isolated_and_load_builders(self):
        releases = {
            "1.20.1": {5399967, 8020595, 6186971, 5137938, 9530571, 7446143, 9842853},
            "1.21.1": {8838118, 9396059, 8463898, 10062765, 10412313, 9939003},
            "26.1.2": {8838096, 10221309, 8463898, 9648857, 10414142, 9770647, 9148547},
        }
        scenario = client.PANELS["derivatives"]
        for mc, ids in releases.items():
            with self.subTest(mc=mc), tempfile.TemporaryDirectory() as temp, patch.object(pack, "download") as download:
                root = Path(temp)
                self.assertIn("derivatives-" + mc, reference.PROFILES)
                _, mods, _ = scenario.stage(mc, root)
                self.assertEqual(ids, {call.args[0]["file"] for call in download.call_args_list})
                self.assertEqual("betteradvancedtooltips" in mods, mc == "26.1.2")
                self.assertFalse((root / "kubejs").exists())
                scenario.configure(mc, root)
                script = root / "kubejs/startup_scripts/siu_derivatives.js"
                data = script.read_text(encoding="utf-8")
                self.assertIn("theurgy:alchemical_sulfur", data)
                self.assertIn("theurgy:alchemical_niter", data)
                self.assertEqual(data.count(".sulfurTier(" if mc == "1.20.1" else ".derivativeTier("), 2)
                with self.assertRaises(FileExistsError):
                    scenario.configure(mc, root)

    def test_modonomicon_reader_and_forge_materials(self):
        book = client.PANELS["modonomicon"]
        releases = {"1.20.1": 7446143, "1.21.1": 10412313, "1.21.11": 7925575,
                    "26.1.2": 10414142, "26.2": 8806201, "26.3": 10120974}
        for version, release in releases.items():
            with self.subTest(version=version), patch.object(pack, "download") as download:
                self.assertIn("modonomicon-" + version, reference.PROFILES)
                _, expected, receipt = book.stage(version, Path("game"))
                files = [call.args[0] for call in download.call_args_list]
                self.assertEqual(files, receipt["files"])
                pins = {538392: release}
                if version in ("1.21.1", "26.1.2"):
                    lock = pack.read_lock("atm10" if version == "1.21.1" else "atm11")
                    self.assertEqual(files, [pin for pin in lock["files"] if pin["project"] == 538392])
                modules = {"modonomicon"}
                if version == "1.20.1":
                    pins.update({430636: 9530571, 388172: 9842853, 238222: 9882487, 1689768: 10459375})
                    modules.update(("theurgy", "geckolib", "jei", "mezz_config"))
                self.assertEqual(modules, set(expected))
                self.assertEqual(len(files), len(pins))
                self.assertEqual(pins, {f["project"]: f["file"] for f in files})
                self.assertTrue(all(len(f["sha512"]) == 128 and f["size"] > 0 for f in files))
                self.assertEqual(book.FRAMES, set(book.screens(version)))
                self.assertEqual("book-linked" in book.coverage(version)[0], version in ("26.1.2", "26.3"))


class EquipmentPins(unittest.TestCase):
    def test_tool_and_heart_profiles_share_exact_curios_release(self):
        # Tool Belt, Baubley Heart Canisters, Curios. Verify the requested
        # artifacts, not only the filenames listed in the stage receipt.
        releases = {
            "1.20.1": (7906260, 7773813, 6418456),
            "1.21.1": (8309722, 9558741, 9806453),
            "1.21.11": (8100660, 7773910, 7642217),
            "26.1.2": (7927463, 9558892, 10293228),
            "26.2": (8326256, 8658519, 10294098),
            "26.3": (10253456, 9019429, 9822276),
        }
        for version, (belt, heart, accessory) in releases.items():
            with self.subTest(version=version):
                runtime = None
                shared = None
                for name, expected in (("toolbelt", [belt, accessory]), ("bhearts", [heart, accessory]), ("beltslot", [belt])):
                    self.assertIn(f"{name}-{version}", client.PROFILES)
                    with patch.object(pack, "download") as download:
                        loader, mods, receipt = client.PANELS[name].stage(version, Path("game"))
                    files = [call.args[0] for call in download.call_args_list]
                    self.assertEqual(receipt["files"], files)
                    self.assertEqual(expected, [entry["file"] for entry in files])
                    self.assertTrue(all(len(entry["sha512"]) == 128 and entry["size"] > 0 for entry in files))
                    if runtime is None:
                        runtime = loader
                    self.assertEqual(runtime, loader)
                    if name == "beltslot":
                        self.assertNotIn("curios", mods)
                    elif name == "toolbelt":
                        shared = (files[1], mods["curios"])
                    else:
                        self.assertEqual(shared, (files[1], mods["curios"]))

    def test_legacy_occultism_routes_match_published_menus(self):
        miner = client.PANELS["occultism"]
        bags = client.PANELS["satchels"]
        self.assertEqual({"occult-miner", "occult-miner-loaded"}, miner.coverage("1.20.1")[0])
        self.assertEqual({"satchel-storage", "satchel-offhand", "satchel-worn"}, bags.coverage("1.20.1")[0])
        self.assertEqual(("occultism:satchel", 153), bags.menu("satchel-storage", "1.20.1"))
        self.assertIn("satchel-worn-replaced", bags.coverage("1.20.1")[1])
        self.assertIn("satchel-t2-reject", bags.coverage("1.21.1")[1])
        self.assertIn("satchel-tablet-reject", bags.coverage("26.3")[1])
        self.assertEqual(("occultism:satchel", 155), bags.menu("satchel-storage", "26.3"))


class CapturePlan(unittest.TestCase):
    def test_cc_uses_actual_screen_origin_with_both_atm10_candidates(self):
        original, = (f for f in pack.read_lock("atm10")["files"] if f["project"] == 282001)
        report = {"loadedMods": {"computercraft": "1.120.2"}}
        for filename in (Path(original["path"]).name, "old-" + client.cc.OVERRIDE, client.cc.OVERRIDE + ".old"):
            with self.subTest(filename=filename), self.assertRaises(RuntimeError):
                report["ccCodeSource"] = f"union:/game/mods/{filename}%231081!/"
                client.cc.verify_source(report, "1.21.1", "neoforge")
        report["ccCodeSource"] = f"union:/game/mods/{client.cc.OVERRIDE}%231081!/"
        client.cc.verify_source(report, "1.21.1", "neoforge")

    def test_only_atm10_grows_the_botany_pots_addon_crop(self):
        for pack_name, version in (("atm10", "1.21.1"), ("atm11", "26.1.2")):
            with self.subTest(pack=pack_name):
                blocks = reference.capture_plan(pack_name, version, "neoforge")["blocks"]
                crops = {k: v for k, v in blocks.items() if v.startswith("botanypots:")}
                self.assertEqual(crops, {"host-inferium": "botanypots:terracotta_botany_pot"} if pack_name == "atm10" else {})

    def test_only_atm11_includes_the_furnace_and_one_dank_bag(self):
        for scenario, version in (("atm10", "1.21.1"), ("atm11", "26.1.2")):
            with self.subTest(scenario=scenario):
                plan = reference.capture_plan(scenario, version, "neoforge")
                self.assertEqual({k: v for k, v in plan["items"].items() if k.startswith("dank-")},
                                 {"dank-1": "dankstorage:dank_1"} if scenario == "atm11" else {})
                self.assertEqual({k: v for k, v in plan["blocks"].items() if k.startswith("energy-")},
                                 {"energy-powered_furnace": "energizedpower:powered_furnace"} if scenario == "atm11" else {})

    def test_only_atm10_includes_the_cooking_pot_and_gift(self):
        for scenario, version in (("atm10", "1.21.1"), ("atm11", "26.1.2")):
            with self.subTest(scenario=scenario):
                blocks = reference.capture_plan(scenario, version, "neoforge")["blocks"]
                self.assertEqual({k: v for k, v in blocks.items() if v.startswith(("farmersdelight:", "supplementaries:"))},
                                 {"host-rice": "farmersdelight:cooking_pot",
                                  "host-supp-present": "supplementaries:present"} if scenario == "atm10" else {})

    def test_packs_reprocess_entro_without_adding_the_automation_port(self):
        for scenario, version in (("atm10", "1.21.1"), ("atm11", "26.1.2")):
            with self.subTest(scenario=scenario):
                blocks = reference.capture_plan(scenario, version, "neoforge")["blocks"]
                self.assertEqual({k: v for k, v in blocks.items() if k.startswith("mystical-")},
                                 {"mystical-seed_reprocessor": "mysticalagriculture:seed_reprocessor"})

    def test_packs_exercise_the_available_quarry_mover(self):
        for scenario, version in (("atm10", "1.21.1"), ("atm11", "26.1.2")):
            with self.subTest(scenario=scenario):
                blocks = reference.capture_plan(scenario, version, "neoforge")["blocks"]
                self.assertEqual({k: v for k, v in blocks.items() if k.startswith("quarry-")},
                                 {"quarry-mover": "quarryplus:mover"})

    def test_packs_exercise_one_furniture_appliance(self):
        for scenario, version in (("atm10", "1.21.1"), ("atm11", "26.1.2")):
            with self.subTest(scenario=scenario):
                blocks = reference.capture_plan(scenario, version, "neoforge")["blocks"]
                self.assertEqual({k: v for k, v in blocks.items() if k.startswith("appliance-")},
                                 {"appliance-stove": "refurbished_furniture:light_stove"})

    def test_pack_trader_and_infuser_use_the_stock_blocks(self):
        for scenario, version in (("atm10", "1.21.1"), ("atm11", "26.1.2")):
            with self.subTest(scenario=scenario):
                blocks = reference.capture_plan(scenario, version, "neoforge")["blocks"]
                self.assertEqual({k: v for k, v in blocks.items() if k.startswith(("villager-", "evil-"))},
                                 {"villager-auto_trader": "easy_villagers:auto_trader",
                                  "evil-blood_infuser": "evilcraft:blood_infuser"})

    def test_cc_held_routing_is_isolated_from_pack_probes(self):
        for scenario, version in (("atm10", "1.21.1"), ("atm11", "26.1.2"), ("cc", "1.21.1"), ("ccnext", "1.21.1")):
            with self.subTest(scenario=scenario):
                plan = reference.capture_plan(scenario, version, "neoforge")
                blocks = {k: v for k, v in plan["blocks"].items() if k.startswith("cc-")}
                expected = {"atm10": client.cc.PACK_BLOCKS, "atm11": {}}.get(scenario, client.cc.BLOCKS)
                self.assertEqual(blocks, expected)
                self.assertEqual({k: v for k, v in plan["items"].items() if k.startswith("cc-")},
                                 client.cc.ITEMS if scenario.startswith("cc") else {})

    def test_gson_round_trip_includes_false_primitive_fields(self):
        for scenario, loader, expected in (("appliances", "neoforge", False),
                                           ("rsroutes", "neoforge", True),
                                           ("rsroutes", "fabric", False)):
            with self.subTest(scenario=scenario, loader=loader):
                plan = reference.capture_plan(scenario, "1.21.1", loader)
                emitted = json.loads(json.dumps(plan))
                self.assertEqual(set(emitted), {"scenario", "minecraft", "blocks", "items", "refinedStick"})
                self.assertIs(emitted["refinedStick"], expected)
                self.assertEqual(list(emitted["blocks"]), list(reference.blocks(scenario, "1.21.1", loader=loader)))
                self.assertEqual(emitted, plan)


class PackLocks(unittest.TestCase):
    def test_release_pins(self):
        distinct = {}
        projects = {folder: set() for folder in pack.DIRECTORIES}
        for code, export, mc, loader, mods, shaders, total, ae2 in [
            ("atm10", 10433859, "1.21.1", "21.1.268", 493, 4, 1483156599, 9676922),
            ("atm11", 10472650, "26.1.2", "26.1.2.130", 317, 6, 914794770, 10466986),
        ]:
            with self.subTest(pack=code):
                lock = pack.read_lock(code)
                self.assertEqual((export, mc, loader),
                                 (lock["export"]["file"], lock["minecraft"], lock["neoforge"]))
                files = lock["files"]
                self.assertEqual(Counter(f["path"].split("/")[0] for f in files),
                                 {"mods": mods, "shaderpacks": shaders, "resourcepacks": 1})
                self.assertEqual(sum(f["size"] for f in files), total)
                by_project = {f["project"]: f["file"] for f in files}
                self.assertEqual(by_project[223794], ae2)
                self.assertEqual(by_project.get(282001), 5714512 if code == "atm10" else None)
                for f in files:
                    projects[f["path"].split("/")[0]].add(f["project"])
                    self.assertEqual(f, distinct.setdefault(f["file"], f))
        self.assertEqual({key: len(ids) for key, ids in projects.items()},
                         {"mods": 563, "shaderpacks": 6, "resourcepacks": 2})
        self.assertEqual(len(set().union(*projects.values())), 571)
        self.assertEqual(len(distinct), 817)

    def test_untrusted_destinations_cannot_be_downloaded(self):
        for name in ("mods/../unrelated.jar", "mods\\path.jar", "/mods/f.jar", "mods/.//x.jar",
                     "mods/D:x.jar", "mods/\0.jar", "config/f.jar", "mods/x.zip"):
            with self.subTest(name=name):
                lock = pack.read_lock("atm10")
                lock["files"][0]["path"] = name
                with self.assertRaises(pack.StageError):
                    pack.validate_lock(lock)


class Staging(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name).resolve()
        self.game = self.root / "game"
        self.report = self.root / "staging.json"
        self.lock = {
            "name": "Pack", "version": "1", "minecraft": "1.21.1", "neoforge": "21.1.268",
            "recommendedRam": 8196, "overrides": 3, "expectedModules": {"example": "2.0"},
            "files": [dict(project=10, **pin(1234001, "mods/old +1.jar", b"old"))],
        }
        self.manifest = {
            "manifestType": "minecraftModpack", "manifestVersion": 1, "overrides": "overrides",
            "name": "Pack", "version": "1",
            "minecraft": {"version": "1.21.1", "recommendedRam": 8196,
                          "modLoaders": [{"id": "neoforge-21.1.268", "primary": True}]},
            "files": [{"projectID": 10, "fileID": 1234001, "required": True}],
        }
        self.modlist = {
            name: {"modId": "example", "version": version, "modrinthHash": hashlib.sha1(data).hexdigest()}
            for name, version, data in [("old +1.jar", "1.0", b"old"), ("new.jar", "2.0", b"new")]
        }
        self.env = {"RUNNER_TEMP": str(self.root), "GITHUB_ACTIONS": "true", "GITHUB_SHA": "a" * 40,
                    "RUNNER_ENVIRONMENT": "github-hosted", "RUNNER_OS": "Linux"}
        self.export()

    def export(self, extra=()):
        buf = BytesIO()
        with ZipFile(buf, "w") as z:
            z.writestr("manifest.json", json.dumps(self.manifest))
            z.writestr("overrides/", b"")
            z.writestr("overrides/config/crash_assistant/modlist.json", json.dumps(self.modlist))
            z.writestr("overrides/mods/new.jar", b"new")
            z.writestr("overrides/kubejs/server_scripts/recipe.js", b"example\r\n")
            for name in extra:
                z.writestr(name, b"extra")
        self.lock["export"] = pin(1234567, "pack.zip", buf.getvalue())
        self.data = {"pack.zip": buf.getvalue(), "old +1.jar": b"old"}
        pack.validate_lock(self.lock)

    def response(self, request, timeout):
        return BytesIO(self.data[unquote(urlsplit(request.full_url).path.split("/")[-1])])

    def invoke(self):
        argv = ["pack", "atm10", "--game-dir", str(self.game), "--report", str(self.report)]
        with patch.dict(os.environ, self.env), patch.object(sys, "argv", argv), \
                patch.object(pack, "read_lock", return_value=self.lock), \
                patch.object(pack, "build_opener") as factory:
            factory.return_value.open.side_effect = self.response
            status = pack.main()
        return status, json.loads(self.report.read_bytes())

    def test_frontmenu_installs_only_config_and_assets_from_authenticated_export(self):
        names = ["config/fancymenu/customization/title_screen_layout.txt", "config/fancymenu/assets/logo.png"]
        self.lock["overrides"] += len(names)
        self.export(["overrides/" + name for name in names])
        with patch.object(pack, "build_opener") as factory:
            factory.return_value.open.side_effect = self.response
            client.frontmenu.configure(self.lock, self.game)
        self.assertEqual({file.relative_to(self.game).as_posix(): file.read_bytes()
                          for file in self.game.rglob("*") if file.is_file()}, dict.fromkeys(names, b"extra"))

    def test_publish_complete_override_tree_preserving_two_versions(self):
        status, report = self.invoke()
        self.assertEqual((status, report["status"], report["sha"]), (0, "staged", "a" * 40))
        self.assertEqual(report["verifiedBytes"], sum(map(len, self.data.values())))
        self.assertEqual(report["counts"], {"mods": 2, "resourcepacks": 0, "shaderpacks": 0})
        self.assertEqual(report["moduleCandidates"], {"example": ["1.0", "2.0"]})
        self.assertIsNone(report["observedModules"])
        self.assertEqual((self.game / "mods/new.jar").read_bytes(), b"new")
        self.assertEqual((self.game / "mods/old +1.jar").read_bytes(), b"old")
        self.assertEqual((self.game / "kubejs/server_scripts/recipe.js").read_bytes(), b"example\r\n")
        self.assertFalse((self.game / "manifest.json").exists())

    def test_digest_mismatch_aborts_and_removes_partials(self):
        self.data["old +1.jar"] = b"bad"
        status, report = self.invoke()
        self.assertEqual((status, report["status"]), (1, "failed"))
        self.assertIn("1234001 SHA-512 mismatch", report["error"])
        self.assertEqual(list(self.root.iterdir()), [self.report])
        self.assertNotIn(str(self.root), self.report.read_text())

    def test_exported_inventory_is_an_independent_check(self):
        self.modlist["new.jar"]["modrinthHash"] = self.modlist["old +1.jar"]["modrinthHash"]
        self.export()
        status, report = self.invoke()
        self.assertEqual(status, 1)
        self.assertIn("exported mod list", report["error"])
        self.assertFalse(self.game.exists())

    def test_pack_identity_loader_and_exact_selection(self):
        for changed in [
            {"version": "2"}, {"overrides": "../"}, {"minecraft": {}}, {"files": []},
            {"files": self.manifest["files"] * 2},
            {"files": [{"projectID": 10, "fileID": 1234001, "required": False}]},
            {"files": [{"projectID": 11, "fileID": 1234001, "required": True}]},
            {"files": [{"projectID": 10, "fileID": 1234002, "required": True}]},
        ]:
            with self.subTest(changed=changed), self.assertRaises(pack.StageError):
                pack.validate_manifest({**self.manifest, **changed}, self.lock)

    def test_unsafe_archive_rejected_before_writes(self):
        link = ZipInfo("overrides/link")
        link.external_attr = (stat.S_IFLNK | 0o777) << 16
        for name in ["overrides/../escape", "overrides//abs", "overrides/C:/escape",
                     "overrides/..\\escape", "outside/file", "/absolute",
                     "overrides/MODS/New.jar", "overrides/mods/old +1.jar", link]:
            with self.subTest(entry=name):
                self.export([name])
                with self.assertRaises(pack.StageError):
                    pack.unpack(BytesIO(self.data["pack.zip"]), self.game, self.lock)
                self.assertFalse(self.game.exists())
                self.assertFalse((self.root / "escape").exists())

    def test_outputs_must_be_new_disjoint_and_hosted(self):
        with patch.dict(os.environ, self.env):
            existing = self.root / "existing"
            existing.mkdir()
            symlink = self.root / "link"
            symlink.symlink_to(self.root.parent, target_is_directory=True)
            for game, report in [
                (existing, self.report), (self.game, existing), (self.game, self.game / "report"),
                (self.root.parent / "other", self.report), (symlink / "escape", self.report),
            ]:
                with self.assertRaises(pack.StageError):
                    pack.hosted_paths(game, report)
            os.environ["RUNNER_ENVIRONMENT"] = "self-hosted"
            with self.assertRaises(pack.StageError):
                pack.hosted_paths(self.game, self.report)

    def test_retries_honor_rate_limits_and_restart_truncated_download(self):
        with patch.object(pack, "build_opener") as factory, patch.object(pack.time, "sleep") as sleep:
            requests = factory.return_value.open
            requests.side_effect = [
                HTTPError("private", 429, "limit", {"Retry-After": "5"}, BytesIO()),
                BytesIO(b"ol"), BytesIO(b"old"),
            ]
            self.assertEqual(pack.download(self.lock["files"][0], self.root), 3)
            self.assertEqual([call.args[0] for call in sleep.call_args_list], [5, 4])
            self.assertTrue(requests.call_args.args[0].full_url.endswith("/1234/001/old%20%2B1.jar"))
            self.assertEqual((self.root / "mods/old +1.jar").read_bytes(), b"old")

    def test_do_not_retry_forbidden_file_or_follow_external_redirect(self):
        with patch.object(pack, "build_opener") as factory:
            requests = factory.return_value.open
            requests.side_effect = HTTPError("private", 403, "forbidden", {}, BytesIO())
            with self.assertRaisesRegex(pack.StageError, r"HTTP 403"):
                pack.download(self.lock["files"][0], self.root)
            self.assertEqual(requests.call_count, 1)
        for url in ["http://edge.forgecdn.net/file", "https://forgecdn.net.example.org/file"]:
            with self.assertRaises(pack.StageError):
                pack.CdnRedirect().redirect_request(None, None, 302, "", {}, url)


if __name__ == "__main__":
    unittest.main()
