"""Publisher structures whose interactive blocks delegate to Minecraft."""
import json
from pathlib import Path

from . import fabric, pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = {"1.20.1": "47.4.0", "1.21.1": "21.1.268", "1.21.11": "21.11.44",
            "26.1.2": "26.1.2.130", "26.2": "26.2.0.95", "26.3": "26.3.0.119"}
# Fabric and Forge-family distributions have different templates and metadata.
SHIPS = {"1.20.1": ("OS8tIX09", "st9shaM3"), "1.21.1": ("7556684", None),
         "1.21.11": ("7354054", "7522112"), "26.1.2": ("7806321", "7931473"),
         "26.2": ("8261571", "8274719"), "26.3": ("8890693", "8898350")}
BOOKS = ("mangrove-hut", "old-manor", "old-mansion", "ship-lectern")
BARRELS = ("manor-treasure", "nomad-barrel")
FRAMES = {*BOOKS, *BARRELS, "vagabond", "vagabond-pay"}
CHECKS = {label + "-" + step for label in BOOKS for step in ("open", "take", "server")}
CHECKS.update(label + "-" + step for label in BARRELS for step in ("open", "pick", "return", "server", "close"))
CHECKS.update("vagabond-" + step for step in (
    "open", "bridge", "down", "up", "next", "row", "select", "cost", "take", "store", "close", "server"))


def pins(version, *, fabric_port):
    structures = ("FkaSuQb0", "fTl6NfPL") if version == "1.20.1" else (
        ("8968053", "8968055") if version == "26.3" else ("8396883", "8396885"))
    ship = SHIPS[version][0 if fabric_port else 1]
    return [PINS[key] for key in ("9509145", *structures, ship)]


def stage(version, game):
    if version != "1.21.1":
        structory, towers = {"1.20.1": ("1.3.5", "1.0.7"), "26.3": ("1.3.18+26.3", "1.0.19+26.3")}.get(
            version, ("1.3.17", "1.0.17"))
        expected = {"explorify": "1.6.6", "structory": structory, "structory_towers": towers,
                    "illagerwarship": "1.0.1" if version == "1.20.1" else "1.0.0"}
        return PROFILES[version], expected, {"source": "publisher", "artifacts": [
            fabric.artifact(pin, game) for pin in pins(version, fabric_port=False)]}
    # The ATM10 export contains an older Towers release alongside this same ship.
    lock = pack.read_lock("atm10")
    files = {entry["project"]: entry for entry in lock["files"]}
    selected = [files[698309], files[636540], files[783522], files[1091632]]
    for entry in selected:
        pack.download(entry, game)
    expected = {"explorify": "1.6.6", "structory": "1.3.17", "structory_towers": "1.0.16", "illagerwarship": "1.0.1"}
    return lock["neoforge"], expected, {"source": "atm10", "files": selected}
