"""ATM10 Utility Vest, real item and Curios openings plus the hold-to-select wheel."""

from . import pack

MOD = "utilityvest"
PROFILES = {"1.21.1": "atm10"}
ROOT = "dev.satherov.utilityvest.client.screen."
LARGE = MOD + ":netherite_utility_vest"
SMALL = MOD + ":leather_utility_vest"
BAG = MOD + ":inventory_menu_five"
FILTER = MOD + ":filter_menu_one"
SCREENS = {
    "vest-banks": ("UVInventoryScreen", LARGE, BAG, 81),
    "vest-stored": ("UVInventoryScreen", LARGE, BAG, 81),
    "vest-worn": ("UVInventoryScreen", LARGE, BAG, 81),
    "vest-wheel": ("RadialMenuScreen", LARGE, "", 0),
    "vest-next": ("RadialMenuScreen", LARGE, "", 0),
    "vest-filter": ("UVFilterScreen", SMALL, FILTER, 45),
    "vest-template": ("UVFilterScreen", SMALL, FILTER, 45),
}
FRAMES = set(SCREENS)
CHECKS = {"vest-banks-source", "vest-stored-server", "vest-worn-source", "vest-worn-release",
          "vest-wheel-return", "vest-filter-source", "vest-template-server", "vest-clear-server", "vest-return"}


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    files = [pin for pin in lock["files"] if pin["project"] in (1284144, 309927)]
    for pin in files:
        pack.download(pin, game)
    return lock["neoforge"], {MOD: "1.3.1", "curios": "9.6.1+1.21.1"}, {"source": "atm10", "files": files}
