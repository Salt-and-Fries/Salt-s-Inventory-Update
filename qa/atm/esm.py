"""Extreme Sound Muffler inventory button with published loader-specific config writers."""
import json
from pathlib import Path
from . import pack


PACKS = {
    "1.21.1": ("atm10", "4.07", "ExtremeSoundMuffler-4.07_NeoForge-1.21.1.jar"),
    "26.1.2": ("atm11", "4.04", "ExtremeSoundMuffler-4.04_NeoForge-26.1.jar"),
}
PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
# ESM 4.05 declares NeoForge [21.11.45,) on 1.21.11.
RUNTIMES = {"1.20.1": "47.4.0", "1.21.11": "21.11.45", "26.2": "26.2.0.90", "26.3": "26.3.0.119"}
FRAMES = {"esm-native", "esm-character", "esm-moved", "esm-muffler", "esm-creative"}
CHECKS = {"esm-original-widget", "esm-native-hover", "esm-launcher-position", "esm-launcher-hover",
          "esm-dragging", "esm-drag-saved", "esm-reopened", "esm-persisted", "esm-open-muffler", "esm-dismiss",
          "esm-creative-offset", "esm-creative-drag", "esm-cancelled", "esm-survival-restored"}


def stage(version, game):
    if version in PACKS:
        source, release, filename = PACKS[version]
        lock = pack.read_lock(source)
        pin, = [entry for entry in lock["files"] if entry["path"] == "mods/" + filename]
        runtime = lock["neoforge"]
    else:
        pin = PINS[version]["forge" if version == "1.20.1" else "neoforge"]
        source, release, runtime = "curseforge", pin["release"], RUNTIMES[version]
    pack.download(pin, game)
    return runtime, {"extremesoundmuffler": release}, {"source": source, "files": [pin]}
