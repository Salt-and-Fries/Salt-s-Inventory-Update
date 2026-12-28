"""AllTheLeaks F3 summary and JEI player replacement during a live recipe lookup."""
from . import catalogfiles, fabric, jeitabs

PROFILES = ("1.20.1", "1.21.1")
VIEWS = {"atl-debug": "", "atl-respawned": "",
         "atl-death": "net.minecraft.client.gui.screens.DeathScreen",
         "atl-before": "mezz.jei.gui.recipes.RecipesGui",
         "atl-after": "mezz.jei.gui.recipes.RecipesGui"}
FRAMES = set(VIEWS)
CHECKS = FRAMES | {"atl-hide", "atl-inventory-before", "atl-inventory-after", "atl-closed", "atl-restored"}


def stage(mc, game):
    classic = mc == "1.20.1"
    runtime, expected, receipt = jeitabs.browser_inputs(mc, game)
    pin, = catalogfiles.inputs(mc, "forge" if classic else "neoforge", {"alltheleaks": "alltheleaks"}, {})
    receipt["artifacts"].append(fabric.artifact(pin, game))
    expected["alltheleaks"] = "1.1.6+1.20.1-forge" if classic else "1.1.16+1.21.1-neoforge"
    return runtime, expected, receipt
