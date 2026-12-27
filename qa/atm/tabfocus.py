"""Creative Search with and without the pack's manual focus mixins."""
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


class Manual:
    PROFILES = {
        "1.21.1": {"allthetweaks": (9047119, "2.12.1"), "xycraft_core": (6872525, "0.7.53")},
        "26.1.2": {"allthetweaks": (10151909, "3.2.0")},
    }
    FRAMES = FRAMES | {"pack-creative-labels", "pack-creative-secondary"}
    CHECKS = (CHECKS - {"creative-auto-focus"}) | {
        "pack-creative-manual-focus", "pack-creative-no-input", "pack-creative-inventory-key",
        "pack-creative-oak", "pack-creative-tab-labels"
    }

    @staticmethod
    def stage(version, game):
        pins = Manual.PROFILES[version]
        lock = pack.read_lock("atm10" if version == "1.21.1" else "atm11")
        files = [next(f for f in lock["files"] if f["file"] == file) for file, _ in pins.values()]
        for entry in files:
            pack.download(entry, game)
        return lock["neoforge"], {mod: release for mod, (_, release) in pins.items()}, {"files": files}
