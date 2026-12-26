"""Item Collectors includes a standalone widget and an optional ghost grid."""
import json
from pathlib import Path

from . import corelib, fabric, pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
BASIC = "itemcollectors:basic_collector"
ADVANCED = "itemcollectors:advanced_collector"
MENU = "itemcollectors:filter_collector_container"
BLOCKS = {"collector-advanced": ADVANCED}
FRAMES = {"collector-basic", "collector-basic-settings", "collector-advanced", "collector-advanced-settings",
          "collector-advanced-filter", "collector-advanced-reopened", "collector-advanced-restored"}
CHECKS = {"collector-" + tier + "-" + step for tier in ("basic", "advanced")
          for step in ("settings-server", "restored-server")}
CHECKS.update({"collector-basic-return", "collector-advanced-layout", "collector-advanced-captured-session",
               "collector-advanced-session-closed", "collector-advanced-filter-copy", "collector-advanced-persisted",
               "collector-advanced-filter-clear", "collector-advanced-whitelist", "collector-advanced-collected"})


def libraries(mc, loader):
    return [pin for pin in corelib.PINS[mc][loader] if pin["filename"].startswith("supermartijn642")]


def stage(mc, game):
    if mc in ("1.21.1", "26.1.2"):
        source = "atm10" if mc == "1.21.1" else "atm11"
        lock = pack.read_lock(source)
        files = []
        for project in (395620, 438332, 454372):
            pin, = [entry for entry in lock["files"] if entry["project"] == project]
            pack.download(pin, game)
            files.append(pin)
        return lock["neoforge"], {"itemcollectors": "1.1.13", "supermartijn642corelib": "1.1.29"}, {
            "source": source, "files": files}
    loader = "forge" if mc == "1.20.1" else "neoforge"
    runtime, expected, receipt = corelib.stage_widgets(mc, loader, game, libraries(mc, loader))
    receipt["artifacts"].append(fabric.artifact(PINS[mc][loader], game))
    receipt["source"] = "modrinth+curseforge"
    expected["itemcollectors"] = "1.1.13"
    return runtime, expected, receipt
