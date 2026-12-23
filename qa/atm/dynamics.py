"""Cyclops Core and Integrated Dynamics in the released ATM packs."""
from . import pack

PROFILES = ("1.21.1", "26.1.2")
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
    source = {"1.21.1": "atm10", "26.1.2": "atm11"}[mc]
    lock = pack.read_lock(source)
    versions = (("1.30.4", "2.11.6", "1.39.3") if mc == "1.21.1"
                else ("1.31.8", "2.11.8-403", "1.37.3"))
    expected = dict(zip(("cyclopscore", "commoncapabilities", MOD), versions, strict=True))
    files = []
    for project in (232758, 247007, 236307):
        pin, = [f for f in lock["files"] if f["project"] == project]
        pack.download(pin, game)
        files.append(pin)
    return lock["neoforge"], expected, {"source": source, "files": files}
