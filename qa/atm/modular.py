"""Modular Routers and the ATM10 chemical module extension."""
from . import pack

PROFILES = ("1.20.1", "1.21.1", "26.1.2", "26.2")
BASE = "modularrouters:"
ROUTER = BASE + "modular_router"
PULLER = BASE + "puller_module_1"
ROUTER_STEPS = ("mr-eco", "mr-installed", "mr-back")
FILTER_STEPS = ("mr-help", "mr-toggle", "mr-ghost")
MOD_STEPS = ("mr-mod-added", "mr-mod-removed")
TAG_STEPS = ("mr-tag-options", "mr-tag-added")
CHEMICAL = {"mr-direction": "mekanisticrouters:chemical_module_mk1",
            "mr-section": "mekanisticrouters:chemical_refill_module"}
NESTED = ("mr-nested", "mr-nested-added", "mr-nested-reopen", "mr-nested-removed")
INSTALLED = ("mr-child", "mr-parent", "mr-parent-cleared")
FRAMES = ROUTER_STEPS + FILTER_STEPS + MOD_STEPS + TAG_STEPS + INSTALLED + NESTED
BLOCKS = {"mr-router": ROUTER}
SCREENS = "me.desht.modularrouters.client.gui."
EDITS = {"mr-regex": "Regex", "mr-append": "Regex", "mr-inspect": "Inspection"}
DIALOGS = {label + suffix: SCREENS + "filter." + kind + "FilterScreen"
           for label, kind in EDITS.items() for suffix in ("", "-entered")}
DIALOGS.update(dict.fromkeys(("mr-sync", "mr-sync-reopen"), SCREENS + "upgrade.SyncUpgradeScreen"))
HELD_FILTERS = {"mr-held-regex": BASE + "regex_filter", "mr-held-inspect": BASE + "inspection_filter"}
for label in HELD_FILTERS:
    DIALOGS.update(dict.fromkeys((label, label + "-reopen"), DIALOGS[label.replace("held-", "")]))
RETURN = tuple(label + "-return" for label in EDITS)


def items(mc):
    # Actual publisher names. The energy distributor registration has no underscore.
    routes = {
        BASE + key + "_module": (BASE + "module_" + key, SCREENS + "module." + key.title() + "ModuleScreen")
        for key in ("activator", "breaker", "detector", "distributor", "flinger", "fluid", "player", "vacuum")
    }
    module = "AbstractModuleScreen" if mc == "1.20.1" else "ModuleScreen"
    routes[BASE + "puller_module_1"] = (BASE + "module_basic", SCREENS + "module." + module)
    routes[BASE + "extruder_module_2"] = (BASE + "module_extruder_2", SCREENS + "module.ExtruderModule2Screen")
    if mc != "1.20.1":
        routes[BASE + "energy_distributor_module"] = (
            BASE + "moduleenergy_distributor", SCREENS + "module.EnergyDistributorModuleScreen")
    for key, title in (("tag", "Tag"), ("mod", "Mod"), ("bulk_item", "BulkItem")):
        item = BASE + key + "_filter"
        routes[item] = (item, SCREENS + "filter." + title + "FilterScreen")
    if mc == "1.21.1":
        addon = "mekanisticrouters:"
        screens = "com.matyrobbrt.mekanisticrouters.client."
        routes[addon + "chemical_module_mk1"] = (addon + "chemical_module", screens + "ChemicalModuleScreen")
        routes[addon + "chemical_refill_module"] = (addon + "chemical_refill_module", screens + "ChemicalRefillModuleScreen")
    return routes


def held(mc):
    return {"mr-" + item.split(":")[1]: item for item in items(mc)}


def stage_forge(directory):
    pin = {"project": 250294, "file": 5056687, "path": "mods/modular-routers-12.1.1+mc1.20.1.jar",
           "size": 1163834, "sha512": "9b8e00b86abe0c6f94a4359ba28898f5f4125466a281be6d2797eade1901a4b4"
                                      "9ac5a1b1ec8be04a0d62d30dbb71a0bb7162f3f9a54b67f361e5157d759dbd41"}
    pack.download(pin, directory)
    return "47.4.0", {"modularrouters": "12.1.1+mc1.20.1"}, {"source": "forge", "files": [pin]}


def stage(mc, game):
    if mc == "1.20.1":
        return stage_forge(game)
    if mc == "26.2":
        pin = {"project": 250294, "file": 8281270, "path": "mods/modular-routers-26.2.0.1.jar",
               "size": 1343450, "sha512": "49d9d56cfe59280c2b3968399b94a8aa3a087c80909a8645c145b81c6a82ceb5"
                                          "837aa91fbab0432d7fcf7fc01d1b084b0b690d16e4282404e4749a2acc17c0b2"}
        pack.download(pin, game)
        return "26.2.0.90", {"modularrouters": "26.2.0.1"}, {"source": "modular", "files": [pin]}
    source = {"1.21.1": "atm10", "26.1.2": "atm11"}[mc]
    lock = pack.read_lock(source)
    projects = [250294]
    expected = {"modularrouters": "26.1.2.2" if mc == "26.1.2" else "13.2.7"}
    if mc == "1.21.1":
        projects.extend((1148201, 268560))
        expected.update(mekanisticrouters="1.2.0", mekanism="10.7.19")
    files = []
    for project in projects:
        pin, = [f for f in lock["files"] if f["project"] == project]
        files.append(pin)
        pack.download(pin, game)
    return lock["neoforge"], expected, {"source": source, "files": files}
