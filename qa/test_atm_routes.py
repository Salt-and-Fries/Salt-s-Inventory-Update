import io
import json
from pathlib import Path
import tempfile
import unittest

from qa.atm import routes


class PackRoutesTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        for folder in ("native", "desktop", "report"):
            (self.root / folder).mkdir()
        self.native = dict.fromkeys(routes.VANILLA, routes.SCREENS)
        self.native["minecraft:lectern"] = routes.SCREENS
        menus, factories = routes.ORIGINAL["atm11"]
        self.auto = [f"test:mod_{n}" for n in range(factories - len(self.native))]
        self.native.update(dict.fromkeys(self.auto, "example.Menu"))
        self.native.update(dict.fromkeys((f"test:custom_{n}" for n in range(menus - factories)), ""))
        self.desktop = self.native | dict.fromkeys(routes.VANILLA, routes.DESKTOP)
        self.desktop["salts_inventory_compat:curios_accessories"] = ""
        self.api = ["test:mod_0", "test:custom_1", "salts_inventory_compat:curios_accessories"]
        self.advertised = self.api + self.auto[1:]

    def compare(self):
        for folder, menus in (("native", self.native), ("desktop", self.desktop)):
            (self.root / folder / "pack-menus.json").write_text(json.dumps(menus))
        capabilities = dict(api=self.api, advertised=self.advertised)
        (self.root / "desktop" / "pack-capabilities.json").write_text(json.dumps(capabilities))
        routes.compare("atm11", self.root, io.StringIO())
        return json.loads((self.root / "report" / "menu-routes.json").read_bytes())

    def test_native_api_and_automatic_are_distinct(self):
        report = self.compare()
        self.assertEqual(report["test:mod_0"]["candidate"], "API")
        self.assertEqual(report["test:mod_1"]["candidate"], "automatic")
        self.assertEqual(report["test:custom_0"]["candidate"], "no factory")
        self.assertEqual(report["test:custom_1"]["candidate"], "API")
        self.assertEqual(report["minecraft:lectern"]["candidate"], "native")
        self.assertEqual(report["minecraft:furnace"]["candidate"], "vanilla desktop")

    def test_replaced_mod_factory(self):
        self.desktop["test:mod_1"] = routes.DESKTOP
        with self.assertRaisesRegex(ValueError, "test:mod_1"):
            self.compare()

    def test_truncated_advertisement(self):
        omitted = self.advertised.pop()
        with self.assertRaisesRegex(ValueError, omitted):
            self.compare()

    def test_lost_api_only_entry(self):
        self.advertised.remove("test:custom_1")
        with self.assertRaisesRegex(ValueError, "test:custom_1"):
            self.compare()

    def test_missing_menu_even_without_factory(self):
        del self.desktop["test:custom_0"]
        with self.assertRaisesRegex(ValueError, "test:custom_0"):
            self.compare()

    def test_duplicate(self):
        self.advertised.append(self.api[0])
        with self.assertRaisesRegex(ValueError, "Duplicate menu"):
            self.compare()
