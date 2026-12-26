"""Iron Furnaces normal, endgame and crossover blocks plus the wireless heater."""
from . import pack, refoxed

MOD = "ironfurnaces"
PREFIX = "ironfurnaces.gui."
PROFILES = {"1.20.1": "4.1.8", "1.21.1": "4.3.2", "26.1.2": "4.4.2"}
OTHER = ("allthemodium", "vibranium", "unobtainium")
METALS = ("iron", "copper", "silver", "gold", "diamond", "emerald", "obsidian", "crystal", "netherite", "million") + OTHER
BLOCKS = {"if-" + metal: MOD + ":" + metal + "_furnace" for metal in METALS}
BLOCKS["if-heater"] = MOD + ":heater"
ITEMS = {}
ROUTES = {
    "if-" + metal: (BLOCKS["if-" + metal], PREFIX + "furnaces." + ("other." if metal in OTHER else "")
                    + "Block" + metal.title() + "FurnaceScreen", 55) for metal in METALS
}
ROUTES["if-heater"] = (BLOCKS["if-heater"], PREFIX + "BlockWirelessEnergyHeaterScreen", 37)
ACTIONS = {"if-input", "if-output", "if-up", "if-redstone", "if-factory", "if-generator",
           "if-generator-augment", "if-factory-augment", "if-split",
           "if-burning", "if-ingot", "if-link", "if-charge", "if-ore"}
LEGACY = {"if-comparator", "if-threshold"}
FRAMES = set(ROUTES) | ACTIONS | {"if-settings", "if-factory-installed", "if-generator-installed", "if-edge"}
CHECKS = {label + "-route" for label in ROUTES} | {label + "-server" for label in ACTIONS}
CHECKS.update({"if-link-collected-server", "if-ingot-collected-server"})


def stage(version, game):
    if version == "1.20.1":
        source, loader = "forge", "47.4.0"
        pin = {"project": 237664, "file": 7888952, "path": "mods/ironfurnaces-1.20.1-4.1.8.jar",
               "size": 612921, "sha512": "72b1a549f74bd93054baa78619f6ac8b5d7c6a6df7565b0fcb3dcb3ae5c4d076"
               "801eae0193a76885d8db516247bb3817c7e3542eb86d69fe2dc8ad1d45e3960e"}
    else:
        source = "atm10" if version == "1.21.1" else "atm11"
        lock = pack.read_lock(source)
        loader = lock["neoforge"]
        pin = next(f for f in lock["files"] if f["project"] == 237664)
    pack.download(pin, game)
    if version == "1.21.1":
        runtime, modules, sorter = refoxed.stage(version, game)
        if loader != runtime:
            raise ValueError("Iron Furnaces and ReFoxed require different test runtimes")
        return runtime, {MOD: PROFILES[version], **modules}, {
            "source": source, "files": [pin, *sorter["files"]], "refoxed": sorter,
        }
    return loader, {MOD: PROFILES[version]}, {"source": source, "files": [pin]}
