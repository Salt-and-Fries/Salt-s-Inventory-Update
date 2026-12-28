"""Retrieve successful packaged captures. Never run downloaded game or mod code."""
import json
import os
from pathlib import Path
import re
import subprocess
import sys

from . import performance

ROOT = Path("build/atm-review")


def download(run, reference):
    repo = os.environ["GITHUB_REPOSITORY"]
    meta = json.loads(subprocess.check_output(["gh", "api", f"repos/{repo}/actions/runs/{run}"]))
    if (meta["event"] != "workflow_dispatch" or meta["conclusion"] != "success"
            or meta["head_repository"]["full_name"] != repo or meta["head_branch"] != os.environ["GITHUB_REF_NAME"]
            or meta["path"] != ".github/workflows/remote.yml"):
        raise ValueError(f"Run {run} must be a successful remote dispatch on the selected branch")
    match = re.fullmatch(r"packaged ([a-z0-9.\-]+) · .*", meta["display_title"])
    if not match or match[1].startswith("reference-") != reference:
        raise ValueError(f"Wrong packaged client for run {run}")
    sha = meta["head_sha"]
    artifact = f"captures-{match[1]}-{sha}-{meta['run_attempt']}"
    directory = ROOT / ("native" if reference else "desktop")
    subprocess.run(["gh", "run", "download", run, "-R", repo, "-n", artifact, "-D", directory], check=True)
    return directory, match[1], sha


def load(run, reference):
    directory, profile, sha = download(run, reference)
    receipt = json.loads((directory / "run.json").read_bytes())
    if (receipt["sha"] != sha or receipt["status"] != "passed"
            or receipt["profile"] != profile.removeprefix("reference-")
            or (receipt.get("mode") == "native-reference") != reference):
        raise ValueError(f"Receipt does not match the requested job {run}")
    source = {"run": run, "sha": sha, "profile": receipt["profile"], "expected": receipt["expected"]}
    if "publisherAccess" in receipt:
        source["publisherAccess"] = receipt["publisherAccess"]
    return source


def ephero_artwork(profile, report):
    from zipfile import ZipFile
    from . import catalogfiles, fabric

    loader = "fabric" if profile.endswith("-fabric") else "neoforge"
    pin, = catalogfiles.inputs("1.21.1", loader, {"epherolib": "epherolib"}, {})
    name = "fabric" if loader == "fabric" else "editors"
    for side in ("native", "desktop"):
        receipt = json.loads((ROOT / side / f"{name}-fixtures.json").read_bytes())
        selected, = (item for item in receipt["artifacts"] if item["coordinate"] == fabric.coordinate(pin))
        if selected["sha512"] != pin["sha512"]:
            raise ValueError(f"Unexpected EpheroLib artifact on {side}")
        for button in ("widgets", "discord", "patreon"):
            if not (ROOT / side / f"editor-{button}.png").is_file():
                raise ValueError(f"Missing {side} EpheroLib frame for {button}")
    archive = ROOT / pin["filename"]
    fabric.download(pin, archive)
    with ZipFile(archive) as jar:
        for folder, sprites in (("links", ("disc_logo", "pat_logo")), ("widgets", ("small_button", "arrow_up", "arrow_down"))):
            for sprite in sprites:
                for suffix in ("", "_highlight") if not sprite.startswith("arrow_") else ("",):
                    file = sprite + suffix + ".png"
                    (ROOT / file).write_bytes(jar.read(f"assets/epherolib/textures/gui/{folder}/{file}"))
    (report / "epherolib-file.txt").write_text(pin["version_id"] + "\n", encoding="ascii")


def tree_guide_sprite():
    from zipfile import ZipFile
    from . import pack, productive

    lock = pack.read_lock("atm11")
    stage = json.loads((ROOT / "desktop" / "atm11-staging.json").read_bytes())
    if stage["export"] != lock["export"]:
        raise ValueError("Guide artwork requires the captured ATM11 release")
    pin, = (mod for mod in lock["files"] if mod["project"] == productive.PROJECTS[productive.TREES])
    pack.download(pin, ROOT)
    with ZipFile(ROOT / pin["path"]) as jar:
        (ROOT / "tree-guide.png").write_bytes(jar.read("assets/productivetrees/textures/item/book.png"))


def foundry_sprite(profile, report):
    from zipfile import ZipFile
    from . import pack, productive

    # Fetch only the project lock's exact JAR. Read the animated sprite outside
    # the uploaded report. Neither receipt supplies a path for downloading.
    version = profile.removeprefix("productive-")
    lock = pack.read_lock(productive.PACKS[version])
    project = productive.PROJECTS[productive.METALS]
    pin, = (mod for mod in lock["files"] if mod["project"] == project)
    for side in ("native", "desktop"):
        fixtures = json.loads((ROOT / side / "productive-fixtures.json").read_bytes())
        selected, = (mod for mod in fixtures["files"] if mod["project"] == project)
        if selected != pin:
            raise ValueError("Metalworks receipt differs from the pack lock")
    pack.download(pin, ROOT)
    with ZipFile(ROOT / pin["path"]) as jar:
        sprite = "assets/productivemetalworks/textures/block/fluid/molten_metal.png"
        (ROOT / "molten-metal.png").write_bytes(jar.read(sprite))
    (report / "metalworks-file.txt").write_text(str(pin["file"]) + "\n", encoding="ascii")


def miner_atlas(profile, report):
    from zipfile import ZipFile
    from . import enviro, pack

    version = profile.split("-")[1]
    files = enviro.FORGE if version == "1.20.1" else pack.read_lock("atm10")["files"]
    pin, = (mod for mod in files if mod["project"] == 245480)
    for side in ("native", "desktop"):
        receipt = json.loads((ROOT / side / "enviro-fixtures.json").read_bytes())
        selected, = (mod for mod in receipt["files"] if mod["project"] == 245480)
        if selected != pin:
            raise ValueError(f"Unexpected ValkyrieLib source for {side}")
    pack.download(pin, ROOT)
    with ZipFile(ROOT / pin["path"]) as jar:
        path = "assets/valkyrielib/textures/gui/themes/default/vlib_tex_symbols_flat_48x48.png"
        (ROOT / "vlib-symbols.png").write_bytes(jar.read(path))
        buttons = "assets/valkyrielib/textures/gui/themes/default/vanilla_gsb_buttons.png"
        (ROOT / "vlib-buttons.png").write_bytes(jar.read(buttons))
    (report / "valkyrielib.json").write_text(json.dumps(pin, indent=2), encoding="utf8")


def thaum_textures(profile, report):
    from zipfile import ZipFile
    from . import scans, pack

    scene, version = profile.split("-")
    if version == "1.21.1":
        pin = scans.PORT
    else:
        lock = pack.read_lock(scans.PROFILES[version])
        pin, = (mod for mod in lock["files"] if mod["project"] == 1628024)
    for side in ("native", "desktop"):
        receipt = json.loads((ROOT / side / f"{scene}-fixtures.json").read_bytes())
        selected, = (mod for mod in receipt["files"] if mod["project"] == 1628024)
        if selected != pin:
            raise ValueError("Thaumaturge receipt differs from the selected archive")
    pack.download(pin, ROOT)
    (report / "thaumaturge-file.txt").write_text(str(pin["file"]) + "\n", encoding="ascii")
    with ZipFile(ROOT / pin["path"]) as jar:
        if scene == "thaumgear":
            glow = json.loads(jar.read("assets/thaumaturge/textures/block/animatedglow.png.mcmeta"))["animation"]
            if glow.get("frametime") != 3 or glow.get("interpolate") is not True or len(glow["frames"]) < 2:
                raise ValueError("Expected the publisher's interpolated essentia sprite")
        if scene != "thaumaturge":
            devices = (("focuspouch", "handmirror", "thaumostatic_harness") if scene == "thaumgear" else
                       ("base", "logistics") if scene == "thaumbell" else
                       ("turret_basic", "turret_advanced", "arcanebore", "pech"))
            for device in devices:
                (ROOT / f"{device}.png").write_bytes(jar.read(f"assets/thaumaturge/textures/gui/gui_{device}.png"))
            return
        (ROOT / "mind_clockwork.png").write_bytes(jar.read("assets/thaumaturge/textures/item/mind_clockwork.png"))
        for aspect in ("aer", "ignis", "aversio", "fabrico", "instrumentum", "motus"):
            metadata = json.loads(jar.read(f"data/thaumaturge/thaumaturge/aspect/{aspect}.json"))
            (ROOT / f"{aspect}.rgb").write_text(str(metadata["color"]), encoding="ascii")
            (ROOT / f"{aspect}.png").write_bytes(jar.read(f"assets/thaumaturge/textures/aspects/{aspect}.png"))


def gem_animations(profile, report):
    from zipfile import ZipFile
    from . import apothlatest, attributes, pack

    scenario, version = profile.split("-")
    if scenario == "apothlatest":
        pin = apothlatest.archive(version)
    else:
        lock = pack.read_lock(attributes.PROFILES[version][0])
        pin, = (mod for mod in lock["files"] if mod["project"] == 313970)
    for side in ("native", "desktop"):
        receipt = json.loads((ROOT / side / f"{scenario}-fixtures.json").read_bytes())
        selected, = (mod for mod in receipt["files"] if mod["project"] == 313970)
        if selected != pin:
            raise ValueError("Apotheosis receipt differs from the selected lock")
    pack.download(pin, ROOT)
    with ZipFile(ROOT / pin["path"]) as jar:
        for name in ("blood_lord", "inferno", "molten_breach"):
            (ROOT / f"{name}.png").write_bytes(jar.read(f"assets/apotheosis/textures/items/gems/{name}.png"))
    (report / "apotheosis-file.txt").write_text(str(pin["file"]) + "\n", encoding="ascii")


def inscription_skills(report):
    from . import magica, pack

    project, file_id, name, size, digest = magica.FORGE
    pin = dict(project=project, file=file_id, path="mods/" + name, size=size, sha512=digest)
    for side in ("native", "desktop"):
        receipt = json.loads((ROOT / side / "magica-fixtures.json").read_bytes())
        selected, = (mod for mod in receipt["files"] if mod["project"] == project)
        if selected != pin:
            raise ValueError("Ars Magica archive differs from the pinned release")
    # Only the repository pin determines the download. Read the sprites as ZIP
    # data outside the class path and outside the published comparison.
    pack.download(pin, ROOT)
    (ROOT / pin["path"]).rename(ROOT / "legacy-skills.jar")
    (report / "magica-file.txt").write_text(f"{file_id}\n", encoding="ascii")


def main(profile):
    if atlas := re.fullmatch(r"review-atlas-([0-9]+)", profile):
        from .atlas import profiles
        directory, name, sha = download(atlas[1], False)
        key = profiles()[name]
        receipt, = directory.glob("focused-qa/*/results.json")
        case, = json.loads(receipt.read_bytes())["cases"]
        if (case["key"], case["status"], case["mode"]) != (key, "PASS", "packaged"):
            raise ValueError(f"Unexpected atlas receipt for {key}")
        report = ROOT / "report"
        report.mkdir()
        sources = dict(profile=name, capture=atlas[1], sha=sha, review=os.environ["GITHUB_SHA"])
        (report / "sources.json").write_text(json.dumps(sources, indent=2) + "\n", encoding="utf8")
        print(f"Reviewing {key} on {sha}")
        return
    match = re.fullmatch(r"review-([0-9]+)-([0-9]+)", profile)
    if not match:
        raise ValueError("Use review-<original run ID>-<SIU run ID>")
    original = load(match[1], True)
    desktop = load(match[2], False)
    if original["profile"] != desktop["profile"] or original["expected"] != desktop["expected"]:
        raise ValueError("Game profile or mod pins differ")
    report = ROOT / "report"
    report.mkdir()
    if original["profile"] == "atm11-client":
        tree_guide_sprite()
    if original["profile"].startswith(("relics-", "relicgear-", "relicpack-")):
        (report / "relic-profile.txt").write_text(original["profile"], encoding="ascii")
    if original["profile"] in ("editors-1.21.1", "editors-1.21.1-fabric"):
        ephero_artwork(original["profile"], report)
    if original["profile"].startswith("modoptions-") and "cloth-config" in original["expected"]:
        checks = json.loads((ROOT / "desktop" / "results.json").read_bytes())["results"]
        if not any(r["name"] == "options-drops-title" and r["status"] == "PASS" for r in checks):
            raise ValueError("Missing rendered Cloth configuration title check")
        (report / "drops-title.txt").write_text("Get It Together, Drops!", encoding="ascii")
    if original["profile"] in ("jeitabs-1.20.1", "jeitabs-1.20.1-fabric", "jeitabs-1.21.1-fabric"):
        (report / "breeding-legacy.txt").write_text("Upstream preview click rejected\n", encoding="ascii")
    if original["profile"] == "libhooks-26.1.2-fabric" and original["expected"]["shatterlib"] == "0.7.0.2+26.1.2":
        (report / "shatter-missing-hook.txt").write_text("Upstream injection misses extractGui\n", encoding="ascii")
    if original["profile"].startswith("cloudglass-"):
        (report / "cloudglass-version.txt").write_text(original["expected"]["cloudglass"], encoding="ascii")
    if original["profile"].startswith("laserio-"):
        (report / "laserio-version.txt").write_text(original["expected"]["laserio"], encoding="ascii")
    if original["profile"].startswith(("xytank-", "xynegative-")):
        (report / "xycraft-version.txt").write_text(original["expected"]["xycraft_core"], encoding="ascii")
    if original["profile"] in ("productive-1.21.1", "productive-26.1.2"):
        foundry_sprite(original["profile"], report)
    if original["profile"] == "magica-1.20.1":
        inscription_skills(report)
    if re.fullmatch(r"apoth(eosis|latest)-(1\.21\.1|26\.1\.2)", original["profile"]):
        gem_animations(original["profile"], report)
    if original["profile"].startswith("enviro-"):
        miner_atlas(original["profile"], report)
    if original["profile"].startswith(("thaumaturge-", "thaumgear-", "thaumconstruct-", "thaumbell-")):
        thaum_textures(original["profile"], report)
    if original["profile"].startswith("pipez-"):
        def pipe_pin(side):
            receipt = json.loads((ROOT / side / "pipez-fixtures.json").read_bytes())
            pin, = (mod for mod in receipt["files"] if mod["project"] == 443900)
            return pin

        pin = pipe_pin("native")
        if pin != pipe_pin("desktop"):
            raise ValueError("Different Pipez archives in the two clients")
        (report / "pipez-file.txt").write_text(str(int(pin["file"])) + "\n", encoding="ascii")
    metadata = {"comparison": os.environ["GITHUB_SHA"], "original": original, "desktop": desktop}
    (report / "sources.json").write_text(json.dumps(metadata, indent=2) + "\n", encoding="utf-8")
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as out:
        print(f"Comparing {original['profile']} with {metadata['comparison']}", file=out)
        for key in ("original", "desktop"):
            info = metadata[key]
            print(f"- [{key} {info['sha']}](https://github.com/{os.environ['GITHUB_REPOSITORY']}/actions/runs/{info['run']})", file=out)
        if "publisherAccess" in original:
            print("The original client used the following adjustment. " + original["publisherAccess"], file=out)
        if original["profile"] in ("atm10-client", "atm11-client"):
            performance.compare(ROOT, out)


if __name__ == "__main__":
    main(sys.argv[1])
