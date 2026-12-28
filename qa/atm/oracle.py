"""Open Oracle Index and navigate a search result from its own bundled book."""
from . import catalogfiles, fabric

PROFILES = ("1.21.1", "26.1.2")
SCREENS = dict.fromkeys(("oracle-guide", "oracle-article"), "rearth.oracle.ui.OracleScreen")
SCREENS.update(dict.fromkeys(("oracle-search", "oracle-results", "oracle-back"), "rearth.oracle.ui.SearchScreen"))
SCREENS["oracle-inventory"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
FRAMES = set(SCREENS)
CHECKS = FRAMES | {"oracle-dismiss", "oracle-exit", "oracle-return"}


def inputs(mc, loader):
    return catalogfiles.inputs(mc, loader, {"oracle-index": "oracle_index", "architectury-api": "architectury"},
                               {}, ("Native", "Shared"))


def stage(mc, game):
    files = inputs(mc, "neoforge")
    expected = {"oracle_index": "1.4.1", "architectury": "13.0.12"} if mc == "1.21.1" else {
        "oracle_index": "2.0.1", "architectury": "20.2.20"}
    return catalogfiles.runtime(mc, "neoforge"), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
