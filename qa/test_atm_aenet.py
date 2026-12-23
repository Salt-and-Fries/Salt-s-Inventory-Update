"""Protect the server-backed access point and native diagnostic profile contracts."""
from pathlib import Path
import unittest
from unittest.mock import patch

from qa.atm import aenet, client, pack, reference


class AeNetworkFixtures(unittest.TestCase):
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
                self.assertEqual(set(files), {223794, 1173950, 559313} | ({957920, 961856} if analyser else set()))
                self.assertEqual(files[559313], booster)
                self.assertEqual(files.get(961856), analyser)
                self.assertNotIn("ae2wtlib", expected)
                self.assertEqual("ae2netanalyser" in expected, bool(analyser))
                self.assertEqual("ae2-profiler" in aenet.items(version), version in {"1.21.1", "26.1.2"})
                self.assertEqual("ae2-color" in aenet.actions(version), version in {"1.21.1", "26.1.2"})
                self.assertTrue(all(len(item["sha512"]) == 128 for item in receipt["files"]))

    def test_each_card_is_installed_and_returned_to_its_source(self):
        for item in ("infinity_card", "dimension_card"):
            for action in ("install", "remove"):
                name = f"ae2-radio-{item}-{action}"
                self.assertIn(name, aenet.actions("26.3"))
                self.assertIn(name + "-authority", aenet.checks("26.3"))
