"""Lootr storage must still be visibly open after the native opener recount."""

from . import pack


PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
KINDS = ("chest", "barrel")
FRAMES = {"loot-" + kind + suffix for kind in KINDS for suffix in ("", "-reopened")}
CHECKS = {"loot-" + kind + "-" + suffix for kind in KINDS for suffix in (
    "captured-session", "menu", "first-open", "first-closed", "reopen", "reopen-open", "reopen-closed",
    "cursor", "persisted", "client-marker", "session-closed")}


def blocks(version):
    prefix = "lootr:lootr_" if version == "1.21.1" else "lootr:"
    return {"loot-" + kind: prefix + kind for kind in KINDS}


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pin = next(entry for entry in lock["files"] if entry["project"] == 361276)
    pack.download(pin, game)
    release = "1.21.1-1.11.38.128" if version == "1.21.1" else "1.23.38.123"
    return lock["neoforge"], {"lootr": release}, {"source": PROFILES[version], "files": [pin]}
