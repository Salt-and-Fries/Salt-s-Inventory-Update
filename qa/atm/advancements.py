"""The opt-in Better Advancements button, including both pack releases."""
import json
from pathlib import Path

from . import fabric, pack


PACKS = {"1.21.1": ("atm10", "0.4.3.21"), "26.1.2": ("atm11", "0.6.0.76")}
PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
FRAMES = {"advancements-native", "advancements-character", "advancements-moved", "advancements-tree"}
CHECKS = {"advancements-native-button", "advancements-native-hover", "advancements-single-tab",
          "advancements-tab-hover", "advancements-move", "advancements-right-click", "advancements-open",
          "advancements-populated", "advancements-return", "advancements-disabled",
          "advancements-reopen", "advancements-reenabled", "advancements-creative-hidden", "advancements-restored",
          "advancements-character-toggle", "advancements-inventory-resume", "advancements-inventory-toggle",
          "advancements-creative-resume", "advancements-creative-toggle"}


def configure(game, loader):
    folder = game / "config"
    folder.mkdir(parents=True, exist_ok=True)
    if loader == "fabric":
        (folder / "betteradvancements.json").write_text('{"addInventoryButton":true}\n', encoding="utf-8")
    else:
        (folder / "betteradvancements-client.toml").write_text("addInventoryButton = true\n", encoding="utf-8")


def stage(version, game):
    if version not in PACKS:
        loader = "forge" if version == "1.20.1" else "neoforge"
        pin = PINS[version][loader]
        runtime = "47.4.0"
        if loader == "neoforge":
            target, = [t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                       if t["minecraft"] == version and t["loader"] == loader]
            runtime = target["qa_runtime"][loader]
        release = pin["filename"].removesuffix(".jar").rsplit("-", 1)[1]
        return runtime, {"betteradvancements": release}, {
            "source": "curseforge", "artifacts": [fabric.artifact(pin, game)], "addInventoryButton": True,
        }
    source, release = PACKS[version]
    lock = pack.read_lock(source)
    filename = f"BetterAdvancements-NeoForge-{version}-{release}.jar"
    pin, = [entry for entry in lock["files"] if entry["path"] == "mods/" + filename]
    pack.download(pin, game)
    return lock["neoforge"], {"betteradvancements": release}, {
        "source": source, "files": [pin], "addInventoryButton": True,
    }
