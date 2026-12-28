"""Create building blocks, the Hypertube lesson and the Mechanical Chisel's JEI catalyst."""
from . import catalogfiles, catalogitems, corelib, create, fabric, forge, jeitabs

PROFILES = create.PROFILES
FRAMES = {"tabs-chiseling", "tabs-chiseling-tip"}
CHECKS = {"tabs-close", "tabs-chiseling-recipe", "tabs-chiseling-clearance", "tabs-chiseling-server"}


def catalog(tubes):
    labels = ["rails", "beam", "cog", "chisel"]
    if tubes:
        labels.append("tube")
    return catalogitems.transfers(["kinetic-" + label for label in labels])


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
    runtime, expected, receipt = jeitabs.browser_inputs(mc, game)
    _, kinetic, sources = create.stage(mc, game)
    _, tooling, lib = corelib.stage_widgets(mc, loader, game, libraries(mc, loader))
    expected.update(kinetic)
    expected.update(tooling)
    expected.update(bellsandwhistles="0.4.3-1.20.x" if loader == "forge" else "0.4.7-1.21.1",
                    copycats="3.0.10+mc.1.20.1-forge" if loader == "forge" else "3.0.11+mc.1.21.1-neoforge",
                    create_hypertube="0.6.1", rechiseledcreate="1.1.1")
    receipt.setdefault("files", []).extend(sources["files"])
    if loader == "forge":
        receipt["artifacts"].extend(forge.artifacts(game, sources["files"]))
    receipt["artifacts"].extend(lib["artifacts"])
    receipt["artifacts"].extend(fabric.artifact(pin, game) for pin in addons(mc, loader))
    return runtime, expected, receipt
