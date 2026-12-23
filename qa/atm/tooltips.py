"""Native and SIU creative catalog hovers using the pack versions of Better Advanced Tooltips and Jade."""

from . import pack


PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
FRAMES = {"tooltips-category", "tooltips-search", "tooltips-hidden", "tooltips-advanced",
          "tooltips-jade", "tooltips-jade-advanced"}
CHECKS = {"tooltips-bound", "tooltips-snapshot", "tooltips-no-hit", "tooltips-tab-color",
          "tooltips-advanced-visible", "tooltips-jade-category", "tooltips-jade-search", "tooltips-clean", "creative-tab-search-matches-hit"}


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pins = [entry for entry in lock["files"] if entry["project"] in (1637623, 324717)]
    for pin in pins:
        pack.download(pin, game)
    release = "2101.1.0-build.5" if version == "1.21.1" else "2601.1.0-build.11"
    jade = "15.11.0+neoforge" if version == "1.21.1" else "26.1.12+neoforge"
    return lock["neoforge"], {"betteradvancedtooltips": release, "jade": jade}, {"source": PROFILES[version], "files": pins}
