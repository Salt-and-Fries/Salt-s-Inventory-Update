"""Compare More Overlays' JEI match feedback with and without the desktop."""

import json
from pathlib import Path

from . import fabric, pack


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PACKS = {"1.21.1": "atm10", "26.1.2": "atm11"}
PROFILES = tuple(PINS)


def mezz_config(version, loader):
    pin, = [item for item in PINS[version][loader] if item["project_id"] == "7tEfOcA7"]
    return pin


NATIVE_FRAMES = {"overlays-filter", "overlays-off"}
FRAMES = NATIVE_FRAMES | {"overlays-empty", "overlays-new-query", "overlays-chest", "overlays-storage",
                          "overlays-bookmarks", "overlays-history", "overlays-selected"}
CHECKS = {"overlays-provider", "overlays-single", "overlays-double", "overlays-typed", "overlays-unfiltered",
          "overlays-change", "overlays-clear", "overlays-native-mode", "overlays-pick", "overlays-close", "overlays-model-tint",
          "overlays-bookmarks-blank-search", "overlays-filter-search-contrast", "overlays-selected-search-contrast",
          "overlays-native-index", "overlays-default", "overlays-favorites", "overlays-history", "overlays-switch", "overlays-type",
          "overlays-storage-captured-session", "overlays-storage", "overlays-storage-session-closed"}


def locked_browser(version, game):
    """Stage only the pinned standalone JEI and its config dependency on non-pack releases."""
    loader = "forge" if version == "1.20.1" else "neoforge"
    target, = [t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
               if t["minecraft"] == version and t["loader"] == loader]
    config = PINS[version][loader][1]
    jei = target["integrations"]["jei"]
    runtime = "47.4.0" if loader == "forge" else target["qa_runtime"][loader]
    return runtime, {"mezz_config": "0.7.6", "jei": jei["version"]}, [fabric.artifact(pin, game) for pin in (config, jei)]


def stage(version, game):
    if version not in PACKS:
        runtime, expected, browser = locked_browser(version, game)
        overlay = PINS[version]["forge" if version == "1.20.1" else "neoforge"][0]
        expected["moreoverlays"] = overlay["filename"].split("-")[1]
        return runtime, expected, {"artifacts": [fabric.artifact(overlay, game), *browser]}
    lock = pack.read_lock(PACKS[version])
    expected = ({"jei": "19.76.1.484", "mezz_config": "0.7.5", "moreoverlays": "1.24.2"} if version == "1.21.1"
                else {"jei": "29.54.0.123", "mezz_config": "0.7.6", "moreoverlays": "1.24.4"})
    files = []
    projects = [238222, 1689768, 391382]
    if version == "1.21.1":
        from . import tanks
        _, storage, receipt = tanks.stage(version, game, decoration=True)
        expected.update(storage)
        files.extend(receipt["files"])
        projects.append(532610)
        expected["owo"] = "0.12.15.6-beta.1+1.21"
    for project in projects:
        pin, = [f for f in lock["files"] if f["project"] == project]
        pack.download(pin, game)
        files.append(pin)
    return lock["neoforge"], expected, {"source": PACKS[version], "files": files}
