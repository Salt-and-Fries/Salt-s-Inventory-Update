"""Stateful tooltips after moving a packed barrel or spending time from a bottle."""
from . import building, catalogfiles, fabric, pack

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


def stage(mc, game, *, atm11=False):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    if atm11:
        pins = {str(p["project"]): p for p in pack.read_lock("atm11")["files"]}
        for entry in files:
            pin = pins[entry["project_id"]]
            entry.update(version_id=str(pin["file"]), filename=pin["path"].rsplit("/", 1)[-1],
                         size=pin["size"], sha512=pin["sha512"])
    expected = {pin["mod"]: pin["filename"][:-4].rsplit("-", 1)[1] for pin in files}
    if loader == "forge":
        expected["tiab"] = "4.1.1-mc1.20.1"
    runtime = "26.1.2.130" if atm11 else catalogfiles.runtime(mc, loader)
    return runtime, expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}


class Pack:
    PROFILES = ("26.1.2",)
    FRAMES = FRAMES
    CHECKS = CHECKS

    @staticmethod
    def stage(mc, game):
        return stage(mc, game, atm11=True)
