"""Staged Forge clients must trace every loaded copy to its shipping artifact."""
import hashlib
import importlib.util
import io
import zipfile
import json
import subprocess
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

from qa.atm import client, forge, ftb, reference, tanks, waystones


class ForgeFixtureTests(unittest.TestCase):
    def test_pack_stations_add_only_the_registered_grid_provider_and_jei(self):
        pack_releases = {
            "1.21.1": {1757848: 10416081, 238222: 9882346, 1689768: 10413293, 233071: 8697050, 531761: 10032224},
            "26.1.2": {1757848: 10416066, 238222: 9751901, 1689768: 10459384, 233071: 9423830, 531761: 10032237},
        }
        for mc, releases in pack_releases.items():
            with self.subTest(mc=mc), patch.object(client.pack, "download"):
                runtime, expected, receipt = client.stations.stage(mc, self.directory)
                self.assertEqual(set(expected), {"justenoughcraftingtables", "craftingtweaks", "balm", "jei", "mezz_config"})
                self.assertEqual(runtime, client.pack.read_lock(client.stations.PACKS[mc])["neoforge"])
                self.assertEqual(len(receipt["files"]), 5)
                self.assertEqual({entry["project"]: entry["file"] for entry in receipt["files"]}, releases)

    def test_station_ports_use_required_runtime_with_jei_and_config(self):
        for mc, runtime, release in (("1.20.1", "47.4.28", "10416098"), ("26.3", "26.3.0.100", "10416075")):
            with (self.subTest(mc=mc), patch.object(client.fabric, "download"), patch.object(client.pack, "hosted_paths"),
                  patch.object(client, "EVIDENCE", self.directory)):
                version, fixture, expected = client.prepare(f"stations-{mc}", self.directory / mc)
                loader = "forge" if mc == "1.20.1" else "neoforge"
                self.assertEqual(version, mc)
                self.assertEqual(json.loads(fixture.read_bytes())["runtime"], {loader: runtime})
                self.assertEqual(expected[loader], runtime)
                self.assertEqual(set(expected), {loader, "justenoughcraftingtables", "jei", "mezz_config"})
                receipt = json.loads((self.directory / "stations-fixtures.json").read_bytes())
                station, config, jei = receipt["artifacts"]
                self.assertEqual(station["coordinate"], "curseforge:1757848:" + release)
                self.assertTrue(config["filename"].startswith("mezz_config-"))
                self.assertTrue(jei["filename"].startswith("jei-"))

    def setUp(self):
        root = tempfile.TemporaryDirectory()
        self.addCleanup(root.cleanup)
        self.directory = Path(root.name)

    def test_waystone_launcher_follows_balms_registered_config_type(self):
        for version, loader, kind in (("26.2", "neoforge", "common"), ("26.3", "neoforge", "local"),
                                      ("26.3", "fabric", "common")):
            with self.subTest(version=version, loader=loader):
                game = self.directory / version / loader
                waystones.configure(version, loader, game)
                file = game / f"config/waystones-{kind}.toml"
                self.assertEqual(list((game / "config").iterdir()), [file])
                self.assertIn('inventoryButton = "any"', file.read_text())

    def test_window_fallback_is_not_a_successful_capture(self):
        self.assertRegex("[desktop] native template layout declined: Region pattern partially clips real slot 1",
                         client.ERRORS)
        self.assertRegex("[desktop] native template callback failed screen=GuiModularStorage", client.ERRORS)
        self.assertNotRegex("SIU_GAMEPLAY_CHECK name=rf-modular_storage-captured-session status=PASS", client.ERRORS)

    def test_chunks_named_runtime_maps_only_reviewed_injections_and_their_call_sites(self):
        spec = importlib.util.spec_from_file_location(
            "forge_remap", Path(__file__).resolve().parents[1] / "tools/remap-controlify-forge-qa.py")
        mapper = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(mapper)
        pin, = [pin for pin in ftb.pins("1.20.1") if pin["project"] == 314906]
        self.assertEqual(pin["file"], 10218557)
        selectors = mapper.PINNED_SELECTORS[pin["sha512"]]
        names = {"m_137580_": "shutdownExecutors", "m_7111_": "interactAt",
                 "m_183879_": "anyPlayerCloseEnoughForSpawning", "m_5771_": "handleChunkBlocksUpdate",
                 "m_183388_": "handleLevelChunkWithLight", "m_6773_": "handleBlockUpdate",
                 "m_280523_": "renderEffects", "m_60181_": "moveBlocks", "m_60436_": "getToPush"}
        jar, mappings = self.directory / "named.jar", self.directory / "maps.zip"
        with zipfile.ZipFile(jar, "w") as archive:
            for path, targets in selectors.items():
                archive.writestr(path, b"".join(map(mapper.class_utf8, targets)))
            archive.writestr("other.class", mapper.class_utf8("m_137580_"))
        with zipfile.ZipFile(mappings, "w") as archive:
            archive.writestr("methods.csv", "searge,name,side,desc\n" + "".join(
                f"{srg},{name},0,\n" for srg, name in names.items()))
        changes = mapper.remap_selectors(jar, mappings, selectors)
        owner = "Lnet/minecraft/world/level/block/piston/PistonStructureResolver;"
        self.assertEqual(changes.pop(owner + "m_60436_()Ljava/util/List;"), owner + "getToPush()Ljava/util/List;")
        del names["m_60436_"]
        self.assertEqual(changes, names)
        with zipfile.ZipFile(jar) as archive:
            self.assertEqual(archive.read("other.class"), mapper.class_utf8("m_137580_"))
            self.assertEqual(archive.read(mapper.CHUNKS_MIXINS + "PistonBaseBlockMixin.class"),
                             mapper.class_utf8("moveBlocks") + mapper.class_utf8(owner + "getToPush()Ljava/util/List;"))
        with self.assertRaisesRegex(ValueError, "Unexpected mixin selector"):
            mapper.remap_selectors(jar, mappings, selectors)

    def test_named_runtime_preserves_descriptors_and_owners(self):
        spec = importlib.util.spec_from_file_location(
            "forge_remap", Path(__file__).resolve().parents[1] / "tools/remap-controlify-forge-qa.py")
        mapper = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(mapper)
        names = {"m_8036_": "canUse", "m_8037_": "tick", "m_6227_": "use", "m_224648_": "buildSurface",
                 "m_188230_": "read", "m_63454_": "write", "m_156246_": "lambda$static$9",
                 "m_20183_": "blockPosition", "m_63706_": "read", "m_7495_": "below", "m_128928_": "read",
                 "m_8714_": "tickChunk", "m_91526_": "onScroll", "m_183407_": "getBlendingData",
                 "m_5885_": "getHeight", "m_91265_": "getOverlay", "m_7856_": "init", "m_6311_": "render"}
        mappings = self.directory / "maps.zip"
        with zipfile.ZipFile(mappings, "w") as archive:
            archive.writestr("methods.csv", "searge,name,side,desc\n" + "".join(
                f"{srg},{name},0,\n" for srg, name in names.items()))
        pins = {pin["mod"]: pin["sha512"] for pin in client.inherited.PINS["1.20.1"]["forge"]}
        pins["keybindspurger"] = client.bindings.PINS["1.20.1"]["keybindspurger"]["sha512"]
        for mod, count in (("biomeswevegone", 7), ("corgilib", 7), ("ohthetreesyoullgrow", 6), ("keybindspurger", 2)):
            with self.subTest(mod=mod):
                selectors = mapper.PINNED_SELECTORS[pins[mod]]
                jar = self.directory / (mod + ".jar")
                with zipfile.ZipFile(jar, "w") as archive:
                    for path, targets in selectors.items():
                        archive.writestr(path, b"".join(map(mapper.class_utf8, targets)))
                changes = mapper.remap_selectors(jar, mappings, selectors)
                self.assertEqual(len(changes), count)
                for original, mapped in changes.items():
                    method, = [srg for srg in names if srg in original]
                    self.assertEqual(mapped, original.replace(method, names[method]))
        self.assertNotIn(pins["geckolib"], mapper.PINNED_SELECTORS)

    def test_reporter_remap_keeps_bundled_files_and_rejects_duplicate_data(self):
        spec = importlib.util.spec_from_file_location(
            "forge_remap", Path(__file__).resolve().parents[1] / "tools/remap-controlify-forge-qa.py")
        mapper = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(mapper)
        pin, = client.moddiff.inputs("1.20.1", "forge")
        self.assertEqual(mapper.CRASH_ASSISTANT_SHA512, pin["sha512"])
        source = self.directory / "source.jar"
        child = "META-INF/jarjar/app.jar"
        for duplicate in (False, True):
            app = io.BytesIO()
            with self.assertWarns(UserWarning), zipfile.ZipFile(app, "w") as jar:
                for name in ("META-INF/versions/", "META-INF/versions/9/"):
                    jar.writestr(name, b"")
                    jar.writestr(name, b"")
                jar.writestr("data", b"original")
                if duplicate:
                    jar.writestr("data", b"replacement")
            with zipfile.ZipFile(source, "w") as jar:
                jar.writestr(child, app.getvalue())
            if duplicate:
                with self.assertRaisesRegex(ValueError, "duplicate reporter entry data"):
                    mapper.stage_reporter(source, self.directory / "invalid.jar")
            else:
                staged = self.directory / "staged.jar"
                mapper.stage_reporter(source, staged)
                with zipfile.ZipFile(staged) as outer, zipfile.ZipFile(io.BytesIO(outer.read(child))) as clean:
                    self.assertEqual(clean.namelist(), ["META-INF/versions/", "META-INF/versions/9/", "data"])
                    self.assertEqual(clean.read("data"), b"original")

    def test_drawlayers_pins_the_reviewed_immediatelyfast_annotations(self):
        spec = importlib.util.spec_from_file_location(
            "forge_remap", Path(__file__).resolve().parents[1] / "tools/remap-controlify-forge-qa.py")
        mapper = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(mapper)
        files = {pin["mod"]: pin for pin in client.drawlayers.inputs("1.20.1", "forge")}
        self.assertEqual(files["immediatelyfast"]["version_id"], "10309432")
        self.assertEqual(files["immediatelyfast"]["sha512"], mapper.IMMEDIATELYFAST_SHA512)
        self.assertEqual(set(mapper.ANNOTATION_MANIFESTS).intersection(pin["sha512"] for pin in files.values()),
                         {mapper.IMMEDIATELYFAST_SHA512})

    def test_terrain_selects_audited_dependencies_and_only_the_reviewed_tectonic_selectors(self):
        spec = importlib.util.spec_from_file_location(
            "forge_remap", Path(__file__).resolve().parents[1] / "tools/remap-controlify-forge-qa.py")
        mapper = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(mapper)
        files = {pin["mod"]: pin for pin in client.terrain.inputs("1.20.1", "forge")}
        self.assertEqual(files["lithostitched"]["version_id"], "9486341")
        self.assertEqual(files["tectonic"]["version_id"], "7197834")
        self.assertEqual(files["tectonic"]["sha512"], mapper.TECTONIC_SHA512)
        self.assertEqual(set(mapper.ANNOTATION_MANIFESTS).intersection(pin["sha512"] for pin in files.values()),
                         {mapper.TECTONIC_SHA512})
        pack = {pin["mod"]: pin for pin in client.terrain.inputs("26.1.2", "neoforge", pack=True)}
        self.assertNotIn("apollib", pack)
        self.assertEqual(pack["terralith"]["version_id"], "7841479")
        self.assertEqual(pack["terralith"]["sha512"], next(pin["sha512"] for pin in client.pack.read_lock("atm11")["files"]
                                                          if pin["file"] == 7841479))

    def test_bumblezone_named_runtime_maps_shared_injections_and_field_accessors(self):
        spec = importlib.util.spec_from_file_location(
            "forge_remap", Path(__file__).resolve().parents[1] / "tools/remap-controlify-forge-qa.py")
        mapper = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(mapper)
        with patch.object(client.pack, "download"):
            _, _, receipt = client.bumblezone.stage("1.20.1", self.directory)
        pin, = receipt["files"]
        self.assertEqual((pin["file"], pin["sha512"]), (9914082, mapper.BUMBLEZONE_SHA512))
        glow = "m_91314_(Lnet/minecraft/world/entity/Entity;)Z"
        tick = "Lnet/minecraft/world/entity/Entity;m_8119_()V"
        annotations = [("LModifyReturnValue;", {"method": [glow], "at": ("LAt;", {"target": tick})}),
                       ("LAccessor;", {"value": "f_58855_"}), ("LExample;", {"value": "ignore m_8119_"})]
        selectors = {"first.class": list(mapper.annotation_selectors(annotations)), "second.class": [tick]}
        self.assertEqual(selectors["first.class"], [glow, tick, "f_58855_"])
        jar, mappings = self.directory / "named.jar", self.directory / "maps.zip"
        with zipfile.ZipFile(mappings, "w") as archive:
            archive.writestr("methods.csv", "searge,name\nm_91314_,shouldEntityAppearGlowing\nm_8119_,tick\n")
            archive.writestr("fields.csv", "searge,name\nf_58855_,type\n")
        with zipfile.ZipFile(jar, "w") as archive:
            for path, targets in selectors.items():
                archive.writestr(path, b"".join(map(mapper.class_utf8, targets)))
        with self.assertRaisesRegex(ValueError, "Missing mixin classes"):
            mapper.remap_selectors(jar, mappings, {**selectors, "missing.class": [tick]})
        changes = mapper.remap_selectors(jar, mappings, selectors)
        self.assertEqual(changes, {glow: glow.replace("m_91314_", "shouldEntityAppearGlowing"),
                                   tick: tick.replace("m_8119_", "tick"), "f_58855_": "type"})
        with zipfile.ZipFile(jar) as archive:
            for path, targets in selectors.items():
                self.assertEqual(archive.read(path), b"".join(mapper.class_utf8(changes[key]) for key in targets))

    def test_named_remap_keeps_only_unmodified_published_companions(self):
        spec = importlib.util.spec_from_file_location(
            "forge_remap", Path(__file__).resolve().parents[1] / "tools/remap-controlify-forge-qa.py")
        remap = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(remap)

        def archive(files):
            buffer = io.BytesIO()
            with zipfile.ZipFile(buffer, "w") as output:
                for name, data in files.items():
                    output.writestr(name, data)
            return buffer

        assets = {"gui.png": b"art", "Menu.class": b"class"}
        mapped = assets | {"Menu.class": b"named"}
        for base, suffix in (("KO316", "EC"), ("SIGNFILE", "DSA")):
            sf, companion = f"META-INF/{base}.SF", f"META-INF/{base}.{suffix}"
            publisher = assets | {sf: b"metadata", companion: b"companion"}
            retained = mapped | {companion: b"companion"}
            for good in (retained, mapped):
                remap.verify_resources(archive(publisher), archive(good))
            for bad in (retained | {companion: b"changed"}, retained | {sf: b"metadata"},
                        retained | {f"META-INF/OTHER.{suffix}": b"companion"}, retained | {"gui.png": b"changed"},
                        {companion: b"companion"}):
                with self.subTest(bad=bad), self.assertRaises(AssertionError):
                    remap.verify_resources(archive(publisher), archive(bad))
            with self.assertRaises(AssertionError):
                remap.verify_resources(archive(retained), archive(retained))

    def test_neoforge_modal_dependency_failure_stops_client_even_across_log_reads(self):
        self.assert_client_stops("launch.log", b"startup\n-- Mod load", b"ing issue for: ctm --\n", "Minecraft crashed")

    def test_fml_startup_failure_stops_before_blocking_at_the_error_dialog(self):
        self.assert_client_stops("fml.log", b"[main/ERROR] Failed to start FML: net.neoforged.fml.",
                                 b"ModLoadingException: Loading errors encountered:\n", "Minecraft crashed")

    def test_harness_setup_failure_stops_the_title_screen(self):
        self.assert_client_stops("driver.log", b"[ERROR] Functional test harness failed to ini",
                                 b"tialize\njava.lang.reflect.InvocationTargetException\n", "harness unavailable")
        self.assert_client_stops("missing.log", b"[WARN] Functional tests requested, but test sources ",
                                 b"were not included. Re-run with -PincludeFunctionalTests=true.\n", "harness unavailable")

    def assert_client_stops(self, filename, first, second, message):
        log = self.directory / filename
        with patch.object(client.subprocess, "Popen") as start:
            process = start.return_value.__enter__.return_value
            parts = iter((first, second))

            def wait(timeout=None):
                if timeout is None:
                    return -15
                with log.open("ab") as output:
                    output.write(next(parts))
                raise subprocess.TimeoutExpired("game", timeout)

            process.wait.side_effect = wait
            with self.assertRaisesRegex(RuntimeError, message):
                client.run_client(["game"], log)
            process.terminate.assert_called_once_with()

    def test_native_crash_retains_only_bounded_sanitized_stack_frames(self):
        game = self.directory / "game"
        game.mkdir()
        (game / "hs_err_pid7.log").write_text(
            "Command Line: private\nNative frames: (J=compiled Java)\nC  [libX11.so+0x1] XCloseDisplay\n"
            "V  bearer private\n\nJava frames:\nj  game.Exit.finish()V\n\nEnvironment:\n"
            "C  private\n" + "Native frames:\n" + "C  [libGL.so+0x4]\n" * 500, encoding="utf-8")
        with patch.object(client, "EVIDENCE", self.directory):
            client.collect(self.directory / "output", self.directory / "launch.log", game)
        frames = (self.directory / "jvm-frames.log").read_text(encoding="utf-8")
        self.assertIn("XCloseDisplay", frames)
        self.assertIn("game.Exit.finish", frames)
        self.assertIn("[redacted]", frames)
        self.assertNotIn("private", frames)
        self.assertEqual(len(frames.splitlines()), 96)

    def test_refoxed_forge_stages_the_legacy_original_only(self):
        with (patch.object(client.pack, "hosted_paths"), patch.object(client.pack, "download") as download,
              patch.object(client, "EVIDENCE", self.directory)):
            mc, fixture, expected = client.prepare("refoxed-1.20.1", self.directory)
        self.assertEqual(mc, "1.20.1")
        self.assertEqual(expected, {"forge": "47.4.0", "invtweaks": "1.2.2"})
        artifact, = json.loads(fixture.read_bytes())["artifacts"]
        self.assertEqual(artifact["curseforgeFileId"], 6816947)
        self.assertEqual(Path(artifact["path"]), self.directory / "forge-inputs/mods/invtweaks-1.20.1-1.2.2.jar")
        self.assertEqual(download.call_count, 1)
        self.assertFalse(list((self.directory / "game/mods").iterdir()))

    def test_ender_storage_config_follows_the_game_in_both_clients(self):
        for reference in (False, True):
            root = self.directory / ("original" if reference else "desktop")
            with (self.subTest(reference=reference), patch.object(client.pack, "hosted_paths"),
                  patch.object(client.pack, "download"), patch.object(client, "EVIDENCE", root)):
                client.prepare("enderlinks-1.20.1", root, reference=reference)
                self.assertEqual((root / "game/config/EnderStorage.cfg").read_text(encoding="utf-8"),
                                 'I:"item_storage_size"=0\n')
                self.assertFalse((root / "forge-inputs/config/EnderStorage.cfg").exists())

    def test_originals_staged_separately_from_named_runtime(self):
        with (patch.object(client.pack, "hosted_paths"), patch.object(client.pack, "download") as download,
              patch.object(client, "EVIDENCE", self.directory)):
            mc, fixture, expected = client.prepare("tanks-1.20.1", self.directory)
        data = json.loads(fixture.read_bytes())
        self.assertEqual(mc, "1.20.1")
        self.assertEqual(data["loader"], "forge")
        self.assertEqual(data["runtime"], {"forge": "47.4.0"})
        self.assertEqual(expected["sophisticatedstorageinmotion"], "0.10.45.412")
        self.assertEqual(download.call_count, 3)
        self.assertFalse(list((self.directory / "game" / "mods").iterdir()))
        self.assertEqual({row["curseforgeFileId"] for row in data["artifacts"]}, {10466961, 10466946, 10196763})
        for row in data["artifacts"]:
            self.assertEqual(Path(row["path"]), self.directory / "forge-inputs" / "mods" / row["filename"])

    def test_mobile_profiles_keep_required_menus(self):
        for version, has_tank in [("1.21.11", False), ("26.2", True), ("26.3", True)]:
            with self.subTest(version=version), patch.object(client.pack, "download"):
                _, mods, _ = tanks.stage(version, self.directory, mobile=True)
                self.assertIn("sophisticatedstorageinmotion", mods)
                frames, checks = tanks.mobile_evidence(version)
                self.assertEqual("moving-tank-filled" in frames, has_tank)
                self.assertEqual("horse-tank-saddle-filter" in checks, has_tank)
                self.assertEqual("llama-barrel-carpeted" in frames, version.startswith("26."))
                self.assertEqual("llama-barrel-carpet-filter" in checks, version.startswith("26."))
                self.assertIn("moving-limited-loaded", frames)
                self.assertIn("horse-barrel-authority", checks)
                if has_tank:
                    _, regular, _ = tanks.stage(version, self.directory)
                    self.assertNotIn("sophisticatedstorageinmotion", regular)

    def test_mobile_profiles_can_run_without_the_stationary_sequence(self):
        for version in ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2", "26.3"):
            with self.subTest(version=version), patch.object(client.pack, "download"):
                self.assertIn("mobile-" + version, client.PROFILES)
                self.assertIn("mobile-" + version, reference.PROFILES)
                self.assertEqual("mobileslot-" + version in reference.PROFILES, version.startswith("26."))
                self.assertNotIn("mobileslot-" + version, client.PROFILES)
                if version.startswith("26."):
                    self.assertEqual(reference.blocks("mobile", version), reference.blocks("mobileslot", version))
                    self.assertEqual("sophisticatedstorageinmotion:moving_storage",
                                     reference.MOBILE_MENUS["llama-barrel-carpeted"])
                _, mods, _ = tanks.stage(version, self.directory, mobile=True)
                self.assertEqual(set(mods), {"sophisticatedcore", "sophisticatedstorage", "sophisticatedstorageinmotion"})
                frames, checks = tanks.mobile_evidence(version)
                for state in ("emptied", "filled"):
                    label = "tank-bucket-" + state
                    self.assertEqual("moving-" + label in frames, version != "1.21.11")
                    self.assertEqual("moving-" + label + "-authority" in checks, version != "1.21.11")
                    self.assertIn("moving-" + label, reference.MOBILE_MENUS)
                    self.assertIn("mounted-" + label, reference.MOUNTED_MENUS)
                    self.assertIn("mounted-" + label, tanks.MOUNTED_FRAMES)
                    self.assertIn("mounted-" + label + "-authority", tanks.MOUNTED_CHECKS)

    def test_create_uses_only_its_own_addon_and_supported_loader(self):
        with patch.object(client.pack, "download"):
            _, mods, _ = tanks.stage("1.20.1", self.directory, mounted=True)
            self.assertEqual(mods["create"], "6.0.8")
            self.assertEqual(mods["sophisticatedstoragecreateintegration"], "0.1.29.261")
            self.assertNotIn("sophisticatedstorageinmotion", mods)
            _, regular, _ = tanks.stage("1.20.1", self.directory)
            self.assertNotIn("create", regular)
            self.assertIn("sophisticatedstorageinmotion", regular)
            with self.assertRaises(ValueError):
                tanks.stage("1.21.11", self.directory, mounted=True)

    def test_reference_archives_are_pinned_before_remap(self):
        source = self.directory / "upstream.jar"
        source.write_bytes(b"publisher")
        fixture = self.directory / "fixture.json"
        fixture.write_text(json.dumps({"artifacts": [{"path": str(source), "filename": source.name,
                             "sha512": hashlib.sha512(source.read_bytes()).hexdigest()}]}), encoding="utf8")
        game = self.directory / "game"
        game.mkdir()
        staged = forge.native_inputs(game, fixture)
        self.assertEqual(staged[0]["sha256"], forge.sha256(source))
        self.assertEqual((game / "original-mods" / source.name).read_bytes(), source.read_bytes())
        source.write_bytes(b"changed")
        other = self.directory / "other"
        other.mkdir()
        with self.assertRaisesRegex(RuntimeError, "Changed native Forge original"):
            forge.native_inputs(other, fixture)

    def test_backpack_shortcuts_do_not_rely_on_storage_or_create(self):
        for version in ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2", "26.3"):
            with self.subTest(version=version), patch.object(client.pack, "download"):
                self.assertIn("stash-" + version, client.PROFILES)
                self.assertIn("stash-" + version, reference.PROFILES)
                _, mods, receipt = tanks.stage(version, self.directory, portable=True)
                self.assertEqual(set(mods), {"sophisticatedcore", "sophisticatedbackpacks"})
                self.assertEqual(len(receipt["files"]), 2)
                with self.assertRaises(ValueError):
                    tanks.stage(version, self.directory, portable=True, mobile=True)

    def test_create_backpack_fixtures_do_not_require_storage(self):
        for version in ("1.20.1", "1.21.1"):
            with self.subTest(version=version), patch.object(client.pack, "download"):
                _, mods, _ = tanks.stage(version, self.directory, backpack=True)
                self.assertEqual(set(mods), {"create", "sophisticatedcore", "sophisticatedbackpacks",
                                             "sophisticatedbackpackscreateintegration"})
                with self.assertRaises(ValueError):
                    tanks.stage(version, self.directory, mounted=True, backpack=True)

    def test_production_preserves_shipping_bytes_and_rejects_extra_mods(self):
        game = self.directory / "production"
        mods = game / "mods"
        mods.mkdir(parents=True)
        source = self.directory / "subject.jar"
        source.write_bytes(b"subject")
        runtime = mods / source.name
        runtime.write_bytes(source.read_bytes())
        staged = [{"file": str(source), "filename": source.name, "sha256": forge.sha256(source)}]
        (mods / "villages-observer-srg.jar").write_bytes(b"observer")
        self.assertEqual(forge.verify_production(staged, game)["operation"], "production")
        runtime.write_bytes(b"modified")
        with self.assertRaisesRegex(RuntimeError, "Changed production Forge archive"):
            forge.verify_production(staged, game)
        runtime.write_bytes(source.read_bytes())
        (mods / "extra.jar").write_bytes(b"unexpected")
        with self.assertRaisesRegex(RuntimeError, "Unexpected production Forge mod"):
            forge.verify_production(staged, game)

    def test_changed_jar_or_mapping_is_rejected(self):
        game = self.directory / "game"
        source = self.directory / "subject.jar"
        original = game / "original-mods" / source.name
        mapped = game / "mods" / source.name
        mappings = self.directory / "mappings"
        tool = self.directory / "installer"
        source.write_bytes(b"published")
        original.parent.mkdir(parents=True)
        original.write_bytes(source.read_bytes())
        mapped.parent.mkdir()
        mapped.write_bytes(b"runtime")
        mappings.write_bytes(b"names")
        tool.write_bytes(b"program")
        staged = [{"filename": source.name, "file": str(source), "sha256": forge.sha256(source)}]
        record = {"operation": "SRG_TO_MCP", "installer_tools": str(tool), "installer_tools_sha256": forge.sha256(tool),
                  "mappings": str(mappings), "mappings_sha256": forge.sha256(mappings),
                  "artifacts": [{"original": str(original), "original_sha256": forge.sha256(original),
                                 "mapped": str(mapped), "mapped_sha256": forge.sha256(mapped)}]}
        (self.directory / "forge-remap-lineage.json").write_text(json.dumps(record), encoding="utf8")
        self.assertEqual(forge.verify(staged, game, self.directory), record)
        for path in (source, original, mapped, mappings, tool):
            with self.subTest(path=path):
                content = path.read_bytes()
                path.write_bytes(b"changed")
                with self.assertRaises(RuntimeError):
                    forge.verify(staged, game, self.directory)
                path.write_bytes(content)
