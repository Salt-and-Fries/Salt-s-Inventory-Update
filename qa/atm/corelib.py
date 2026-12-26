"""One paired launch per port for Core Lib item and block widgets."""
import json
from pathlib import Path

from . import chisel, fabric, magnets


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
BLOCKS = magnets.BLOCKS
ITEMS = magnets.ITEMS | chisel.ITEMS
FRAMES = magnets.FRAMES | chisel.BASE_FRAMES
CHECKS = magnets.CHECKS | chisel.BASE_CHECKS


def stage(version, game):
    loader = "forge" if version == "1.20.1" else "neoforge"
    return stage_widgets(version, loader, game, PINS[version][loader])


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
