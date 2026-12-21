"""Exercise planning estimates with disposable manifests, without launching Minecraft."""
import json
from pathlib import Path
import tempfile
import unittest

if __package__:
    from .timing import _history, fallback_seconds, read_timings
else:
    from timing import _history, fallback_seconds, read_timings


def attempt(seconds, **extra):
    return dict(started_at="2026-01-01T00:00:00+00:00",
                finished_at=f"2026-01-01T00:00:{seconds:02d}+00:00", exit_code=0) | extra


def profile(seconds, browser="", phase="mods", scope="mod-compat", status="PASS"):
    return dict(minecraft="26.3", loader="neoforge", phase=phase, scope=scope, browser=browser,
                status=status, startedAt="2026-01-01T00:00:00.0000000Z",
                finishedAt=f"2026-01-01T00:00:{seconds:02d}.0000000Z")


class TimingTests(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name)

    def manifest(self, path, **data):
        out = self.root / "build" / path / "results.json"
        out.parent.mkdir(parents=True)
        out.write_text(json.dumps(data), encoding="utf-8-sig")

    def test_only_valid_successes_estimate_time_but_replays_count_all_finished_attempts(self):
        key = "1.21.1:fabric:complete-core"
        self.manifest("full-validation-local/a/core", cases=[
            dict(key=key, status="PASS", attempts=[
                attempt(2, exit_code=1), attempt(3, provenance_error="no evidence"),
                attempt(4, input_changed_during_profile=True), attempt(14), attempt(10)]),
            dict(key="failed", status="FAIL", attempts=[attempt(9)]),
            dict(key="running", status="RUNNING", attempts=[{"started_at": "2026-01-01"}]),
        ])
        times, costs = _history(self.root)
        self.assertEqual(times, {key: 12})
        run = next(iter(costs.values()))
        self.assertEqual(run["total"], 42)
        self.assertEqual(run["replays"], 31)
        self.assertEqual(run["untimed"], 1)

    def test_controller_groups_require_every_browser_and_ignore_resumed_wrapper(self):
        self.manifest("full-validation-local/a/controller", cases=[
            dict(key="all:controller", status="PASS", attempts=[attempt(4)])])
        self.manifest("controlify-release-local/a-all", profiles=[
            profile(10, "jei"), profile(1, "rei", status="PREVIOUS_PASS"),
            profile(3, "rei", status="FAIL"), profile(15, phase="focused", scope="wheel-polish"),
        ])
        self.assertEqual(read_timings(self.root), {})
        self.manifest("controlify-release-local/b-all", profiles=[
            profile(20, "jei"), profile(40, "rei"), profile(31, phase="standalone", scope="all"),
            profile(32, phase="baseline", scope="all"),
            profile(27, phase="handoff", scope="handoff"),
        ])
        self.assertEqual(read_timings(self.root), {
            "26.3:neoforge:controller-mods": 55,
            "26.3:neoforge:controller-standalone": 31,
            "26.3:neoforge:controller-baseline": 32,
            "26.3:neoforge:controller-handoff": 27,
        })

    def test_bad_intervals_are_never_free_passes(self):
        self.manifest("full-validation-local/a/core", cases=[
            dict(key="failed", status="PASS", attempts=[
                attempt(0), attempt(1, finished_at="invalid"), attempt(1, started_at=None),
                attempt(1, started_at="2026-01-01T00:00:02Z")])])
        self.assertEqual(read_timings(self.root), {})

    def test_no_history_distinguishes_estimates_from_unknowns(self):
        self.assertEqual(read_timings(self.root), {})
        self.assertGreater(fallback_seconds("26.3:neoforge:server-sophisticated"), 0)
        self.assertGreater(fallback_seconds("26.3:fabric:controller-focused"),
                           fallback_seconds("26.2:fabric:controller-focused"))
        self.assertIsNone(fallback_seconds("26.2:fabric:controller-mods"))
        self.assertIsNone(fallback_seconds("26.2:fabric:controller-handoff"))
        self.assertGreater(fallback_seconds("26.3:fabric:controller-handoff"), 0)
        self.assertGreater(fallback_seconds("26.3:fabric:desktop-lifecycle"), 0)
        self.assertGreaterEqual(fallback_seconds("26.3:fabric:desktop-load"), 210)
        self.assertIsNone(fallback_seconds("26.3:neoforge:unrecognized"))

    def test_narrow_cases_budget_their_documented_parents(self):
        for child, parent in (("core", "complete-core"), ("ae2-drive", "ae2-atlas"),
                              ("spatial-transitions", "complete-spatial"),
                              ("hud-movement", "raised-with-mouse-tweaks")):
            with self.subTest(child=child):
                budget = fallback_seconds(f"26.3:fabric:{child}")
                self.assertGreater(budget, 0)
                self.assertEqual(budget, fallback_seconds(f"26.3:fabric:{parent}"))


if __name__ == "__main__":
    unittest.main()
