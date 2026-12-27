"""Real Living Things cargo, both ground and mounted access, and invalidation."""
import json
from pathlib import Path

from . import fabric

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
CARGO = {"elephant", "elephant-loaded", "elephant-mounted"}
FRAMES = CARGO | {"elephant-player"}
CHECKS = {"elephant-" + step for step in (
    "spawn", "saddle", "equip", "chest", "crouch", "open", "inventory", "pick", "store", "verify",
    "distance", "close", "mount", "key", "kill", "dead", "invalidate")}


def stage(version, game):
    release = "2.3.1" if version == "1.20.1" else "2.3.2"
    return fabric.stage_single_port(version, game, PINS[version], "livingthings", f"{version}-{release}")
