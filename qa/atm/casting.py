"""The Casting Table is a JEI catalyst for both tool-part add-ons."""
from . import arsenal, catalogfiles, fabric, jeitabs, silent

PROFILES = ("1.21.1", "26.1.2")
CHECKS = {"tabs-close"}
FRAMES = set()


def views(mc):
    categories = ["gearcast"]
    if mc == "26.1.2":
        categories.append("partcast")
    return {"tabs-" + name + suffix for name in categories for suffix in ("", "-tip")}


def stage(mc, game, pack_build=False):
    legacy = mc == "1.21.1"
    projects = [1184570, 1199188]
    if pack_build:
        projects.append(1751401)
    runtime, expected, receipt = jeitabs.browser_inputs(mc, game, projects)
    expected["productivemetalworks"] = "1.21.1-1.15.1" if legacy else "26.1.2-1.18.1"
    expected["sgearmetalworks"] = "1.21.1-1.5.0" if legacy else "26.1.2-1.6.1"
    _, mods, gear = silent.stage(mc, game)
    expected.update(mods)
    receipt["files"].extend(gear["files"])
    if not legacy:
        _, mods, tools = arsenal.stage(mc, game, update=not pack_build)
        expected.update(mods)
        receipt["files"].extend(tools["files"])
        if not pack_build:
            pin, = catalogfiles.inputs(mc, "neoforge", {"hephaestus-metalworks": "hephaestusmetalworks"}, {})
            receipt["artifacts"].append(fabric.artifact(pin, game))
        expected["hephaestusmetalworks"] = "26.1.2-1.1.0" if pack_build else "26.1.2-1.2.0"
    return runtime, expected, receipt


class Pack:
    PROFILES = ("26.1.2",)
    FRAMES = FRAMES
    CHECKS = CHECKS

    @staticmethod
    def stage(mc, game):
        return stage(mc, game, pack_build=True)
