"""JEI layouts supplied by the generator, tap and armadillo mods."""
from . import catalogfiles, fabric, jeitabs

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
FRAMES = set()
CHECKS = {"tabs-close"}


def views(mc):
    pages = {"1.20.1": ("tap",), "1.21.1": ("tap", "cobble", "scute"), "26.1.2": ("cobble",)}
    return {"tabs-" + page + suffix for page in ("campfire", *pages[mc]) for suffix in ("", "-tip")}


def checks(mc):
    return {page + suffix for page in views(mc) if not page.endswith("-tip")
            for suffix in ("-recipe", "-clearance", "-server")}


def stage(mc, game):
    runtime, expected, receipt = jeitabs.browser_inputs(mc, game)
    projects = {}
    if mc != "1.20.1":
        projects["cobblegen-galore"] = "cobblegengalore"
        expected["cobblegengalore"] = mc + "-0.2.9"
    if mc != "26.1.2":
        projects["treetap"] = "treetap"
        expected["treetap"] = "1.20.1-0.5.0" if mc == "1.20.1" else "1.21.1-0.4.6"
    if mc == "1.21.1":
        projects["hardened-armadillos"] = "hardenedarmadillos"
        expected["hardenedarmadillos"] = "1.21.1-0.2.0"
    pins = catalogfiles.inputs(mc, "forge" if mc == "1.20.1" else "neoforge", projects, {})
    receipt["artifacts"].extend(fabric.artifact(pin, game) for pin in pins)
    return runtime, expected, receipt
