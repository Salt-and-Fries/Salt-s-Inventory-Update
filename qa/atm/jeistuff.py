"""All five layouts shipped by JEI Stuff, using each pack's exact JEI and plugin."""
from . import jeitabs

PROFILES = ("1.21.1", "26.1.2")
PAGES = {"tabs-" + name for name in ("loot", "trade", "firework", "fluid", "ore")}
TIPS = {page + "-tip" for page in PAGES}
FRAMES = PAGES | TIPS
CHECKS = {"tabs-close", "tabs-fluid-cubes"} | TIPS | {page + suffix for page in PAGES for suffix in ("-recipe", "-clearance", "-server")}


def stage(mc, game):
    runtime, expected, receipt = jeitabs.browser_inputs(mc, game, (978621,))
    expected["jeistuff"] = "1.21.1-1.4.0" if mc == "1.21.1" else "26.1.2-1.3.0"
    return runtime, expected, receipt
