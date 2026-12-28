"""Crystalix keyboard and radial controls, including the shared Sathlib picker in ATM11."""
from . import catalogfiles, catalogitems, fabric

VERSIONS = {"1.20.1": "1.3.5", "1.21.1": "3.0.3", "26.1.2": "4.1.1"}
PROFILES = tuple(VERSIONS)
FRAMES, CHECKS = catalogitems.transfers(("crystalix",))


def controls(mc):
    if mc == "1.20.1":
        return {x: "" for x in ("wand-shadeless", "wand-reinforced", "wand-light", "wand-ghost", "wand-creative-light")}
    base = "dev.satherov.crystalix.client."
    latest = mc == "26.1.2"
    radial = base + ("screen.CXRadialScreen" if latest else "renderer.RadialMenuScreen")
    picker = base + ("screen.CXColorScreen" if latest else "renderer.ColorPickerScreen")
    screens = {"wand-radial": radial, "wand-focus": radial, "wand-color": picker,
               "wand-tint": picker, "wand-reopen": picker}
    if latest:
        screens.update(dict.fromkeys(("glow-color", "glow-tint", "glow-reopen"),
                                    "dev.satherov.luminax.client.screen.LXColorScreen"))
        screens["glow-switch"] = ""
    return screens


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    projects = {"crystalix": "crystalix"}
    expected = {"crystalix": VERSIONS[mc]}
    if mc == "26.1.2":
        projects["luminax"] = "luminax"
        expected.update(luminax="2.0.1", sathlib="1.1.0")
    pins = catalogfiles.inputs(mc, loader, projects, {}, ("Native",))
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in pins]}
