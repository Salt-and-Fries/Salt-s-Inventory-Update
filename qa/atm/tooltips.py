"""Native and SIU creative catalog hovers using the two exact Better Advanced Tooltips releases."""

from . import pack


PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
FRAMES = {"tooltips-category", "tooltips-search", "tooltips-hidden", "tooltips-advanced"}
CHECKS = {"tooltips-bound", "tooltips-snapshot", "tooltips-no-hit", "tooltips-tab-color",
          "tooltips-advanced-visible", "tooltips-clean", "creative-tab-search-matches-hit"}


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pin, = [entry for entry in lock["files"] if entry["project"] == 1637623]
    pack.download(pin, game)
    release = "2101.1.0-build.5" if version == "1.21.1" else "2601.1.0-build.11"
    return lock["neoforge"], {"betteradvancedtooltips": release}, {"source": PROFILES[version], "files": [pin]}
