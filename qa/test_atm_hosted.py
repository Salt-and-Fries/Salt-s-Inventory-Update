"""Lock the menu, book provider and optional recipe dependencies to their publisher releases."""
from pathlib import Path
import unittest
from unittest.mock import patch

from qa.atm import aenet, client, hosted, pack, reference


class HostedWorkstations(unittest.TestCase):
    def test_hosted_uses_matching_publishers_and_machine_families(self):
        with patch.object(pack, "download"):
            for mc in hosted.PROFILES:
                with self.subTest(mc=mc):
                    _, mods, receipt = hosted.stage(mc, Path("fixtures"))
                    pins = {entry["project"]: entry["file"] for entry in receipt["files"]}
                    self.assertEqual(len(pins), len(receipt["files"]))
                    plan = reference.capture_plan("hosted", mc, client.loader_for(mc))
                    blocks = plan["blocks"]
                    self.assertEqual("host-cold" in blocks, mc != "1.20.1")
                    self.assertEqual("host-infuser" in blocks, mc in ("1.21.1", "26.1.2"))
                    self.assertEqual("undergarden" in mods, mc in ("1.20.1", "1.21.1", "26.1.2"))
                    self.assertEqual("host-cheese" in blocks, mc == "1.21.1")
                    self.assertEqual("herbsandharvest" in mods, "farmersdelight" in mods)
                    self.assertEqual(pins.get(398521), 8765184 if mc == "1.21.1" else None)
                    self.assertEqual("botanypots" in mods, mc in ("1.20.1", "1.21.1"))
                    self.assertEqual(pins.get(353928), {"1.20.1": 7612402, "1.21.1": 8243851}.get(mc))
                    self.assertEqual(pins.get(411357), {"1.20.1": 7612410, "1.21.1": 8188485}.get(mc))
                    self.assertEqual("host-oak" in blocks, "botanytrees" in mods)
                    if "host-oak" in blocks:
                        self.assertEqual(blocks["host-oak"], "botanypots:green_terracotta_hopper_botany_pot")
                        self.assertEqual(hosted.product_frames("host-oak"), ("host-oak-product",))

    def test_each_guide_release_is_exercised_with_one_provider(self):
        releases = {"1.20.1": 8204776, "1.21.1": 9366366, "1.21.11": 7366493,
                    "26.1.2": 9366331, "26.2": 9094891, "26.3": 9397723}
        found = {}
        for scenario, module in (("hosted", hosted), ("aenet", aenet)):
            for profile in client.PROFILES:
                if not profile.startswith(scenario + "-") or profile.endswith("-fabric"):
                    continue
                mc = profile.split("-")[1]
                with self.subTest(profile=profile), patch.object(pack, "download"):
                    self.assertIn(profile, reference.PROFILES)
                    _, expected, receipt = module.stage(mc, Path("fixtures"))
                    if hosted.guide_book(scenario, mc, expected):
                        self.assertIn("guideme", expected)
                        self.assertIn("auroral" if scenario == "hosted" else "ae2", expected)
                        self.assertNotIn(mc, found)
                        found[mc], = (pin["file"] for pin in receipt["files"] if pin["project"] == 1173950)
        self.assertEqual(found, releases)
        self.assertFalse(hosted.guide_book("aenet", "1.20.1", {"fabricloader": "0.20.1", "ae2": "15"}))
        self.assertFalse(hosted.guide_book("hosted", "1.21.1", {"botanypots": "21.1.44"}))
