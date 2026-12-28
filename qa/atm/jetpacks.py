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
    # The Fabric port still uses the standalone Auto Config API, in addition to Cloth.
    pins.append(dict(project_id="373261", version_id="3668220", filename="autoconfig1u-3.4.0.jar",
                     size=245894, curseforge=True,
                     sha512="c766ca4288c82e9bcda976775a0132e0e970a0094d6ed62e447df7922a4b9b84"
                            "234254315849bce0e159735e534e63c6ade24b5ef44ac97479a92651939dda18"))
    return pins
