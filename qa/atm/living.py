"""Real Living Things cargo, both ground and mounted access, and invalidation."""
import json
from pathlib import Path

from . import fabric, patchouli

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
CARGO = {"elephant", "elephant-loaded", "elephant-mounted"}
FRAMES = CARGO | {"elephant-player", "blaze-hud", "blaze-gear", "blaze-clear", "living-lexicon"}
CHECKS = {"elephant-" + step for step in (
    "spawn", "saddle", "equip", "chest", "crouch", "open", "inventory", "pick", "store", "verify",
    "distance", "close", "mount", "key", "kill", "dead", "invalidate")}
CHECKS.update({"blaze-hud", "blaze-gear", "blaze-clear", "living-book-equip", "living-lexicon", "living-book-return"})


def stage(version, game):
    if version == "1.21.1":
        runtime, expected, receipt = patchouli.stage(version, game)
        expected["livingthings"] = "1.21.1-2.3.2"
        return runtime, expected, {"source": "atm10", "files": receipt["files"],
                                   "artifacts": [fabric.artifact(PINS[version]["neoforge"], game)]}
    release = "2.3.1" if version == "1.20.1" else "2.3.2"
    return fabric.stage_single_port(version, game, PINS[version], "livingthings", f"{version}-{release}")
