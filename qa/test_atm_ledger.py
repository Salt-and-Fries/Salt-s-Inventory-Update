"""Keep the initial ATM audit and subsequent target decisions traceable."""
import csv
import json
from pathlib import Path
import re
import unittest

from qa.atm import client, reference


ROOT = Path(__file__).resolve().parents[1]
LEDGER = ROOT / "compatibility" / "atm"


def rows(name):
    with (LEDGER / f"{name}.csv").open(encoding="utf8", newline="") as stream:
        return list(csv.DictReader(stream))


def key(row):
    return row["project"], row["minecraft"], row["loader"]


class AtmLedgerTest(unittest.TestCase):
    def test_every_hosted_profile_reaches_its_gradle_fixture(self):
        workflow = (ROOT / ".github/workflows/remote.yml").read_text(encoding="utf8")
        routes = re.findall(r"contains\(fromJSON\('([^']+)'\), inputs.profile\)", workflow)
        self.assertEqual(len(routes), 2, "shared runner exclusion and capture job selection")
        expected = set(client.PROFILES) | {f"reference-{p}" for p in reference.PROFILES}
        for route in routes:
            self.assertCountEqual(json.loads(route), expected)
        for profiles, script, variable in (
            (client.PROFILES, "chest-close-qa.init.gradle", "fullScenario"),
            (reference.PROFILES, "atm-reference/qa.init.gradle", "scenario"),
        ):
            config = (ROOT / "functional-tests" / script).read_text(encoding="utf8")
            prefix = "def stagedClient = fullGameplay && " if variable == "fullScenario" else "!("
            scenarios = re.search(rf"{re.escape(prefix)}{variable} in \[([^\]]+)\]", config)
            self.assertIsNotNone(scenarios, script)
            self.assertEqual(set(re.findall(r"'([^']+)'", scenarios[1])),
                             {p.split("-")[0] for p in profiles}, script)
            fabric = re.search(
                rf"loader == 'fabric' && \({variable} \+ '-' \+ mc \+ '-fabric'\) in \[([^\]]+)\]", config)
            self.assertIsNotNone(fabric, script)
            self.assertCountEqual(re.findall(r"'([^']+)'", fabric[1]),
                                  [p for p in profiles if p.endswith("-fabric")], script)

    def test_legacy_mixin_configs_declare_refmaps(self):
        # Legacy Forge is configured even for a packaged client on another
        # target. Catch missing refmaps before scheduling gameplay profiles.
        legacy = ROOT / "compatibility" / "versions" / "1.20.1"
        for source in ("common", "forge"):
            resources = legacy / source / "src" / "main" / "resources"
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
        coverage = json.loads((ROOT / "compatibility/coverage-targets.json").read_text(encoding="utf8"))
        self.assertEqual({key(r)[1:] for r in targets},
                         {(r["minecraft"], r["loader"]) for r in coverage["targets"]})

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

    def test_progress_identifies_a_real_target_and_evidence(self):
        targets = set(map(key, rows("targets") + rows("ports")))
        progress = rows("progress")
        self.assertEqual(len(set(map(key, progress))), len(progress))
        for row in progress:
            with self.subTest(target=key(row)):
                self.assertIn(key(row), targets)
                self.assertIn(row["status"], {"implemented", "verified", "unavailable"})
                self.assertTrue(row["notes"].strip())
                if row["status"] != "unavailable":
                    source = (ROOT / row["source"]).resolve()
                    self.assertTrue(source.is_relative_to(ROOT) and source.is_file(), source)
                if row["status"] != "implemented":
                    self.assertTrue(row["evidence"].strip())
