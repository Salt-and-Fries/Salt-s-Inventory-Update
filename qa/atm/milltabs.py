"""Exercise Create Crafts & Additions and the compatible Aquatic Ambitions releases through JEI."""
from . import catalogfiles, create, fabric, forge, jeitabs

PROFILES = create.PROFILES
FRAMES = set()
CHECKS = {"tabs-close"}


def views(mc, loader, scenario):
    if scenario == "tidetabs":
        return {"tabs-tide", "tabs-tide-tip"}
    pages = ["rolling", "charging", "burning"]
    if loader != "fabric":
        pages.append("channeling" if mc == "1.20.1" else "revival")
    return {"tabs-" + page + suffix for page in pages for suffix in ("", "-tip")}


def inputs(mc, loader):
    projects = {"createaddition": "createaddition"}
    if loader != "fabric":
        projects["create-aquatic-ambitions"] = "create_aquatic_ambitions"
    return catalogfiles.inputs(mc, loader, projects, {})


def stage(mc, game):
    runtime, expected, receipt = jeitabs.browser_inputs(mc, game)
    _, kinetic, sources = create.stage(mc, game)
    expected.update(kinetic)
    classic = mc == "1.20.1"
    expected.update(createaddition="1.20.1-1.3.3" if classic else "1.7.2",
                    create_aquatic_ambitions="1.20.1-2.0.2" if classic else "2.0.4")
    receipt.setdefault("files", []).extend(sources["files"])
    if classic:
        receipt["artifacts"].extend(forge.artifacts(game, sources["files"]))
    receipt["artifacts"].extend(fabric.artifact(pin, game) for pin in inputs(mc, "forge" if classic else "neoforge"))
    return runtime, expected, receipt
