"""Unlinked Construction Sticks with a two-block supply, an excluded neighbor and Undo."""
from zipfile import ZipFile
from . import catalogfiles, fabric

PROFILES = ("1.20.1", "1.21.11", "26.1.2", "26.2", "26.3")
OPTIONS = {"construction-open", "construction-horizontal", "construction-reopen"}
WORLD = {"construction-preview", "construction-place", "construction-undo"}
FRAMES = OPTIONS | WORLD
CHECKS = FRAMES | {"construction-setting-server", "construction-place-server", "construction-undo-server",
                   "construction-close", "construction-return"}


CHECKS.update(label + "-native" for label in OPTIONS)
CHECKS.update(label + "-world" for label in WORLD)


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    pin, = catalogfiles.inputs(mc, loader, {"construction-sticks": "constructionstick"}, {}, ("Native",))
    artifact = fabric.artifact(pin, game)
    with ZipFile(game / "mods" / pin["filename"]) as jar:
        version, = (line.split(": ", 1)[1] for line in jar.read("META-INF/MANIFEST.MF").decode().splitlines()
                    if line.startswith("Implementation-Version: "))
    return catalogfiles.runtime(mc, loader), {"constructionstick": "0.0NONE" if loader == "forge" else version}, {
        "artifacts": [artifact], "publishedVersion": version
    }
