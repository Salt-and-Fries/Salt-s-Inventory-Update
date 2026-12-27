"""Run the read-only chat command with the renderer that enables its registration."""
import json
from pathlib import Path

from . import aether, fabric

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = ("1.20.1",)
FRAMES = {"pack-chat-query", "pack-chat-feedback"}
CHECKS = {"pack-chat-open", "pack-chat-submit", "pack-chat-close"}


def pins(version, loader):
    files = list(PINS[version + "-" + loader])
    if version == "1.20.1" and loader == "fabric":
        files.extend(aether.RENDERER)
    return files


def stage(version, game):
    expected = {"colorwheel": "1.3.3+mc1.20.1", "oculus": "1.8.0",
                "embeddium": "0.3.31+mc1.20.1", "flywheel": "1.0.6"}
    return "47.4.0", expected, {"artifacts": [fabric.artifact(pin, game) for pin in pins(version, "forge")]}
