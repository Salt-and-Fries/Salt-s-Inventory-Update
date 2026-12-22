"""TrashSlot with the exact Balm release from each pack."""
from . import pack


PROFILES = {
    "1.21.1": ("atm10", {"trashslot": "21.1.11", "balm": "21.0.68"}),
    "26.1.2": ("atm11", {"trashslot": "26.1.2.5", "balm": "26.1.2.16"}),
}
FRAMES = {"trashslot-native", "trashslot-inventory", "trashslot-stored", "trashslot-moved", "trashslot-toggle-hint"}
CHECKS = {"trashslot-original", "trashslot-visible", "trashslot-attachment-cursor", "trashslot-deposit-one", "trashslot-undo-one",
          "trashslot-deposit-all", "trashslot-undo-all", "trashslot-key", "trashslot-key-all",
          "trashslot-server-source-rejected", "trashslot-shift-held", "trashslot-disabled", "trashslot-reenabled",
          "trashslot-move", "trashslot-creative-hidden", "trashslot-restored", "trashslot-cold-open",
          "trashslot-position", "trashslot-saved-position", "trashslot-toggle-help", "trashslot-empty-icon"}


def stage(version, game):
    source, expected = PROFILES[version]
    lock = pack.read_lock(source)
    pins = {entry["path"]: entry for entry in lock["files"]}
    files = [pins[f"mods/{mod}-neoforge-{version}-{release}.jar"] for mod, release in expected.items()]
    for pin in files:
        pack.download(pin, game)
    return lock["neoforge"], expected, {"source": source, "files": files}
