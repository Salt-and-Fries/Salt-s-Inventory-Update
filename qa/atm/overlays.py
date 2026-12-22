"""Compare More Overlays' JEI match feedback with and without the desktop."""

from . import pack


PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
NATIVE_FRAMES = {"overlays-filter", "overlays-off"}
FRAMES = NATIVE_FRAMES | {"overlays-empty", "overlays-new-query", "overlays-chest", "overlays-storage"}
CHECKS = {"overlays-provider", "overlays-single", "overlays-double", "overlays-typed", "overlays-unfiltered",
          "overlays-change", "overlays-clear", "overlays-native-mode", "overlays-pick", "overlays-close", "overlays-model-tint",
          "overlays-storage-captured-session", "overlays-storage", "overlays-storage-session-closed"}


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    expected = ({"jei": "19.76.1.484", "mezz_config": "0.7.5", "moreoverlays": "1.24.2"} if version == "1.21.1"
                else {"jei": "29.54.0.123", "mezz_config": "0.7.6", "moreoverlays": "1.24.4"})
    files = []
    for project in (238222, 1689768, 391382):
        pin, = [f for f in lock["files"] if f["project"] == project]
        pack.download(pin, game)
        files.append(pin)
    return lock["neoforge"], expected, {"source": PROFILES[version], "files": files}
