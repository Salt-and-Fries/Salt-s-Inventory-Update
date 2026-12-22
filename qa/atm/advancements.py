"""The opt-in Better Advancements button on the exact ATM10 and ATM11 releases."""
from . import pack


PROFILES = {"1.21.1": ("atm10", "0.4.3.21"), "26.1.2": ("atm11", "0.6.0.76")}
FRAMES = {"advancements-native", "advancements-character", "advancements-moved", "advancements-tree"}
CHECKS = {"advancements-native-button", "advancements-native-hover", "advancements-single-tab",
          "advancements-tab-hover", "advancements-move", "advancements-right-click", "advancements-open",
          "advancements-populated", "advancements-return", "advancements-disabled",
          "advancements-reopen", "advancements-reenabled", "advancements-creative-hidden", "advancements-restored",
          "advancements-character-toggle", "advancements-inventory-resume", "advancements-inventory-toggle",
          "advancements-creative-resume", "advancements-creative-toggle"}


def stage(version, game):
    source, release = PROFILES[version]
    lock = pack.read_lock(source)
    filename = f"BetterAdvancements-NeoForge-{version}-{release}.jar"
    pin, = [entry for entry in lock["files"] if entry["path"] == "mods/" + filename]
    pack.download(pin, game)
    config = game / "config/betteradvancements-client.toml"
    config.parent.mkdir()
    config.write_text("addInventoryButton = true\n", encoding="utf-8")
    return lock["neoforge"], {"betteradvancements": release}, {
        "source": source, "files": [pin], "addInventoryButton": True,
    }
