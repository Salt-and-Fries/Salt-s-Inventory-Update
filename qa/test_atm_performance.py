import io
import json
from pathlib import Path
import tempfile
import unittest

from qa.atm import performance


class PackFrameTest(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.root = Path(folder.name)
        for name in ("native", "desktop", "report"):
            (self.root / name).mkdir()

    def sample(self, client, **changes):
        settings = dict(width=1280, height=720, guiScale=2.0, heapLimitBytes=4096 << 20,
                        heapStartBytes=1024 << 20, heapEndBytes=1100 << 20, gcMs=102,
                        frameIntervalsNs=[100_000_000] * 94 + [200_000_000] * 6, elapsedNs=10_600_000_000)
        data = dict(world=settings, inventory=dict(settings, **changes))
        path = self.root / client / "pack-frames.json"
        path.write_text(json.dumps(data))
        return path

    def test_nearest_rank_and_heap_units(self):
        self.sample("native")
        self.sample("desktop")
        out = io.StringIO()
        performance.compare(self.root, out)
        report = json.loads((self.root / "report" / "performance.json").read_bytes())
        sample = report["desktop"]["inventory"]
        self.assertEqual((sample["medianMs"], sample["p95Ms"], sample["heapEndMiB"]), (100, 200, 1100))
        self.assertIn("|native|world|100|10.60|", out.getvalue())

    def test_paired_requires_two_identical_stages_and_both_samples(self):
        stage = dict(status="staged", sha="revision", version="8.8")
        out = io.StringIO()
        with self.assertRaises(FileNotFoundError):
            performance.compare(self.root, out, paired_staging=[stage, stage])
        self.sample("native")
        self.sample("desktop")
        for changes in (dict(status="failed"), dict(sha="other"), dict(version="8.9")):
            with self.assertRaises(ValueError):
                performance.compare(self.root, out, paired_staging=[stage, dict(stage, **changes)])
        performance.compare(self.root, out, paired_staging=[stage, stage])
        self.assertIn("Same runner", out.getvalue())

    def test_profile_requires_both_scenes_and_render_samples(self):
        path = self.sample("native")
        with self.assertRaisesRegex(ValueError, "Incomplete render profile"):
            performance.summary(path.parent, require_profile=True)
        data = json.loads(path.read_bytes())
        for sample in data.values():
            sample.update(frameIntervalsNs=sample["frameIntervalsNs"] * 2, elapsedNs=21_200_000_000,
                          profile=dict(renderCpuNs=400_000_000, renderAllocatedBytes=200 * 1024,
                                       samples={"render/jdk.ExecutionSample": {"samples": 35}}))
        path.write_text(json.dumps(data))
        result = performance.summary(path.parent, require_profile=True)
        self.assertEqual(result["world"]["renderCpuMsPerFrame"], 2)
        self.assertEqual(result["inventory"]["renderKiBPerFrame"], 1)
        data["inventory"]["profile"]["samples"] = {"server/jdk.ExecutionSample": {"samples": 5}}
        path.write_text(json.dumps(data))
        with self.assertRaisesRegex(ValueError, "Incomplete render profile for inventory"):
            performance.summary(path.parent, require_profile=True)

    def test_incomplete_or_invalid(self):
        for changes in (dict(width=960), dict(elapsedNs=1), dict(gcMs=-1), dict(heapEndBytes=5000 << 20),
                        dict(frameIntervalsNs=[0, 10_600_000_000]), dict(frameIntervalsNs=[100], elapsedNs=100)):
            with self.subTest(changes=changes), self.assertRaises(ValueError):
                self.sample("native", **changes)
                performance.summary(self.root / "native")

    def test_cannot_pair_missing_or_different_settings(self):
        self.sample("desktop")
        with self.assertRaises(FileNotFoundError):
            performance.compare(self.root, io.StringIO())
        path = self.sample("native")
        data = json.loads(path.read_bytes())
        for scene in data.values():
            scene["guiScale"] = 3
        path.write_text(json.dumps(data))
        with self.assertRaises(ValueError):
            performance.compare(self.root, io.StringIO())
