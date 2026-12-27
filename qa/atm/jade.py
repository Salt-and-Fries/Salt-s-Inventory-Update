"""Standalone Jade releases. The pack pair and 26.3 NeoForge also use the BAT tooltip profiles."""
import json
from pathlib import Path

from . import fabric, landmarks

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
FABRIC = {"1.20.1": "8478743", "1.21.1": "8591528", "1.21.11": "7886760",
          "26.1.2": "8856979", "26.2": "8650785", "26.3": "9042194"}
FORGE = {"1.20.1": ("10373603", "11.13.4+forge"), "1.21.1": ("8591319", "15.10.6+neoforge"),
         "1.21.11": ("7938498", "21.1.7+neoforge"), "26.2": ("8755115", "26.2.10+neoforge")}
PROFILES = {mc: landmarks.PROFILES[mc] for mc in FORGE}
FRAMES = {"tooltips-category", "tooltips-search", "tooltips-advanced", "tooltips-jade", "tooltips-jade-advanced"}
CHECKS = {"tooltips-bound", "tooltips-snapshot", "tooltips-no-hit", "tooltips-jade-category", "tooltips-clean",
          "tooltips-tabs", "tooltips-jade-search",
          "tooltips-advanced-visible", "creative-tab-search-matches-hit"}
WORLD = {"jade-chest", "jade-off", "jade-on", "jade-expanded", "jade-clear"}
HUD_CHECKS = WORLD | {"jade-config", "jade-back", "jade-server"}


def screens(version, *, with_bat=False):
    screens = dict.fromkeys(WORLD, "")
    screens["jade-config"] = "snownee.jade.gui.HomeConfigScreen"
    if with_bat and version in ("1.21.1", "26.1.2"):
        screens.update(dict.fromkeys(("jade-inventory", "jade-inventory-switched"),
                                     "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
    if version not in ("1.20.1", "1.21.1"):
        screens["jade-pin"] = "snownee.jade.gui.PinScreen"
    return screens


def stage(version, game):
    file, release = FORGE[version]
    return PROFILES[version], {"jade": release}, {
        "source": "curseforge", "artifacts": [fabric.artifact(PINS[file], game)]}
