"""Cyclops Core and Integrated Dynamics in the released ATM packs."""
from . import cyclops

PROFILES = cyclops.PROFILES
MOD = "integrateddynamics"
PACKAGE = "org.cyclops.integrateddynamics.client.gui.container.ContainerScreen"
BLOCKS = {"id-" + name: MOD + ":" + name for name in (
    "mechanical_squeezer", "mechanical_drying_basin", "coal_generator", "materializer", "delay",
    "proxy", "variablestore", "logic_programmer")}
ITEMS = {"id-" + name: MOD + ":" + name for name in (
    "labeller", "portable_logic_programmer", "on_the_dynamics_of_integration")}
ACTIONS = {"id-interval": BLOCKS["id-delay"], "id-capacity": BLOCKS["id-delay"],
           "id-logic_programmer-item": BLOCKS["id-logic_programmer"],
           "id-portable_logic_programmer-item": ITEMS["id-portable_logic_programmer"]}
PAGES = dict.fromkeys(("id-next", "id-previous"), ITEMS["id-on_the_dynamics_of_integration"])


def menu(source):
    return source.replace(":portable_logic_programmer", ":logic_programmer_portable")


def stage(mc, game):
    return cyclops.stage(mc, game, "commoncapabilities", MOD)
