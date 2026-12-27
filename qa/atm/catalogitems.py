"""Integrated or dedicated Creative tabs, variant text and player inventory handoff."""
from pathlib import Path

from . import carving, catalogfiles, corelib, fabric

PROFILES = tuple(corelib.PINS)
PROJECTS = {"connected-glass": "connectedglass", "factory-blocks": "factory_blocks",
            "laser-bridges-doors": "laserbridges"}
LIBRARIES = {"deimos-lib": "deimos", "fusion-connected-textures": "fusion"}
FRAMES = {mod + "-" + phase for mod in PROJECTS.values() for phase in ("category", "search", "placed")}
CHECKS = {mod + "-" + phase for mod in PROJECTS.values()
          for phase in ("contents", "item", "label", "pickup", "authority")}


def inputs(mc, loader):
    pins = catalogfiles.inputs(mc, loader, PROJECTS | LIBRARIES, {}, ("Shared", "Native"))
    core, = (item for item in corelib.PINS[mc][loader] if item["filename"].startswith("supermartijn642corelib-"))
    pins.append(dict(core, mod="supermartijn642corelib"))
    if mc in ("1.20.1", "1.21.1"):
        api = carving.PINS["reborn"][mc][loader]["architectury"]
        pins.append(dict(project_id=str(api["project"]), version_id=str(api["file"]), mod="architectury",
                         filename=Path(api["path"]).name, size=api["size"], sha512=api["sha512"],
                         release=api["release"], curseforge=True))
    return pins


def release(pin):
    parts = pin["filename"][:-4].split("-")
    if pin["mod"] == "connectedglass" and parts[1] == "1.1.14a":
        return "1.1.14+a"  # Metadata suffix differs from the published filenames.
    if pin["mod"] in ("deimos", "laserbridges", "factory_blocks"):
        return parts[-1]
    return pin.get("release", parts[1])


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {pin["mod"]: release(pin) for pin in files}
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
