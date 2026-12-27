"""One paired launch per port for Core Lib item and block widgets."""
import json
from pathlib import Path

from . import chisel, fabric, forge, magnets, pack, workbenches


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
BLOCKS = magnets.BLOCKS
ITEMS = magnets.ITEMS | chisel.ITEMS
FRAMES = magnets.FRAMES | chisel.BASE_FRAMES
CHECKS = magnets.CHECKS | chisel.BASE_CHECKS
CHIPPED = {"project": 1007578, "file": 7524469, "path": "mods/rechiseled_chipped-2.0-1.20.1.jar",
           "size": 182898, "sha512": "250f3acb4c6c4fbc6e084544d71674586592081526476e836c2885c43f024dc3"
                                     "a7be1be167a35ba3e8f51e7b035e63a3215161121cfe0460fa705992bb40c0f3"}


def chipped_pins():
    return [pin for pin in workbenches.PINS["1.20.1"] if pin["project"] in (456956, 841890, 570073)] + [CHIPPED]


def addon_evidence(tool):
    frames = {tool, *(tool + "-" + action for action in ("loaded", "search", "selected", "all", "clear"))}
    checks = {tool + "-" + action for action in ("captured-session", "client-lock", "server-lock",
                                                 "menu-type", "server", "clear", "released")}
    return frames, checks


def stage(version, game):
    loader = "forge" if version == "1.20.1" else "neoforge"
    runtime, expected, receipt = stage_widgets(version, loader, game, PINS[version][loader])
    if loader == "forge":
        pins = chipped_pins()
        for pin in pins:
            pack.download(pin, game)
        receipt.update(source="modrinth+curseforge")
        receipt["artifacts"].extend(forge.artifacts(game, pins))
        # The 2.0 archive declares 1.2 in its Forge mods.toml.
        expected.update(chipped="3.0.7", athena="3.1.2", resourcefullib="2.1.29", rechiseled_chipped="1.2")
    return runtime, expected, receipt


def stage_widgets(version, loader, game, pins):
    runtime = "47.4.0"
    if loader == "neoforge":
        target, = [t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                   if t["minecraft"] == version and t["loader"] == loader]
        runtime = target["qa_runtime"]["neoforge"]
    mods = game / "mods"
    mods.mkdir(parents=True, exist_ok=True)
    artifacts = []
    expected = {}
    for pin in pins:
        name = pin["filename"]
        if Path(name).name != name or not name.endswith(".jar"):
            raise RuntimeError("Unexpected Core Lib fixture path")
        path = mods / name
        fabric.download(pin, path)
        mod, release, _ = name.split("-", 2)
        if mod in {"simplemagnets", "rechiseled", "supermartijn642corelib", "fusion", "trashcans", "wirelesschargers"}:
            expected[mod] = release
        artifacts.append({"coordinate": f"maven.modrinth:{pin['project_id']}:{pin['version_id']}",
                          "filename": name, "path": str(path), "sha512": pin["sha512"]})
    return runtime, expected, {"source": "modrinth", "artifacts": artifacts}
