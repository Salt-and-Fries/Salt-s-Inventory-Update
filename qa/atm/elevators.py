"""Elevator options, publisher movement keys and Dyenamics' shared shulker menu."""

import json
from pathlib import Path

from . import fabric, landmarks

PROFILES = landmarks.PROFILES
PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
FABRIC = {"1.21.1": "5552108", "1.21.11": "7404702", "26.1.2": "9738051", "26.2": "8288453", "26.3": "9118239"}
FORGE = {"1.20.1": ("9635495", "1.20.1-1.9.2-forge"), "1.21.1": ("6199696", "1.21.1-1.11.4"),
         "1.21.11": ("7404698", "1.21.11-1.15.0"), "26.1.2": ("9738049", "26.1.2-1.16.4"),
         "26.2": ("8288454", "26.2-1.16.4"), "26.3": ("9118236", "26.3-1.16.6")}
AMBER = {"1.20.1": ("5353528", "6755420", "3.2.0", "1.9.3"),
         "1.21.1": ("9011797", "7204108", "3.5.0", "2.2.2"),
         "26.1.2": ("9012945", "9919437", "3.5.0", "3.0.0")}
WHITE = "elevatorid:elevator_white"
COLORED = "dyenamicsandfriends:elevatorid_amber_elevator"
PAGES = ("open", "direction", "arrow", "facing", "reset", "reopen", "disable")
FRAMES = {"lift-tab", "lift-up", "lift-down", *("lift-" + page for page in PAGES)}
CHECKS = {"lift-tab", "lift-up", "lift-down", "lift-up-server", "lift-down-server", "lift-camo", "lift-reset-server", "lift-server",
          *("lift-" + page for page in PAGES)}
CARGO = {"amber-box", "amber-box-loaded", "amber-box-reopen"}
AMBER_FRAMES = {*CARGO, *("amber-" + page for page in PAGES)}
AMBER_CHECKS = {"amber-camo", "amber-server", "amber-reset-server", "amber-box-split", "amber-box-server", "amber-box-reopen",
                *("amber-" + page for page in PAGES)}


def fabric_pins(version):
    if version == "1.21.11":
        config = PINS["7337130"]
    else:
        version_id, filename, digest = (fabric.CONFIG_PORT if version == "1.21.1" else fabric.MCJTY_CONFIG)[version]
        config = dict(project_id="ohNO6lps", version_id=version_id, filename=filename, sha512=digest)
    return [PINS[FABRIC[version]], config]


def stage(version, game):
    file, release = FORGE[version]
    expected = {"elevatorid": release}
    files = [PINS[file]]
    if version in AMBER:
        base, extra, base_release, extra_release = AMBER[version]
        expected.update(dyenamics=version + "-" + base_release, dyenamicsandfriends=version + "-" + extra_release)
        files.extend([PINS[base], PINS[extra]])
    return PROFILES[version], expected, {"source": "curseforge", "artifacts": [fabric.artifact(pin, game) for pin in files]}
