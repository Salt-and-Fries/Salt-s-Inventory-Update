import hashlib
import io
import unittest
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

    def test_includes_pack_and_listed_releases(self):
        sources = inspect_ui.requests()
        rows = [row for row in sources.values() if row["pin"]["project"] == "accelerated-decay"]
        self.assertTrue(any("atm10" in row["targets"] and row["pin"]["sha512"] for row in rows))
        self.assertTrue(any("1.20.1:fabric" in row["targets"] for row in rows))
        self.assertTrue(any("modrinth" in row["pin"] for row in sources.values()))
