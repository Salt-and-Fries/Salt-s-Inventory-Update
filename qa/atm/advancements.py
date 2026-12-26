"""The opt-in Better Advancements button, including both pack releases."""
import json
from pathlib import Path

from . import attributes, curios, fabric, pack


PACKS = {"1.21.1": ("atm10", "0.4.3.21"), "26.1.2": ("atm11", "0.6.0.76")}
PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
FRAMES = {"advancements-native", "advancements-character", "advancements-moved", "advancements-tree"}
CHECKS = {"advancements-single-tab",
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
        release = pin["filename"].removesuffix(".jar").rsplit("-", 1)[1]
        if loader == "forge":
            runtime, expected, receipt = fabric.stage_single_port(
                version, game, PINS[version], "betteradvancements", release)
        else:
            # These releases have Curios but no Apothic Attributes fixture.
            assets = {version: (int(pin["version_id"]), pin["size"], pin["sha512"])}
            runtime, provider, receipt = curios.resolve(version, int(pin["project_id"]), pin["filename"], assets)
            for entry in receipt["files"]:
                pack.download(entry, game)
            expected = {"betteradvancements": release, "curios": provider}
        return runtime, expected, {**receipt, "addInventoryButton": True}
    source, release = PACKS[version]
    lock = pack.read_lock(source)
    filename = f"BetterAdvancements-NeoForge-{version}-{release}.jar"
    pin, = [entry for entry in lock["files"] if entry["path"] == "mods/" + filename]
    # Exercise the opt-in tab next to the pack's left and upper panels.
    # The normal full-pack profiles keep the player's original settings.
    runtime, expected, receipt = attributes.stage(version, game)
    _, provider, equipment = curios.resolve(version)
    expected.update(betteradvancements=release, curios=provider)
    for extra in (pin, *equipment["files"]):
        pack.download(extra, game)
        receipt["files"].append(extra)
    return runtime, expected, {**receipt, "addInventoryButton": True}
