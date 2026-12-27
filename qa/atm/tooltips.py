"""Native and SIU creative catalog hovers using the pack versions of Better Advanced Tooltips and Jade."""

from . import pack


PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11", "26.3": "neoforge"}
PACK_JADE = {"1.21.1": "15.11.0+neoforge", "26.1.2": "26.1.12+neoforge"}
FRAMES = {"tooltips-category", "tooltips-search", "tooltips-hidden", "tooltips-advanced", "tooltips-tags", "tooltips-components",
          "tooltips-jade", "tooltips-jade-advanced"}
CHECKS = {"tooltips-bound", "tooltips-snapshot", "tooltips-no-hit", "tooltips-tab-color",
          "tooltips-tabs",
          "tooltips-tags-visible", "tooltips-components-visible", "tooltips-alt-camera",
          "tooltips-alt-normal-camera", "tooltips-alt-empty-camera",
          "tooltips-advanced-visible", "tooltips-jade-category", "tooltips-jade-search", "tooltips-clean", "creative-tab-search-matches-hit"}


def stage(version, game):
    if version == "26.3":
        pins = [
            {"project": 1637623, "file": 9148628, "size": 37562,
             "path": "mods/better-advanced-tooltips-2603.1.1-build.13.jar",
             "sha512": "6b4854af1ab5c68c7ae09ad1a26af2dc725da3b4bd8a4ce5a3c94e32f76b3020"
                       "78812b2b2c1549858ba8d39f2a7deebedb9ebb72d368b2353124c2a6822eed1a"},
            {"project": 324717, "file": 9042207, "size": 1084541, "path": "mods/Jade-mc26.3-NeoForge-26.3.5.jar",
             "sha512": "32219fb2a8b004d027179bdf2707647be4c08ab374ca5204432d63601e7e4cbc"
                       "4f4574273289bb867a8afa476db63a69a5a0d08746e9bc134d52eb41489e3add"},
        ]
        for pin in pins:
            pack.download(pin, game)
        return "26.3.0.119", {"betteradvancedtooltips": "2603.1.1-build.13",
                              "jade": "26.3.5+neoforge"}, {"source": PROFILES[version], "files": pins}
    lock = pack.read_lock(PROFILES[version])
    pins = [entry for entry in lock["files"] if entry["project"] in (1637623, 324717)]
    for pin in pins:
        pack.download(pin, game)
    release = "2101.1.0-build.5" if version == "1.21.1" else "2601.1.0-build.11"
    return lock["neoforge"], {"betteradvancedtooltips": release, "jade": PACK_JADE[version]}, {"source": PROFILES[version], "files": pins}
