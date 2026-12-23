"""Use Cooking for Blockheads and Balm from the corresponding original pack."""

from . import pack

PROFILES = {"1.21.1": ("atm10", "21.1.26", "21.0.68"), "26.1.2": ("atm11", "26.1.2.8", "26.1.2.16")}
MOD = "cookingforblockheads"
PACKAGE = "net.blay09.mods.cookingforblockheads.client.gui.screen."
# Match the publisher's menu IDs independently of block color, height and upgrade.
APPLIANCES = {"counter": ("counter", "counter"), "fridge": ("white_fridge", "fridge"),
              "double_fridge": ("red_fridge", "fridge"), "spice_rack": ("spice_rack", "spice_rack"),
              "fruit_basket": ("fruit_basket", "fruit_basket"), "oven": ("black_oven", "oven"),
              "electric_oven": ("white_oven", "oven"), "cookie_jar": ("cookie_jar", "cookie_jar"),
              "chicken_sink": ("chicken_sink", "chicken_sink")}
TABLE = {"cookbook-table": MOD + ":cooking_table"}
BOOKS = {"cookbook-" + key: MOD + ":" + key for key in ("recipe_book", "crafting_book", "no_filter_edition")}
CRAFTING = {"cookbook-table", "cookbook-crafting_book"}
ENERGY = "kitchen-electric_oven-energy"


def blocks(version):
    return {"kitchen-" + key: MOD + ":" + block for key, (block, _) in APPLIANCES.items()
            if version.startswith("26.") or key not in ("cookie_jar", "chicken_sink")}


def menu(label):
    return APPLIANCES[label.split("-")[1]][1]


def screen(label):
    return PACKAGE + menu(label).title().replace("_", "") + "Screen"


def stage(version, game):
    source, release, balm = PROFILES[version]
    lock = pack.read_lock(source)
    expected = {MOD: release, "balm": balm}
    files = []
    for name, release in expected.items():
        pin, = [f for f in lock["files"] if f["path"] == f"mods/{name}-neoforge-{version}-{release}.jar"]
        pack.download(pin, game)
        files.append(pin)
    return lock["neoforge"], expected, {"source": source, "files": files}
