"""MalisisSwitches lamp previews, Power Linker and remote on Forge and NeoForge."""

import json
from pathlib import Path

from . import fabric, overlays, pack


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = (*PINS, "26.1.2")
CREATIVE = {"lights-category", "lights-search", "lights-cycle"}
SURVIVAL = {"lights-jei", "lights-jei-cycle", "lights-mode", "lights-count", "lights-position"}
FRAMES = CREATIVE | SURVIVAL
CHECKS = {"lights-bound", "lights-tab", "lights-result", "lights-pixel-change", "lights-restored",
          "creative-tab-search-matches-hit", "lights-clean", "lights-jei-colour", "lights-jei-held",
          "lights-jei-restored", "lights-devices-server"}


def stage(version, game):
    if version in PINS:
        runtime, expected, receipt = fabric.stage_single_port(
            version, game, PINS[version], "malisisswitchesreborn", "1.0.13")
        if version not in overlays.PACKS:
            _, browser, artifacts = overlays.locked_browser(version, game)
            expected.update(browser)
            receipt["artifacts"].extend(artifacts)
        # The 26.3 release requires NeoForge >= 26.3.0.102.
        return ("26.3.0.102" if version == "26.3" else runtime), expected, receipt
    lock = pack.read_lock("atm11")
    pin = next(entry for entry in lock["files"] if entry["project"] == 1526106)
    pack.download(pin, game)
    return lock["neoforge"], {"malisisswitchesreborn": "1.0.13"}, {"source": "atm11", "files": [pin]}
