"""XyCraft releases without its focus mixin, plus Forge All The Tweaks."""
import json
from pathlib import Path

from . import pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
FRAMES = {"pack-creative", "creative-tab-search", "pack-creative-filter"}
CHECKS = {"creative-tab-search-matches-hit", "creative-auto-focus", "pack-creative-result", "pack-creative-right-click"}


def stage(version, game):
    pins = PINS[version]
    for pin in pins.values():
        pack.download(pin, game)
    runtime = "47.4.0" if version == "1.20.1" else pack.read_lock("atm11")["neoforge"]
    return runtime, {mod: pin["release"] for mod, pin in pins.items()}, {"files": list(pins.values())}
