"""Modular Bees engines, production units and optional AE2 hatches."""
from . import ae2, pack, productive

PROFILES = ("1.21.1", "26.1.2")
MOD = "modularbees"
FILTER = "mb-me_beehive_export"
ROOT = "com.glodblock.github.modularbees."
# Actual blocks, including pairs that share the same menu.
SCREENS = {
    "bee_extractor": "BeeExtractor",
    "modular_beehive_alveary": "Alveary",
    "modular_beehive_feeder": "Feeder",
    "modular_beehive_overclocker": "Overclocker",
    "modular_treater": "Treater",
    "modular_dragon_hive": "Dragon",
    "modular_centrifuge_overclocker": "Overclocker",
    "modular_centrifuge_import": "Import",
    "modular_centrifuge_heater": "Heater",
    "modular_centrifuge_gearbox": "Gearbox",
    "me_beehive_export": "MEExport",
    "me_centrifuge_export": "MEExport",
    "me_centrifuge_import": "MEImport",
    "modular_beehive_core": "ModularBeehive",
    "modular_centrifuge_core": "ModularCentrifuge",
}


def blocks(version):
    return {"mb-" + name: MOD + ":" + name for name in SCREENS
            if version == "1.21.1" or name != "me_centrifuge_import"}


def menu(block):
    name = block.split(":")[1]
    path = {"Overclocker": "modular_overclocker", "Treater": "modular_beehive_treater",
            "MEExport": "modular_me_export", "MEImport": "modular_me_import"}.get(SCREENS[name], name)
    return MOD + ":" + path


def screen(block):
    kind = SCREENS[block.split(":")[1]]
    return ROOT + ("xmod.ae.gui." + kind + "GUI" if kind.startswith("ME") else "client.gui.MB" + kind + "Gui")


def stage(version, game):
    source, pins = ae2.PINS[version]
    lock = pack.read_lock(source)
    entries = {pin["project"]: pin for pin in lock["files"]}
    bees = entries[productive.PROJECTS[productive.BEES]]
    files = [bees, *(entries[project] for project in (223794, 1173950, 957920))]
    extra = {"project": 1350380, "file": 8380989, "path": "mods/ModularBees-26.1.2-1.0-neoforge.jar",
             "size": 569257,
             "sha512": "b844c044cc77eaebe18bad604ae3adb31439a649138a6031fd87ee06f654ab75"
                       "ff59ca4298d726219d19f9f8392a6a1ef2d2f808c66c7b9b6f5ece2909c687de"}
    files.append(entries[1350380] if version == "1.21.1" else extra)
    expected = {key: pins[key] for key in ("ae2", "guideme", "glodium")}
    expected[MOD] = files[-1]["path"].removeprefix("mods/ModularBees-").removesuffix(".jar")
    expected[productive.BEES] = bees["path"].removeprefix("mods/productivebees-").removesuffix(".jar")
    for pin in files:
        pack.download(pin, game)
    return lock["neoforge"], expected, {"source": source, "files": files}
