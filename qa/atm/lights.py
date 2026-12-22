"""MalisisSwitches creative-only lamp previews in the exact ATM11 release."""

from . import pack


PROFILES = {"26.1.2": "atm11"}
FRAMES = {"lights-category", "lights-search", "lights-cycle"}
CHECKS = {"lights-bound", "lights-tab", "lights-result", "lights-pixel-change", "lights-restored",
          "creative-tab-search-matches-hit", "lights-clean"}


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pin = next(entry for entry in lock["files"] if entry["project"] == 1526106)
    pack.download(pin, game)
    return lock["neoforge"], {"malisisswitchesreborn": "1.0.13"}, {"source": PROFILES[version], "files": [pin]}
