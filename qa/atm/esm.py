"""Extreme Sound Muffler. Use the exact client-only release in each pack."""
from . import pack


PROFILES = {
    "1.21.1": ("atm10", "4.07", "ExtremeSoundMuffler-4.07_NeoForge-1.21.1.jar"),
    "26.1.2": ("atm11", "4.04", "ExtremeSoundMuffler-4.04_NeoForge-26.1.jar"),
}
FRAMES = {"esm-native", "esm-character", "esm-moved", "esm-muffler", "esm-creative"}
CHECKS = {"esm-original-widget", "esm-native-hover", "esm-launcher-position", "esm-launcher-hover",
          "esm-dragging", "esm-drag-saved", "esm-reopened", "esm-persisted", "esm-open-muffler", "esm-dismiss",
          "esm-creative-offset", "esm-creative-drag", "esm-cancelled", "esm-survival-restored"}


def stage(version, game):
    source, release, filename = PROFILES[version]
    lock = pack.read_lock(source)
    pin, = [entry for entry in lock["files"] if entry["path"] == "mods/" + filename]
    pack.download(pin, game)
    return lock["neoforge"], {"extremesoundmuffler": release}, {"source": source, "files": [pin]}
