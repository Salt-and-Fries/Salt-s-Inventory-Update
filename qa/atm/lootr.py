"""Lootr storage must still be visibly open after the native opener recount."""

import json
from pathlib import Path

from . import fabric, pack


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
PACKS = {"1.21.1": "atm10", "26.1.2": "atm11"}
RELEASES = {"1.20.1": "0.7.36.95", "1.21.1": "1.21.1-1.11.38.128",
            "1.21.11": "1.21.11-1.20.34.104", "26.1.2": "1.23.38.123",
            "26.2": "1.24.41.124", "26.3": "1.25.42.124"}
KINDS = ("chest", "barrel", "trapped_chest")
FRAMES = {"loot-" + kind + suffix for kind in KINDS for suffix in ("", "-reopened")}
CHECKS = {"loot-" + kind + "-" + suffix for kind in KINDS for suffix in (
    "captured-session", "menu", "first-open", "first-closed", "reopen", "reopen-open", "reopen-closed",
    "cursor", "persisted", "client-marker", "session-closed")}
CHECKS.update(f"loot-trapped_chest-{stage}-{state}-redstone"
              for stage in ("first", "reopen") for state in ("open", "closed"))


def blocks(version):
    prefix = "lootr:lootr_" if version.startswith("1.") else "lootr:"
    return {"loot-" + kind: prefix + kind for kind in KINDS}


def stage(version, game):
    if version not in PACKS:
        return fabric.stage_single_port(version, game, PINS[version], "lootr", RELEASES[version])
    lock = pack.read_lock(PACKS[version])
    pin = next(entry for entry in lock["files"] if entry["project"] == 361276)
    pack.download(pin, game)
    return lock["neoforge"], {"lootr": RELEASES[version]}, {"source": PACKS[version], "files": [pin]}
