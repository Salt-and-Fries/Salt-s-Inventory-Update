"""Estimate serial gameplay time. Timing observations never qualify a test pass."""
from collections import Counter, defaultdict
from datetime import datetime
import json
from pathlib import Path
import runpy
from statistics import median
import sys


# Rounded per-scenario medians from fullval-20261023, readiness-final-20261106
# and ovh7 on the development machine. Used only when the exact key is missing.
_SECONDS = {
    "complete-core": 237, "extension-empty": 82, "browser-jei": 84, "browser-rei": 84,
    "browser-emi": 92, "toms": 109, "sophisticated": 102, "ae2": 94,
    "toms-pickup-both-terminals": 81, "mouse-tweaks": 132, "raised-with-mouse-tweaks": 98,
    "complete-spatial": 210, "ae2-atlas": 693, "ae2-cpu-lifecycle": 121,
    "config-entrypoint": 57, "ancient-jei": 73, "ancient-rei": 83, "trinkets": 108,
    "curios": 91, "server-core": 51, "server-extension-empty": 55, "server-ae2": 64,
    "server-toms": 49, "server-sophisticated": 57, "server-trinkets": 65,
    "server-curios": 54, "startup": 671,
    # GitHub-hosted source launches, including Gradle setup inside the launcher.
    "desktop-lifecycle": 387, "desktop-load": 566,
}
_CONTROLLER_SECONDS = {
    "feature-parity": 115, "all": 385, "playtest-adapters": 118, "public-api": 118,
    "wheel-polish": 132, "playtest-fixes": 154, "status-tray": 105, "crafting-qol": 149,
    "wheel-stability": 113, "mod-compat-jei": 126, "mod-compat-rei": 126,
    "handoff": 86,  # Hosted 26.3 Fabric, excluding assembly.
}

# A narrower launch has no entry in the full campaign. Budget its parent
# scenario without claiming the subtest itself was timed or promising a cap.
PARENT_SCENARIOS = {
    "inventory-sort": "complete-core", "window-walls": "complete-core",
    "window-controls": "complete-core", "keybinds": "complete-core",
    "core": "complete-core", "ae2-drive": "ae2-atlas",
    "spatial-controls": "complete-spatial", "spatial-transitions": "complete-spatial",
    "spatial-scale": "complete-spatial", "hud-visibility": "raised-with-mouse-tweaks",
    "hud-movement": "raised-with-mouse-tweaks", "mouse-tweaks-absent": "mouse-tweaks",
}


def _scopes(version, phase):
    """One -SelectedTargets pair and one -Phase in Run-ControlifyReleaseQa.ps1."""
    legacy = version in ("1.20.1", "1.21.1", "1.21.11")
    if not legacy and version not in ("26.1.2", "26.2", "26.3"):
        return ()
    if phase in ("standalone", "baseline"):
        return ("feature-parity" if legacy else "all",)
    if phase == "focused":
        if legacy:
            return ("playtest-adapters",)
        extra = ("playtest-fixes", "status-tray", "crafting-qol", "wheel-stability")
        return ("public-api", "wheel-polish") + (extra if version == "26.3" else ())
    if phase == "handoff" and version == "26.3":
        return ("handoff",)
    if phase == "mods" and version == "26.3":
        return ("mod-compat-jei", "mod-compat-rei")
    return ()


def fallback_seconds(key: str) -> int | None:
    """Approximate time. PARENT_SCENARIOS identifies broader parent estimates."""
    name = key.split(":")[-1]
    if name.startswith("controller-"):
        scopes = _scopes(key.split(":")[0], name.removeprefix("controller-"))
        return sum(_CONTROLLER_SECONDS[s] for s in scopes) if scopes else None
    return _SECONDS.get(PARENT_SCENARIOS.get(name, name))


def _seconds(attempt, start="started_at", end="finished_at"):
    try:
        begin, finish = (datetime.fromisoformat(attempt[k].replace("Z", "+00:00")) for k in (start, end))
        elapsed = (finish - begin).total_seconds()
    except (KeyError, AttributeError, TypeError, ValueError):
        return None
    return elapsed if elapsed > 0 else None


def _manifests(build, pattern, field):
    for path in sorted(build.glob(pattern)):
        try:
            rows = json.loads(path.read_text(encoding="utf-8-sig"))[field]
        except (OSError, ValueError, KeyError, TypeError) as error:
            print(f"Skipping unreadable timing history {path} ({error})", file=sys.stderr)
            continue
        if isinstance(rows, list):
            yield path, rows


def _history(root):
    build = root / "build"
    samples = defaultdict(list)
    costs = defaultdict(Counter)
    for path, cases in _manifests(build, "full-validation-*/*/*/results.json", "cases"):
        for case in cases:
            if not isinstance(case, dict) or not isinstance(case.get("attempts"), list) or not case.get("key"):
                continue
            totals = costs[path.parents[1].relative_to(build)]
            attempts = case["attempts"]
            for index, entry in enumerate(attempts):
                elapsed = _seconds(entry)
                if elapsed is None:
                    totals["untimed"] += 1
                    continue
                totals["total"] += elapsed
                totals["attempts"] += 1
                if index:
                    totals["replays"] += elapsed
                if (entry.get("exit_code") != 0 or entry.get("input_changed_during_profile")
                        or entry.get("provenance_error")
                        or (index == len(attempts) - 1 and case.get("status") != "PASS")):
                    continue
                # The outer controller command may reuse most of its profiles.
                if case["key"] != "all:controller":
                    samples[case["key"]].append(elapsed)
    for _, cases in _manifests(build, "focused-qa/*/results.json", "cases"):
        for case in cases:
            if not isinstance(case, dict) or case.get("status") != "PASS":
                continue
            elapsed = case.get("seconds")
            if isinstance(elapsed, (int, float)) and elapsed > 0 and isinstance(case.get("key"), str):
                samples[case["key"]].append(elapsed)
    times = {key: median(values) for key, values in samples.items()}

    # Sum per-profile medians only when every required browser/scope is timed.
    # PREVIOUS_PASS validates retained results and has no new launch duration.
    controller = defaultdict(lambda: defaultdict(list))
    for _, profiles in _manifests(build, "controlify-release-*/*/results.json", "profiles"):
        for profile in profiles:
            if not isinstance(profile, dict) or profile.get("status") != "PASS" or not all(
                isinstance(profile.get(k), str) for k in ("minecraft", "loader", "phase", "scope")
            ):
                continue
            elapsed = _seconds(profile, "startedAt", "finishedAt")
            if elapsed is None:
                continue
            group = (profile["minecraft"], profile["loader"], profile["phase"])
            scope = profile["scope"]
            if profile.get("browser"):
                scope += "-" + profile["browser"]
            controller[group][scope].append(elapsed)
    for (version, loader, phase), durations in controller.items():
        required = _scopes(version, phase)
        if required and set(required) == durations.keys():
            times[f"{version}:{loader}:controller-{phase}"] = sum(median(v) for v in durations.values())
    return times, costs


def read_timings(root: Path) -> dict[str, float]:
    """Return measured seconds by case or complete controller target/phase."""
    return _history(root)[0]


def main():
    root = Path(__file__).resolve().parents[1]
    sys.path.insert(0, str(root / "tools"))
    matrix = runpy.run_path(str(root / "tools/run-full-validation.py"))
    targets = json.loads((root / "controlify/targets.json").read_text(encoding="utf-8"))["targets"]
    times, costs = _history(root)
    print("Serial estimates in minutes. Measured counts are keys with exact timing history.")
    print(f"{'Phase':20} {'Rows':>6} {'Keys':>6} {'Measured':>10} {'Fallback':>10} {'Unknown':>9} {'Minutes':>9}")
    total, missing = 0, 0
    for phase in matrix["PHASES"]:
        rows = matrix["plan"](phase, "estimate")
        keys = [row["key"] for row in rows]
        if phase == "controller":
            keys = [f"{t['minecraft']}:{t['loader']}:controller-{p}" for t in targets
                    for p in ("standalone", "baseline", "focused", "mods", "handoff") if _scopes(t["minecraft"], p)]
        values = [times.get(k, fallback_seconds(k)) for k in keys]
        measured = sum(k in times for k in keys)
        minutes = sum(x for x in values if x is not None) / 60
        unknown = values.count(None)
        print(f"{phase:20} {len(rows):6} {len(keys):6} {measured:10} {len(keys)-measured-unknown:10} "
              f"{unknown:9} {minutes:9.1f}")
        total += minutes
        missing += unknown
    print(f"Estimated {total:.1f} minutes ({total/60:.2f} h) excluding {missing} unknown keys, builds, "
          "orchestration, retries and separate release campaigns.")
    print("Controller keys group individual launches by target and phase.")
    print("Historical completed attempts include failures. Replay time is the subset spent after "
          "the first attempt for each case, including changed inputs and resumed wrappers.")
    for name, stats in costs.items():
        print(f"{name}  {stats['attempts']} timed  {stats['untimed']} untimed  "
              f"{stats['total']/3600:.2f} h total  {stats['replays']/3600:.2f} h replay")


if __name__ == "__main__":
    main()
