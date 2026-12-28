"""Roots Classic's Runic Tablet. The book, group and research page are client screens."""
from . import catalogfiles, fabric

RELEASES = {"1.20.1": "1.4.2", "1.21.1": "1.21.1-1.5.10", "26.1.2": "26.1.2-1.6.7", "26.3": "26.3-1.7.1"}
PROFILES = tuple(RELEASES)
FLIB = {"project_id": "FAUSd09K", "version_id": "CDihtEoy", "filename": "flib-1.20.1-0.0.16.jar",
        "sha512": "d4069f37c1d8c80bc32d1d6977db418f7bd7f6a14ab1d22b9a5a49050ff92d03"
                  "b4c5f7334ac4d79796c703ae72d5111bfd1d10d53ae6b1c70a30188f1c99ceae"}
INDEX = {"roots-index", "roots-group", "roots-back", "roots-reopen"}
PAGES = {"roots-materials", "roots-next", "roots-previous"}
FRAMES = INDEX | PAGES
CHECKS = FRAMES | {"roots-return", "roots-closed", "roots-server"} | {name + "-native" for name in FRAMES}


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = catalogfiles.inputs(mc, loader, {"roots-classic": "rootsclassic"}, {}, ("Native",))
    expected = {"rootsclassic": RELEASES[mc]}
    if loader == "forge":
        files.append(FLIB)
        expected["flib"] = "0.0.16"
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
