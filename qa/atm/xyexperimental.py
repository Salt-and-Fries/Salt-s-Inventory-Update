"""XyCraft's opt-in Engineering, Charger and Proto blocks, separate from normal pack behavior."""
from . import xycraft

PROFILES = xycraft.PROFILES
CHECKS = set()
FRAMES = set()
PREVIEWS = {"xy-aluminum", "xy-copper", "xy-scrolled", "xy-returned"}


def blocks(version):
    preview = xycraft.experimental(version)
    return {name: block for name, block in xycraft.blocks(version).items() if name in preview}


def stage(version, game):
    runtime, expected, receipt = xycraft.stage(version, game)
    receipt["features"] = ["xycraft_core:experimental" if version == "26.1.2" else "minecraft:bundle"]
    return runtime, expected, receipt
