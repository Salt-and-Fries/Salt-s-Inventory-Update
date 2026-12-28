"""Exercise Occulted Jars' in-world and held-item UI with the ATM11 Occultism and Jade releases."""
from . import catalogfiles, catalogitems, fabric, occultism, pack, tooltips

PROFILES = ("26.1.2",)
FRAMES = set()
CHECKS = {"jar-place", "jar-loaded", "jar-start", "jar-running", "jar-output", "jar-restored", "jar-server"}


def coverage(mc):
    frames, checks = catalogitems.transfers(("jar-block",))
    views = dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen")
    for phase in ("item", "gem", "collected"):
        views["jar-" + phase] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
    for phase in ("empty", "loaded", "running", "restored"):
        views["jar-" + phase] = ""
    return views, checks


def stage(mc, game):
    runtime, expected, receipt = occultism.stage(mc, game)
    jade, = (p for p in pack.read_lock("atm11")["files"] if p["project"] == 324717)
    pack.download(jade, game)
    receipt["files"].append(jade)
    expected.update(jade=tooltips.PACK_JADE[mc], occultedjars="1.1.0")
    pin, = catalogfiles.inputs(mc, "neoforge", {"occulted-jars": "occultedjars"}, {})
    receipt["artifacts"] = [fabric.artifact(pin, game)]
    return runtime, expected, receipt
