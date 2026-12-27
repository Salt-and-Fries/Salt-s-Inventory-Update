"""Structure lookups, wagon and shipwreck loot, and books from publisher templates."""
import json
from pathlib import Path

from . import carving, fabric, landmarks, pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = landmarks.PROFILES
FRAMES = {"wagon", "wreck", "wits-query", "wits-feedback"}
CHECKS = {"wits-open", "wits-query", "wits-submit", "wits-feedback", "wits-close"}
CHECKS.update(label + "-" + step for label in ("wagon", "wreck")
              for step in ("place", "open", "pick", "return", "close", "server"))


def extra(version, fabric_port):
    frames = set()
    checks = set()
    if version == "26.1.2" and not fabric_port:
        checks.add("tree-mangrove-backdrop")
    if version in ("1.20.1", "1.21.1") or (version == "26.1.2" and not fabric_port):
        frames.update(("pub-book", "pub-book-next", "pub-book-back", "tree-dungeons_arise"))
        checks.update(label + suffix for label in ("pub-book-next", "pub-book-back") for suffix in ("", "-server"))
        checks.update(("pub-book-open", "pub-book-take", "pub-book-server", "tree-dungeons_arise-selected"))
    if version in ("1.21.1", "26.3") or (version == "1.20.1" and fabric_port):
        frames.update(("castle-log", "castle-log-next"))
        checks.update(("castle-log-recover", "castle-log-collect", "castle-log-next", "castle-log-saved"))
    if version == "1.20.1" and fabric_port:
        frames.add("tree-mostructures")
        checks.add("tree-mostructures-selected")
    if version not in ("1.20.1", "1.21.1"):
        for entry in ("region", "structure") if version == "26.3" else ("region",):
            frames.add("litho-" + entry)
            checks.add("litho-" + entry + "-restore")
    return frames, checks


def pins(version, loader):
    result = PINS[version + "-" + loader].copy()
    if version in ("1.21.1", "26.3"):
        pin = carving.PINS["reborn"][version][loader]["architectury"]
        result.append({"project_id": str(pin["project"]), "version_id": str(pin["file"]),
                       "filename": Path(pin["path"]).name, "size": pin["size"], "sha512": pin["sha512"],
                       "mod": "architectury", "version": pin["release"], "curseforge": True})
    return result


def stage(version, game):
    files = []
    if version == "1.21.1":
        source = "atm10"
        expected = {"ctov": "3.6.4", "lithostitched": "1.8.1", "mostructures": "1.6.0+1.21.1",
                    "dungeons_arise": "2.1.68", "wits": "1.3.1", "architectury": "13.0.12"}
        projects = (623908, 936015, 378266, 442508, 909375, 419699)
    elif version == "26.1.2":
        source = "atm11"
        expected = {"lithostitched": "1.8.1", "dungeons_arise": "2.1.71", "wits": "1.4.3+26.1-neoforge"}
        projects = (936015, 442508, 909375)
    else:
        source, expected, projects = "publisher", {}, ()
    if projects:
        lock = {entry["project"]: entry for entry in pack.read_lock(source)["files"]}
        for project in projects:
            pack.download(lock[project], game)
            files.append(lock[project])
    releases = [] if version == "1.21.1" else pins(version, "forge" if version == "1.20.1" else "neoforge")
    expected.update({entry["mod"]: entry["version"] for entry in releases})
    return PROFILES[version], expected, {"source": source, "files": files,
                                         "artifacts": [fabric.artifact(pin, game) for pin in releases]}
