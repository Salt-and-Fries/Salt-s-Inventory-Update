"""Programmer, Remote, Amadron and a configured security-station practice puzzle."""
from . import pnc

PROFILES = pnc.PROFILES
stage = pnc.stage
PROGRAMMER = "pnc-native-programmer"
ARMOR = "pnc-helmet-options"
PUZZLE = "pnc-puzzle"
BOARD = "pnc-puzzle-board"
MARKET = "pnc-native-amadron"
EDIT = "pnc-native-edit"
REMOTE = "pnc-native-remote"
BLOCKS = {PROGRAMMER: pnc.PREFIX + "programmer", PUZZLE: pnc.PREFIX + "security_station"}
ITEMS = {REMOTE: pnc.PREFIX + "remote", EDIT: pnc.PREFIX + "remote", MARKET: pnc.PREFIX + "amadron_tablet"}
NATIVE = {PROGRAMMER, *ITEMS}
PAGES = {
    PROGRAMMER: (PROGRAMMER, "programmer", "ProgrammerScreen", 37),
    PROGRAMMER + "-loaded": (PROGRAMMER, "programmer", "ProgrammerScreen", 37),
    REMOTE: (REMOTE, "remote", "RemoteScreen", 0),
    EDIT: (EDIT, "remote_editor", "RemoteEditorScreen", 0),
    EDIT + "-import": (EDIT, "inventory_searcher", "InventorySearcherScreen", 37),
    EDIT + "-return": (EDIT, "remote_editor", "RemoteEditorScreen", 0),
    MARKET: (MARKET, "amadron", "AmadronScreen", 0),
    MARKET + "-offers": (MARKET, "amadron", "AmadronScreen", 0),
    MARKET + "-trade": (MARKET, "amadron_add_trade", "AmadronAddTradeScreen", 2),
    MARKET + "-return": (MARKET, "amadron", "AmadronScreen", 0),
    PUZZLE: (PUZZLE, "security_station_main", "SecurityStationInventoryScreen", None),
    BOARD: (PUZZLE, "security_station_hacking", "SecurityStationHackingScreen", 35),
    PUZZLE + "-return": (PUZZLE, "security_station_main", "SecurityStationInventoryScreen", None),
}


def page(label, version):
    owner, menu, screen, slots = PAGES[label]
    if version == "1.21.1" and screen.startswith("Remote"):
        screen = "remote." + screen
    return (ITEMS | BLOCKS)[owner], pnc.PREFIX + menu, pnc.PKG + screen, slots
