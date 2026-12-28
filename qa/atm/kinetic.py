"""Create building blocks, the Hypertube lesson and the Mechanical Chisel's JEI catalyst."""
from . import catalogfiles, catalogitems, corelib, create, fabric

PROFILES = create.PROFILES
FRAMES = {"tabs-chiseling", "tabs-chiseling-tip"}
CHECKS = {"tabs-close", "tabs-chiseling-recipe", "tabs-chiseling-clearance", "tabs-chiseling-server"}


def catalog(tubes):
    labels = ["rails", "beam", "cog", "chisel"]
    if tubes:
        labels.append("tube")
    samples, checks = catalogitems.transfers(["kinetic-" + label for label in labels])
    views = dict.fromkeys(samples, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen")
    config = "net.createmod.catnip.config.ui."
    views.update({"kinetic-query": config + "ConfigModListScreen", "kinetic-settings": config + "BaseConfigScreen",
                  "kinetic-common": config + "SubMenuConfigScreen"})
    checks.update(("kinetic-mods", "kinetic-query", "kinetic-settings", "kinetic-common", "kinetic-up",
                   "kinetic-back", "kinetic-return", "kinetic-resume"))
    if tubes:
        for label in ("tube-manual", "tube-automatic"):
            views[label] = ""
            checks.update((label, label + "-server"))
    return views, checks


def libraries(mc, loader):
    return [p for p in corelib.PINS[mc][loader] if p["filename"].startswith(
            ("supermartijn642corelib-", "supermartijn642configlib-", "rechiseled-", "fusion-"))]


def addons(mc, loader):
    mods = {"bellsandwhistles": "bellsandwhistles", "copycats": "copycats", "rechiseled-create": "rechiseledcreate"}
    if loader != "fabric":
        mods["hypertubes"] = "create_hypertube"
    return catalogfiles.inputs(mc, loader, mods, {"m0GUubvz": "bellsandwhistles-0.4.5+1.20.1-FABRIC.jar"},
                               ("Native", "Shared"))


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    runtime, expected, receipt = create.with_browser(mc, game)
    _, tooling, lib = corelib.stage_widgets(mc, loader, game, libraries(mc, loader))
    expected.update(tooling)
    expected.update(bellsandwhistles="0.4.3-1.20.x" if loader == "forge" else "0.4.7-1.21.1",
                    copycats="3.0.10+mc.1.20.1-forge" if loader == "forge" else "3.0.11+mc.1.21.1-neoforge",
                    create_hypertube="0.6.1", rechiseledcreate="1.1.1")
    receipt["artifacts"].extend(lib["artifacts"])
    receipt["artifacts"].extend(fabric.artifact(pin, game) for pin in addons(mc, loader))
    return runtime, expected, receipt
