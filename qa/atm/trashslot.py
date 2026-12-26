"""TrashSlot with each pack's Balm runtime or a pinned release pair."""
import json
from pathlib import Path
from . import kitchen


PACKS = {
    "1.21.1": ("atm10", "21.1.11", "21.0.68"),
    "26.1.2": ("atm11", "26.1.2.5", "26.1.2.16"),
}
PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
FRAMES = {"trashslot-native", "trashslot-inventory", "trashslot-stored", "trashslot-moved", "trashslot-toggle-hint"}
CHECKS = {"trashslot-original", "trashslot-visible", "trashslot-attachment-cursor", "trashslot-deposit-one", "trashslot-undo-one",
          "trashslot-deposit-all", "trashslot-undo-all", "trashslot-key", "trashslot-key-all",
          "trashslot-server-source-rejected", "trashslot-shift-held", "trashslot-disabled", "trashslot-reenabled",
          "trashslot-move", "trashslot-creative-hidden", "trashslot-restored", "trashslot-cold-open",
          "trashslot-position", "trashslot-saved-position", "trashslot-toggle-help", "trashslot-empty-icon"}


def pins(mc, loader):
    return [PINS[mc][loader], kitchen.balm(mc, loader)]


def stage(version, game):
    return kitchen.stage_pair(version, game, "trashslot", PACKS, pins)
