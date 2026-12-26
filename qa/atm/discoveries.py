"""Vanilla discovery trees, generated containers and Moog's configuration screens."""
import json
from pathlib import Path

from . import fabric, landmarks

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = landmarks.PROFILES
# Each row is the Fabric port, Forge-family port and Nullscape distribution.
PORTS = {
    "1.20.1": ("10171251", "10471057", "5759138"),
    "1.21.1": ("10171257", "10171678", "7078265"),
    "1.21.11": ("10171266", "10171692", "7756060"),
    "26.1.2": ("10171268", "10171695", "8394599"),
    "26.2": ("10171270", "10171698", "8396846"),
    "26.3": ("10171272", "10171702", "9001762"),
}
TREES = {"tree-" + mod for mod in ("mns", "mes", "mvs", "mss", "nullscape")}
FRAMES = TREES | {"moogs-settings"}
CHECKS = {"tree-close", "moogs-return"} | {label + "-selected" for label in TREES}


def sites(version):
    labels = {"crimson-hall": "lectern", "warped-tower": "lectern", "sky-arena": "barrel"}
    if version == "1.20.1":
        labels["ender-spire"] = "barrel"
    else:
        labels["bloody-mary"] = "lectern"
    if version == "26.3":
        labels["crashed-ship"] = "brewing_stand"
    return labels


def pins(version, *, fabric_port):
    fabric_id, forge_id, nullscape = PORTS[version]
    if version == "1.20.1":
        data = ["10213775", "10063432", "10063017", "10063010"]
    else:
        data = ["10471703", "10171327", "10171333", "10171328"]
    if version == "1.21.1" and not fabric_port:
        data[0] = "10217180"  # ATM10 pins the preceding Nether build.
        data.append("10271212")  # Cloth Config opens the full editor.
    return [PINS[key] for key in [fabric_id if fabric_port else forge_id, nullscape, *data]]


def stage(version, game):
    legacy = version == "1.20.1"
    expected = {"moogs_structures": "4.1.2" if legacy else "4.1.1",
                "nullscape": {"1.20.1": "1.2.8", "1.21.1": "1.2.14", "1.21.11": "1.2.16",
                              "26.3": "2.0.1+26.3"}.get(version, "1.2.20"),
                "mns": "3.2.0" if legacy else "3.2.2", "mes": "2.2.0" if legacy else "2.2.1",
                "mvs": "5.2.0" if legacy else "5.2.1", "mss": "2.3.0" if legacy else "2.3.1"}
    if version == "1.21.1":
        expected.update(mns="3.2.1", cloth_config="15.0.166")
    return PROFILES[version], expected, {"source": "publisher", "artifacts": [
        fabric.artifact(pin, game) for pin in pins(version, fabric_port=False)]}
