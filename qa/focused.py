"""Plan by default. Execute explicitly selected development checks without starting a release campaign."""
import argparse
import csv
from datetime import datetime, timezone
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import time
import uuid

from selection import ROOT, catalog, changed_paths, select
from timing import PARENT_SCENARIOS, fallback_seconds, read_timings

sys.path.insert(0, str(ROOT / "tools"))
import full_suite_provenance as provenance
from ae2_runtime import atlas_runtime
from project_versions import filename
from qa_runtime import GRADLE, runtime_lock

ORDINARY = "functional-tests/scripts/Run-ReleaseGameplayQa.ps1"


def command(row, run_id):
    script = ROOT / row["script"]
    launcher = [sys.executable] if script.suffix == ".py" else [shutil.which("pwsh") or "pwsh", "-NoProfile", "-File"]
    return [*launcher, str(script), *(a.replace("{runid}", run_id) for a in row["args"])]


def from_source(row):
    """Only adapt cases supported directly by Run-GameplayQa.ps1."""
    if row["script"] != ORDINARY or row["phase"] not in {"core", "compatibility"}:
        raise ValueError(f"{row['key']} requires packaged verification")
    args = [option for option in row["args"] if option != "-CompleteCore"]
    if row["phase"] == "compatibility":
        args.append("-UpstreamSnapshot")
    env = dict(row.get("env", {}))
    if row["name"] == "complete-core":
        env["SIU_QA_FULL_CORE"] = "true"
    return dict(row, source=True, script="functional-tests/scripts/Run-GameplayQa.ps1", args=args, env=env)


def artifact_paths(row):
    mc, ld = row["minecraft"], row["loader"]
    for kind in row["kinds"]:
        name = filename(kind, mc, ld)
        base = ROOT if kind == "core" else ROOT / kind
        yield base / "versions" / mc / ld / "build/libs" / name, ROOT / "dist" / kind / name


def subjects(row, *, check_build=True):
    """Compare clean assembly once. QA launches can rebuild scratch JARs with different metadata."""
    if row.get("source"):
        return {}
    result = {}
    for built, packaged in artifact_paths(row):
        if not packaged.is_file() or (check_build and (
            not built.is_file() or provenance.sha(built) != provenance.sha(packaged)
        )):
            raise ValueError(f"Missing or stale {packaged}. Refresh distribution with --refresh-dist.")
        matches = [f for f in packaged.parent.glob("*.jar")
                   if f"-{row['minecraft']}-{row['loader']}-" in f.name.lower()]
        if matches != [packaged]:
            raise ValueError(f"Ambiguous distribution for {row['key']} in {packaged.parent}")
        result[packaged.relative_to(ROOT).as_posix()] = provenance.sha(packaged)
    return result


def missing_interactions(row, report):
    if row["name"] == "sophisticated":
        required = {"backpack-return-source-locked", "backpack-return-client-stock", "backpack-return-authoritative-stock"}
    elif row["key"] == "1.20.1:fabric:toms":
        required = {"terminal-search-reload-verified", "terminal-search-stock-preserved", "terminal-search-translated-rows"}
    else:
        return set()
    return required - {r["name"] for r in report["results"] if r["status"] == "PASS"}


def verify_previous(row, prior, artifacts):
    """Only the ordinary launcher has an independently verifiable inner report and runtime copies."""
    if not __debug__:
        raise ValueError("Run Python without optimization for evidence verification")
    if row["script"] != ORDINARY or prior.get("status") != "PASS":
        return False
    if any(prior.get(k) != row[k] for k in ("key", "minecraft", "loader", "name", "script", "args", "kinds")):
        return False
    if not prior.get("attempts") or prior.get("artifacts") != artifacts:
        return False
    attempt = prior["attempts"][-1]
    if attempt["command"] != command(row, attempt["run_id"]):
        return False
    if attempt.get("qa_inputs") != provenance.sources(ROOT, row):
        return False
    if not provenance.verify_attempt(ROOT, attempt, prior):
        return False
    report = ROOT / attempt["runtime_evidence"]["report"]["file"]
    return not missing_interactions(row, json.loads(report.read_text(encoding="utf-8")))


def evidence(folder, row, artifacts):
    if not folder or row["script"] != ORDINARY:
        return None
    source = folder / row["phase"] / "results.json"
    if not source.is_file():
        return None
    try:
        rows = json.loads(source.read_text(encoding="utf-8"))["cases"]
        previous = next((r for r in rows if r["key"] == row["key"]), None)
        if previous and verify_previous(row, previous, artifacts):
            return previous["attempts"][-1]["log"]
    except (AssertionError, KeyError, OSError, TypeError, ValueError) as error:
        print(f"Cannot reuse {row['key']} ({error}). A new launch is needed.")
    return None


def gradle_tasks(rows):
    return sorted({f":{'' if kind == 'core' else kind + ':'}{r['minecraft']}:{r['loader']}:assemble"
                   for r in rows if not r.get("source") for kind in r["kinds"]})


def stage_subjects(rows):
    """Stage selected assemblies in a fresh checkout and verify each copy before use."""
    (ROOT / "dist").mkdir()
    for row in rows:
        for built, packaged in artifact_paths(row):
            packaged.parent.mkdir(exist_ok=True)
            shutil.copyfile(built, packaged)
    return [subjects(row) for row in rows]


def check_atlas(row, run_id):
    folder = ROOT / "build/gameplay-qa/packaged-native" / f"{row['minecraft']}-{row['loader']}-{run_id}"
    report = json.loads((folder / "results.json").read_text(encoding="utf-8"))
    atlas_runtime(ROOT, folder, report, row, subjects(row, check_build=False))
    passed = {r["name"] for r in report["results"] if r["status"] == "PASS"}
    if row["name"] == "ae2-atlas":
        if not {"ae2-atlas-40-containers", "ae2-atlas-native-presentations"} <= passed:
            raise RuntimeError("Missing complete AE2 atlas coverage")
        return
    menu = {"ae2-drive": "ae2:drive", "ae2-cpu-lifecycle": "ae2:craftingcpu"}[row["name"]]
    if "ae2-atlas-focused-container" not in passed:
        raise RuntimeError("Missing AE2 focused menu result")
    with (folder / "atlas/manifest.csv").open(encoding="utf-8-sig", newline="") as stream:
        if [item["menu"] for item in csv.DictReader(stream)] != [menu]:
            raise RuntimeError(f"{menu} was not the sole captured menu")


def check_feature(row, run_id):
    if row["script"] == "functional-tests/scripts/Run-Ae2ReleaseQa.ps1":
        return check_atlas(row, run_id)
    if row.get("source"):
        scenario = row["args"][row["args"].index("-Scenario") + 1]
        folder = ROOT / "build/gameplay-qa" / scenario / f"{row['minecraft']}-{row['loader']}-{run_id}"
    elif row["script"] == ORDINARY:
        folder, _ = provenance.ordinary_report(ROOT, row, {"run_id": run_id})
    else:
        return  # Other specialist launchers enforce their own checks.
    report = json.loads((folder / "results.json").read_text(encoding="utf-8"))
    if row.get("source"):
        if (report["scenario"] != scenario or report["minecraft"] != row["minecraft"]
                or report["loader"] != row["loader"] or report["failures"] != 0
                or not report["results"] or report["completeCoreFeatureSuite"] != (row["name"] == "complete-core")):
            raise RuntimeError("Wrong source scenario or unsuccessful test report")
    else:
        for _, jar in artifact_paths(row):
            provenance.runtime_subject(ROOT, folder, report["runDirectory"], jar.name,
                                       provenance.sha(jar), row["loader"])
    missing = missing_interactions(row, report)
    if missing:
        raise RuntimeError(f"Missing interaction evidence for {row['key']}: {sorted(missing)}")
    if "check" not in row:
        return
    if not any(r["name"] == row["check"] and r["status"] == "PASS" for r in report["results"]):
        raise RuntimeError(f"Requested check {row['check']} did not pass")
    scope = {
        "inventory-sort": "in-place-inventory-sorting",
        "window-walls": "recipe-book-and-movement-controls",
        "window-controls": "recipe-book-and-movement-controls",
        "mouse-actions": "desktop-mouse-actions",
        "keybinds": "key-bindings-and-inventory-hold",
        "native-view": "native-view-and-top-tab",
        "native-player": "native-player-inventory-periodic-sync",
        "desktop-lifecycle": "desktop-lifecycle",
        "desktop-load": "desktop-load",
    }[row["name"]]
    if report.get("scope") != scope or report.get("completeCoreFeatureSuite") is not False:
        raise RuntimeError(f"Wrong scope for {row['name']}")


def run(rows, review, previous, refresh, reuse_only=False, stage=False):
    run_id = "focus-" + uuid.uuid4().hex[:12]
    output = ROOT / "build/focused-qa" / run_id
    output.mkdir(parents=True)
    print(f"Focused development evidence in {output}", flush=True)
    results = [{"key": r["key"], "mode": "source" if r.get("source") else "packaged",
                "status": "PENDING"} for r in rows]

    def save():
        data = dict(scope="focused", run_id=run_id, cases=results, review=review)
        temp = output / "progress.tmp"
        temp.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
        temp.replace(output / "results.json")

    save()
    env = dict(os.environ, PYTHONUTF8="1")
    # Developer-shell overrides must never turn one requested profile into another.
    for name in list(env):
        if name.upper().startswith(("SIU_QA_", "SIU_AE2_", "SIU_FUNCTIONAL_TEST_", "ORG_GRADLE_PROJECT_QA")):
            del env[name]
    with runtime_lock(ROOT):
        tasks = [":bundleLatestMods"] if refresh else gradle_tasks(rows)
        if tasks:
            gradle = [str(ROOT / GRADLE), "--daemon", "--console=plain", "--max-workers=2", *tasks]
            print("Checking selected artifacts with", *tasks, flush=True)
            with (output / "build.log").open("wb") as log:
                subprocess.run(gradle, cwd=ROOT, env=env, stdout=log, stderr=subprocess.STDOUT, check=True)
        inputs = stage_subjects(rows) if stage else [subjects(row) for row in rows]
        for i, (row, result, artifacts) in enumerate(zip(rows, results, inputs), 1):
            if (output / "stop.request").exists():
                raise RuntimeError("Stopped before the next focused case")
            if subjects(row, check_build=False) != artifacts:
                raise RuntimeError(f"Artifacts changed before {row['key']}")
            result["artifacts"] = artifacts
            retained = evidence(previous, row, artifacts)
            if retained:
                result.update(status="REVERIFIED", previous_log=retained)
                print("REVERIFIED", row["key"], flush=True)
                save()
                continue
            if reuse_only:
                result.update(status="UNVERIFIED")
                save()
                raise RuntimeError(f"No verified result for {row['key']}. No game launched.")
            case_id = f"{run_id}-{i}"
            args = command(row, case_id)
            qa_sources = provenance.sources(ROOT, row)
            result["qa_sha256"] = provenance.digest_inputs(qa_sources)
            log_path = output / f"{i}.log"
            result.update(status="RUNNING", command=args, env=row.get("env", {}),
                          log=log_path.name, started_at=datetime.now(timezone.utc).isoformat())
            print("START", row["key"], flush=True)
            save()
            start = time.monotonic()
            try:
                with log_path.open("wb") as log:
                    subprocess.run(args, cwd=ROOT, env={**env, **result["env"]}, stdout=log,
                                   stderr=subprocess.STDOUT, check=True)
                check_feature(row, case_id)
                if provenance.sources(ROOT, row) != qa_sources:
                    raise RuntimeError("QA input changed during gameplay")
                if subjects(row, check_build=False) != artifacts:
                    raise RuntimeError("Artifact changed during gameplay")
                result["status"] = "PASS"
            except BaseException as error:
                result.update(status="FAILED", error=str(error))
                raise
            finally:
                result["seconds"] = round(time.monotonic() - start, 2)
                save()
                print(result["status"], row["key"], result["seconds"], "s", flush=True)


def estimate(key, timings):
    if key in timings:
        return timings[key], "local median"
    value = fallback_seconds(key)
    if value:
        parent = PARENT_SCENARIOS.get(key.split(":")[-1])
        if parent:
            duration = timings.get(key.rsplit(":", 1)[0] + ":" + parent, value)
            return duration, f"broader {parent} estimate"
        return value, "historical estimate"
    return None, "unmeasured"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    group = parser.add_mutually_exclusive_group()
    group.add_argument("--base", help="Git commit to compare against (default HEAD)")
    group.add_argument("--path", action="append", help="plan for a repository-relative path, repeatable")
    group.add_argument("--case", action="append", help="exact version:loader:scenario, repeatable")
    parser.add_argument("--target", action="append", help="version:loader constraint for changed files or --list")
    parser.add_argument("--list", action="store_true", help="list supported cases without launching")
    parser.add_argument("--source", action="store_true", help="run supported Core and integration cases from source")
    parser.add_argument("--run", action="store_true", help="perform the focused checks on a hosted runner")
    parser.add_argument("--stage-dist", action="store_true", help="stage selected assemblies into a fresh dist on CI")
    parser.add_argument("--refresh-dist", action="store_true", help="clear and rebuild all generated dist files (even a failed build clears dist)")
    parser.add_argument("--reuse-full", help="reverify exact ordinary cases from this full-validation run ID")
    parser.add_argument("--reuse-only", action="store_true", help="verify prior cases without falling back to a new launch")
    parser.add_argument("--max-minutes", type=int, help="reject plans above this estimated gameplay time")
    args = parser.parse_args()
    if args.stage_dist and (args.refresh_dist or args.source or args.reuse_full or (ROOT / "dist").exists()):
        parser.error("--stage-dist requires a fresh checkout and packaged mode")
    if args.reuse_only and not args.reuse_full:
        parser.error("--reuse-only requires --reuse-full")
    cases = catalog()
    targets = set(k.rsplit(":", 1)[0] for k in cases)
    invalid = set(args.target or ()) - targets
    if invalid:
        parser.error("Unknown target(s) " + ", ".join(sorted(invalid)))
    if args.list:
        for key in sorted(cases):
            if not args.target or key.rsplit(":", 1)[0] in args.target:
                print(key)
        return 0
    if args.case:
        if args.target or set(args.case) - cases.keys():
            parser.error("Use exact --case names from --list without --target")
        selected, review = dict.fromkeys(args.case, ["explicit"]), []
    else:
        paths = args.path or changed_paths(args.base or "HEAD")
        selected, review = select(paths, cases, args.target)
    if not args.source and args.run and any(cases[k].get("source_only") for k in selected):
        parser.error("This case requires source mode (GitHub gameplay suite)")
    if args.source:
        if args.refresh_dist or args.reuse_full:
            parser.error("Source checks use neither dist nor saved release evidence")
        try:
            for key in selected:
                cases[key] = from_source(cases[key])
        except ValueError as error:
            parser.error(str(error))
        print("Source mode. Budget estimates may use packaged launch times.")
    previous = None
    if args.reuse_full:
        if not re.fullmatch("[a-z0-9-]+", args.reuse_full):
            parser.error("Invalid history ID")
        previous = ROOT / "build/full-validation-20261023" / args.reuse_full
        if not previous.is_dir():
            parser.error("No such full-validation history")
    timings = read_timings(ROOT)
    total, unknown = 0, 0
    for key, reasons in sorted(selected.items()):
        seconds, basis = estimate(key, timings)
        if seconds is None:
            unknown += 1
        else:
            total += seconds
        extra = f" (+{len(reasons)-1} files)" if len(reasons) > 1 else ""
        duration = f"{seconds/60:.1f} min, " if seconds is not None else ""
        print(f"{key} [{duration}{basis}] {reasons[0]}{extra}")
    print(f"{len(selected)} focused selections, {total/60:.1f} estimated minutes plus {unknown} unmeasured."
          " Excludes build time and any savings from reuse.")
    if review:
        print(f"{len(review)} paths or scenarios need review. No coverage assumed.")
        for path, reason in review[:10]:
            print(" ", reason, path)
        if len(review) > 10:
            print("  Narrow the selection with --path or --case to inspect or run individual features.")
    if args.run and review:
        print("Review outstanding items before launch. Use --case to request just the confirmed checks.")
        return 2
    if args.run and selected:
        if not args.reuse_only and args.max_minutes is not None and (unknown or total > 60 * args.max_minutes):
            parser.error("Estimated duration exceeds the budget or is unknown. No game launched.")
        if not __debug__ or os.environ.get("PYTHONOPTIMIZE"):
            parser.error("Evidence checks require Python assertions")
        run([cases[k] for k in selected], review, previous, args.refresh_dist, args.reuse_only, args.stage_dist)
    if not selected:
        print("No gameplay selected. Check changed tests and any unclassified inputs separately.")
    return 2 if review else 0


if __name__ == "__main__":
    raise SystemExit(main())
