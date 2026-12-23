"""Check SIU desktop documents against exact publisher archives on a hosted runner."""
import json
from pathlib import Path
import posixpath
import runpy
import tempfile
import unittest
from zipfile import ZipFile

from qa.atm import ae2, aearcane, aeflux, aekeys, pack


ROOT = Path(__file__).resolve().parents[2]
VERSIONS = ROOT / "compatibility/ae2/versions"
SCREENS = "assets/ae2/screens/"
ADVANCED = 1084104
EXTENDEDAE = 892005
EXPANDEDAE = 1213351
MEGACELLS = 622112
WIRELESS = 459929
OMNI = 1359517
CRAFTING_TREE = 1086241
FLOW = 1739441
CARDS = 982512
CHEMICAL = aekeys.CHEMICAL

# Legacy releases from the same UI audit. They aren't part of either modern client export.
LEGACY = [
    ("fabric", EXTENDEDAE, 5407904, "ExtendedAE-1.20-1.0.2-fabric.jar", 1500656,
     "89c415a25d4b59e9df3241cdf03f4283ec86cebf39c8cc425e462e45342ebb0b"
     "b69737015621a801a3925d2b2e3338ea4f6a56c3dc47a08fa1ba78f8fba4123c"),
    ("fabric", WIRELESS, 4936436, "ae2wtlib-15.2.1-fabric.jar", 228542,
     "aa1593f4466370daf2c4acbeea93dbb6249e9aaddaacc0383b0b016067ca4720"
     "2398d89255812fa5758c56e873fbedb23595c1f05be01e9736f978a771332bca"),
    ("fabric", MEGACELLS, 6175007, "megacells-fabric-2.4.6-1.20.1.jar", 311129,
     "1a3b63876be10bc8dc4c5fcbb7f9f782e1f7ce42f070cffd871ace519f9ad945"
     "b5cbc28aeb2d810cc8bb671d6fa5dc1dd0188edcb4d2cd00c32a03779402613b"),
]


def include_paths(path, style):
    return {posixpath.normpath(posixpath.join(posixpath.dirname(path), child))
            for child in style.get("includes", [])}


class AtmAddonStylesTest(unittest.TestCase):
    def exercise(self, mc, loader, pin):
        def desktop(name):
            candidates = [VERSIONS / mc / source / "src/main/resources" / SCREENS / "desktop" / name
                          for source in ("common", loader)]
            candidates.append(VERSIONS.parent / "src/main/resources" / SCREENS / "desktop" / name)
            found = [p for p in candidates if p.is_file()]
            self.assertEqual(len(found), 1, f"{mc} {loader} {name}: missing or ambiguous desktop document")
            return json.loads(found[0].read_bytes())

        with tempfile.TemporaryDirectory() as temporary:
            pack.download(pin, Path(temporary))
            with ZipFile(Path(temporary) / pin["path"]) as jar:
                if loader == "forge" and pin["project"] == EXPANDEDAE:
                    self.check_expanded_terminal(json.loads(jar.read("mixins.expandedae.refmap.json")))
                if pin["project"] == FLOW:
                    translations = json.loads(jar.read("assets/appliedflowanalytics/lang/en_us.json"))
                    for part in ("terminal", "monitor", "level_emitter"):
                        title = desktop(f"appliedflowanalytics/flow_{part}.json")["text"]["dialog_title"]
                        self.assertEqual(title["text"]["translate"], f"item.appliedflowanalytics.flow_{part}")
                        self.assertTrue(translations[title["text"]["translate"]])
                styles = {path.removeprefix(SCREENS): json.loads(jar.read(path))
                          for path in jar.namelist() if path.startswith(SCREENS) and path.endswith(".json")
                          and not path.endswith(("/schema.json", "/exp$schema.json"))}
                self.assertTrue(styles)

        fragments = set()
        if pin["project"] == WIRELESS:
            self.check_wireless_grids(styles, desktop, mc)
        if pin["project"] == ADVANCED:
            self.check_advanced(styles, desktop, mc)
        elif pin["project"] == EXPANDEDAE:
            fragments.update(self.check_expanded(styles, desktop, mc))
        elif pin["project"] == EXTENDEDAE and mc == "1.20.1":
            if loader == "forge":
                fragments.update(f"crafting/{mode}.json" for mode in ("crafting", "smithing", "stonecutting", "anvil"))
                self.assertLessEqual(fragments, set(styles["ex_crafting_terminal.json"]["includes"]))
            profiles = runpy.run_path(str(ROOT / "tools/generate-extended-ae-desktop-styles.py"))["profiles"]
            generated = {name + ".json": doc for name, doc in profiles(styles["pattern_modifier.json"])}
            for name in styles.keys() - fragments:
                overlay = desktop(name)
                self.assertEqual(overlay, generated[name], name)
                if "titlePosition" in overlay["desktop"]:
                    self.assertNotIn("text", overlay)
                    source = "ex_pattern_access_terminal.json" if name == "u_ex_pat.json" else name
                    key = styles[source]["text"]["dialog_title"]["text"]["translate"]
                    self.assertTrue(key.startswith("gui.expatternprovider." if loader == "forge" else "gui.extendedae."))
            self.assertIn("ex_pattern_access_terminal.json", styles["u_ex_pat.json"]["includes"])
        elif pin["project"] == EXTENDEDAE:
            fragments.add("pattern_modifier_inventory.json")
            self.assertIn("pattern_modifier_inventory.json", styles["pattern_modifier.json"]["includes"])
            self.assertEqual(set(styles["pattern_modifier_inventory.json"]["slots"]),
                             {"PLAYER_INVENTORY", "PLAYER_HOTBAR"})
            self.check_extended(styles, desktop, mc)
        elif pin["project"] == WIRELESS and mc == "1.20.1":
            base = "wtlib/universal_terminal_no_viewcells.json"
            cells = "wtlib/universal_terminal_with_viewcells.json"
            fragments.update((base, cells))
            self.assertIn(base, include_paths(cells, styles[cells]))
            self.assertIn("AE2WTLIB_SINGULARITY", styles[base]["slots"])
            self.assertIn("TOOLBOX", styles[base]["slots"])
            for terminal in ("crafting", "pattern_encoding", "pattern_access"):
                name = f"wtlib/wireless_{terminal}_terminal.json"
                self.assertIn(base if terminal == "pattern_access" else cells, include_paths(name, styles[name]))
        elif pin["project"] == MEGACELLS:
            self.check_megacells(styles, desktop, loader)
        elif pin["project"] == FLOW:
            self.check_flow(styles, desktop)
        elif pin["project"] == CARDS:
            self.check_cards(styles, desktop, loader)
        elif pin["project"] == aearcane.PORT["project"]:
            self.check_arcane(styles, desktop)
        elif pin["project"] == CHEMICAL:
            name = "terminals/portable_chemical_cell.json"
            self.assertEqual(set(styles), {name})
            self.assertEqual(styles[name]["includes"], ["portable_fluid_cell.json"])
            self.assertEqual(desktop(name)["desktop"], desktop("terminals/portable_fluid_cell.json")["desktop"])
        elif pin["project"] in (OMNI, aeflux.FLUX):
            name = "terminals/portable_universal_cell.json" if pin["project"] == OMNI else "terminals/portable_fe_cell.json"
            if pin["project"] == aeflux.FLUX and mc != "1.20.1":
                accessor = styles.pop("flux_accessor.json")
                self.assertNotIn("slots", accessor)
                self.assertEqual(set(accessor["widgets"]), {"fast_mode_btn", "input_btn", "output_btn", "io_btn"})
            self.assertEqual(set(styles), {name})
            self.assertEqual(styles[name]["includes"], ["terminal.json"])
            self.assertEqual(styles[name]["terminalStyle"], {
                "maxRows": 3, "supportsAutoCrafting": False, "stackSizeStyle": "FLUIDS",
                "showTooltipsWithItemInHand": True,
            })
            self.assertEqual(styles[name]["text"]["dialog_title"]["text"]["translate"], "gui.ae2.PortableCell")
            self.assertEqual(set(desktop(name)), {"includes", "desktop"})
            self.assertEqual(desktop(name)["desktop"], desktop("terminals/portable_fluid_cell.json")["desktop"])
        elif pin["project"] == CRAFTING_TREE:
            fragments.update(("common.json", "palette.json"))
            self.assertIn("palette.json", styles["common.json"]["includes"])
            for name in ("crafting_tree.json", "crafting_tree_setting.json"):
                original, layout = styles[name], desktop(name)
                self.assertIn("common.json", original["includes"])
                self.assertEqual(layout["generatedBackground"],
                                 {key: layout["desktop"][key] for key in ("width", "height")})
                self.assertEqual(layout["desktop"]["width"], original["generatedBackground"]["width"])
                self.assertEqual(layout["widgets"]["back"]["top"], -5)
                if name == "crafting_tree.json":
                    # The native input and scissor rectangles are fixed at
                    # 330 x 210 on Forge and 330 x 190 on NeoForge.
                    self.assertEqual(layout["generatedBackground"], original["generatedBackground"])
                    self.assertEqual(layout["desktop"]["height"], 250 if loader == "forge" else 230)
                else:
                    for key, item in original["widgets"].items():
                        if key != "back":
                            self.assertGreaterEqual(layout["desktop"]["height"], item["top"] + 24)
                            self.assertLessEqual(item["left"] + item["width"], layout["desktop"]["width"] - 10)

        for name in sorted(styles.keys() - fragments):
            with self.subTest(document=name):
                overlay = desktop(name)
                self.assertIn(name, include_paths("desktop/" + name, overlay))
                self.assertTrue(overlay["desktop"]["preserveAeLayout"])
        print(f"{pin['path']}: {len(styles) - len(fragments)} desktop documents and {len(fragments)} fragments")

    def check_arcane(self, styles, desktop):
        equivalents = {
            "arcane_assembler": "molecular_assembler",
            "essentia_level_emitter": "level_emitter",
            "terminals/portable_essentia_cell": "terminals/portable_fluid_cell",
            "terminals/arcane_terminal": "terminals/crafting_terminal",
            "terminals/arcane_inscriber": "terminals/crafting_terminal",
            "terminals/wireless_arcane_terminal": "terminals/crafting_terminal",
            "terminals/wireless_essentia_terminal": "terminals/wireless_terminal",
        }
        self.assertEqual(set(styles), {name + ".json" for name in equivalents})
        for name, base in equivalents.items():
            layout = desktop(name + ".json")
            self.assertEqual(set(layout), {"desktop", "includes"})
            self.assertEqual(layout["desktop"], desktop(base + ".json")["desktop"])
        for kind in ("arcane_terminal", "arcane_inscriber"):
            style = styles[f"terminals/{kind}.json"]
            self.assertEqual(style["terminalStyle"]["bottom"]["srcRect"], [0, 71, 195, 180])
            for slot in style["slots"].values():
                self.assertGreaterEqual(slot["bottom"] - 91, 17)
        for kind in ("arcane", "essentia"):
            style = styles[f"terminals/wireless_{kind}_terminal.json"]
            self.assertIn("../wtlib/universal_terminal.json", style["includes"])
        assembler = styles["arcane_assembler.json"]
        self.assertEqual(assembler["background"]["srcRect"], [0, 0, 176, 199])
        self.assertLessEqual(assembler["slots"]["APPLIEDTHAUMATURGE_ARCANE_WAND"]["top"] + 17, 108)

    def check_cards(self, styles, desktop, loader):
        legacy = loader == "forge"
        actions = ("insert", "export") if legacy else ("import", "export")
        names = {f"{action}_card.json" for action in actions}
        self.assertEqual(set(styles), names if legacy else names | {"block_picker_amount.json"})
        for action in actions:
            name = f"{action}_card.json"
            original = styles[name]
            layout = desktop(name)["desktop"]
            self.assertEqual(original["background"]["srcRect"], [0, 0, layout["width"], layout["height"]])
            self.assertEqual(layout["inventoryCut"], 0)  # inventory-shaped selector, not storage
            namespace = "ae2insertexportcard" if legacy else "ae2importexportcard"
            config = original["slots"][f"{namespace}_{action}_config".upper()]
            self.assertEqual((config["left"], config["top"]), (8, 20) if legacy else (23, 29))
            self.assertEqual(original["widgets"]["back"]["left"], 151 if legacy else 167)
        if not legacy:
            name = "block_picker_amount.json"
            layout = desktop(name)["desktop"]
            # The last row of steppers occupies 20 pixels. Leave the native
            # footer clear and stop before the first player slot at y=103.
            self.assertGreaterEqual(layout["height"], 77 + 20 + 4)
            self.assertLessEqual(layout["height"], 103)
            self.assertEqual(styles[name]["background"]["srcRect"],
                             [0, 0, layout["width"], layout["inventoryCut"] + layout["height"]])

    def check_flow(self, styles, desktop):
        emitter, monitor, terminal = ("appliedflowanalytics/flow_" + part + ".json"
                                      for part in ("level_emitter", "monitor", "terminal"))
        self.assertEqual(set(styles), {emitter, monitor, terminal})
        self.assertEqual(include_paths(emitter, styles[emitter]), {"level_emitter.json"})
        self.assertEqual(desktop(emitter)["desktop"], desktop("level_emitter.json")["desktop"])
        self.assertEqual(styles[monitor]["slots"], {"CONFIG": {"left": 80, "top": 37}})
        self.assertIn("common/player_inventory.json", include_paths(monitor, styles[monitor]))
        self.assertNotIn("common/player_inventory.json", include_paths(terminal, styles[terminal]))
        self.assertEqual(styles[terminal]["images"]["detail"]["srcRect"], [0, 0, 256, 231])
        for name, cut in ((monitor, 91), (terminal, 0)):
            original, overlay = styles[name], desktop(name)
            width, height = original["background"]["srcRect"][2:]
            self.assertEqual(set(overlay), {"includes", "text", "desktop"})
            layout = overlay["desktop"]
            self.assertEqual((layout["width"], layout["height"], layout["inventoryCut"]), (width, height - cut, cut))
            self.assertEqual(layout["resize"], "fixed")
            for widget in original.get("widgets", {}).values():
                self.assertLessEqual(widget["top"] + widget["height"], layout["height"])
                self.assertLessEqual(widget["left"] + widget.get("width", 0), layout["width"])

    def check_wireless_grids(self, styles, desktop, mc):
        if mc != "1.20.1":
            crafting = "wtlib/wireless_crafting_terminal.json"
            overlay = desktop(crafting)
            key = "crafting_grid_title"
            self.assertEqual(overlay["text"][key]["text"], styles[crafting]["text"][key]["text"])
            for name in ("wirelessTerminalSettingsButton", "magnetCardMenuButton", "trashButton"):
                widget = overlay["widgets"][name]
                self.assertGreaterEqual(widget["bottom"] - widget["height"], overlay["desktop"]["inventoryCut"] + 8)
                self.assertLessEqual(widget["bottom"], overlay["slots"]["CRAFTING_RESULT"]["bottom"] - 20)
        # Modern Magnet Filter has two framed grids, each with a small pointer
        # toward its own button. Keep the complete banks and leave the buttons live.
        legacy = mc == "1.20.1"
        pickup = [7, 17, 162, 54] if legacy else [5, 19, 166, 60]
        insert = [7, 109, 162, 54] if legacy else [5, 98, 166, 60]
        magnet_offset = 8 if legacy else 4
        regions = (
            ("trash", "trashGrid", "TRASH", [7, 17, 162, 54], 8),
            ("magnet", "pickupGrid", "PICKUP_CONFIG", pickup, magnet_offset),
            ("magnet", "insertGrid", "INSERT_CONFIG", insert, magnet_offset),
        )
        for screen, region, bank, rect, offset in regions:
            name = f"wtlib/{screen}.json"
            native, overlay = styles[name], desktop(name)
            image = overlay["images"][region]
            self.assertEqual(image["texture"], native["background"]["texture"])
            self.assertEqual(image["srcRect"], rect)
            key = "AE2WTLIB_" + bank
            slot = native["slots"][key]
            self.assertEqual(overlay["slots"][key], {**slot, "top": slot["top"] + offset})
            self.assertLessEqual(rect[1] + rect[3] + offset, overlay["desktop"]["height"] - 4)
        magnet = "wtlib/magnet.json"
        widgets = desktop(magnet)["widgets"]
        for button in ("pickup_mode", "copy_down", "switch", "copy_up", "insert_mode"):
            original = styles[magnet]["widgets"][button]
            moved = widgets[button]
            self.assertEqual((moved["left"], moved["top"]), (original["left"], original["top"] + magnet_offset))
            self.assertGreaterEqual(moved["top"], pickup[1] + pickup[3] + magnet_offset)
            self.assertLessEqual(moved["top"] + 17, insert[1] + magnet_offset)

    def check_advanced(self, styles, desktop, mc):
        self.assertEqual(len(styles), 18)
        for name, source in styles.items():
            with self.subTest(document=name):
                overlay = desktop(name)
                catalog = name.endswith("quantum_crafter_terminal.json")
                encoder = name == "adv_pattern_encoder.json"
                keys = {"includes", "desktop"}
                if encoder or catalog:
                    keys.add("text")
                    base = styles["quantum_crafter_terminal.json"] if catalog else source
                    title = overlay["text"]["dialog_title"]
                    self.assertEqual(title["text"], base["text"]["dialog_title"]["text"])
                    self.assertEqual(title["position"]["top"] + (13 if catalog else 12),
                                     base["text"]["dialog_title"]["position"]["top"])
                if name == "quantum_armor_config.json":
                    keys.add("text")
                    title = overlay["text"]["dialog_title"]
                    self.assertEqual(title["text"], source["text"]["dialog_title"]["text"])
                    self.assertEqual(title["position"], {"left": 8, "top": 4})
                    # The second desktop control row ends before the armor list starts.
                    self.assertLess(title["position"]["top"] + 10 + 11, source["slots"]["AAE_ARMOR"]["top"])
                if name == "quantum_armor_style.json":
                    keys.add("text")
                    title = overlay["text"]["dialog_title"]
                    self.assertEqual(title["text"], source["text"]["dialog_title"]["text"])
                    self.assertEqual(title["position"], {"left": 4, "top": 4})
                    if mc != "1.20.1":
                        self.assertEqual(title, source["text"]["dialog_title"])
                if catalog:
                    keys.add("widgets")
                    self.assertEqual(overlay["widgets"], {"search": {"left": 7, "top": 4, "width": 162, "height": 12}})
                    self.assertEqual(base["widgets"]["scrollbar"]["top"], 18)
                self.assertEqual(set(overlay), keys)
                body = overlay["desktop"]
                if name == "quantum_computer.json":
                    self.assertEqual(source["includes"], ["crafting_status.json"])
                    expected = (238, 185, 0)
                elif name.endswith("_bus.json"):
                    self.assertEqual(source["includes"], ["io_bus.json"])
                    expected = (176, 160 if mc == "1.20.1" else 162, 91)
                elif catalog:
                    # The native screen sizes itself as a header, four rows and a player footer.
                    expected = (195, 95 if mc == "1.20.1" else 97, 91)
                else:
                    width, height = source["background"]["srcRect"][2:]
                    cut = 91 if "common/player_inventory.json" in source["includes"] else 0
                    expected = (width, height - cut, cut)
                self.assertEqual((body["width"], body["height"], body["inventoryCut"]), expected)
                for widget in source.get("widgets", {}).values():
                    if "top" in widget:
                        self.assertLessEqual(widget["top"] + widget.get("height", 1), body["height"])
                for slot in source.get("slots", {}).values():
                    if "top" in slot:
                        self.assertLessEqual(slot["top"] + 16, body["height"])

    def check_expanded(self, styles, desktop, mc):
        processing = "terminals/encoding/modify_processing.json"
        self.assertEqual(set(styles[processing]["widgets"]),
                         {"processingCycleOutput", "mult2", "mult3", "mult8", "div2", "div3", "div8"})
        legacy = mc == "1.20.1"
        io_port = "exp_io_port.json"
        provider = "exp_pattern_provider.json"
        if legacy:
            entry = "terminals/modify_pattern_encoding_terminal.json"
            wireless = "wtlib/modify_wireless_pattern_encoding_terminal.json"
            self.assertEqual({"terminals/pattern_encoding_terminal.json", processing}, include_paths(entry, styles[entry]))
            self.assertEqual({entry, "wtlib/universal_terminal_with_viewcells.json"}, include_paths(wireless, styles[wireless]))
            giga = "giga_pattern_provider.json"
            self.assertEqual(desktop(giga)["desktop"], desktop(provider)["desktop"])
            for page in range(1, 5):
                self.assertEqual(styles[giga]["slots"][f"EXP_PAGE_{page}"], styles[provider]["slots"]["ENCODED_PATTERN"])
            name = "set_processing_pattern_name.json"
            body = desktop(name)["desktop"]
            self.assertEqual(styles[name]["generatedBackground"], {"width": body["width"], "height": body["height"]})
            self.assertEqual(body["inventoryCut"], 0)
            for widget in ("name", "confirm", "back"):
                control = styles[name]["widgets"][widget]
                self.assertLessEqual(control["top"] + control.get("height", 16), body["height"])
        else:
            entry = "terminals/exp_encoding_terminal.json"
            wireless = "expandedae/wireless_exp_encoding_terminal.json"
            base = "terminals/exp_encoding_terminal_base.json"
            self.assertEqual({processing, base}, include_paths(entry, styles[entry]))
            self.assertEqual(styles[base]["terminalStyle"]["bottom"]["srcRect"], [0, 71, 195, 180])
            self.assertIn("io_port.json", styles[io_port]["includes"])
            self.assertEqual(desktop(io_port)["desktop"], desktop("io_port.json")["desktop"])
        for name in (entry, wireless):
            self.assertEqual(desktop(name)["desktop"], desktop("terminals/pattern_encoding_terminal.json")["desktop"])
        for name in ((provider, io_port, giga) if legacy else (provider,)):
            body = desktop(name)["desktop"]
            self.assertEqual([body["width"], body["height"] + body["inventoryCut"]],
                             styles[name]["background"]["srcRect"][2:])
            slot = styles[name]["slots"]["MACHINE_OUTPUT" if name == io_port else "STORAGE"]
            self.assertLessEqual(slot["top"] + (52 if name == io_port else 16), body["height"])
        return {processing} if legacy else {processing, base}

    def check_extended(self, styles, desktop, mc):
        pattern = "ex_pattern_access_terminal.json"
        self.assertIn(pattern, styles["wireless_ex_pat.json"]["includes"])
        for name in (pattern, "wireless_ex_pat.json"):
            self.assertEqual(desktop(name)["text"]["dialog_title"], styles[pattern]["text"]["dialog_title"])
        cell = styles["void_cell.json"]
        overlay = desktop("void_cell.json")
        self.assertEqual(cell["background"]["srcRect"], [0, 0, 121, 60])
        self.assertEqual(overlay["desktop"]["width"], 131)
        self.assertEqual(overlay["desktop"]["height"], 60)
        self.assertEqual(overlay["text"]["dialog_title"]["text"], cell["text"]["dialog_title"]["text"])
        dimensions = {"vacuum_interface.json": (176, 166, 87), "set_work_area.json": (122, 75, 0)}
        if mc == "26.1.2":
            dimensions["pulverizer.json"] = (176, 85, 87)
            machine = styles["pulverizer.json"]
            self.assertEqual(machine["slots"]["MACHINE_OUTPUT"]["grid"], "BREAK_AFTER_2COLS")
            self.assertIn("progressBar", machine["widgets"])
            self.assertIn("progressBar", machine["images"])
        self.assertEqual(styles["vacuum_interface.json"]["slots"]["CONFIG"]["grid"], "BREAK_AFTER_9COLS")
        controls = styles["set_work_area.json"]["widgets"]
        self.assertIn("return", controls)
        for index in range(1, 7):
            for side in ("left", "right"):
                arrow = controls[f"{side}_{index}"]
                self.assertLessEqual(arrow["left"] + arrow["width"], 122 - 4)
                self.assertLessEqual(arrow["top"] + arrow["height"], 75 - 4)
        for name, (width, height, cut) in dimensions.items():
            overlay = desktop(name)
            body = overlay["desktop"]
            self.assertEqual((body["width"], body["height"], body["inventoryCut"]), (width, height, cut))
            native = styles[name]
            self.assertEqual(native["background"]["srcRect"][2], width)
            self.assertEqual(native["background"]["srcRect"][3] - cut,
                             78 if name == "pulverizer.json" else height)
            self.assertEqual("common/player_inventory.json" in native["includes"], bool(cut))
            self.assertEqual(overlay["text"]["dialog_title"]["text"], native["text"]["dialog_title"]["text"])
            self.assertFalse({"background", "widgets", "slots", "images"} & overlay.keys())

    def check_megacells(self, styles, desktop, loader):
        emc = "megacells/mega_emc_interface.json"
        normal = "megacells/mega_interface.json"
        native = styles[normal]
        self.assertEqual(native["slots"]["CONFIG"]["top"], 53)
        self.assertEqual(native["slots"]["STORAGE"]["top"], 107)
        overlay = desktop(normal)
        self.assertEqual(emc in styles, loader != "fabric")
        if emc in styles:
            if "slots" not in styles[emc]:
                self.assertIn(normal, include_paths(emc, styles[emc]))
            else:
                self.assertEqual(styles[emc]["slots"], native["slots"])
                self.assertEqual(styles[emc]["text"]["interface_stored_items"], native["text"]["interface_stored_items"])
            emc_overlay = desktop(emc)
            self.assertEqual(emc_overlay["desktop"], overlay["desktop"])
            self.assertEqual(emc_overlay.get("background"), overlay.get("background"))
            self.assertFalse({"text", "widgets", "slots"} & emc_overlay.keys())
        # Keep the localized Stored Items caption on the last safe row. The first
        # player inventory well starts at 154, beneath our four-pixel closing edge.
        self.assertNotIn("text", overlay)
        caption = native["text"]["interface_stored_items"]
        self.assertEqual(caption["text"], {"translate": "gui.ae2.StoredItems"})
        edge = overlay["desktop"]["height"] - 4
        self.assertLessEqual(caption["position"]["top"] + 9, edge)
        self.assertLessEqual(edge, 154)
        self.assertEqual(overlay["desktop"]["height"] + overlay["desktop"]["inventoryCut"],
                         native["background"]["srcRect"][3])
        self.assertNotIn("widgets", overlay)
        self.assertNotIn("slots", overlay)

    def check_expanded_terminal(self, refmap):
        """ExpandedAE wraps the terminal's original super call in both namespaces."""
        base = "appeng/client/gui/AEBaseScreen"
        terminal = "appeng/client/gui/me/common/MEStorageScreen"
        anchor = f"L{base};keyPressed(III)Z"
        mapping, = (mapping for owner, mapping in refmap["mappings"].items() if owner.endswith("/MixinMEStorageScreen"))
        for suffix, name in (("", "keyPressed"), ("-runtime", "m_7933_")):
            if suffix:
                self.assertEqual(mapping[anchor], f"L{base};{name}(III)Z")
                self.assertEqual(mapping["keyPressed"], f"L{terminal};{name}(III)Z")
            root = VERSIONS / "1.20.1/forge/src/main/resources" / ("ae2-native-patches" + suffix)
            factories = json.loads((root / "appeng/init/client/InitScreens.json").read_bytes())
            calls = {m["name"]: [n["name"] for n in m["instructions"] if n["type"] == 5] for m in factories["methods"]}
            self.assertEqual(calls["desktopStylePath"][-1], "encodingPath")
            for method in ("desktopDefaultContentSize", "createDesktopContent"):
                self.assertIn("desktopStylePath", calls[method])
                self.assertIn("loadIndependentStyleDoc", calls[method])
                self.assertNotIn("loadStyleDoc", calls[method])
            patch = json.loads((root / (terminal + ".json")).read_bytes())
            method, = (m for m in patch["changes"] if m["name"] == name and m["desc"] == "(III)Z")
            # Index 44 is INVOKESPECIAL AEBaseScreen.keyPressed on the sealed method.
            for edit in method["edits"]:
                self.assertFalse(edit["from"] <= 44 < edit["to"])
            base_patch = json.loads((root / (base + ".json")).read_bytes())
            bridge, = (m for m in base_patch["methods"] if m["name"] == name and m["desc"] == "(III)Z")
            self.assertEqual(bridge["access"], 1)
            self.assertEqual([(node["owner"], node["name"]) for node in bridge["instructions"]
                              if node["op"] == 183 and node["name"] != "<init>"],
                             [(base, "keyPressed"), ("net/minecraft/client/gui/screens/inventory/AbstractContainerScreen", name)])

    def test_legacy_access_point_has_a_separate_link_panel(self):
        path = "appeng/client/gui/implementations/WirelessAccessPointScreen.json"
        for loader in ("fabric", "forge"):
            for namespace in ("ae2-native-patches", "ae2-native-patches-runtime"):
                with self.subTest(loader=loader, namespace=namespace):
                    delta = VERSIONS / "1.20.1" / loader / "src/main/resources" / namespace / path
                    methods = {method["name"] for method in json.loads(delta.read_bytes())["methods"]}
                    self.assertIn("drawBG", methods)
                    self.assertTrue(methods.isdisjoint({"drawDesktopBottomEdge", "drawDesktopOverlayHints"}))

    def test_pack_addons(self):
        self.exercise("1.21.1", "neoforge", aearcane.PORT)
        for name, projects in (("atm10", (ADVANCED, EXTENDEDAE, EXPANDEDAE, MEGACELLS, WIRELESS, CRAFTING_TREE, CARDS,
                                          aeflux.FLUX, CHEMICAL)),
                               ("atm11", (ADVANCED, EXTENDEDAE, WIRELESS, OMNI, FLOW, CARDS, aearcane.PORT["project"]))):
            lock = pack.read_lock(name)
            files = {entry["project"]: entry for entry in lock["files"]}
            for project in projects:
                with self.subTest(pack=name, project=project):
                    self.exercise(lock["minecraft"], "neoforge", files[project])

    def test_legacy_addons(self):
        forge = {project: ("forge", project, file, path, size, digest)
                 for project, file, path, size, digest in ae2.FORGE_FILES}
        for loader, project, file, path, size, digest in LEGACY + [
                forge[key] for key in (CRAFTING_TREE, EXPANDEDAE, ADVANCED, WIRELESS, MEGACELLS, EXTENDEDAE, CARDS)]:
            with self.subTest(archive=path):
                self.exercise("1.20.1", loader, dict(project=project, file=file, path=path, size=size, sha512=digest))

    def test_portable_addons(self):
        for mc, files in aeflux.EXTRA.items():
            for project, file, path, size, digest in (*files, *(aekeys.FORGE if mc == "1.20.1" else ())):
                if project in (aeflux.FLUX, CHEMICAL):
                    with self.subTest(archive=path):
                        self.exercise(mc, "forge" if mc == "1.20.1" else "neoforge",
                                      dict(project=project, file=file, path=path, size=size, sha512=digest))
        for mc in ("1.20.1", "1.21.1", "26.2", "26.3"):
            projects = {OMNI, WIRELESS} if mc in ae2.PORTABLE_RUNTIME else {OMNI}
            if mc == "1.21.1":
                projects.add(FLOW)
            files = {project: (file, path, size, digest)
                     for project, file, path, size, digest in ae2.EXTRA_FILES[mc]}
            for project in projects:
                file, path, size, digest = files[project]
                with self.subTest(archive=path):
                    self.exercise(mc, "forge" if mc == "1.20.1" else "neoforge",
                                  dict(project=project, file=file, path=path, size=size, sha512=digest))

    def test_universal_terminal_coverage(self):
        for mc, loader in (("1.20.1", "fabric"), ("1.20.1", "forge"), ("1.21.1", "neoforge"),
                           ("26.1.2", "neoforge"), ("26.2", "neoforge"), ("26.3", "neoforge")):
            with self.subTest(minecraft=mc, loader=loader):
                fabric = loader == "fabric"
                actions = ae2.FABRIC_ACTIONS if fabric else ae2.wireless_actions(mc)
                checks = ae2.FABRIC_CHECKS if fabric else ae2.checks(mc)
                items = ae2.FABRIC_ITEMS if fabric else ae2.items(mc)
                self.assertIn(ae2.UNIVERSAL, items.values())
                if mc == "26.1.2":
                    self.assertIn("ae2-wut-extended-access", ae2.frames(mc))
                    self.assertIn("ae2-wut-extended-access-authority", checks)
                    self.assertIn("ae2-wut-extended-access-single-session", checks)
                for choice, item in (("encoding", ae2.ENCODING), ("access", ae2.ACCESS), ("crafting", ae2.CRAFTING)):
                    name = "ae2-wut-" + choice
                    menu = ae2.CRAFTING_MENU if choice == "crafting" else item
                    if mc == "1.20.1":
                        menu = menu.replace("ae2wtlib:", "ae2:")
                    self.assertEqual(actions[name], (ae2.UNIVERSAL, menu, ae2.WIRELESS[item]))
                    self.assertIn(name + "-authority", checks)
                    self.assertIn(name + "-single-session", checks)

    def test_portable_action_coverage(self):
        self.assertEqual(set(ae2.PORTABLE_RUNTIME), {"26.2", "26.3"})
        self.assertNotIn(ae2.OMNI, ae2.FABRIC_ITEMS.values())
        for mc in ("1.20.1", "1.21.1", "26.1.2", "26.2", "26.3"):
            with self.subTest(minecraft=mc):
                self.assertEqual(ae2.items(mc)["ae2-portable_omni_cell_1k"], ae2.OMNI)
                actions = ae2.wireless_actions(mc)
                for name in ("ae2-omni-withdraw", "ae2-omni-deposit", "ae2-wt-withdraw", "ae2-wt-deposit"):
                    self.assertIn(name, actions)
                    self.assertIn(name, ae2.frames(mc))
                    self.assertIn(name + "-authority", ae2.checks(mc))
                self.assertEqual(actions["ae2-omni-withdraw"], (
                    ae2.OMNI, "ae2:portable_universal_cell", "appeng.client.gui.me.common.MEStorageScreen"))
                if mc in ae2.PORTABLE_RUNTIME:
                    self.assertEqual(set(ae2.items(mc).values()), {
                        ae2.CRAFTING, ae2.ENCODING, ae2.ACCESS, ae2.UNIVERSAL, ae2.OMNI})
                    self.assertFalse(ae2.blocks(mc))
                    self.assertTrue({"ae2-wt-settings", "ae2-wt-trash", "ae2-wt-magnet", "ae2-wt-processing"}
                                    <= ae2.frames(mc))
                    self.assertFalse(ae2.frames(mc) & (ae2.REACTION | ae2.ARMOR_STYLE | set(ae2.TREE_ACTIONS)))
