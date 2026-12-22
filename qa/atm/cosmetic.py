"""Cosmetic Armor Reworked in ATM10, including the pack's four position overrides."""
from . import pack


FRAMES = {"cosmetic-native", "cosmetic-character", "cosmetic-equipped", "cosmetic-creative"}
CHECKS = {"cosmetic-native-buttons", "cosmetic-launchers", "cosmetic-disabled", "cosmetic-enabled",
          "cosmetic-real-menu", "cosmetic-armor-full-title", "cosmetic-hit-targets", "cosmetic-denied-item", "cosmetic-denied-server",
          "cosmetic-return-denied",
          "cosmetic-equipped-server", "cosmetic-hide-server", "cosmetic-reopened", "cosmetic-show-server",
          "cosmetic-shift-held", "cosmetic-quick-transfer", "cosmetic-empty-cursor", "cosmetic-conserved",
          "cosmetic-creative-launcher", "cosmetic-survival"}
POSITIONS = {"CosArmorGuiButton_Top": 68, "CosArmorToggleButton_Left": 60,
             "CosArmorCreativeGuiButton_Left": 96, "CosArmorCreativeGuiButton_Top": 40}


def stage(version, game):
    lock = pack.read_lock("atm10")
    if version != lock["minecraft"]:
        raise ValueError("Cosmetic Armor Reworked is only in ATM10")
    release = "1.21.1-v1-neoforge"
    pin, = [p for p in lock["files"] if p["path"] == f"mods/cosmeticarmorreworked-{release}.jar"]
    pack.download(pin, game)
    path = game / "config/cosmeticarmorreworked-client.toml"
    path.parent.mkdir()
    path.write_text("[Client]\n" + "".join(f"{key} = {value}\n" for key, value in POSITIONS.items()), encoding="utf-8")
    return lock["neoforge"], {"cosmeticarmorreworked": release}, {
        "source": "atm10", "files": [pin], "positions": POSITIONS,
    }
