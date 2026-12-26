"""Mahou Tsukai held Mystic Codes and the native inventory-only effect filter."""

from . import pack

PROFILES = {"1.20.1": "forge", "1.21.1": "atm10", "26.1.2": "atm11"}
FRAMES = {"mahou-effects", "mahou-code", "mahou-scroll", "mahou-offhand"}
CHECKS = {"mahou-hidden", "mahou-source", "mahou-layout", "mahou-invalid", "mahou-conservation",
          "mahou-code-locked", "mahou-reopen-locked", "mahou-offhand-locked",
          "mahou-release", "mahou-persistence", "mahou-offhand-lock", "mahou-replacement"}


def stage(version, game):
    if version == "1.20.1":
        pin = {"project": 342543, "file": 7168950, "path": "mods/mahoutsukai-1.20.1-v1.34.81.jar", "size": 4442849,
               "sha512": "b0c3887e9386fb655facfade803ce6f9f4b58b7753296d8f990c88a65dd1edee"
                         "9071c13a1032699bf19422fb22aef985aa393283b3468e556de8a739bc8a1d68"}
        pack.download(pin, game)
        return "47.4.0", {"mahoutsukai": "1.20.1-v1.34.81"}, {"files": [pin]}
    lock = pack.read_lock(PROFILES[version])
    pin, = [f for f in lock["files"] if f["project"] == 342543]
    pack.download(pin, game)
    release = "1.21.1-v1.36.31" if version == "1.21.1" else "26.1.2-v1.36.38"
    return lock["neoforge"], {"mahoutsukai": release}, {"source": PROFILES[version], "files": [pin]}
