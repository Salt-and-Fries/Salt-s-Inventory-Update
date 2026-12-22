"""Original and desktop Thaumometer hover behavior on a new research profile."""

from . import pack


PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
PORT = {"project": 1628024, "file": 9815157, "path": "mods/thaumaturge-1.21.1-NeoForge-1.1.1.jar", "size": 34016795,
        "sha512": "182f280b0efc2ec3b97dab0923e6e8b6cfc62db5c502becaec9983701affee78"
                  "c4aade417c36db14b5117ea8e3f70733899a61ffa080a557c0d1ba66a11b072e"}
NATIVE_FRAMES = {"scans-hover", "scans-learned", "scans-self"}
FRAMES = NATIVE_FRAMES | {"scans-storage", "scans-storage-hover", "scans-storage-learned"}
CHECKS = {"scans-no-cursor", "scans-interrupted", "scans-player-slot", "scans-player-server",
          "scans-model", "scans-storage-captured-session", "scans-menu-slot", "scans-storage-server",
          "scans-storage-session-closed", "scans-conservation"}


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pins = {entry["project"]: entry for entry in lock["files"]}
    files = [pins[309927], pins[936015], PORT if version == "1.21.1" else pins[1628024]]
    for pin in files:
        pack.download(pin, game)
    expected = {"lithostitched": "1.8.1", "curios": "9.6.1+1.21.1" if version == "1.21.1" else "15.0.1+26.1.2",
                "thaumaturge": "1.1.1" if version == "1.21.1" else "1.1.0"}
    return lock["neoforge"], expected, {"source": PROFILES[version], "files": files}
