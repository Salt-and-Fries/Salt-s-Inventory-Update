"""Immersive Energistics adds four items to AE2's main tab and four shaped recipes."""
from . import catalogfiles, catalogitems, fabric, jeitabs

PROFILES = ("1.21.1",)
ITEMS = ("coil", "densecoil", "connector", "relay")
CREATIVE, TRANSFERS = catalogitems.transfers(["wire-" + item for item in ITEMS])
TABS = {"tabs-" + item for item in ITEMS}
RECIPES = TABS | {label + "-tip" for label in TABS}
FRAMES = CREATIVE | RECIPES
CHECKS = TRANSFERS | {"tabs-close"} | {
    label + suffix for label in TABS for suffix in ("-recipe", "-clearance", "-server")}


def stage(mc, game):
    runtime, expected, receipt = jeitabs.browser_inputs(mc, game, (231951, 223794, 1173950))
    expected.update(immersiveengineering="12.4.2-194", ae2="19.2.20", guideme="21.1.22", immeng="1.1.0-beta")
    pin, = catalogfiles.inputs(mc, "neoforge", {"immersive-energistics": "immeng"}, {})
    receipt["artifacts"].append(fabric.artifact(pin, game))
    return runtime, expected, receipt
