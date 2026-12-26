"""Witchery’s standalone screens and held-quill selector on NeoForge."""
from .witchery import PROFILES, SCREENS, stage

PAGES = {
    "magic-abilities": "dev.sterner.witchery.client.AbilitySelectionScreen",
    "magic-hud": SCREENS + "HudEditorScreen",
    "magic-twig": SCREENS + "SymbologyDrawScreen",
    "magic-quill": SCREENS + "SigilVariantScreen",
    "magic-tarot": "dev.sterner.witchery.client.tarot.TarotReadingScreen",
}
PAGES["magic-drawn"] = PAGES["magic-tarot"]
FRAMES = set(PAGES)
CHECKS = {name + suffix for name in PAGES if name != "magic-drawn"
          for suffix in ("-open", "-close", "-server")} | {"magic-drawn"}
