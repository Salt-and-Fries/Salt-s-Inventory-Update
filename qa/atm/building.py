"""Creative pickup, Measurements box lifecycle, Additional Lights wand and Bridging assist."""
from . import catalogfiles, catalogitems, fabric

PROFILES = catalogitems.PROFILES
FRAMES, CHECKS = catalogitems.transfers({"measurements"})
CONTROLS = dict.fromkeys(("measure-start", "measure-preview", "measure-done", "measure-resume",
                          "bridge-crosshair", "bridge-off", "bridge-placed"), "")
CONTROLS["measure-inventory"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
CONTROLS["bridge-options"] = "dev.isxander.yacl3.gui.YACLScreen"
CHECKS.update(CONTROLS)
CHECKS.update({"measure-ready", "measure-clear", "bridge-ready", "bridge-on", "bridge-authority", "bridge-close"})


def additional(mods):
    if "additional_lights" not in mods:
        return set(), set()
    frames, checks = catalogitems.transfers({"additional_lights"})
    if mods["additional_lights"].startswith("3."):
        ordering = {"lights-controls", "lights-reverse", "lights-color", "lights-reopen", "lights-search"}
        frames.update(ordering)
        checks.update(ordering | {"lights-scroll", "lights-ordinary", "lights-reset", "lights-restore"})
    return frames | {"wand-help"}, checks | {"wand-help", "wand-release"}


def inputs(mc, loader):
    projects = {"bridging-mod": "bridgingmod", "measurements": "measurements", "yacl": "yet_another_config_lib_v3"}
    if (mc, loader) != ("1.20.1", "fabric"):
        projects["additional-lights"] = "additional_lights"
    if loader == "fabric":
        if mc.startswith("1."):
            projects["cloth-config"] = "cloth-config"
        else:
            projects["forge-config-api-port"] = "forgeconfigapiport"
    return catalogfiles.inputs(mc, loader, projects, {}, ("Native", "Shared"))


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {}
    for pin in files:
        mod = pin["mod"]
        name = pin["filename"][:-4]
        if mod == "bridgingmod":
            release = name.split("-", 1)[1].removesuffix(f".{loader}-release").replace("-", "+")
        elif mod == "yet_another_config_lib_v3":
            release = name.split("-", 1)[1].replace("-26.", "+26.")
        else:
            release = name.rsplit("-", 1)[1]
        expected[mod] = release
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
