import contextlib
from copy import deepcopy
import io
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch
import zipfile

sys.path.insert(0, str(Path(__file__).resolve().parent))
import focused
from selection import changed_paths, catalog, select


class SelectionTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.cases = catalog()

    def test_capture_profiles_run_only_complete_packaged_ae2_atlases(self):
        from qa.atm.atlas import profiles
        cases = profiles()
        self.assertEqual(cases["atlas-1.21.1-neoforge"], "1.21.1:neoforge:ae2-atlas")
        self.assertEqual(cases["atlas-1.20.1-fabric"], "1.20.1:fabric:ae2-atlas")
        self.assertCountEqual(cases.values(), [key for key in self.cases if key.endswith(":ae2-atlas")])

    def test_git_includes_staged_deleted_untracked_and_both_sides_of_rename(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            def git(*args):
                subprocess.run(["git", *args], cwd=root, check=True, capture_output=True)
            git("init")
            for name in ("one.java", "old.java", "remove.java"):
                (root / name).write_text(name)
            git("add", ".")
            git("-c", "user.name=Fixture", "-c", "user.email=qa@example.org", "commit", "-m", "fixture")
            git("mv", "old.java", "new name.java")
            (root / "remove.java").unlink()
            (root / "one.java").write_text("modified")
            (root / "untracked.java").touch()
            self.assertEqual(changed_paths("HEAD", root),
                             ["new name.java", "old.java", "one.java", "remove.java", "untracked.java"])

    def test_source_run_skips_assembly_and_keeps_the_pinned_fixture(self):
        row = focused.from_source(self.cases["1.20.1:fabric:toms"])
        self.assertFalse(focused.gradle_tasks([row]))
        self.assertFalse(focused.subjects(row))
        self.assertIn("-UpstreamSnapshot", row["args"])
        self.assertIn("-IntegrationOnly", row["args"])
        self.assertNotIn("-CompleteCore", row["args"])
        self.assertIn("Run-GameplayQa.ps1", row["script"])
        with self.assertRaises(ValueError):
            focused.from_source(self.cases["26.3:neoforge:controller-mods"])

    def test_mouse_tweaks_optional_profile_uses_absent_launcher(self):
        present = {name: row for name, row in self.cases.items() if row["name"] == "mouse-tweaks"}
        self.assertIn("1.20.1:forge:mouse-tweaks", present)
        self.assertIn("26.3:fabric:mouse-tweaks", present)
        for selector, row in present.items():
            with self.subTest(selector=selector):
                absent = self.cases[selector + "-absent"]
                self.assertEqual(absent["script"], "functional-tests/scripts/Run-MouseTweaksQa.ps1")
                self.assertEqual(absent["kinds"], ["core"])
                self.assertNotIn("-Absent", focused.command(row, "present"))
                self.assertEqual(focused.command(absent, "missing"), [*focused.command(row, "missing"), "-Absent"])
                with self.assertRaises(ValueError):
                    focused.from_source(absent)

    def test_complete_core_source_scope_survives_switch(self):
        row = focused.from_source(self.cases["1.20.1:forge:complete-core"])
        self.assertEqual(row["env"]["SIU_QA_FULL_CORE"], "true")
        self.assertNotIn("-CompleteCore", row["args"])

    def test_native_profiles_request_specific_harness_and_final_assertion(self):
        for feature, marker in (("native-view", "native-view-anvil-clean-close"),
                                ("native-player", "native-view-player-inventory-clean-close")):
            row = focused.from_source(self.cases[f"26.3:fabric:{feature}"])
            self.assertEqual(row["check"], marker)
            self.assertEqual(row["env"]["SIU_QA_NATIVE_VIEW"], "true")
            self.assertEqual(row["env"]["ORG_GRADLE_PROJECT_qaWindowControlsOnly"], "true")
            self.assertEqual("SIU_QA_NATIVE_VIEW_PLAYER_ONLY" in row["env"], feature == "native-player")

    def test_lifecycle_and_device_profiles_are_isolated(self):
        for scenario, flag in (("desktop-lifecycle", "DESKTOP_LIFECYCLE"), ("desktop-load", "DESKTOP_LOAD")):
            for target in ("26.3:fabric", "1.21.1:neoforge"):
                source = focused.from_source(self.cases[f"{target}:{scenario}"])
                self.assertEqual(source["env"], {f"SIU_QA_{flag}": "true"})
                self.assertNotIn("-CompleteCore", source["args"])
                self.assertEqual(source["check"], f"{scenario}-verified")
                self.assertTrue(source["source_only"])
            self.assertNotIn(f"26.2:fabric:{scenario}", self.cases)
        self.assertNotIn("26.2:fabric:controller-handoff", self.cases)
        handoff = self.cases["26.3:fabric:controller-handoff"]
        self.assertIn("handoff", handoff["args"])
        self.assertEqual(handoff["kinds"], ["core", "compatibility", "controlify"])
        with self.assertRaises(ValueError):
            focused.from_source(handoff)

    def test_hosted_staging_never_overwrites_existing_distribution(self):
        with tempfile.TemporaryDirectory() as tmp, patch.object(focused, "ROOT", Path(tmp)):
            (Path(tmp) / "dist").mkdir()
            args = ["focused.py", "--case", "26.3:neoforge:server-core", "--stage-dist", "--run"]
            with patch.object(sys, "argv", args), patch.object(focused, "run") as run, contextlib.redirect_stderr(io.StringIO()):
                with self.assertRaises(SystemExit) as result:
                    focused.main()
                self.assertEqual(result.exception.code, 2)
                run.assert_not_called()

    def test_runtime_lock_excludes_other_launches_and_releases_after_exception(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            with self.assertRaisesRegex(RuntimeError, "interrupted"):
                with focused.runtime_lock(root):
                    with self.assertRaises(OSError):
                        with focused.runtime_lock(root):
                            self.fail("simultaneous launch acquired the same lock")
                    raise RuntimeError("interrupted")
            with focused.runtime_lock(root):
                pass

    def test_no_nested_full_runs_or_invalid_pairs(self):
        for key, row in self.cases.items():
            self.assertNotIn("Run-FunctionalMatrix", row["script"])
            self.assertTrue((focused.ROOT / row["script"]).is_file())
            self.assertEqual(key, f"{row['minecraft']}:{row['loader']}:{row['name']}")
            self.assertIn("{runid}", row["args"])
            if row["phase"] == "controller":
                self.assertIn("-SelectedTargets", row["args"])
                self.assertNotIn("all", row["args"])
        self.assertNotIn("1.20.1:neoforge:core", self.cases)
        self.assertNotIn("26.3:fabric:ae2-drive", self.cases)

    def test_platform_keybinding_distinct_from_public_api(self):
        path = ("versions/fabric-platform-legacy/src/main/java/com/salts_inventory_update/"
                "platform/fabric/api/client/keybinding/v1/KeyBindingHelper.java")
        rows, review = select([path], self.cases)
        self.assertEqual(list(rows), ["1.20.1:fabric:keybinds"])
        self.assertFalse(review)
        self.assertFalse(select([path.replace("legacy", "modern")], self.cases, ["1.20.1:fabric"])[0])

    def test_modern_sources_exclude_both_legacy_loaders(self):
        path = "versions/modern-shared/src/main/java/com/salts_inventory_update/api/desktop/DesktopPayloadCodecs.java"
        legacy = ["1.20.1:fabric", "1.20.1:forge"]
        rows, review = select([path], self.cases, legacy)
        self.assertFalse(rows)
        self.assertEqual(review, [(path, "outside selected targets")])
        rows, review = select([path], self.cases, legacy + ["26.3:neoforge"])
        self.assertTrue(rows)
        self.assertTrue(all(key.startswith("26.3:neoforge:") for key in rows))
        self.assertFalse(review)

    def test_classic_sources_end_at_1_21_1(self):
        path = "versions/classic-shared/src/main/java/com/salts_inventory_update/api/desktop/DesktopItemVariants.java"
        modern = ["1.21.11:fabric", "26.3:neoforge"]
        self.assertEqual(select([path], self.cases, modern), ({}, [(path, "outside selected targets")]))
        for target in ("1.20.1:forge", "1.21.1:neoforge"):
            rows, review = select([path], self.cases, modern + [target])
            self.assertTrue(rows)
            self.assertTrue(all(key.startswith(target + ":") for key in rows))
            self.assertFalse(review)

    def test_recipe_shelf_profiles_follow_renderer_and_provider(self):
        base = "versions/extractor-shared/src/main/java/com/salts_inventory_update/"
        targets = ["1.21.1:fabric", "1.21.11:neoforge", "26.3:fabric"]
        rows, review = select([base + "client/RecipeShelfSprites.java"], self.cases, targets)
        self.assertFalse(review)
        self.assertEqual(set(rows), {"26.3:fabric:browser-jei", "26.3:fabric:browser-rei"})
        rows, review = select(["compatibility/" + base + "compat/rei/ReiShelf.java"], self.cases, targets)
        self.assertFalse(review)
        self.assertEqual(set(rows), {"26.3:fabric:browser-rei"})
        for shared in ("versions/native-shared/src/main/java/com/salts_inventory_update/client/RecipeShelves.java",
                       "artwork/shared-resources/core/assets/salts_inventory_update/textures/gui/recipe_browser/shelves/grip.png"):
            rows, review = select([shared], self.cases, targets[:1])
            self.assertFalse(review)
            self.assertEqual(set(rows), {"1.21.1:fabric:browser-" + name for name in ("emi", "rei", "jei")})

    def test_identifier_sources_start_at_1_21_11(self):
        path = "versions/identifier-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopClientApi.java"
        old = ["1.20.1:fabric", "1.20.1:forge", "1.21.1:fabric", "1.21.1:neoforge"]
        self.assertEqual(select([path], self.cases, old), ({}, [(path, "outside selected targets")]))
        for target in ("1.21.11:fabric", "26.3:neoforge"):
            rows, review = select([path], self.cases, old + [target])
            self.assertTrue(rows)
            self.assertTrue(all(key.startswith(target + ":") for key in rows))
            self.assertFalse(review)

    def test_shared_locks_and_guide_follow_their_affected_profiles(self):
        base = "versions/native-shared/src/main/java/com/salts_inventory_update/"
        rows, review = select([base + "internal/desktop/DesktopItemSourceLocks.java",
                               base + "client/InstructionsPage.java"], self.cases, ["26.3:neoforge"])
        self.assertFalse(review)
        self.assertEqual(set(rows), {"26.3:neoforge:" + name for name in
                                    ("sophisticated", "server-core", "window-controls", "keybinds")})

    def test_shared_java_allows_native_target(self):
        path = "versions/26.1.2/fabric/src/main/java/com/test/server/DesktopContainerSessions.java"
        rows, review = select([path], self.cases, ["26.1.2:neoforge"])
        self.assertFalse(review)
        self.assertEqual(set(rows), {"26.1.2:neoforge:" + n for n in ("complete-core", "server-core", "sophisticated")})

    def test_sort_only_and_overlapping_coverage(self):
        folder = "versions/26.3/fabric/src/main/java/com/test/"
        paths = [folder + name + ".java" for name in ("DesktopSortSlots", "DesktopSlotGestures", "InventoryDesktopScreen")]
        selected, _ = select(paths[:1], self.cases)
        self.assertEqual(list(selected), ["26.3:fabric:inventory-sort"])
        selected, review = select(paths, self.cases)
        self.assertFalse(review)
        self.assertEqual(list(selected), ["26.3:fabric:complete-core"])
        self.assertCountEqual(selected["26.3:fabric:complete-core"], paths)

    def test_optional_port_boundaries(self):
        bootstrap = "compatibility/sophisticated-fabric/src/main/java/SophisticatedFabricBootstrap.java"
        selected, review = select([bootstrap, "compatibility/versions/1.20.1/fabric/src/main/java/TomsTradingWindows.java",
                                   "compatibility/versions/1.20.1/fabric/src/main/java/TomsStoragePayloads.java"], self.cases)
        self.assertEqual(set(selected), {"1.21.1:fabric:sophisticated", "1.20.1:fabric:toms"})
        self.assertEqual(len(review), 1)
        self.assertIn("TomsTrading", review[0][0])
        self.assertFalse(select([bootstrap], self.cases, ["26.3:neoforge"])[0])

    def test_ae2_drive_menu_uses_registry_id_and_scale_enables_report(self):
        drive = self.cases["26.3:neoforge:ae2-drive"]
        self.assertEqual(drive["env"], {"SIU_AE2_ATLAS_FOCUS": "drive"})
        self.assertNotIn("-CpuLifecycle", drive["args"])
        self.assertIn("-VisualReport", self.cases["26.3:neoforge:spatial-scale"]["args"])
        result, _ = select(["functional-tests/ae2/26.3/neoforge/src/main/java/DesktopAtlasQa.java"], self.cases)
        self.assertEqual(list(result), ["26.3:neoforge:ae2-atlas"])

    def test_test_and_docs_only_edits_do_not_launch(self):
        self.assertEqual(select(["README.md", "qa/timing.py", "versions/common/src/test/java/SortTest.java"],
                                self.cases), ({}, []))

    def test_unclassified_change_cannot_silently_launch_a_partial_plan(self):
        args = ["focused.py", "--path", "versions/common/InventorySort.java", "--path", "unknown.java", "--run"]
        with patch.object(sys, "argv", args), patch.object(focused, "run") as run, contextlib.redirect_stdout(io.StringIO()):
            self.assertEqual(focused.main(), 2)
            run.assert_not_called()

    def test_plan_and_budget_do_not_start_game(self):
        args = ["focused.py", "--case", "26.3:fabric:complete-core"]
        with patch.object(sys, "argv", args), patch.object(focused, "run") as run, \
                contextlib.redirect_stdout(io.StringIO()), contextlib.redirect_stderr(io.StringIO()):
            self.assertEqual(focused.main(), 0)
            args.extend(["--run", "--max-minutes", "1"])
            with self.assertRaises(SystemExit):
                focused.main()
            run.assert_not_called()


class EvidenceTests(unittest.TestCase):
    def setUp(self):
        self.row = catalog()["1.20.1:fabric:toms"]
        self.artifacts = {"dist/core/example.jar": "digest"}
        self.prior = dict(self.row, status="PASS", artifacts=self.artifacts,
                          attempts=[dict(command=focused.command(self.row, "fixture"),
                                         run_id="fixture", qa_inputs={"file": "hash"})])

    def test_missing_compatibility_interactions_fail_even_if_the_process_succeeded(self):
        for key in ("1.20.1:fabric:toms", "1.21.1:neoforge:sophisticated"):
            with self.subTest(key=key), tempfile.TemporaryDirectory() as tmp, \
                    patch.object(focused.provenance, "ordinary_report", return_value=(Path(tmp), None)), \
                    patch.object(focused, "artifact_paths", return_value=[]):
                Path(tmp, "results.json").write_text(json.dumps(dict(
                    failures=0, results=[dict(name="desktop-handshake", status="PASS")])))
                with self.assertRaisesRegex(RuntimeError, "Missing interaction evidence"):
                    focused.check_feature(catalog()[key], "fixture")

    def test_matching_pass_requires_provenance_check(self):
        with patch.object(focused.provenance, "sources", return_value={"file": "hash"}), \
                patch.object(focused.provenance, "verify_attempt", return_value=True) as verify:
            with tempfile.TemporaryDirectory() as tmp:
                report = Path(tmp, "results.json")
                self.prior["attempts"][0]["runtime_evidence"] = dict(report=dict(file=str(report)))
                passes = [dict(name=n, status="PASS") for n in (
                    "terminal-search-reload-verified", "terminal-search-stock-preserved", "terminal-search-translated-rows")]
                report.write_text(json.dumps(dict(results=passes)))
                self.assertTrue(focused.verify_previous(self.row, self.prior, self.artifacts))
                verify.assert_called_once()
                report.write_text(json.dumps(dict(results=passes[:-1])))
                self.assertFalse(focused.verify_previous(self.row, self.prior, self.artifacts))

    def test_rejects_stale_inputs_and_scope_even_on_pass(self):
        with patch.object(focused.provenance, "sources", return_value={"file": "hash"}), \
                patch.object(focused.provenance, "verify_attempt") as verify:
            for key, change in (("status", "FAIL"), ("args", []), ("artifacts", {}), ("attempts", [])):
                self.assertFalse(focused.verify_previous(self.row, dict(self.prior, **{key: change}), self.artifacts))
            for key in ("command", "qa_inputs"):
                other = deepcopy(self.prior)
                other["attempts"][0][key] = {}
                self.assertFalse(focused.verify_previous(self.row, other, self.artifacts))
            verify.assert_not_called()

    def drive_runtime(self, mc, *, relocated):
        row = catalog()[f"{mc}:neoforge:ae2-drive"]
        folder = focused.ROOT / "build/gameplay-qa/packaged-native" / f"{mc}-neoforge-fixture"
        path = folder / "atlas/manifest.csv"
        path.parent.mkdir(parents=True)
        path.write_text("menu\nae2:drive")
        runtime = focused.ROOT / "runtime"
        group = runtime / "qa-launch-mods"
        group.mkdir(parents=True)
        (runtime / "mods").mkdir()
        copies = {}
        for _, jar in focused.artifact_paths(row):
            jar.parent.mkdir(parents=True)
            kind = jar.parent.name
            with zipfile.ZipFile(jar, "w") as archive:
                owner = "SaltsInventoryUpdate" if kind == "core" else "compat/CompatibilityBootstrap"
                archive.writestr(f"com/salts_inventory_update/{owner}.class", b"shipped")
            target = group if relocated and kind == "compatibility" else runtime / "mods"
            copies[kind] = target / jar.name
            copies[kind].write_bytes(jar.read_bytes())
        observation = group / "qa.jar"
        with zipfile.ZipFile(observation, "w") as archive:
            archive.writestr("com/salts_inventory_update/compat/ae2/qa/DesktopAtlasQa.class", b"qa")
            archive.writestr("com/salts_inventory_update/functionaltest/InWorldGameplayHarness.class", b"qa")
        compat = copies["compatibility"]
        (folder / "qa-runtime-group.json").write_text(json.dumps(dict(
            purpose="AE2 observation and metadata overlay; no duplicated production classes",
            archives=[dict(file=str(p), sha256=focused.provenance.sha(p)) for p in (observation, compat)])))
        (folder / "results.json").write_text(json.dumps(dict(
            scenario="ae2-atlas", minecraft=mc, loader="neoforge", failures=0,
            coreCodeSource=copies["core"].as_uri(), compatibilityCodeSource=observation.as_uri(),
            results=[dict(name="ae2-atlas-focused-container", status="PASS")], runDirectory=str(runtime))))
        return row, path, compat

    def test_wrong_atlas_target_or_count_rejected(self):
        with tempfile.TemporaryDirectory() as tmp, patch.object(focused, "ROOT", Path(tmp)):
            row, path, copied = self.drive_runtime("26.3", relocated=False)
            for menus in ("ae2:craftingcpu", "ae2:drive\nae2:drive", ""):
                path.write_text("menu\n" + menus)
                with self.assertRaises(RuntimeError):
                    focused.check_feature(row, "fixture")
            path.write_text("menu\nae2:drive")
            focused.check_feature(row, "fixture")
            for key in ("ae2-atlas", "ae2-cpu-lifecycle"):
                with self.assertRaises(RuntimeError):
                    focused.check_feature(catalog()["26.3:neoforge:" + key], "fixture")
            copied.write_bytes(b"different")
            with self.assertRaises(AssertionError):
                focused.check_feature(row, "fixture")

    def test_legacy_atlas_group_rejects_shadow_copy_and_duplicate_production_class(self):
        with tempfile.TemporaryDirectory() as tmp, patch.object(focused, "ROOT", Path(tmp)):
            row, path, compat = self.drive_runtime("1.21.1", relocated=True)
            focused.check_feature(row, "fixture")
            shadow = compat.parents[1] / "mods" / compat.name
            shadow.write_bytes(compat.read_bytes())
            with self.assertRaisesRegex(AssertionError, "duplicate group relocation"):
                focused.check_feature(row, "fixture")
            shadow.unlink()
            receipt = path.parents[1] / "qa-runtime-group.json"
            group = json.loads(receipt.read_text())
            observation = group["archives"][0]
            with zipfile.ZipFile(observation["file"], "a") as archive:
                archive.writestr("com/salts_inventory_update/compat/CompatibilityBootstrap.class", b"replacement")
            observation["sha256"] = focused.provenance.sha(observation["file"])
            receipt.write_text(json.dumps(group))
            with self.assertRaisesRegex(AssertionError, "duplicates production classes"):
                focused.check_feature(row, "fixture")

    def test_processed_fabric_atlas_sources_are_bound_to_their_mods(self):
        row = catalog()["1.20.1:fabric:ae2-drive"]
        with tempfile.TemporaryDirectory() as tmp, patch.object(focused, "ROOT", Path(tmp)):
            root = Path(tmp)
            runtime = root / "runtime"
            (runtime / "mods").mkdir(parents=True)
            processed = runtime / ".fabric/processedMods"
            processed.mkdir(parents=True)
            folder = root / "build/gameplay-qa/packaged-native/1.20.1-fabric-fixture"
            (folder / "atlas").mkdir(parents=True)
            (folder / "atlas/manifest.csv").write_text("menu\nae2:drive")
            report = dict(scenario="ae2-atlas", minecraft="1.20.1", loader="fabric", failures=0,
                          results=[dict(name="ae2-atlas-focused-container", status="PASS")],
                          runDirectory=str(runtime))
            for _, jar in focused.artifact_paths(row):
                jar.parent.mkdir(parents=True)
                kind = jar.parent.name
                owner = "SaltsInventoryUpdate" if kind == "core" else "compat/CompatibilityBootstrap"
                remapped = processed / jar.name
                for destination, body in ((jar, b"original"), (remapped, b"remapped")):
                    with zipfile.ZipFile(destination, "w") as archive:
                        archive.writestr("fabric.mod.json", json.dumps(dict(id=jar.name.split("-")[0])))
                        archive.writestr(f"com/salts_inventory_update/{owner}.class", body)
                (runtime / "mods" / jar.name).write_bytes(jar.read_bytes())
                report[kind + "CodeSource"] = remapped.as_uri()
            (folder / "results.json").write_text(json.dumps(report))
            focused.check_feature(row, "fixture")
            report["compatibilityCodeSource"] = report["coreCodeSource"]
            (folder / "results.json").write_text(json.dumps(report))
            with self.assertRaisesRegex(AssertionError, "Wrong processed Fabric atlas subject"):
                focused.check_feature(row, "fixture")

    def test_stale_and_ambiguous_dist_fail(self):
        with tempfile.TemporaryDirectory() as tmp, patch.object(focused, "ROOT", Path(tmp)):
            built, package = next(focused.artifact_paths(self.row))
            built.parent.mkdir(parents=True)
            package.parent.mkdir(parents=True)
            built.write_bytes(b"new")
            package.write_bytes(b"old")
            with self.assertRaisesRegex(ValueError, "stale"):
                focused.subjects(self.row)
            package.write_bytes(b"new")
            (package.parent / "extra-1.20.1-Fabric-older.jar").touch()
            with self.assertRaisesRegex(ValueError, "Ambiguous"):
                focused.subjects(self.row)

    def test_wrong_scope_or_missing_inner_marker_fails(self):
        row = catalog()["26.3:fabric:inventory-sort"]
        with tempfile.TemporaryDirectory() as tmp, patch.object(focused, "artifact_paths", return_value=[]), \
                patch.object(focused.provenance, "ordinary_report",
                                                              return_value=(Path(tmp), "core")):
            report = Path(tmp) / "results.json"
            data = dict(results=[], scope="in-place-inventory-sorting", completeCoreFeatureSuite=False)
            report.write_text(json.dumps(data))
            with self.assertRaises(RuntimeError):
                focused.check_feature(row, "example")
            data["results"].append(dict(name=row["check"], status="PASS"))
            report.write_text(json.dumps(data))
            focused.check_feature(row, "example")
            data["completeCoreFeatureSuite"] = True
            report.write_text(json.dumps(data))
            with self.assertRaises(RuntimeError):
                focused.check_feature(row, "example")


if __name__ == "__main__":
    unittest.main()
