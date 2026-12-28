"""Compare generator tiers on the hotbar and Tree Tap's separate Jade readout in the world."""
from . import catalogfiles, catalogitems, fabric, jade, pack, tooltips

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
FRAMES = set()
CHECKS = {"harvest-stowed", "harvest-server"}


def coverage(mc):
    names = [] if mc == "26.1.2" else ["harvest-tap"]
    if mc != "1.20.1":
        names.extend(("harvest-stone", "harvest-diamond"))
    frames, checks = catalogitems.transfers(names)
    views = dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen")
    for name in names:
        views[name + "-inspect"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        checks.add(name + "-inspect")
    if mc != "26.1.2":
        views["harvest-overlay"] = ""
        checks.update(("harvest-place", "harvest-overlay"))
    return views, checks


def stage(mc, game):
    projects = {}
    if mc == "1.20.1":
        runtime, expected, receipt = jade.stage(mc, game)
    else:
        source = tooltips.PROFILES[mc]
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        files = [p for p in lock["files"] if p["project"] == 324717]
        for pin in files:
            pack.download(pin, game)
        receipt = {"files": files, "source": source, "artifacts": []}
        projects["cobblegen-galore"] = "cobblegengalore"
        expected = {"jade": tooltips.PACK_JADE[mc], "cobblegengalore": mc + "-0.2.9"}
    if mc != "26.1.2":
        projects["treetap"] = "treetap"
        expected["treetap"] = "1.20.1-0.5.0" if mc == "1.20.1" else "1.21.1-0.4.6"
    pins = catalogfiles.inputs(mc, "forge" if mc == "1.20.1" else "neoforge", projects, {})
    receipt["artifacts"].extend(fabric.artifact(pin, game) for pin in pins)
    return runtime, expected, receipt
