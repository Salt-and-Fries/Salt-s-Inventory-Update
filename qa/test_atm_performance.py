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
