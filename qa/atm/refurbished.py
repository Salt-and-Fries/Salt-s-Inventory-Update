"""Exercise the furniture catalog, workshop and every appliance in one client session."""
import json
from pathlib import Path

from . import appliances, categories, fabric, workshop

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
BLOCKS = workshop.BLOCKS | appliances.BLOCKS
FRAMES = categories.FRAMES | workshop.FRAMES | appliances.BASE_FRAMES
CHECKS = categories.CHECKS | workshop.CHECKS | appliances.BASE_CHECKS


def stage(version, game):
    if version in categories.PROFILES:
        return categories.furniture(version, game)
    loader = "forge" if version == "1.20.1" else "neoforge"
    runtime = "47.4.0"
    if loader == "neoforge":
        target, = [t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                   if t["minecraft"] == version and t["loader"] == loader]
        runtime = target["qa_runtime"]["neoforge"]
    pins = PINS[version][loader]
    expected = {pin["filename"].split("-")[0]: pin["release"] for pin in pins}
    return runtime, expected, {"source": "curseforge", "artifacts": [fabric.artifact(pin, game) for pin in pins]}
