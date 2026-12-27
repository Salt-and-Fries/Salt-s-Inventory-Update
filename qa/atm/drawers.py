"""Functional Storage uses Titanium's tile menu plus a dedicated modern Armory."""
from . import pack


ADDON = "com.hrznstudio.titanium.client.screen.container.BasicAddonScreen"
ARMORY = "com.buuz135.functionalstorage.client.gui.ArmoryCabinetScreen"
TITANIUM = "titanium:addon_container"
CABINET = "functionalstorage:armory_cabinet"
FORGE_TITANIUM = {"project": 287342, "file": 9441193, "path": "mods/titanium-1.20.1-3.8.37.jar", "size": 622121,
                  "sha512": "57e575c0ec506f3715bee91d134004813a3a18349b1628ff9644079d4917ff40"
                            "d39a3f92e19ccf5e6ee1b1f92a6368536375ba773d86f0e562d409308c53401f"}


def frames(version):
    actions = {"drawer-oak_1-" + stage: "drawer-oak_1" for stage in ("upgraded", "reopened")}
    if version != "1.20.1":
        actions.update({"drawer-oak_1-priority": "drawer-oak_1",
                        "drawer-armory_cabinet-filter": "drawer-armory_cabinet",
                        "drawer-armory_cabinet-scrolled": "drawer-armory_cabinet",
                        "drawer-armory_cabinet-cleared": "drawer-armory_cabinet",
                        "drawer-armory_cabinet-reopened": "drawer-armory_cabinet"})
    return actions


def blocks(version):
    # One material per count, both framed geometries and both controllers.
    names = ["oak_1", "oak_2", "oak_4", "framed_4", "fluid_1", "fluid_2", "fluid_4", "ender_drawer",
             "compacting_drawer", "simple_compacting_drawer", "compacting_framed_drawer",
             "framed_simple_compacting_drawer", "storage_controller", "framed_storage_controller"]
    if version != "1.20.1":
        names.extend(("framed_fluid_4", "armory_cabinet"))
    return {"drawer-" + name: "functionalstorage:" + name for name in names}


def stage(version, game):
    if version == "1.20.1":
        runtime = "47.4.0"
        mods = {"functionalstorage": "1.20.1-1.2.10", "titanium": "3.8.37"}
        files = [
            {"project": 556861, "file": 5169765, "path": "mods/functionalstorage-1.20.1-1.2.10.jar", "size": 653393,
             "sha512": "d4805dc6b26a371a1d19364f4454d497ba4b6125a7636625087177ebb2808a0d"
                       "25262ca8a6a384432b9659abd49a43b6aadee9140fe0a77ff08c1a1a098812df"},
            FORGE_TITANIUM,
        ]
    else:
        name, storage, titanium = {"1.21.1": ("atm10", "1.5.8", "4.0.57"),
                                   "26.1.2": ("atm11", "1.6.6", "4.0.19")}[version]
        lock = pack.read_lock(name)
        runtime = lock["neoforge"]
        mods = {"functionalstorage": version + "-" + storage, "titanium": titanium}
        files = [entry for entry in lock["files"] if entry["project"] in (556861, 287342)]
        if len(files) != 2:
            raise RuntimeError("Expected Functional Storage and Titanium in " + name)
    for pin in files:
        pack.download(pin, game)
    return runtime, mods, {"files": files}
