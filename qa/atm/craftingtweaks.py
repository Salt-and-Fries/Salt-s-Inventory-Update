"""Crafting Tweaks with the pack locks or matching publisher ports and Balm."""
import json
from pathlib import Path

from . import ae2, fabric, forge, kitchen, pack

PACKS = {"1.21.1": ("atm10", "21.1.11", "21.0.68"), "26.1.2": ("atm11", "26.1.2.4", "26.1.2.16")}
PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
ACTIONS = {"table-balance", "table-rotate", "table-clear"}
FRAMES = ACTIONS | {"table-workbench", "table-seed"}
MODES = {"table-hotkeys", "table-buttons", "table-disabled"}
TERMINALS = {"table-ae-wired", "table-ae-wireless"}
TERMINAL_CONTROLS = {label + "-enabled" + suffix for label in TERMINALS for suffix in ("", "-rotate", "-balance", "-clear")}
DESKTOP_FRAMES = {"table-book", "table-spread", "table-craft-stack", "table-refill-stack", "table-mini-rotate", "table-mini-result",
                  "table-first", "table-second", "table-transfer-all"} | MODES
DESKTOP_ACTIONS = {"table-mouse-balance", "table-key-rotate", "table-reverse", "table-spread",
                   "table-clear-full", "table-force", "table-single", "table-option",
                   "table-hotkeys-active", "table-hotkeys-no-button", "table-buttons-active",
                   "table-buttons-no-key", "table-disabled-no-key", "table-disabled-no-button",
                   "table-mini-balance", "table-mini-rotate", "table-mini-clear", "table-mini-result",
                   "table-empty", "table-refill-locked", "table-refill", "table-refill-stack",
                   "table-no-grid", "table-locked-transfer", "table-transfer", "table-transfer-all",
                   "table-compress", "table-decompress"}
CHECKS = {label + "-server" for label in ACTIONS | DESKTOP_ACTIONS} | {
    "table-force-drops", "table-guide-hidden", "table-distinct", "table-pair-closed",
    "table-log-locked", "table-source-locked", "table-source-released",
    "table-incompatible-server", "table-craft-stack-server", "table-full-server",
    "table-workbench-captured-session", "table-workbench-session-closed", "table-workbench-window-size-positive"}
CHECKS.update(label + suffix for label in MODES for suffix in ("-guide", "-captured-session", "-session-closed"))


def pins(mc, loader):
    files = [PINS[mc][loader], kitchen.balm(mc, loader)]
    if (mc, loader) == ("1.20.1", "fabric"):
        project, release, filename, digest = fabric.AE_BASE
        files.append(dict(project_id=project, version_id=release, filename=filename, sha512=digest))
    return files


def stage(version, game):
    runtime, expected, manifest = kitchen.stage_pair(version, game, "craftingtweaks", PACKS, pins)
    if version in ae2.PINS:
        # Only these two native AE2 classes match the publisher's providers.
        # The separate Wireless Terminals routes retain their own menu classes.
        source, releases = ae2.PINS[version]
        runtime = ae2.PORTABLE_RUNTIME.get(version, runtime)
        if version in PACKS:
            files = {f["project"]: f for f in pack.read_lock(source)["files"]}
        else:
            files = {project: dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)
                     for project, file, name, size, digest in ae2.EXTRA_FILES[version]}
            manifest["source"] = "curseforge+modrinth"
            manifest["files"] = []
        for project, mod in ((223794, "ae2"), (1173950, "guideme")):
            pin = files[project]
            pack.download(pin, game)
            manifest["files"].append(pin)
            expected[mod] = releases[mod]
        if source == "forge":
            # Both Forge launchers remap only the mixed-provider artifacts list.
            manifest["artifacts"].extend(forge.artifacts(game, manifest["files"]))
    return runtime, expected, manifest
