"""Publisher book navigation and a small reader/associated-item fixture."""

import json
from pathlib import Path

from . import pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
ROOT = "com.klikli_dev.modonomicon.client.gui.book."
FRAMES = {"book-overview", "book-entry"}
CHECKS = {"book-native", "book-reader", "book-back", "book-escape", "book-conservation"}


def screens(version):
    legacy = version == "1.20.1"
    return {"book-overview": ROOT + ("BookOverviewScreen" if legacy else "node.BookParentNodeScreen"),
            "book-entry": ROOT + ("BookContentScreen" if legacy else "entry.BookEntryDoublePageScreen")}


def coverage(version):
    if version in ("26.1.2", "26.3"):
        return {"book-tooltip", "book-linked"}, {"book-associated", "book-release"}
    return set(), set()


def stage(version, game):
    runtime = {"1.20.1": "47.4.0", "1.21.1": "21.1.268", "1.21.11": "21.11.42",
               "26.1.2": "26.1.2.130", "26.2": "26.2.0.95", "26.3": "26.3.0.119"}
    targets = PINS[version]
    guide = targets["forge" if version == "1.20.1" else "neoforge"]
    expected = {"modonomicon": guide["filename"].removesuffix(".jar").rsplit("-", 1)[1]}
    pins = [guide]
    if version == "1.20.1":
        pins.append(targets["theurgy"])
    files = [{"project": int(pin["project_id"]), "file": int(pin["version_id"]), "path": "mods/" + pin["filename"],
              "size": pin["size"], "sha512": pin["sha512"]} for pin in pins]
    if version == "1.20.1":
        legacy = json.loads(Path(__file__).with_name("occultism.json").read_bytes())[version]
        gecko, = [pin for pin in legacy["files"] if pin["project"] == 388172]
        files.append(gecko)
        expected.update(theurgy="1.31.0", geckolib=legacy["mods"]["geckolib"])
    for pin in files:
        pack.download(pin, game)
    return runtime[version], expected, {"source": "curseforge", "files": files}

