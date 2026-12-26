"""Cosmetic Armor alone on Forge, and alongside ATM10's equipment tabs on NeoForge."""
from . import aether, curios, pack


LEGACY = {"project": 237307, "file": 4600191, "path": "mods/cosmeticarmorreworked-1.20.1-v1a.jar",
          "size": 88752, "sha512": "85bd5946cbbed8fa4cf2d98b3001ea578a2c312a5844553b01c78365de50f319"
                                   "61cb1f21be187fccec36bdb4947cea3b0b131836df0ee0cbdb0a5ac30d4155f6"}
ORIGINAL = dict.fromkeys(("cosmetic-armor", "cosmetic-equipped", "cosmetic-hidden", "cosmetic-recovered"),
                         "lain.mods.cos.impl.client.gui.GuiCosArmorInventory")
ORIGINAL["cosmetic-native"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
FRAMES = {*ORIGINAL, "cosmetic-character", "cosmetic-creative"}
CHECKS = {"cosmetic-native-buttons", "cosmetic-launchers", "cosmetic-disabled", "cosmetic-enabled",
          "cosmetic-real-menu", "cosmetic-armor-full-title", "cosmetic-hit-targets", "cosmetic-denied-item", "cosmetic-denied-server",
          "cosmetic-return-denied",
          "cosmetic-equipped-server", "cosmetic-hide-server", "cosmetic-reopened", "cosmetic-show-server",
          "cosmetic-shift-held", "cosmetic-quick-transfer", "cosmetic-empty-cursor", "cosmetic-conserved",
          "cosmetic-creative-launcher", "cosmetic-survival", "cosmetic-death-drops", "cosmetic-respawn-clear",
          "cosmetic-recovered-server"}
POSITIONS = {"CosArmorGuiButton_Top": 68, "CosArmorToggleButton_Left": 60,
             "CosArmorCreativeGuiButton_Left": 96, "CosArmorCreativeGuiButton_Top": 40}


def stage(version, game):
    if version == "1.20.1":
        pack.download(LEGACY, game)
        return "47.4.0", {"cosmeticarmorreworked": "1.20.1-v1a"}, {"files": [LEGACY]}
    lock = pack.read_lock("atm10")
    if version != lock["minecraft"]:
        raise ValueError("Unknown Cosmetic Armor Reworked release")
    release = "1.21.1-v1-neoforge"
    pin, = [p for p in lock["files"] if p["path"] == f"mods/cosmeticarmorreworked-{release}.jar"]
    pack.download(pin, game)
    path = game / "config/cosmeticarmorreworked-client.toml"
    path.parent.mkdir(exist_ok=True)
    path.write_text("[Client]\n" + "".join(f"{key} = {value}\n" for key, value in POSITIONS.items()), encoding="utf-8")
    runtime, equipment, cloud = aether.stage(version, game)
    _, provider, slots = curios.resolve(version)
    for entry in slots["files"]:
        pack.download(entry, game)
    return runtime, {"cosmeticarmorreworked": release, "curios": provider, **equipment}, {
        "source": "atm10", "files": [pin, *cloud["files"], *slots["files"]], "positions": POSITIONS,
    }
