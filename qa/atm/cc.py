"""Both ATM10 candidates together, plus individual publisher releases on every SIU target."""
import json
from pathlib import Path
from urllib.parse import unquote, urlsplit
from zipfile import ZipFile

from . import fabric, pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
OVERRIDE = "cc-tweaked-1.21.1-forge-1.120.2.jar"
# The default 1.21.1 NeoForge profile reproduces the actual pack.
PROFILES = ("ccnext-1.21.1", *(f"cc-{version}" for version in PINS))


BLOCKS = {
    "cc-printer": "computercraft:printer",
    "cc-disk": "computercraft:disk_drive",
    "cc-computer": "computercraft:computer_normal",
    "cc-advanced": "computercraft:computer_advanced",
    "cc-turtle": "computercraft:turtle_advanced",
    "cc-command": "computercraft:computer_command",
    "cc-basic-turtle": "computercraft:turtle_normal",
}
PACK_BLOCKS = {name: BLOCKS[name] for name in ("cc-printer", "cc-disk", "cc-turtle")}
ITEMS = {
    "cc-pocket": "computercraft:pocket_computer_normal",
    "cc-pocket-advanced": "computercraft:pocket_computer_advanced",
    "cc-offhand": "computercraft:pocket_computer_normal",
    "cc-lectern": "computercraft:pocket_computer_advanced",
    "cc-page": "computercraft:printed_page",
    "cc-pages": "computercraft:printed_pages",
    "cc-book": "computercraft:printed_book",
    "cc-reader": "computercraft:printed_book",
}
POCKETS = {label for label, item in ITEMS.items() if "pocket" in item}
MULTIPAGE = ITEMS.keys() - POCKETS - {"cc-page"}
TURTLE_FRAMES = {"cc-turtle-pointer", "cc-turtle-selected", "cc-turtle-equipped"}
PRINTER_FRAMES = {"cc-printer-printing", "cc-printer-complete"}
FRAMES = {*BLOCKS, *ITEMS, *PRINTER_FRAMES, *TURTLE_FRAMES, "cc-basic-turtle-equipped", "cc-pointer", "cc-upload", "cc-upload-warning", "cc-lectern-pointer",
          *(label + "-typed" for label in POCKETS),
          *(label + "-second" for label in MULTIPAGE)}
PACK_CHECKS = {"cc-printer-paper", "cc-printer-ink", "cc-printer-produced", "cc-printer-collected",
               "cc-printer-reject-output", "cc-disk-media", "cc-disk-held", "cc-printer-restored", "cc-disk-restored",
               "cc-turtle-echo", "cc-turtle-return", "cc-turtle-storage", "cc-turtle-pointer-server",
               "cc-turtle-quick-transfer", "cc-turtle-upgrades"}
CHECKS = {*PACK_CHECKS, "cc-pointer-server", "cc-upload-resumed", "cc-upload-server", "cc-lectern-same-cell",
          "cc-basic-turtle-storage", "cc-basic-turtle-quick-transfer", "cc-basic-turtle-upgrades"}
CHECKS.update(name + suffix for name in BLOCKS.keys() - PACK_BLOCKS.keys()
              for suffix in ("-echo", "-return"))
CHECKS.update(label + suffix for label in ITEMS for suffix in ("-owner", "-return"))
CHECKS.update(label + "-echo" for label in POCKETS)
CHECKS.update(label + "-page" for label in MULTIPAGE)


def release(version, loader, game):
    pin = PINS[version][loader]
    artifact = fabric.artifact(pin, game)
    if loader == "forge":
        runtime = "47.4.0"
    elif version in ("1.21.1", "26.1.2"):
        # Use the same pack loaders as ReFoxed. CC needs at least 21.1.265 on
        # 1.21.1 and accepts [26.1.2.29-beta,26.2) on the ATM11 target.
        runtime = pack.read_lock("atm10" if version == "1.21.1" else "atm11")["neoforge"]
    else:
        target, = (t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                   if t["minecraft"] == version and t["loader"] == loader)
        runtime = target["qa_runtime"]["neoforge"]
    return runtime, {"computercraft": pin["version"]}, {"release": pin, "artifacts": [artifact]}


def verify_source(report, mc, loader):
    # Verify the code actually defining the screen, including the ATM10
    # duplicate and intermediary-to-named Fabric remaps.
    source = unquote(urlsplit(report["ccCodeSource"]).path)
    if loader == "fabric" and mc.startswith("1."):
        path = Path(source)
        if path.parent.name != "processedMods" or fabric.metadata(path) != ("computercraft", PINS[mc][loader]["version"]):
            raise RuntimeError("Unexpected remapped CC code source " + source)
        return
    atm10 = (mc == "1.21.1" and loader == "neoforge"
             and report["loadedMods"]["computercraft"] == "1.120.2")
    filename = OVERRIDE if atm10 else PINS[mc][loader]["filename"]
    # ModLauncher union URLs end in a percent-encoded #index!/ suffix.
    if Path(source.partition("#")[0].partition("!")[0]).name != filename:
        raise RuntimeError("Unexpected CC code source " + source)


def stage(game):
    lock = pack.read_lock("atm10")
    original, = (f for f in lock["files"] if f["project"] == 282001)
    pack.download(original, game)
    export = lock["export"]
    override = "mods/" + OVERRIDE
    pack.download(export, game.parent)
    with ZipFile(game.parent / export["path"]) as archive:
        with (game / override).open("xb") as out:
            out.write(archive.read("overrides/" + override))
    return lock["neoforge"], {"computercraft": lock["expectedModules"]["computercraft"]}, {
        "manifest": original, "export": export, "override": override,
    }
