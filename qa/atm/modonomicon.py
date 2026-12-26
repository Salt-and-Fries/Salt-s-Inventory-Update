"""Publisher book navigation and a small reader/associated-item fixture."""

import json
from pathlib import Path

from . import pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
ROOT = "com.klikli_dev.modonomicon.client.gui.book."
FRAMES = {"book-overview", "book-entry"}
MATERIAL_FRAMES = {"sulfur-tooltip", "sulfur-jei"}
MATERIAL_CHECKS = {"sulfur-material", "sulfur-recipe", "sulfur-server", "sulfur-clearance"}
CHECKS = {"book-native", "book-reader", "book-back", "book-escape", "book-conservation"}


def screens(version, fabric=False):
    legacy = version == "1.20.1"
    entry = ROOT + ("BookContentScreen" if legacy else "entry.BookEntryDoublePageScreen")
    if fabric and not legacy:
        name = "MultiLayerScreen" if version in ("26.2", "26.3") else "FabricMultiLayerScreen"
        entry = "com.klikli_dev.modonomicon.gui." + name
    return {"book-overview": ROOT + ("BookOverviewScreen" if legacy else "node.BookParentNodeScreen"),
            "book-entry": entry}


def coverage(version):
    if version in ("26.1.2", "26.3"):
        return {"book-tooltip", "book-linked"}, {
            "book-hold-key", "book-associated", "book-release", "book-toggle-reserved", "book-remapped",
            "book-hold-reserved", "book-cancelled", "book-alt-restored",
        }
    return set(), set()


def stage(version, game, *, materials=True):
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
        projects = (388172, 238222, 1689768) if materials else (388172,)
        modules = ("geckolib", "jei", "mezz_config") if materials else ("geckolib",)
        files.extend(pin for pin in legacy["files"] if pin["project"] in projects)
        expected.update({name: legacy["mods"][name] for name in modules})
        expected["theurgy"] = "1.31.0"
    for pin in files:
        pack.download(pin, game)
    return runtime[version], expected, {"source": "curseforge", "files": files}

