"""Map edits to representative gameplay cases. Selection never certifies a release."""
import json
from pathlib import Path
import re
import runpy
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]


def catalog():
    """Consume the release plan without its phase-wide prerequisites or ledgers."""
    if str(ROOT / "tools") not in sys.path:
        sys.path.insert(0, str(ROOT / "tools"))
    full = runpy.run_path(str(ROOT / "tools/run-full-validation.py"))
    cases = {}
    for phase in full["PHASES"]:
        if phase in {"startup", "controller"}:
            continue  # These two rows would launch entire matrices.
        for row in full["plan"](phase, "{runid}"):
            cases[row["key"]] = dict(row, phase=phase)
    for row in list(cases.values()):
        mc, loader, name = row["key"].split(":")
        if name == "complete-core":
            args = [a for a in row["args"] if a != "-CompleteCore"]
            key = f"{mc}:{loader}:core"
            cases[key] = dict(row, key=key, name="core", args=args)
            if (mc, loader) in {("26.3", "fabric"), ("1.21.1", "neoforge")}:
                for scenario in ("desktop-lifecycle", "desktop-load"):
                    key = f"{mc}:{loader}:{scenario}"
                    flag = scenario.upper().replace("-", "_")
                    cases[key] = dict(row, key=key, name=scenario, args=args,
                                      env={f"SIU_QA_{flag}": "true"},
                                      check=f"{scenario}-verified", source_only=True)
            for feature, flag, check in (
                ("inventory-sort", "INVENTORY_SORT_ONLY", "inner-sort-chest-total"),
                ("window-walls", "WINDOW_WALLS_ONLY", "walls-cleanup"),
                ("window-controls", "WINDOW_CONTROLS_ONLY", "window-controls-configure"),
                ("mouse-actions", "MOUSE_ACTIONS", "mouse-actions-complete"),
                ("keybinds", "KEYBINDS_ONLY", "keybinds-configure"),
                ("native-view", "NATIVE_VIEW", "native-view-anvil-clean-close"),
                ("native-player", "NATIVE_VIEW", "native-view-player-inventory-clean-close"),
            ):
                if feature == "mouse-actions" and mc != "1.21.1":
                    continue
                env = {f"SIU_QA_{flag}": "true"}
                if feature == "native-player":
                    env["SIU_QA_NATIVE_VIEW_PLAYER_ONLY"] = "true"
                if feature in {"keybinds", "window-controls", "mouse-actions", "native-view", "native-player"}:
                    env["SIU_QA_WINDOW_CONTROLS_ONLY"] = "true"
                    # The native launcher overrides the environment with its Gradle properties.
                    env["ORG_GRADLE_PROJECT_qaWindowControlsOnly"] = "true"
                    if feature == "keybinds":
                        env["ORG_GRADLE_PROJECT_qaKeybindsOnly"] = "true"
                subkey = f"{mc}:{loader}:{feature}"
                cases[subkey] = dict(row, key=subkey, name=feature, args=args, env=env, check=check)
        elif name == "ae2-atlas":
            # The screenshot is called me-drive, but the menu registry path is drive.
            cases[f"{mc}:{loader}:ae2-drive"] = dict(row, key=f"{mc}:{loader}:ae2-drive", name="ae2-drive",
                                                     env={"SIU_AE2_ATLAS_FOCUS": "drive"})
        elif name == "complete-spatial":
            for focus in ("ControlsOnly", "Transitions", "ScaleOnly"):
                key = f"{mc}:{loader}:spatial-{focus.removesuffix('Only').lower()}"
                args = ["-" + focus if a == "-Complete" else a for a in row["args"]]
                if focus == "ScaleOnly":
                    args.append("-VisualReport")
                cases[key] = dict(row, key=key, name=key.split(":")[-1], args=args)
        elif name == "mouse-tweaks":
            key = f"{mc}:{loader}:mouse-tweaks-absent"
            cases[key] = dict(row, key=key, name="mouse-tweaks-absent", args=[*row["args"], "-Absent"])
        elif name == "raised-with-mouse-tweaks":
            for focus in ("Visibility", "Movement"):
                key = f"{mc}:{loader}:hud-{focus.lower()}"
                cases[key] = dict(row, key=key, name=key.split(":")[-1],
                                  args=[*row["args"], f"-Hud{focus}Only"])
    pins = json.loads((ROOT / "controlify/targets.json").read_text(encoding="utf-8"))
    for t in pins["targets"]:
        mc, loader = t["minecraft"], t["loader"]
        for phase in ("standalone", "baseline", "focused", "mods", "handoff"):
            if phase in {"mods", "handoff"} and mc != "26.3":
                continue
            key = f"{mc}:{loader}:controller-{phase}"
            kinds = ["core", "controlify"] if phase == "standalone" else ["core", "compatibility", "controlify"]
            cases[key] = dict(key=key, name="controller-" + phase, minecraft=mc, loader=loader,
                              script="tools/Run-ControlifyReleaseQa.ps1", phase="controller", kinds=kinds,
                              args=["-SelectedTargets", f"{mc}:{loader}", "-Phase", phase, "-RunId", "{runid}"])
    return cases


def changed_paths(base, root=ROOT):
    def paths(*args):
        raw = subprocess.check_output(["git", "-c", "core.safecrlf=false", *args], cwd=root)
        return set(raw.decode("utf-8", "surrogateescape").rstrip("\0").split("\0")) - {""}

    revision = subprocess.check_output(["git", "rev-parse", "--verify", "--end-of-options",
                                        base + "^{commit}"], cwd=root, text=True).strip()
    return sorted(paths("diff", "--no-renames", "--name-only", "-z", revision, "--")
                  | paths("ls-files", "--others", "--exclude-standard", "-z"))


def features(path):
    """Use multiple signals for shared contracts and treat unknown integrations explicitly."""
    if path.endswith((".md", ".mdx")) or path.startswith(("docs/", "changelogs/", "qa/")):
        return ()
    if "/src/test/" in path or "/tests/" in path or path.startswith("functional-tests/src/test/"):
        return ()  # Tests belong to their owning suite, not the game launcher.
    if path.startswith(("functional-tests/release-", "functional-tests/project-everything-regression/test_")):
        return ()
    if path.startswith(("api-examples/", "tools/", "gradle/")):
        return None
    if path.startswith("core-integrations/modmenu/"):
        return ("config-entrypoint",)
    if path.startswith("controlify/"):
        if re.search("browser|/(jei|rei)/|modcompat", path):
            return ("controller-mods",)
        if re.search("wheel|craftfeedback|statuseffecttray|workspacecontroller|tuckedtabs", path):
            return ("controller-focused",)
        if re.search("binding|workspaceplatform|saltscontrolifyclient|/api/|inputbridge", path):
            return ("controller-standalone", "controller-baseline")
        return ("controller-baseline",)
    if "sophisticated" in path:
        return ("sophisticated",)
    if re.search(r"toms?[_-]?storage|/toms/|/toms(sidebar|pickup)|/terminal(search|view|packet)", path):
        return ("toms-pickup-both-terminals",) if "pickup" in path else ("toms",)
    if "ae2" in path or "appliedenergistics" in path:
        if "drive" in path:
            return ("ae2-drive",)
        if "cpu" in path:
            return ("ae2-cpu-lifecycle",)
        return ("ae2-atlas",) if "atlas" in path else ("ae2",)
    if "ancientremnants" in path or "ancient-remnants" in path:
        return ("ancient-rei",)
    if "curios" in path:
        return ("curios",)
    if "trinkets" in path:
        return ("trinkets",)
    if "spatial" in path:
        for focus in ("transition", "control", "scale"):
            if focus in path:
                return ("spatial-" + focus + ("s" if focus != "scale" else ""),)
        return ("complete-spatial",)
    if "mousetweaks" in path or "mouse-tweaks" in path:
        return ("mouse-tweaks",)
    if "hud" in path or "raised" in path:
        for focus in ("movement", "visibility"):
            if focus in path:
                return ("hud-" + focus,)
        return ("raised-with-mouse-tweaks",)
    browsers = tuple("browser-" + tag for tag in ("jei", "rei", "emi")
                     if re.search(rf"[/._-]{tag}(?:[/._-]|[a-z])", path))
    if browsers:
        return browsers
    if (re.search(r"recipe(browser|provider|transfer|shelf|shelves)", path)
            or path.endswith("/shelfwidths.java") or "/recipe_browser/shelves/" in path):
        return ("browser-jei", "browser-emi", "browser-rei")
    if "desktopregistration" in path or "desktopintegration" in path:
        return ("extension-empty", "server-extension-empty")
    if path.startswith("compatibility/"):
        if re.search("registration|bootstrap|saltsinventorycompatibility|integrationloader", path):
            return ("extension-empty", "server-extension-empty")
        return None  # A generic extension boot would not exercise an unknown menu.
    if "desktopitemsourcelocks" in path or "desktopitemsources" in path:
        return ("sophisticated", "server-core")
    if "instructionspage" in path:
        return ("window-controls", "keybinds")
    if "/com/salts_inventory_update/api/" in path:
        return ("core", "extension-empty", "controller-baseline")
    if path.startswith(("versions/", "core-integrations/")):
        if "sort" in path:
            return ("inventory-sort",)
        if "keybind" in path or "keymapping" in path:
            return ("keybinds",)
        if "windowwall" in path:
            return ("window-walls",)
        if "windowcontrol" in path or "movementcontrol" in path:
            return ("window-controls",)
        if "inventorydesktopscreen" in path:
            return ("complete-core",)
        if "config" in path:
            return ("config-entrypoint",)
        if "containerclient" in path or ("containersession" in path and "/client/" in path):
            return ("complete-core", "sophisticated")
        if "containersession" in path or "desktopprotocol" in path:
            return ("complete-core", "sophisticated", "server-core")
        if "/server/" in path or "/network/" in path:
            return ("core", "server-core")
        return ("core",)
    return None


def select(paths, cases, targets=()):
    """One newest available representative per scenario and applicable version/loader.

    Explicit targets broaden shared-source checks and narrow version-specific ones.
    """
    selected, review = {}, []
    available = list(dict.fromkeys(k.rsplit(":", 1)[0] for k in cases))
    for original in paths:
        path = original.replace("\\", "/").lower()
        version = re.search(r"(?:^|/)(\d+\.\d+(?:\.\d+)?)/", path)
        match = re.search(r"/(neoforge|forge|fabric)(?:-shim)?/", path)
        loader = match[1] if match else None
        if not loader and ("/sophisticated-fabric/" in path or "/modmenu/" in path or "fabric" in path.split("/")[-1]):
            loader = "fabric"
        # Fabric Java is also compiled into the corresponding Forge/NeoForge target.
        shared = (loader == "fabric" and "/fabric/src/main/java/" in path
                  and not path.startswith("controlify/") and "fabric" not in path.split("/java/")[-1])
        if path.startswith("versions/fabric-platform-"):
            loader, shared = "fabric", False
        candidates = [t for t in (targets or available)
                      if (not version or t.split(":")[0] == version[1])
                      and (not loader or shared or t.endswith(":" + loader))
                      and (not path.startswith("versions/classic-shared/") or t.startswith(("1.20.1:", "1.21.1:")))
                      and (not path.startswith("compatibility/betterblockz/") or t in ("1.20.1:forge", "1.21.1:neoforge"))
                      and (not path.startswith("versions/modern-shared/") or not t.startswith("1.20.1:"))
                      and ("versions/extractor-shared/" not in path or t.startswith("26."))
                      and (not path.startswith("versions/identifier-shared/") or not t.startswith(("1.20.1:", "1.21.1:")))
                      and ("fabric-platform-legacy/" not in path or t == "1.20.1:fabric")
                      and ("fabric-platform-modern/" not in path or t != "1.20.1:fabric")]
        names = features(path)
        if names == ():
            continue
        if targets and not candidates:
            review.append((original, "outside selected targets"))
            continue
        if names is None:
            review.append((original, "select the specific test or native driver manually"))
            continue
        for name in names:
            choices = [t + ":" + name for t in candidates if t + ":" + name in cases]
            if not choices:
                if len(names) > 1 and name.startswith("browser-") and any(
                    t + ":" + browser in cases for t in candidates for browser in names
                ):
                    continue
                review.append((original, "no supported " + name + " profile for this target"))
                continue
            if not targets:
                # Prefer the actual source loader, then recent available mappings.
                def rank(key):
                    mc, ld, _ = key.split(":")
                    return (loader == ld, tuple(map(int, mc.split("."))), ld == "fabric")
                choices = [max(choices, key=rank)]
            for key in choices:
                selected.setdefault(key, []).append(original)
    # Complete Core executes the original suite and each of these regression groups.
    for key in list(selected):
        target, name = key.rsplit(":", 1)
        complete = target + ":complete-core"
        if complete in selected and name in {"core", "inventory-sort", "window-controls", "window-walls", "keybinds"}:
            selected[complete].extend(selected.pop(key))
    return selected, review
