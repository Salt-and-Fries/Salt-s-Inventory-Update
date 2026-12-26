"""Both Dis-Enchanting Table implementations, including the automatic menu."""
import json
from pathlib import Path

from . import fabric


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = {"1.20.1": "47.4.0", "1.21.1": "21.1.268", "26.1.2": "26.1.2.130", "26.3": "26.3.0.100"}
MOD = "disenchanting_table"
TABLE = MOD + ":disenchanting_table"
MANUAL = MOD + ":disenchanting_menu"
FRAMES = {"det-manual", "det-prepared", "det-full", "det-transferred", "det-cycle-ready", "det-cycle-collected"}
CHECKS = {"det-manual-captured-session", "det-manual-session-closed", "det-manual-route",
          "det-no-space", "det-output-conserved", "det-cycle-paid", "det-cycle-conserved"}


def blocks(version):
    return {"det-manual": TABLE, "det-auto": TABLE} if version.startswith("1.") else {"det-manual": TABLE}


def screen(version, loader, name):
    if version.startswith("1."):
        prefix = loader + ".com.cursee.disenchanting_table.client.gui.screens."
        return prefix + ("DisenchantingMenuScreen" if name == "det-manual" else "DisenchantingTableScreen")
    return "io.github.jason13official.disenchanting_table.impl.client.screen.DisEnchantingScreen"


def stage(version, game):
    loader = "forge" if version == "1.20.1" else "neoforge"
    expected = {MOD: "5.0.2" if version.startswith("1.") else "6.0.2", "monolib": "4.1.2"}
    return PROFILES[version], expected, {"source": "modrinth", "artifacts": [
        fabric.artifact(pin, game) for pin in PINS[version][loader]]}
