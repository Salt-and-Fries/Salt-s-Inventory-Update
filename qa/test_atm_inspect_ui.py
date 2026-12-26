import csv
import gzip
import hashlib
import io
import json
import unittest
from unittest.mock import patch
from zipfile import ZipFile

from qa.atm import inspect_ui


class ArchiveInspectionTest(unittest.TestCase):
    def test_reference_names_and_nested_boundaries(self):
        stream = io.BytesIO()
        with ZipFile(stream, "w") as archive:
            archive.writestr("example/Server.class", b"net/minecraft/world/inventory/Slot")
            archive.writestr("example/Client.class", b"net/minecraft/class_437;KeyMapping")
            archive.writestr("example/Unrelated.class", b"net/minecraft/class_4379;")
            archive.writestr("assets/demo/textures/gui/panel.png", b"")
            archive.writestr("assets/demo/lang/en_us.json", b'{"tooltip.demo.name":"Hello"}')
            archive.writestr("META-INF/jars/other.jar", b"not loaded")
        result = inspect_ui.inspect(stream.getvalue())
        self.assertEqual(result["classes"], 3)
        self.assertEqual(result["nested"], ["META-INF/jars/other.jar"])
        self.assertEqual(set(result["hits"]), {"menu", "screen", "input", "art", "text"})
        self.assertEqual(list(result["hits"]["screen"]), ["example/Client.class"])
        self.assertEqual(result["sha512"], hashlib.sha512(stream.getvalue()).hexdigest())

    def test_data_pack_has_no_code(self):
        stream = io.BytesIO()
        with ZipFile(stream, "w") as archive:
            archive.writestr("data/ui/worldgen/structure/screen.json", b"{}")
        result = inspect_ui.inspect(stream.getvalue())
        self.assertFalse(result["hits"])
        self.assertEqual(result["classes"], 0)

    def test_visible_data_in_old_and_new_overlay_paths(self):
        stream = io.BytesIO()
        with ZipFile(stream, "w") as archive:
            archive.writestr("data/mod/advancements/root.json", b'{"display": {"title":"Visit"}}')
            archive.writestr("data/mod/advancements/hidden.json", b'{"criteria":{}}')
            archive.writestr("new/data/mod/advancement/start.json", b'{"display" : {}}')
            archive.writestr("old/data/mod/functions/send.mcfunction", b"execute as @a run tellraw @s []")
            archive.writestr("data/mod/function/ignored.mcfunction", b"# title @s\nfunction mod:task")
            archive.writestr("data/mod/function/banner.mcfunction", b"$minecraft:title @a actionbar {}")
            archive.writestr("overlay/assets/mod/textures/gui/pane.png", b"")
            archive.writestr("data/mod/recipe/filter.json", b"{}")
            archive.writestr("data/mod/dialog/tutorial.json", b"{}")
            archive.writestr("blueprints/mod/house.blueprint", b"")
            archive.writestr("data/mod/loot_tables/book.json", b'{"item":"minecraft:written_book"}')
            archive.writestr("old/data/mod/structures/tower.nbt", gzip.compress(
                b"\x00minecraft:barrel\x00minecraft:furnace\x00minecraft:chest_minecart"))
            archive.writestr("data/mod/structure/house.nbt", b"\x00minecraft:lectern\x00")
        hits = inspect_ui.inspect(stream.getvalue())["hits"]
        self.assertEqual(len(hits["advancement"]), 2)
        self.assertCountEqual(hits["command"].values(), ["tellraw", "title"])
        self.assertCountEqual(hits["template"].values(), ["barrel,furnace", "lectern"])
        self.assertEqual(len(hits["pages"]), 2)
        self.assertEqual(set(hits), {"command", "template", "art", "advancement", "pages", "blueprint", "recipes"})

    def test_damaged_structure_is_reported_without_losing_later_evidence(self):
        stream = io.BytesIO()
        with ZipFile(stream, "w") as archive:
            archive.writestr("data/mod/structure/unreadable.nbt", gzip.compress(b"truncated")[:-8])
            archive.writestr("data/mod/structure/tower.nbt", gzip.compress(b"minecraft:barrel"))
        result = inspect_ui.inspect(stream.getvalue())
        self.assertEqual(list(result["damaged"]), ["data/mod/structure/unreadable.nbt"])
        self.assertEqual(result["hits"]["template"], {"data/mod/structure/tower.nbt": "barrel"})

    def test_durable_report_maps_release_and_pack_pins(self):
        sources = inspect_ui.requests()
        with inspect_ui.CATALOG.with_name("inspection.csv").open(encoding="utf8", newline="") as handle:
            records = list(csv.DictReader(handle))
        self.assertCountEqual([row["upstream"] for row in records], list(sources))
        for row in records:
            source = sources[row["upstream"]]
            self.assertEqual(row["project"], source["pin"]["project"])
            self.assertCountEqual(row["targets"].split(), source["targets"])
            self.assertRegex(row["sha512"], r"^[a-f0-9]{128}$")
            if "sha512" in source["pin"]:
                self.assertEqual(row["sha512"], source["pin"]["sha512"])
            self.assertGreaterEqual(int(row["damaged_templates"]), 0)

    def test_passive_review_includes_nested_references_and_preserves_damage(self):
        child = io.BytesIO()
        with ZipFile(child, "w") as jar:
            jar.writestr("nested/ScreenOwner.class", b"Lnet/minecraft/client/gui/screens/Screen;")
            jar.writestr("data/mod/structure/bad.nbt", gzip.compress(b"broken")[:-4])
        parent = io.BytesIO()
        with ZipFile(parent, "w") as jar:
            jar.writestr("example/Bootstrap.class", b"Lnet/minecraftforge/fml/ModContainer;")
            jar.writestr("META-INF/jars/addon.jar", child.getvalue())
        result = inspect_ui.inspect(parent.getvalue(), owners=True)
        self.assertEqual(result["references"]["example/Bootstrap.class"], ["Lnet/minecraftforge/fml/ModContainer"])
        addon = result["bundled"]["META-INF/jars/addon.jar"]
        self.assertIn("net/minecraft/client/gui/screens/Screen", addon["references"]["nested/ScreenOwner.class"])
        self.assertEqual(inspect_ui.unreadable(result), 1)
        with self.assertRaisesRegex(ValueError, "inspection budget"):
            inspect_ui.inspect(parent.getvalue(), owners=True, budget=[len(child.getvalue()) + 38])

    def test_passive_projects_cover_the_baseline(self):
        sources = inspect_ui.passive_sources(inspect_ui.requests())
        with inspect_ui.CATALOG.open(encoding="utf8") as handle:
            for row in csv.DictReader(handle):
                if row["audit"] == "None":
                    source = sources[row["upstream"]]
                    self.assertEqual(len(source["expected_hash"]), 128)
                    self.assertIn(row["minecraft"] + ":" + row["loader"], source["targets"])

    def test_scoped_sources_include_carriers_and_separate_ports(self):
        catalogs = {k: inspect_ui.requests(k) for k in ("Native", "Shared", "Inspect")}
        with inspect_ui.CATALOG.open(encoding="utf8") as handle:
            for row in csv.DictReader(handle):
                if row["audit"] in catalogs:
                    key = row["upstream"]
                    entry = catalogs[row["audit"]][key]
                    self.assertIn(row["minecraft"] + ":" + row["loader"], entry["targets"])
                    self.assertTrue(entry["owners"])
                    if "curseforge.com/" in key:
                        self.assertEqual(entry["pin"]["project"], key.split("/")[-3])
                        self.assertGreater(int(entry["pin"]["bytes"]), 0)
                        self.assertLessEqual(int(entry["pin"]["bytes"]), inspect_ui.MAX_DOWNLOAD)
        self.assertTrue(any("atm11" in item["targets"] for item in catalogs["Native"].values()))

    def test_carrier_metadata_and_digests_match_each_scope(self):
        with inspect_ui.CATALOG.with_name("route-files.csv").open(encoding="utf8") as handle:
            records = list(csv.DictReader(handle))
        for scope in ("Native", "Shared", "Inspect"):
            sources = inspect_ui.requests(scope)
            selected = [row for row in records if row["scope"] == scope]
            self.assertCountEqual([row["upstream"] for row in selected], list(sources))
            for row in selected:
                source = sources[row["upstream"]]
                self.assertEqual(source["pin"]["project"], row["project"])
                self.assertCountEqual(source["targets"], row["targets"].split())
                self.assertRegex(source["expected_hash"], r"^[a-f0-9]{128}$")
                if "sha512" in source["pin"]:
                    self.assertEqual(source["pin"]["sha512"], row["sha512"])

    def test_nested_candidate_owners_have_a_reproducible_summary(self):
        node = dict(classes=1, bundled={}, hits={"menu": {"Widget.class": "MenuType"}},
                    references={"x/Widget.class": ["net/minecraft/world/inventory/MenuType"]})
        root = dict(classes=2, bundled={"shared.jar": node}, hits={"menu": {"Slots.class": "Container"}},
                    references={"y/Slots.class": ["net/minecraft/class_1703"],
                                "Equipment.class": ["net/minecraft/world/entity/EquipmentSlot"]},
                    sha512="a" * 128, project="host", targets=["atm10"])
        record = inspect_ui.route_record("Shared", "example", root)
        self.assertEqual(record["signals"], "menu=2")
        self.assertEqual(record["containers"], "Slots Widget")
        self.assertEqual((record["classes"], record["bundled"]), (3, 1))

    def test_stream_carries_errors_and_nested_damage_across_batches(self):
        sources = {f"file-{n}": {"project": str(n), "targets": ["atm10"]} for n in range(33)}
        sources["file-15"]["error"] = "offline"
        sources["file-32"]["bundled"] = {"child": {"damaged": {"template": "truncated"}}}
        output = io.StringIO()
        with patch.object(inspect_ui, "audit", side_effect=lambda item: item):
            missing, damaged = inspect_ui.write_evidence(sources, output, "abc")
        self.assertEqual(json.loads(output.getvalue()), {"sha": "abc", "releases": sources})
        self.assertEqual(missing, ["file-15"])
        self.assertEqual(damaged, [("32", ["atm10"], 1)])

    def test_includes_pack_and_listed_releases(self):
        sources = inspect_ui.requests()
        rows = [row for row in sources.values() if row["pin"]["project"] == "accelerated-decay"]
        self.assertTrue(any("atm10" in row["targets"] and row["pin"]["sha512"] for row in rows))
        self.assertTrue(any("1.20.1:fabric" in row["targets"] for row in rows))
        self.assertTrue(any("modrinth" in row["pin"] for row in sources.values()))
