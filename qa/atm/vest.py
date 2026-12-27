"""ATM10 Utility Vest, real item and Curios openings plus the hold-to-select wheel."""

from . import pack

MOD = "utilityvest"
PROFILES = {"1.21.1": "atm10"}
ROOT = "dev.satherov.utilityvest.client.screen."
LARGE = MOD + ":netherite_utility_vest"
SCREENS = {
    "vest-worn": ("UVInventoryScreen", LARGE, MOD + ":inventory_menu_five", 81),
    "vest-wheel": ("RadialMenuScreen", LARGE, "", 0),
    "vest-next": ("RadialMenuScreen", LARGE, "", 0),
}
CHECKS = {"vest-worn-source", "vest-worn-release", "vest-wheel-return", "vest-return"}
for rows, (material, word) in enumerate((("leather", "one"), ("iron", "two"), ("gold", "three"),
                                        ("diamond", "four"), ("netherite", "five")), 1):
    item = f"{MOD}:{material}_utility_vest"
    for kind, prefix, screen in (("inventory", "vest-banks", "UVInventoryScreen"),
                                 ("filter", "vest-filter", "UVFilterScreen")):
        first = rows == (1 if kind == "filter" else 5)
        name = prefix if first else f"{prefix}-{rows}"
        loaded = ("vest-template" if kind == "filter" else "vest-stored") if first else name + "-stored"
        SCREENS[name] = SCREENS[loaded] = (screen, item, f"{MOD}:{kind}_menu_{word}", 36 + 9 * rows)
        CHECKS.update((name + "-source", loaded + "-server", name + "-reopen-source", name + "-persistent"))
        if kind == "filter":
            CHECKS.add("vest-clear-server" if first else name + "-clear-server")
FRAMES = set(SCREENS)


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    # Reliquary registers the actual ATM10 Curios body slot for players.
    files = [pin for pin in lock["files"] if pin["project"] in (1284144, 309927, 241319)]
    for pin in files:
        pack.download(pin, game)
    expected = {MOD: "1.3.1", "curios": "9.6.1+1.21.1", "reliquary": "2.0.87"}
    return lock["neoforge"], expected, {"source": "atm10", "files": files}
