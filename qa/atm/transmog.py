"""Compare Transmog's real table and inventory appearance under all three render settings."""

import json
from pathlib import Path

from . import fabric, pack


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = {"1.20.1": "1.3.0+1.20", "1.21.1": "1.6.0", "1.21.11": "1.7.2",
            "26.1.2": "1.8.0", "26.2": "1.8.1", "26.3": "1.8.1"}
BLOCKS = {"transmog-table": "transmog:transmogrification_table"}
MODES = {"transmog-off", "transmog-world", "transmog-everywhere"}
TABLE_STATES = {"transmog-preview", "transmog-used", "transmog-reopen", "transmog-strip", "transmog-shift"}
FRAMES = MODES | set(BLOCKS) | TABLE_STATES
CHECKS = {"transmog-table-captured-session", "transmog-table-session-closed", "transmog-registered",
          "transmog-owner", "transmog-output-slot", "transmog-preview-server", "transmog-output-server", "transmog-return-server",
          "transmog-equipped-server", "transmog-recovered", "transmog-closed", "transmog-model-change",
          "transmog-persist-server", "transmog-strip-server", "transmog-target-sent", "transmog-target-server",
          "transmog-shift-server", "transmog-finish"}


def stage(version, game):
    if version == "26.1.2":
        lock = pack.read_lock("atm11")
        release, = [entry for entry in lock["files"] if entry["project"] == 848032]
        pack.download(release, game)
        return lock["neoforge"], {"transmog": PROFILES[version]}, {"source": "atm11", "files": [release]}
    runtime, expected, receipt = fabric.stage_single_port(version, game, PINS[version], "transmog", PROFILES[version])
    if version == "1.21.1":
        # A separate publisher port using the pack's loader, absent from ATM10.
        runtime = pack.read_lock("atm10")["neoforge"]
    if version == "26.3":
        runtime = "26.3.0.119"  # Required by Transmog 1.8.1 for 26.3.
    return runtime, expected, receipt
