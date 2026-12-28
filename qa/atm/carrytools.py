"""Stateful tooltips after moving a packed barrel or spending time from a bottle."""
from . import building, catalogfiles, fabric

PROFILES = building.PROFILES
FRAMES = set()
CHECKS = set()
BOTTLE = {"time-full", "time-used"}
TAPE = {"parcel-item"}


def coverage(mc, loader):
    frames = {}
    checks = set()
    if loader != "fabric":
        frames.update(dict.fromkeys(("parcel-packed", "parcel-restored"), ""))
        frames.update(dict.fromkeys(TAPE, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
        checks.update(("parcel-equip", "parcel-crouch", "parcel-break", "parcel-place", "parcel-server"))
    if mc != "1.21.11":
        frames["time-accelerated"] = ""
        frames.update(dict.fromkeys(BOTTLE, "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
        checks.update(("time-equip", "time-crouch", "time-server"))
    checks.update(frames)
    checks.update(name + suffix for name in frames if frames[name] for suffix in ("-open", "-close"))
    return frames, checks


def inputs(mc, loader):
    projects = {}
    if mc != "1.21.11":
        projects["time-in-a-bottle"] = "tiab"
    if loader != "fabric":
        projects["packing-tape"] = "packingtape"
    return catalogfiles.inputs(mc, loader, projects, {})


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {pin["mod"]: pin["filename"][:-4].rsplit("-", 1)[1] for pin in files}
    if loader == "forge":
        expected["tiab"] = "4.1.1-mc1.20.1"
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
