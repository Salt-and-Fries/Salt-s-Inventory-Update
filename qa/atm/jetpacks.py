"""Compare the Forge family and the separately maintained Fabric port."""
from . import catalogfiles, catalogitems, fabric

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
CREATIVE, CHECKS = catalogitems.transfers(("jet",))
ARMOR = {"jet-equipped", "jet-settings", "jet-returned"}
HUD = {"jet-idle", "jet-engine", "jet-hover", "jet-stop", "jet-clear"}
FRAMES = CREATIVE | ARMOR | HUD
CHECKS.update(ARMOR | HUD | {"jet-server", "jet-restored", "jet-clean"})


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    pins = catalogfiles.inputs(mc, loader, {"iron-jetpacks": "ironjetpacks", "cucumber": "cucumber"},
                               {}, ("Shared", "Native"))
    expected = {p["mod"]: p["filename"][:-4].rsplit("-", 1)[1] for p in pins}
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(p, game) for p in pins]}


def port(mc):
    pins = catalogfiles.inputs(mc, "fabric", {"iron-jetpacks-fabric": "iron-jetpacks"}, {}, ("Native",))
    for project, release, filename, digest in (fabric.ARCHITECTURY, fabric.CLOTH_CONFIG):
        pins.append(dict(project_id=project, version_id=release, filename=filename, sha512=digest))
    return pins
