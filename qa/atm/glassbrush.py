"""Glassential Renewed creative catalog and the survival glass painter."""
from . import building, catalogfiles, catalogitems, fabric

PROFILES = building.PROFILES
FRAMES, CHECKS = catalogitems.transfers(["glass-block"])
PAINT = {name: "com.github.bigenergy.glassential.client.gui.GlassPainterScreen"
         for name in ("brush-tuning", "brush-changed", "brush-restored", "brush-cancelled")}


def coverage(is_fabric):
    screens = dict.fromkeys(FRAMES, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen")
    checks = CHECKS.copy()
    if not is_fabric:
        frames, extra = catalogitems.transfers(("glass-brush", "glass-decor"))
        screens.update(dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"))
        screens.update(PAINT)
        screens["brush-painted"] = ""
        checks.update(extra)
        checks.update(PAINT)
        checks.update(("panel-select", "panel-place", "brush-held", "brush-save", "brush-escape",
                       "brush-close", "brush-painted", "brush-server"))
    return screens, checks


def inputs(mc, loader):
    return catalogfiles.inputs(mc, loader, {"glassential-renewed": "glassential",
                                            "fusion-connected-textures": "fusion"}, {}, ("Native",))


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {pin["mod"]: (pin["filename"][:-4].rsplit("-", 1)[1] if pin["mod"] == "glassential"
                             else catalogitems.release(pin)) for pin in files}
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
