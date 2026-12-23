"""Mahou Tsukai held Mystic Codes and the native inventory-only effect filter."""

from . import pack

PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
FRAMES = {"mahou-effects", "mahou-code", "mahou-scroll", "mahou-offhand"}
CHECKS = {"mahou-hidden", "mahou-source", "mahou-layout", "mahou-invalid", "mahou-conservation",
          "mahou-code-locked", "mahou-reopen-locked", "mahou-offhand-locked",
          "mahou-release", "mahou-persistence", "mahou-offhand-lock", "mahou-replacement"}


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pin, = [f for f in lock["files"] if f["project"] == 342543]
    pack.download(pin, game)
    release = "1.21.1-v1.36.31" if version == "1.21.1" else "26.1.2-v1.36.38"
    return lock["neoforge"], {"mahoutsukai": release}, {"source": PROFILES[version], "files": [pin]}
