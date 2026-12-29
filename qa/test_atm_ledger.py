"""Keep the initial ATM audit and subsequent target decisions traceable."""
import csv
import json
from pathlib import Path
import re
import tomllib
import unittest

from qa.atm import client, reference, routes


ROOT = Path(__file__).resolve().parents[1]
LEDGER = ROOT / "compatibility" / "atm"


def rows(name):
    with (LEDGER / f"{name}.csv").open(encoding="utf8", newline="") as stream:
        return list(csv.DictReader(stream))


def key(row):
    return row["project"], row["minecraft"], row["loader"]


class AtmLedgerTest(unittest.TestCase):
    def test_video_controls_use_the_pack_graphics_files(self):
        for name, mc in (("atm10", "1.21.1"), ("atm11", "26.1.2")):
            profile = "videopack-" + mc
            self.assertIn(profile, client.PROFILES)
            self.assertIn(profile, reference.PROFILES)
            files = client.pack.read_lock(name)["files"]
            self.assertCountEqual([pin["project"] for pin in files if pin["project"] in client.videopack.PROJECTS],
                                  client.videopack.PROJECTS.keys())
            self.assertTrue(any(pin["path"].startswith("shaderpacks/BSL_") for pin in files))
            self.assertEqual(sum(pin["path"].startswith("shaderpacks/Complementary") for pin in files), 2)

    def test_shader_search_and_standalone_sodium_use_compatible_pairs(self):
        for mc in ("26.1.2", "26.2"):
            for loader in ("fabric", "neoforge"):
                with self.subTest(mc=mc, loader=loader):
                    renderer = client.videopack.inputs(mc, loader, sodium_only=True)
                    iris = client.videopack.inputs(mc, loader)
                    self.assertEqual({f["mod"].replace("-", "_") for f in renderer}, {"sodium", "sodium_extra"})
                    self.assertEqual({f["mod"].replace("-", "_") for f in iris},
                                     {"sodium", "sodium_extra", "iris", "euphoria_patcher", "iris_search"})
                    for files, version, extra in ((renderer, "0.9.4", "0.9.6"), (iris, "0.9.2", "0.9.5")):
                        names = {f["mod"].replace("-", "_"): f["filename"] for f in files}
                        self.assertIn(version, names["sodium"])
                        self.assertIn(extra, names["sodium_extra"])

    def test_shared_editor_actions_match_the_selected_loader_and_controls(self):
        self.assertIn(client.editors.OPENGL, reference.PROFILES)
        self.assertEqual(client.scenario_for(client.editors.OPENGL), "editors")
        for mc in client.editors.PROFILES:
            for fabric in (False, True):
                with self.subTest(version=mc, fabric=fabric):
                    views = client.editors.screens(mc, fabric)
                    checks = client.editors.checks(mc, fabric)
                    self.assertTrue(set(views) <= checks)
                    self.assertTrue({label + "-native" for label in views} <= checks)
                    self.assertEqual("editor-refresh" in views, mc.startswith("26."))
                    stream = not fabric and mc in ("26.1.2", "26.3")
                    self.assertEqual("editor-stream" in views, stream)
                    self.assertEqual("editor-stream-visible" in checks, stream)
                    self.assertEqual("editor-scroll-back" in checks, fabric and mc != "1.20.1")
                    self.assertEqual("editor-increment" in checks, mc in ("1.20.1", "1.21.1"))
                    for link in ("editor-discord", "editor-patreon"):
                        self.assertEqual(link in views, mc == "1.21.1")
                    self.assertEqual("editor-widgets-close" in checks, "editor-widgets" in views)

    def test_connector_preserves_both_atm11_and_audited_releases(self):
        from unittest.mock import patch
        from qa.atm import connector, pack, fabric

        with patch.object(pack, "download") as download, patch.object(fabric, "artifact") as artifact:
            _, shipped, _ = connector.stage("26.1.2", Path("unused"))
            download.assert_called_once()
            artifact.assert_not_called()
            self.assertEqual(download.call_args.args[0]["file"], 9731547)
            self.assertEqual(shipped, {"pipe_connector": "0.6.12"})
            _, audited, _ = connector.stage("26.1.2", Path("unused"), audited=True)
            artifact.assert_called_once()
            self.assertEqual(artifact.call_args.args[0]["version_id"], "10474487")
            self.assertEqual(audited, {"pipe_connector": "0.6.13"})

    def test_standalone_library_profiles_use_exact_audit_releases(self):
        from unittest.mock import patch
        from qa.atm import idnet, pack, theurgy

        for fixture, mc, editions in (
                (idnet, "1.21.1", {232758: (10471955, "cyclopscore", "1.30.5"),
                                   247007: (10471762, "commoncapabilities", "2.12.0")}),
                (idnet, "26.1.2", {232758: (10498970, "cyclopscore", "1.31.9"),
                                   247007: (10519329, "commoncapabilities", "2.12.1")}),
                (theurgy, "26.1.2", {1521685: (10115062, "codedefinedgui", "1.15.0")}),
                (theurgy, "26.3", {1521685: (10115064, "codedefinedgui", "1.17.0")})):
            with self.subTest(mc=mc, fixture=fixture.__name__), patch.object(pack, "download") as download:
                base_runtime, before, base = fixture.stage(mc, Path("unused"))
                download.reset_mock()
                runtime, expected, receipt = fixture.stage(mc, Path("unused"), audited=True)
                self.assertEqual(runtime, base_runtime)
                self.assertEqual([c.args[0] for c in download.call_args_list], receipt["files"])
                self.assertEqual([p for p in base["files"] if p["project"] not in editions],
                                 [p for p in receipt["files"] if p["project"] not in editions])
                for project, (file, mod, version) in editions.items():
                    pin, = [p for p in receipt["files"] if p["project"] == project]
                    self.assertEqual((pin["file"], expected[mod]), (file, version))
                    self.assertNotEqual(before[mod], version)

    def test_monolib_minimum_loader_on_26_3(self):
        from unittest.mock import patch
        from qa.atm import libhooks

        with patch.object(libhooks.fabric, "artifact", side_effect=lambda pin, _: pin):
            runtime, expected, receipt = libhooks.stage("26.3", Path("unused"))
        self.assertEqual(expected["monolib"], "4.1.2")
        self.assertIn("monolib", {entry["mod"] for entry in receipt["artifacts"]})
        self.assertGreaterEqual(tuple(map(int, runtime.split("."))), (26, 3, 0, 99))

    def test_patchouli_consumers_stage_the_matching_pack_book(self):
        from unittest.mock import patch
        from qa.atm import actual, apotheosis, apothlatest, pack, patchouli

        for mc, (source, release) in patchouli.PACKS.items():
            lock = pack.read_lock(source)
            book, = [pin for pin in lock["files"] if pin["project"] == 306770]
            for fixture in (actual, apotheosis, apothlatest):
                if mc not in fixture.PROFILES:
                    continue
                with self.subTest(version=mc, fixture=fixture.__name__), patch.object(pack, "download") as download:
                    loader, expected, receipt = fixture.stage(mc, Path("unused"))
                    self.assertEqual(loader, lock["neoforge"])
                    self.assertEqual(receipt["source"], source)
                    self.assertEqual(expected["patchouli"], release)
                    self.assertIn(book, receipt["files"])
                    download.assert_any_call(book, Path("unused"))

    def test_trial_vaults_catalog_keeps_each_loadable_release(self):
        from qa.atm import catalogfiles, catalogitems

        slug = "repeatable-trial-vaults"
        mod = "repeatable_trial_vaults"
        for mc, loader, file in (("26.1.2", "neoforge", "8444064"), ("26.2", "neoforge", "8444064"),
                                 ("26.2", "fabric", "8444060"), ("26.3", "neoforge", "8906040")):
            with self.subTest(mc=mc, loader=loader):
                pin, = catalogfiles.inputs(mc, loader, {slug: mod}, catalogitems.MODRINTH, ("Shared",))
                self.assertEqual(pin["version_id"], file)
                installed = {p["mod"]: p["version_id"] for p in catalogitems.inputs(mc, loader)}
                self.assertTrue(set(catalogitems.PROJECTS.values()) | set(catalogitems.LIBRARIES.values()) <= installed.keys())
                if (mc, loader) == ("26.2", "neoforge"):
                    self.assertNotIn(mod, installed)
                else:
                    self.assertEqual(installed[mod], file)

    def test_cloud_glass_camera_uses_the_audited_files(self):
        from unittest.mock import patch

        for target in rows("targets"):
            if target["project"] != "cloud-glass":
                continue
            mc = target["minecraft"]
            self.assertIn("cloudglass-" + mc, reference.PROFILES)
            with self.subTest(mc=mc), patch.object(client.pack, "download") as download:
                _, expected, evidence = client.cloudglass.stage(mc, Path("unused"))
                pin, = evidence["files"]
                self.assertEqual(str(pin["file"]), target["upstream"].rsplit("/", 1)[1])
                self.assertEqual(len(pin["sha512"]), 128)
                self.assertEqual(expected["cloudglass"] == "2.3.0", mc == "1.21.11")
                download.assert_called_once_with(pin, Path("unused"))


    def test_village_production_forge_requires_full_release(self):
        self.assertIn("villagesprod-1.20.1", reference.PROFILES)
        pins = client.villages.pins("1.20.1", False, production=True)
        releases = {p["version_id"] for p in pins}
        self.assertTrue({"6789339", "6792379", "5550420"} <= releases)
        self.assertNotIn("4862060", releases)

    def test_village_data_control_has_all_interactions_without_formations(self):
        from tempfile import TemporaryDirectory
        from unittest.mock import patch
        from zipfile import ZipFile

        control = client.villages.Data
        for mc in ("1.20.1", "1.21.11", "1.21.11-fabric", "26.1.2-fabric", "26.2-fabric", "26.3-fabric"):
            self.assertIn("villages-" + mc, reference.PROFILES)
            self.assertIn("villagesdata-" + mc, reference.PROFILES)
        self.assertEqual(control.FRAMES, client.villages.FRAMES)
        self.assertEqual(control.CHECKS, client.villages.CHECKS)

        def archive(pin, game):
            path = game / "mods" / pin["filename"]
            path.parent.mkdir(parents=True, exist_ok=True)
            with ZipFile(path, "w") as jar:
                jar.writestr("META-INF/mods.toml", "not a resource")
                for name in control.RESOURCES.get(pin["version_id"], ()):
                    jar.writestr(name, pin["version_id"])
            return {"path": str(path), "filename": path.name, "sha512": pin["sha512"]}

        for mc in ("1.20.1", "1.21.11"):
            with self.subTest(mc=mc), TemporaryDirectory() as folder, patch.object(client.fabric, "artifact", archive):
                root = Path(folder)
                _, mods, receipt = control.stage(mc, root)
                control.verify(mods)
                for mod in ("formations", "formationsoverworld", "formationsnether"):
                    with self.assertRaises(RuntimeError):
                        control.verify({mod: "1.0.2"})
                self.assertFalse(any("formations" in row["filename"] for row in receipt["artifacts"]))
                self.assertEqual(len(receipt["resources"]), 3)
                resources = root / "village-data"
                self.assertFalse((resources / "META-INF").exists())
                for entry in receipt["resources"]:
                    self.assertEqual((resources / entry["path"]).read_text(), entry["file"])

    def test_security_devices_share_all_block_and_item_cases_with_the_boat_reproducer(self):
        for mc in ("26.2", "26.3"):
            with self.subTest(mc=mc):
                self.assertIn("security-" + mc, client.PROFILES)
                self.assertIn("security-" + mc, reference.PROFILES)
                self.assertIn("securitydevices-" + mc, reference.PROFILES)
                self.assertNotIn("securitydevices-" + mc, client.PROFILES)
                full = reference.capture_plan("security", mc, "neoforge")
                devices = reference.capture_plan("securitydevices", mc, "neoforge")
                self.assertEqual(full["blocks"], client.security.BLOCKS)
                self.assertEqual(full["items"], client.security.ITEMS)
                self.assertEqual(devices, dict(full, scenario="securitydevices"))

    def test_workbench_screens_cover_both_loaders(self):
        for mc in client.workbenches.PROFILES:
            for loader in ("fabric", client.loader_for(mc)):
                with self.subTest(mc=mc, loader=loader):
                    sources = client.workbenches.routes(mc, loader)
                    self.assertEqual(reference.blocks("workbenches", mc, loader=loader),
                                     {name: route[0] for name, route in sources.items()})
                    for block, _, screen in sources.values():
                        self.assertTrue(screen.startswith(reference.SCREEN_PACKAGES[block.split(":")[0]]))

    def test_forge_chipped_chisel_uses_its_publisher_recipes(self):
        self.assertEqual({pin["file"] for pin in client.corelib.chipped_pins()}, {5813138, 5176879, 5659871, 7524469})
        plan = reference.capture_plan("corelib", "1.20.1", "forge")
        self.assertEqual(plan["items"]["pack-chipped"], client.chisel.ITEM)
        self.assertNotIn("pack-chipped", reference.capture_plan("corelib", "1.20.1", "fabric")["items"])

    def test_every_hosted_profile_reaches_its_gradle_fixture(self):
        workflow = (ROOT / ".github/workflows/remote.yml").read_text(encoding="utf8")
        # All packaged runs reach exactly one job. Only the small shared-ci
        # exceptions are enumerated. Capture choices live in the two launchers.
        stages = {"atm10-stage", "atm11-stage", "multiplayer", "multiplayer-fly", "multiplayer-lootr", "multiplayer-client-only", "multiplayer-server-only"}
        script = (ROOT / ".github/ci/packaged.sh").read_text(encoding="utf8")
        cases = re.findall(r"^  ([a-z0-9|-]+)\)", script, re.MULTILINE)
        self.assertEqual({p for case in cases for p in case.split("|")}, stages)
        expected = list(client.PROFILES) + [f"reference-{p}" for p in reference.PROFILES]
        self.assertEqual(len(expected), len(set(expected)))
        for profile in expected:
            self.assertNotIn(":", profile)
            self.assertNotIn(profile.lower(), stages)
            self.assertFalse(profile.lower().startswith("review-"))
        conditions = re.findall(r"^    if: \$\{\{ (.*) \}\}$", workflow, re.MULTILINE)
        self.assertEqual(len(conditions), 3, "shared, review and capture routes")
        shared, review, capture = conditions
        reserved = "startsWith(inputs.profile, 'review-')"
        routes = re.findall(r"contains\(fromJSON\('([^']+)'\), inputs.profile\)", workflow)
        self.assertEqual(len(routes), 2)
        for route in routes:
            self.assertCountEqual(json.loads(route), stages)
        self.assertEqual(routes[0], routes[1])
        other = f"contains(inputs.profile, ':') || contains(fromJSON('{routes[0]}'), inputs.profile)"
        self.assertEqual(shared, f"inputs.suite != 'packaged' || (!{reserved} && ({other}))")
        self.assertEqual(review, f"inputs.suite == 'packaged' && {reserved}")
        self.assertEqual(capture, f"inputs.suite == 'packaged' && !{reserved} && !({other})")
        for condition in conditions:
            self.assertLess(len(condition), 21000)
        self.assertIn('qa.atm.client -- "$PROFILE"', workflow)
        self.assertIn('qa.atm.reference --profile="${PROFILE#reference-}"', workflow)
        for launcher in ("client", "reference"):
            source = (ROOT / "qa/atm" / (launcher + ".py")).read_text(encoding="utf8")
            self.assertIn("choices=PROFILES", source)
        for profiles, script, variable in (
            (client.PROFILES, "chest-close-qa.init.gradle", "fullScenario"),
            (reference.PROFILES, "atm-reference/qa.init.gradle", "scenario"),
        ):
            config = (ROOT / "functional-tests" / script).read_text(encoding="utf8")
            prefix = "def stagedClient = fullGameplay && " if variable == "fullScenario" else "!("
            scenarios = re.search(rf"{re.escape(prefix)}{variable} in \[([^\]]+)\]", config)
            self.assertIsNotNone(scenarios, script)
            # Dependency, release and saved-config variants reuse the same gameplay steps.
            routed = {profile: client.scenario_for(profile) for profile in profiles}
            self.assertEqual({p: route for p, route in routed.items() if route != p.partition("-")[0]},
                             {"mekjei-1.20.1": "mekanism", "compasssaved-1.21.11-fabric": "compasses",
                              "aearcanestable-26.1.2": "aearcane", "editorsgl-26.3": "editors",
                              "connectoraudit-26.1.2": "connector",
                              "idnetlibs-1.21.1": "idnet", "idnetlibs-26.1.2": "idnet",
                              "relicgear-1.20.1": "relics", "relicgear-1.21.1": "relics", "relicpack-1.21.1": "relics",
                              "theurgygui-26.1.2": "theurgy", "theurgygui-26.3": "theurgy"}, script)
            self.assertEqual(set(re.findall(r"'([^']+)'", scenarios[1])), set(routed.values()), script)
            catalog = "qa/atm/fabric-profiles.txt"
            self.assertIn(f"loader == 'fabric' && ({variable} + '-' + mc + '-fabric') in "
                          f"root.file('{catalog}').readLines('UTF-8')", config, script)
            profiles_on_disk = (ROOT / catalog).read_text(encoding="utf8").splitlines()
            self.assertCountEqual(profiles_on_disk, [p for p in profiles if p.endswith("-fabric")], script)

    def test_fabric_catalog_covers_the_publisher_targets(self):
        from qa.atm import fabric, ftb
        all_versions = ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2", "26.3")
        groups = [
            (fabric.FEATURES, fabric.CONFIG_PORT),
            (("quarry", "farming", "essentials", "cookbook", "kitchen", "corelib", "entangled", "collectors", "disposal", "decor", "cc",
              "waystones", "reborn", "energized", "modonomicon", "macaw"), all_versions),
            (("dank",), fabric.dank.FABRIC),
            (("refined", "rsroutes", "rsaddons", "rstiers", "steps"), fabric.REFINED),
            (("fts",), fabric.fts.PROFILES),
            (("ftb",), ftb.PROFILES),
            (("esm", "trashslot", "tweaks", "advancements", "lootr", "overlays", "transmog"), all_versions),
            (("amendments", "workbenches"), fabric.amendments.PROFILES),
            (("pantry", "landmarks", "discoveries", "villages", "hamlets", "living", "nutrition", "compasses"), all_versions),
            (("bindings", "building", "catalogitems", "enchants", "jade"), all_versions),
            (("jetpacks", "edgelights"), ("1.20.1",)),
            (("artifactgear",), all_versions[:4]),
            (("mobgear", "observable", "unified"), all_versions[:2]),
            (("glassbrush",), ("1.21.1",)),
            (("displaymods", "visualsettings"), ("1.20.1", "1.21.1")),
            (("compasssaved",), ("1.21.11",)),
            (("configured",), all_versions[:-1]),
            (("scriptmenus", "scriptponder"), ("1.20.1",)),
            (("settinglibs", "fzzy", "terrain", "editors", "libhooks", "worldflow", "drawlayers", "statuslayers", "journey", "camp", "modreports", "lobby", "jeitabs", "modoptions"), all_versions),
            (("memoryprompt",), ("1.20.1", "1.21.1", "26.1.2", "26.2", "26.3")),
            (("oracle",), ("1.21.1", "26.1.2")),
            (("cropfood",), ("26.2", "26.3")),
            (("sodiumonly",), ("26.1.2", "26.2")),
            (("carrytools",), ("1.21.1", "26.1.2", "26.2", "26.3")),
            (("shrink",), ("1.21.1", "1.21.11", "26.1.2", "26.3")),
            (("elevators", "skyedit"), all_versions[1:]),
            (("videomods", "moddiff"), all_versions),
            (("villagesdata",), ("1.21.11", "26.1.2", "26.2", "26.3")),
            (("villagesprod",), ("1.20.1", "1.21.11", "26.1.2", "26.2", "26.3")),
            (("yungs",), ("1.20.1", "1.21.1", "26.1.2")),
            (("uncraft",), fabric.uncraft.FABRIC),
            (("classicpipes",), fabric.classicpipes.FABRIC),
            (("wearables", "colorwheel"), ("1.20.1", "1.21.1")),
            (("inherited",), ("1.20.1", "1.21.1", "1.21.11")),
            (("vessels",), ("1.20.1", "1.21.1", "26.1.2", "26.2")),
            (("stations",), ("1.20.1", "1.21.1", "26.1.2", "26.3")),
            (("patchouli", "cropguide", "moonoptions"), ("1.20.1", "1.21.1", "26.1.2")),
            (("myths", "tamed", "hosted"), ("1.20.1", "1.21.1")),
            (("stellaris", "stellarcraft", "darkmode"), ("1.21.1", "26.1.2")),
            (("disenchant",), ("1.20.1", "1.21.1", "26.1.2", "26.3")),
            (("flow", "tempad", "aefabric", "aerequests", "aenet", "aeworn", "powah", "miaddons", "mijei"), ("1.20.1",)),
            (("lantern", "oritech", "oriparts", "coven", "starlight"), ("1.21.1",)),
            (("sticks",), ("26.1.2", "26.2", "26.3")),
            (("adastra",), ("1.20.1", "1.21.1")),
            (("rftools",), fabric.MCJTY_API),
            (("aether",), fabric.aether.FABRIC),
            (("bumblezone",), fabric.bumblezone.FABRIC),
            (("circuitry",), fabric.circuitry.FABRIC),
            (("create", "milltabs", "tidetabs", "kinetic", "dragonworks"), ("1.20.1",)),
            (("fly",), fabric.createfly.PINS),
            (("flyjei", "flycolor"), ("1.21.11", "26.1.2")),
            (("refurbished",), ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2")),
        ]
        self.assertCountEqual(fabric.PROFILES, [f"{panel}-{mc}-fabric"
                              for panels, versions in groups for panel in panels for mc in versions])

    def test_forge_activates_optional_compatibility_mixins(self):
        legacy = ROOT / "compatibility" / "versions" / "1.20.1"
        descriptor = legacy / "forge" / "src/main/resources/META-INF/mods.toml"
        parsed = tomllib.loads(descriptor.read_text(encoding="utf8").replace("${mod_id}", "salts_inventory_compat"))
        declared = [entry["config"] for entry in parsed["mixins"]]
        self.assertEqual(len(set(declared)), len(declared))
        # Include the ordering-sensitive shared configs outside the version tree.
        self.assertEqual(declared[:4], [f"salts_inventory_compat.{name}.mixins.json"
                                       for name in ("sophisticated", "ae2", "ae2-native", "ae2-navigation")])
        for source in ("common", "forge"):
            for path in (legacy / source / "src/main/resources").glob("*.mixins.json"):
                with self.subTest(config=path.name):
                    self.assertIn(path.name, declared)

    def test_legacy_mixin_configs_declare_refmaps(self):
        # Legacy Forge is configured even for a packaged client on another
        # target. Catch missing refmaps before scheduling gameplay profiles.
        legacy = ROOT / "compatibility" / "versions" / "1.20.1"
        roots = (legacy / "common", legacy / "forge", ROOT / "compatibility" / "cupboard")
        for source in roots:
            resources = source / "src" / "main" / "resources"
            for config in resources.glob("*.mixins.json"):
                with self.subTest(config=config.name):
                    refmap = json.loads(config.read_text(encoding="utf8")).get("refmap")
                    self.assertTrue(refmap and refmap.endswith(".refmap.json"))

    def test_inventory_matches_the_original_scope(self):
        projects = rows("projects")
        targets = rows("targets")
        ids = {r["project"] for r in projects}
        self.assertEqual(len(ids), len(projects))
        self.assertEqual(sum(r["origin"] == "Manifest" for r in projects), 563)
        self.assertEqual(sum(r["origin"] == "Embedded" for r in projects), 27)
        self.assertEqual({r["project"] for r in targets}, ids)
        self.assertEqual(len(set(map(key, targets))), len(targets))
        self.assertEqual(len(targets), 3392)
        queue = [r for r in targets if r["audit"] in {"Port", "Surface", "Input", "Design", "Addon"}]
        self.assertEqual(len(queue), 836)
        self.assertEqual(len({r["project"] for r in queue}), 188)
        self.assertEqual(sum(r["audit"] == "Hold" for r in targets), 12)
        # The ATM inventory is frozen at a874d400 (see compatibility/atm/README.md).
        original_platforms = {
            (mc, loader)
            for mc in ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2", "26.3")
            for loader in ("fabric", "forge" if mc == "1.20.1" else "neoforge")
        }
        self.assertEqual({key(r)[1:] for r in targets}, original_platforms)

    def test_current_coverage_matches_compatibility_descriptors(self):
        compatibility = ROOT / "compatibility"
        coverage = json.loads((compatibility / "coverage-targets.json").read_text(encoding="utf8"))
        descriptors = {
            "fabric": "fabric.mod.json",
            "forge": "META-INF/mods.toml",
            "neoforge": "META-INF/neoforge.mods.toml",
        }
        platforms = {
            (version.name, loader)
            for version in (compatibility / "versions").iterdir()
            for loader, descriptor in descriptors.items()
            if (version / loader / "src/main/resources" / descriptor).is_file()
        }
        self.assertCountEqual([(r["minecraft"], r["loader"]) for r in coverage["targets"]], platforms)

    def test_additional_ports_have_reviewable_upstream_evidence(self):
        baseline = rows("targets")
        original = set(map(key, baseline))
        projects = {r["project"] for r in baseline}
        platforms = {key(r)[1:] for r in baseline}
        ports = rows("ports")
        self.assertEqual(len(ports), len(set(map(key, ports))))
        for port in ports:
            with self.subTest(port=key(port)):
                self.assertNotIn(key(port), original)
                self.assertIn(port["project"], projects)
                self.assertIn(key(port)[1:], platforms)
                self.assertTrue(port["distribution"].strip())
                self.assertRegex(port["upstream"], r"^https://\S+/(?:version|files)/[a-zA-Z0-9]+$")
                self.assertRegex(port["sha256"], r"^[0-9a-f]{64}$")

    def test_original_pack_menu_snapshots_keep_their_source_and_route(self):
        projects = {row["project"]: row for row in rows("projects")}
        for pack, expected in routes.ORIGINAL.items():
            records = rows(pack + "-menus")
            observed = {row["menu"]: row for row in records}
            self.assertEqual(len(observed), len(records))
            added = {"salts_inventory_compat:" + name for name in routes.EXTRA[pack]}
            original = set(observed) - added
            self.assertEqual((len(original), sum(bool(observed[m]["original"]) for m in original)), expected)
            self.assertEqual({m for m in original if observed[m]["original"] != observed[m]["desktop"]}, routes.VANILLA)
            for menu, row in observed.items():
                with self.subTest(pack=pack, menu=menu):
                    ns = menu.partition(":")[0]
                    owners = row["project_candidates"].split()
                    if ns not in {"minecraft", "salts_inventory_compat"}:
                        self.assertTrue(owners)
                    for slug in owners:
                        self.assertIn(pack.upper(), projects[slug]["packs"])
                        self.assertIn(ns, projects[slug]["mod_ids"].split(", "))
                    if menu in added:
                        self.assertEqual(row["route"], "API")
                        self.assertFalse(row["original"])
                    if menu in routes.VANILLA:
                        self.assertEqual(row["desktop"], routes.DESKTOP)
                    if row["route"] == "automatic":
                        self.assertTrue(row["original"])
                        self.assertNotEqual(ns, "minecraft")
                    if row["route"] == "no factory":
                        self.assertFalse(row["desktop"])

    def test_passive_decisions_require_readable_releases_and_no_owned_pack_menu(self):
        targets = {key(r): r for r in rows("targets")}
        releases = {r["upstream"]: r for r in rows("inspection")}
        # Only individually reviewed Inspect projects may be passive. Compare the
        # recursive report too, so an embedded menu cannot bypass this check.
        world_only = "clean-swing-through-grass"
        passive = {"melody", "mezzconfig", "supermartijn642s-config-lib", world_only}
        self.assertEqual({r["upstream"].rsplit("/", 1)[1] for r in releases.values()
                          if r["project"] == world_only}, {"5962530", "7421146", "7934502", "8746289", "8746293"})
        recursive = {r["upstream"]: r for r in rows("route-files") if r["scope"] == "Inspect"}
        for release in releases.values():
            if release["project"] in passive:
                archive = recursive[release["upstream"]]
                self.assertEqual(archive["project"], release["project"])
                self.assertEqual(archive["sha512"], release["sha512"])
                self.assertEqual(archive["targets"], release["targets"])
                self.assertEqual(archive["containers"], "")
                if release["project"] == world_only:
                    self.assertEqual((archive["classes"], archive["bundled"], archive["signals"]), ("1", "0", ""))
                self.assertGreater(int(archive["classes"]), 0)
                self.assertGreaterEqual(int(archive["bundled"]), int(release["nested"]))
        owners = {owner for pack in routes.ORIGINAL for menu in rows(pack + "-menus")
                  for owner in menu["project_candidates"].split()}
        for decision in rows("progress"):
            if decision["status"] != "no-surface":
                continue
            with self.subTest(target=key(decision)):
                target = targets[key(decision)]
                if target["project"] in passive:
                    self.assertEqual(target["audit"], "Inspect")
                    self.assertEqual(decision["source"], "compatibility/atm/passive.md")
                else:
                    self.assertEqual(target["audit"], "None")
                self.assertNotIn(target["project"], owners)
                inspected = releases[target["upstream"]]
                self.assertEqual(inspected["project"], target["project"])
                self.assertIn(":".join(key(target)[1:]), inspected["targets"].split())
                self.assertRegex(inspected["sha512"], r"^[0-9a-f]{128}$")
                self.assertEqual(inspected["damaged_templates"], "0")
                self.assertRegex(decision["evidence"],
                                 r"^https://github\.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/\d+$")

    def test_progress_identifies_a_real_target_and_evidence(self):
        targets = set(map(key, rows("targets") + rows("ports")))
        progress = rows("progress")
        decisions = set(map(key, progress))
        self.assertEqual(len(decisions), len(progress))
        self.assertSetEqual(decisions, targets)
        for row in progress:
            with self.subTest(target=key(row)):
                self.assertIn(row["status"], {"implemented", "verified", "unavailable", "no-surface"})
                self.assertTrue(row["notes"].strip())
                source = (ROOT / row["source"]).resolve()
                self.assertTrue(source.is_relative_to(ROOT) and source.is_file(), source)
                if row["status"] in ("verified", "no-surface"):
                    self.assertRegex(row["evidence"],
                                     r"^https://github\.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/\d+$")
                elif row["status"] == "unavailable":
                    self.assertRegex(row["evidence"], r"^https://\S+$")

    def test_gameplay_evidence_records_the_packaged_run_or_both_sides_of_a_review(self):
        evidence = rows("evidence")
        runs = {r["run"]: r for r in evidence}
        self.assertEqual(len(runs), len(evidence))
        for run, record in runs.items():
            with self.subTest(run=run):
                self.assertRegex(run, r"^[1-9][0-9]+$")
                self.assertRegex(record["sha"], r"^[0-9a-f]{40}$")
                self.assertGreater(int(record["attempt"]), 0)
                self.assertEqual(record["conclusion"], "success")
                self.assertEqual(record["suite"], "packaged")
                self.assertTrue(record["profile"].strip())
                if record["profile"].startswith("review-"):
                    _, original, desktop = record["profile"].split("-")
                    self.assertEqual(runs[original]["profile"], "reference-" + runs[desktop]["profile"])

        for row in rows("progress"):
            if row["status"] not in {"verified", "no-surface"}:
                continue
            with self.subTest(target=key(row)):
                run = row["evidence"].rsplit("/", 1)[1]
                self.assertIn(run, runs)

    def test_installation_links_use_the_reviewed_client_for_each_pack(self):
        # Local receipts remain useful after the hosted artifacts expire.
        runs = {r["run"]: r for r in rows("evidence")}
        guide = (LEDGER / "installation.md").read_text(encoding="utf8")
        report = (LEDGER / "coverage.md").read_text(encoding="utf8")
        for name in ("atm10", "atm11"):
            lock = client.pack.read_lock(name)
            prefix = f"| {name.upper()} {lock['version']} |"
            with self.subTest(pack=name):
                download, = (line for line in guide.splitlines() if line.startswith(prefix) and "/artifacts/" in line)
                self.assertIn(lock["minecraft"], download)
                run, = re.findall(r"/actions/runs/(\d+)/artifacts/\d+", download)
                self.assertEqual(runs[run]["profile"], name + "-client")
                self.assertIn(runs[run]["sha"], guide)
                summary, = (line for line in report.splitlines() if line.startswith(prefix) and "/actions/runs/" in line)
                original, desktop, review = re.findall(r"/actions/runs/(\d+)", summary)
                self.assertEqual(desktop, run)
                self.assertEqual(runs[review]["profile"], f"review-{original}-{run}")

    def test_both_pack_installations_have_a_decision_for_every_project(self):
        decisions = {key(row): row["status"] for row in rows("progress")}
        projects = rows("projects")
        for name in ("atm10", "atm11"):
            version = client.pack.read_lock(name)["minecraft"]
            for project in projects:
                if name.upper() in project["packs"]:
                    with self.subTest(pack=name, project=project["project"]):
                        self.assertIn(decisions.get((project["project"], version, "neoforge")),
                                      {"verified", "no-surface"})
