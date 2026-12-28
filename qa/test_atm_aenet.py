"""Protect the server-backed access point and native diagnostic profile contracts."""
import importlib.util
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
import zipfile

from qa.atm import forge, ae2, aearcane, aeflux, aekeys, aeemc, aenet, client, craftingtweaks, fabric, pack, reference, refined


class AeNetworkFixtures(unittest.TestCase):
    def test_optional_emc_routes_are_isolated_from_pack_pins(self):
        for mc in ("1.20.1", "1.21.1"):
            with self.subTest(mc=mc), patch.object(pack, "download") as download:
                profile = "aeemc-" + mc
                self.assertIn(profile, client.PROFILES)
                self.assertIn(profile, reference.PROFILES)
                _, expected, receipt = aeemc.stage(mc, Path("fixtures"))
                projects = {223794, 1173950, 957920, 622112, 892005, 226410, 1009940}
                if mc == "1.20.1":
                    projects.add(348521)
                self.assertEqual("cloth_config" in expected, mc == "1.20.1")
                self.assertEqual({item["project"] for item in receipt["files"]}, projects)
                self.assertEqual(download.call_count, len(projects))
                self.assertTrue({"appliede", "projecte", "megacells", aeemc.owner(mc)} <= expected.keys())
                self.assertFalse({"appliede", "projecte"} & ae2.PINS[mc][1].keys())
                self.assertEqual(set(aeemc.blocks(mc)), set(aeemc.SCREENS))
                self.assertEqual(len(aeemc.items(mc)), 2)
                for source in aeemc.items(mc).values():
                    prefix = "ae2" if mc == "1.20.1" else "extendedae"
                    self.assertEqual(aeemc.menu(mc, source), prefix + ":" + source.split(":")[1].removesuffix("_part"))
                frames, required = set(), set()
                ae2.require_panels(aeemc.blocks(mc), frames, required)
                self.assertEqual(frames, {"ae2-ex_emc_interface-loaded", "ae2-ex_emc_interface-page-two",
                                          "ae2-mega_emc_interface-loaded"})
                self.assertTrue({phase + "-server" for phase in frames} <= required)
                self.assertIn("ae2-ex_emc_interface-page-two-config-rows", required)

    def test_jei_transfers_cover_each_wireless_terminal_port(self):
        for mc in ae2.PINS:
            with self.subTest(mc=mc):
                for suffix in ("missing", "partial", "craft", "pattern"):
                    label = "ae2-jei-" + suffix
                    self.assertTrue({label, label + "-hover"} <= ae2.frames(mc))
                    for checks in (ae2.checks(mc), ae2.FABRIC_CHECKS):
                        self.assertIn(label + "-authority", checks)
                        self.assertIn(label + "-tooltip", checks)
        _, fabric_files = fabric.selection("1.20.1", "aefabric")
        self.assertEqual(sum(pin["filename"].startswith("jei-") for pin in fabric_files), 1)
        self.assertEqual(sum(pin["filename"].startswith("mezz_config-") for pin in fabric_files), 1)
        _, network_only = fabric.selection("1.20.1", "aenet")
        self.assertFalse(any(pin["filename"].startswith("jei-") for pin in network_only))

    def test_omni_fluid_uses_a_separate_high_capacity_cell(self):
        for mc in ae2.PINS:
            with self.subTest(mc=mc):
                self.assertIn(ae2.OMNI, ae2.items(mc).values())
                self.assertIn(ae2.OMNI_LARGE, ae2.items(mc).values())
                for action in ("ae2-omni-drain", "ae2-omni-fill"):
                    self.assertIn(action, ae2.frames(mc))
                    self.assertIn(action + "-authority", ae2.checks(mc))
                    self.assertEqual(ae2.wireless_actions(mc)[action], (
                        ae2.OMNI_LARGE, ae2.OMNI_MENU, ae2.WIRELESS[ae2.OMNI]))
        self.assertNotIn(ae2.OMNI_LARGE, ae2.FABRIC_ITEMS.values())

    def test_tweaks_uses_exact_ae2_menus_without_wireless_addons(self):
        for mc in craftingtweaks.PROFILES:
            with self.subTest(mc=mc), patch.object(pack, "download"), patch.object(fabric, "artifact"):
                runtime, expected, receipt = craftingtweaks.stage(mc, Path("fixtures"))
                base = {"craftingtweaks", "balm"}
                if mc in ("1.20.1", "1.21.1", "26.1.2", "26.2", "26.3"):
                    self.assertEqual(set(expected), base | {"ae2", "guideme"})
                    self.assertEqual([f["project"] for f in receipt["files"][-2:]], [223794, 1173950])
                    self.assertEqual(expected["ae2"], ae2.PINS[mc][1]["ae2"])
                    if mc == "1.20.1":
                        self.assertEqual([artifact["curseforgeFileId"] for artifact in receipt["artifacts"][2:]],
                                         [pin["file"] for pin in receipt["files"]])
                    if mc in ("26.2", "26.3"):
                        self.assertEqual(runtime, ae2.PORTABLE_RUNTIME[mc])
                else:
                    self.assertEqual(set(expected), base)

    def test_step_crafter_includes_its_parent_and_grid(self):
        for mc, release in (("1.21.1", 9875221), ("26.1.2", 9875135)):
            with self.subTest(mc=mc), patch.object(pack, "download"):
                _, expected, receipt = refined.stage_steps(mc, Path("fixtures"))
                self.assertEqual(set(expected), {"refinedstorage", "stepcrafter"})
                self.assertEqual(receipt["files"][-1]["file"], release)
                blocks = reference.blocks("steps", mc)
                # Open the parent crafting grid before the task monitor so
                # cancellation observes a real order on the same network.
                routes = [
                    ("rs-step_crafter", "stepcrafter:step_crafter"),
                    ("rs-step_requester", "stepcrafter:step_requester"),
                    ("rs-step_crafter_manager", "stepcrafter:step_crafter_manager"),
                    ("rs-step_requester_manager", "stepcrafter:step_requester_manager"),
                    ("rs-grid", "refinedstorage:grid"),
                    ("rs-crafting_grid", "refinedstorage:crafting_grid"),
                    ("rs-step_crafting_monitor", "stepcrafter:step_crafting_monitor"),
                ]
                self.assertEqual(list(blocks.items()), routes)
                self.assertEqual(list(reference.blocks("steps", mc, loader="fabric").items()), routes)

    def test_sticks_keep_one_network_provider_per_profile(self):
        for mc, release in (("1.21.1", 8588010), ("26.1.2", 8642524)):
            with self.subTest(mc=mc), patch.object(pack, "download"):
                _, expected, receipt = refined.stage_routes(mc, Path("fixtures"))
                self.assertEqual(set(expected), {"refinedstorage", "constructionstick", "refinedsticks"})
                self.assertEqual([pin["file"] for pin in receipt["files"] if pin["project"] == 1460013], [release])
                _, expected, _ = aenet.stage(mc, Path("fixtures"))
                self.assertIn("appliedsticks", expected)
                self.assertNotIn("refinedsticks", expected)

    def test_requester_isolated_from_other_terminal_providers(self):
        for mc in ("1.20.1", "1.21.1", "26.1.2"):
            with self.subTest(mc=mc), patch.object(pack, "download") as download:
                self.assertIn("aerequests-" + mc, reference.PROFILES)
                _, expected, receipt = ae2.stage_requesters(mc, Path("unused"))
                self.assertEqual(download.call_count, len(receipt["files"]))
                self.assertNotIn("ae2omnicells", expected)
                self.assertEqual(expected["merequester"], ae2.PINS[mc][1]["merequester"])
                plan = reference.capture_plan("aerequests", mc, "forge" if mc == "1.20.1" else "neoforge")
                self.assertEqual(plan["blocks"], {"ae2-requester": ae2.REQUESTER})
                self.assertEqual(list(plan["items"].values()), [ae2.REQUESTER_TERM]
                                 + ([] if mc == "1.20.1" else [ae2.REQUESTER_WT]))

    def test_requester_powered_block_precedes_remote_rows(self):
        for mc, release in (("1.20.1", 8298547), ("1.21.1", 9714170), ("26.1.2", 9714194)):
            with self.subTest(mc=mc), patch.object(pack, "download"):
                _, expected, receipt = ae2.stage(mc, Path("fixtures"))
                self.assertIn("merequester", expected)
                self.assertEqual([pin["file"] for pin in receipt["files"] if pin["project"] == 688367], [release])
                self.assertEqual(list(ae2.blocks(mc).values())[-1], ae2.REQUESTER)
                order = list(ae2.items(mc).values())
                self.assertLess(order.index(ae2.CRAFTING), order.index(ae2.BASIC))
                if mc == "1.20.1":
                    self.assertEqual(order[-2:], [ae2.OMNI, ae2.OMNI_LARGE])
                terminals = [ae2.REQUESTER_TERM] + ([] if mc == "1.20.1" else [ae2.REQUESTER_WT])
                self.assertEqual(list(ae2.items(mc).values())[:len(terminals)], terminals)
                self.assertEqual(set(ae2.requester_actions(mc).values()), {ae2.REQUESTER, *terminals})
                self.assertEqual(ae2.requester_actions(mc)["ae2-request-submit"], ae2.REQUESTER)
                self.assertEqual(ae2.requester_actions(mc)["ae2-request-enter"], ae2.REQUESTER_TERM)
                self.assertTrue({name + "-authority" for name in ae2.requester_actions(mc)} <= ae2.checks(mc))
        self.assertEqual(list(ae2.FABRIC_BLOCKS.values())[-1], ae2.REQUESTER)
        self.assertEqual(next(iter(ae2.FABRIC_ITEMS.values())), ae2.REQUESTER_TERM)
        self.assertNotIn(ae2.REQUESTER_WT, ae2.FABRIC_ITEMS.values())
        for mc in ("26.2", "26.3"):
            self.assertNotIn("merequester", ae2.PINS[mc][1])

    def test_arcane_stable_profile_keeps_the_pack_dependencies(self):
        self.assertIn(aearcane.AUDIT_PROFILE, reference.PROFILES)
        self.assertEqual(client.scenario_for(aearcane.AUDIT_PROFILE), "aearcane")
        with patch.object(pack, "download"):
            runtime, mods, receipt = aearcane.stage("26.1.2", Path("fixtures"), stable=True)
            pack_runtime, pack_mods, pinned = aearcane.stage("26.1.2", Path("fixtures"))
        self.assertEqual(runtime, pack_runtime)
        self.assertEqual(mods, {**pack_mods, "appliedthaumaturge": "1.0.0"})
        self.assertEqual([entry["file"] for entry in receipt["files"]],
                         [9090736 if entry["project"] == 1718689 else entry["file"] for entry in pinned["files"]])

    def test_arcane_and_essentia_profiles_include_both_terminal_parents(self):
        for version, release in (("1.21.1", 9979840), ("26.1.2", 9979852)):
            with self.subTest(version=version), patch.object(pack, "download") as download:
                profile = "aearcane-" + version
                self.assertIn(profile, client.PROFILES)
                self.assertIn(profile, reference.PROFILES)
                _, mods, receipt = aearcane.stage(version, Path("fixtures"))
                files = {entry["project"]: entry["file"] for entry in receipt["files"]}
                self.assertEqual(set(mods), {"ae2", "guideme", "ae2wtlib", "ae2wtlib_api",
                                             "curios", "lithostitched", "thaumaturge", "appliedthaumaturge"})
                self.assertEqual(files[1718689], release)
                self.assertEqual(len(files), download.call_count)
                self.assertEqual(len(aearcane.ITEMS), 10)
                self.assertEqual(set(aearcane.SCREENS), set(aearcane.ITEMS.values()))
                self.assertEqual(aearcane.MENUS[aearcane.NS + "essentia_storage_bus"], "ae2:storagebus")
                self.assertEqual(reference.blocks("aearcane", version), aearcane.BLOCKS)
                expected = {"ae2-arcane-recipe": "arcane_terminal", "ae2-arcane-result": "arcane_terminal",
                            "ae2-arcane-substitutions": "arcane_inscriber",
                            "ae2-essentia-threshold": "essentia_level_emitter"}
                required = {"ae2-arcane-craft-authority", "ae2-arcane-substitutions-authority",
                            "ae2-essentia-threshold-authority"}
                for label, owner in (("arcane", "arcane_terminal"), ("wireless", "wireless_arcane_terminal")):
                    for suffix in ("", "-low", "-craft"):
                        expected[f"ae2-{label}-vis{suffix}"] = owner
                    for check in ("attempt", "refused", "price", "debit", "authority"):
                        required.add(f"ae2-{label}-vis-{check}")
                for bus in ("import", "export", "storage"):
                    for state in ("bound", "clear"):
                        expected[f"ae2-essentia-{bus}-{state}"] = f"essentia_{bus}_bus"
                    required.update({f"ae2-essentia-{bus}-filtered", f"ae2-essentia-{bus}-authority"})
                self.assertEqual(aearcane.ACTIONS, {key: aearcane.NS + owner for key, owner in expected.items()})
                self.assertTrue(required <= aearcane.CHECKS, required - aearcane.CHECKS)

    def test_legacy_mixins_follow_official_qa_names_only_on_the_reviewed_release(self):
        spec = importlib.util.spec_from_file_location(
            "forge_remap", Path(__file__).resolve().parents[1] / "tools/remap-controlify-forge-qa.py")
        mapper = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(mapper)
        self.assertEqual(mapper.BOOSTER_SHA512, aenet.EXTRA["1.20.1"][1][-1])
        names = {"m_5857_": "mayPlace", "m_7651_": "setRemoved", "m_38946_": "broadcastChanges"}
        with tempfile.TemporaryDirectory() as folder:
            jar, mappings = Path(folder) / "named.jar", Path(folder) / "maps.zip"
            with zipfile.ZipFile(mappings, "w") as archive:
                archive.writestr("methods.csv", "searge,name,side,desc\n" + "".join(
                    f"{srg},{name},0,\n" for srg, name in names.items()))
            with zipfile.ZipFile(jar, "w") as archive:
                for path, selectors in mapper.BOOSTER_SELECTORS.items():
                    injector = mapper.class_utf8(names[selectors[0]])
                    archive.writestr(path, injector + b"".join(map(mapper.class_utf8, selectors)))
                archive.writestr("other.class", mapper.class_utf8("m_38946_"))
            changes = mapper.remap_selectors(jar, mappings, mapper.PINNED_SELECTORS[mapper.BOOSTER_SHA512])
            self.assertEqual(changes, names | {
                "Lappeng/menu/AEBaseMenu;m_38946_()V": "Lappeng/menu/AEBaseMenu;broadcastChanges()V"})
            with zipfile.ZipFile(jar) as archive:
                for path, selectors in mapper.BOOSTER_SELECTORS.items():
                    injector = mapper.class_utf8(names[selectors[0]])
                    self.assertEqual(archive.read(path), injector + b"".join(mapper.class_utf8(changes[s]) for s in selectors))
                self.assertEqual(archive.read("other.class"), mapper.class_utf8("m_38946_"))
            with self.assertRaisesRegex(ValueError, "Unexpected mixin selector"):
                mapper.remap_selectors(jar, mappings, mapper.PINNED_SELECTORS[mapper.BOOSTER_SHA512])

    def test_equipped_terminal_keeps_all_native_modes_and_release_specific_controls(self):
        for version in client.aeworn.VERSIONS:
            with self.subTest(version=version):
                names = {"ae2-wut-encoding", "ae2-wut-access", "ae2-wut-crafting"}
                steps = client.aeworn.switches(version)
                checks = client.aeworn.checks(version)
                panels = {name + "-panel" for name in names} if version == "1.21.1" else set()
                self.assertEqual(set(steps), names | panels)
                self.assertTrue({name + "-authority" for name in names} <= checks)
                self.assertTrue({name + "-single-session" for name in names} <= checks)
                self.assertEqual("ae2-worn-offline-authority" in checks, version != "1.20.1")
                self.assertEqual("ae2-wut-encoding-panel-fit" in checks, version.startswith("26."))
                self.assertEqual(steps["ae2-wut-crafting"][1],
                                 "ae2:wireless_crafting_terminal" if version == "1.20.1" else ae2.CRAFTING_MENU)

    def test_radio_uses_release_matched_ae_and_no_wireless_terminal_library(self):
        profiles = {"aenet-" + mc for mc in ("1.20.1", "1.20.1-fabric", "1.21.1", "26.1.2", "26.2", "26.3")}
        for suite in (client.PROFILES, reference.PROFILES):
            self.assertEqual({p for p in suite if p.startswith("aenet-")}, profiles)
        for version, booster, analyser in (("1.20.1", 9483350, 5107131), ("1.21.1", 9483395, 9845453),
                                           ("26.1.2", 9483403, 9790822), ("26.2", 9483382, None),
                                           ("26.3", 9483398, None)):
            with self.subTest(version=version), patch.object(pack, "download") as download:
                _, expected, receipt = aenet.stage(version, Path("fixtures"))
                files = {item["project"]: item["file"] for item in receipt["files"]}
                self.assertEqual(len(files), download.call_count)
                stick = version in {"1.21.1", "26.1.2"}
                extra = {1156098, 1452253} if stick else set()
                if version == "1.21.1":
                    extra.add(1528432)
                self.assertEqual(set(files), {223794, 1173950, 559313} | ({957920, 961856} if analyser else set()) | extra)
                self.assertEqual(files.get(1452253), {"1.21.1": 8587998, "26.1.2": 8642543}.get(version))
                for state in ("ae2-wt-withdraw", "ae2-wt-deposit"):
                    self.assertEqual(aenet.actions(version)[state], ae2.WIRELESS[ae2.BASIC])
                    self.assertIn(state + "-authority", aenet.checks(version))
                for state in ("ae2-radio-scale-3", "ae2-radio-scale-2"):
                    self.assertEqual(aenet.actions(version)[state], ae2.WIRELESS[ae2.BASIC])
                    self.assertIn(state + "-retained", aenet.checks(version))
                self.assertEqual(list(reference.blocks("aenet", version)), ["ae2-sky_stone_chest", "ae2-radio"])
                self.assertTrue({"ae2-sky-open-server", "ae2-sky-closed-server"} <= aenet.checks(version))
                self.assertTrue({"ae2-radio-locked", "ae2-radio-source-held", "ae2-radio-protected",
                                 "ae2-radio-released", "ae2-radio-home"} <= aenet.checks(version))
                self.assertEqual("ae2-radio-offline" in aenet.actions(version), version != "1.20.1")
                self.assertEqual("ae2-radio-offline-authority" in aenet.checks(version), version != "1.20.1")
                self.assertEqual("ae2-stick-persisted" in aenet.checks(version), stick)
                for action in ("place", "undo", "replace"):
                    label = "ae2-stick-" + action
                    self.assertEqual(label + "-server" in aenet.checks(version), stick)
                    self.assertEqual(label in aenet.actions(version), stick)
                for action in ("preview", "upgrade", "restrict", "targets"):
                    self.assertEqual("ae2-stick-" + action in aenet.actions(version), stick)
                self.assertEqual("ae2-stick-reopen" in aenet.actions(version), stick)
                self.assertEqual("ae2-stick-fuzzy-search" in aenet.checks(version), version == "1.21.1")
                self.assertEqual(files[559313], booster)
                self.assertEqual(files.get(961856), analyser)
                self.assertNotIn("ae2wtlib", expected)
                self.assertEqual("ae2netanalyser" in expected, bool(analyser))
                self.assertEqual("ae2-scan-world" in aenet.actions(version), "ae2-analyser" in aenet.items(version))
                self.assertEqual("ae2-scan-linked" in aenet.checks(version), "ae2-analyser" in aenet.items(version))
                self.assertEqual("ae2-profiler" in aenet.items(version), version in {"1.21.1", "26.1.2"})
                self.assertEqual("ae2-profile-duration" in aenet.actions(version), "ae2-profiler" in aenet.items(version))
                for phase in ("start-authority", "abort-authority", "result", "idle"):
                    self.assertEqual("ae2-profile-" + phase in aenet.checks(version), "ae2-profiler" in aenet.items(version))
                self.assertEqual("ae2-color" in aenet.actions(version), version in {"1.21.1", "26.1.2"})
                self.assertTrue(all(len(item["sha512"]) == 128 for item in receipt["files"]))

    def test_each_card_is_installed_and_returned_to_its_source(self):
        for item in ("infinity_card", "dimension_card"):
            for action in ("install", "remove"):
                name = f"ae2-radio-{item}-{action}"
                self.assertIn(name, aenet.actions("26.3"))
                self.assertIn(name + "-authority", aenet.checks("26.3"))

    def test_flux_import_requires_explicit_publisher_opt_in(self):
        import tomllib

        for mc in ("1.20.1", "1.21.1", "26.1.2"):
            with self.subTest(mc=mc), tempfile.TemporaryDirectory() as root:
                aeflux.enable_import(mc, Path(root))
                config = Path(root, "config/appflux-common.toml")
                expected = {"enable_FE_pull": True} if mc == "1.20.1" else {"misc": {"enable": True}}
                self.assertEqual(tomllib.loads(config.read_text()), expected)

    def test_flux_providers_and_disk_frequencies_use_the_matching_releases(self):
        for version, flux, drive in (("1.20.1", 10078815, 8607931), ("1.21.1", 10326147, 8607939),
                                     ("26.1.2", 10325816, 8607944)):
            with self.subTest(version=version), patch.object(pack, "download") as download:
                profile = "aeflux-" + version
                self.assertIn(profile, client.PROFILES)
                self.assertIn(profile, reference.PROFILES)
                _, expected, receipt = aeflux.stage(version, Path("fixtures"))
                files = {item["project"]: item["file"] for item in receipt["files"]}
                self.assertEqual(download.call_count, 5)
                self.assertEqual((files[965012], files[1226739]), (flux, drive))
                self.assertEqual(set(expected), {"ae2", "guideme", "glodium", "appflux", "enderdrives"})
                for bus in ("import", "export", "storage"):
                    label = "ae2-part-" + bus + "_bus"
                    item = aeflux.ITEMS[label]
                    self.assertEqual(aeflux.menu(item, version), "ae2:storagebus" if bus == "storage" else "ae2:" + bus + "_bus")
                    self.assertIn(label + "-authority", aeflux.checks(version))
                    for phase in ("-hover", "-clear"):
                        self.assertEqual(aeflux.actions(version)[label + phase], aeflux.SCREENS[item])
                self.assertIn("ae2-fe-cell-authority", aeflux.checks(version))
                self.assertEqual("ae2-flux-accessor" in reference.blocks("aeflux", version), version != "1.20.1")
                self.assertIn("ae2-flux-return-authority", aeflux.checks(version))
                self.assertEqual("ae2-flux-output-authority" in aeflux.checks(version), version != "1.20.1")
                for drive_type in ("item", "fluid"):
                    self.assertIn(f"ender-{drive_type}-authority", aeflux.checks(version))
                    self.assertEqual(aeflux.actions(version)[f"ender-{drive_type}-reopen"], aeflux.END_SCREEN)
                    self.assertIn(f"ender-{drive_type}-personal-authority", aeflux.checks(version))
                    self.assertEqual(aeflux.actions(version)[f"ender-{drive_type}-personal-reopen"], aeflux.END_SCREEN)

    def test_team_drives_use_the_matching_ftb_release_without_flux(self):
        for version, teams, drive in (("1.20.1", "2001.3.2", 8607931), ("1.21.1", "2101.1.12", 8607939),
                                      ("26.1.2", "26.1.2.5", 8607944)):
            with self.subTest(version=version), patch.object(pack, "download") as download:
                profile = "enderdrives-" + version
                self.assertIn(profile, client.PROFILES)
                self.assertIn(profile, reference.PROFILES)
                _, expected, receipt = aeflux.stage(version, Path("fixtures"), teams=True)
                projects = {223794, 1173950, 404465, 404468, 1226739}
                if version != "26.1.2":
                    projects.add(419699)
                files = {item["project"]: item["file"] for item in receipt["files"]}
                self.assertEqual(set(files), projects)
                self.assertEqual(download.call_count, len(projects))
                self.assertEqual((files[1226739], expected["ftbteams"]), (drive, teams))
                self.assertNotIn("appflux", expected)
                self.assertEqual(reference.blocks("enderdrives", version), {})
                frames, checks = aeflux.disk_actions(teams=True), aeflux.disk_checks(teams=True)
                self.assertEqual((len(frames), len(checks)), (15, 7))
                for label in ("ender-item-team", "ender-fluid-team", "ender-item-handoff"):
                    self.assertEqual(frames[label if label.endswith("handoff") else label + "-reopen"], aeflux.END_SCREEN)
                    self.assertIn(label + "-authority", checks)

    def test_only_released_resource_keys_are_selected(self):
        for mc, keys in (("1.20.1", {"chemical", "source"}), ("1.21.1", {"chemical", "source", "souls"}),
                         ("26.1.2", {"souls"})):
            with self.subTest(mc=mc), patch.object(pack, "download") as download, \
                    patch.object(fabric, "artifact", return_value=forge.JEI) as modrinth:
                profile = "aekeys-" + mc
                self.assertIn(profile, client.PROFILES)
                self.assertIn(profile, reference.PROFILES)
                _, expected, receipt = aekeys.stage(mc, Path("fixtures"))
                self.assertEqual(set(aekeys.items(mc)), {"ae2-" + key for key in keys})
                self.assertEqual(set(), set(aekeys.items(mc)) - set(aekeys.menus(mc)))
                for key in keys:
                    base = "ae2-" + key
                    for verb in ("fill", "drain"):
                        action = base + ("-reject-" if key == "souls" else "-") + verb
                        self.assertEqual(aekeys.transfers(mc)[action], base)
                        self.assertIn(action + "-authority", aekeys.checks(mc))
                self.assertEqual(len(receipt["files"]) + len(receipt.get("artifacts", [])), len(expected))
                self.assertEqual(len({pin["project"] for pin in receipt["files"]}), download.call_count)
                if mc == "1.20.1":
                    modrinth.assert_called_once_with(forge.JEI, Path("fixtures"))
                    self.assertEqual(receipt["artifacts"], [forge.JEI])
                else:
                    modrinth.assert_not_called()
                self.assertEqual("ae2jeiintegration" in expected, mc == "1.21.1")
                self.assertEqual("jei" in expected, "chemical" in keys)
                self.assertEqual("ae2-crystal-authority" in aekeys.checks(mc), "chemical" in keys)
                self.assertEqual("mekanism" in expected, "chemical" in keys)
                self.assertEqual("ars_nouveau" in expected, "source" in keys)
                self.assertEqual("industrialforegoingsouls" in expected, "souls" in keys)
