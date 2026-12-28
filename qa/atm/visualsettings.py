"""ModernFix option help and Simple Weather client configuration, using their registered factories."""
from . import building, catalogfiles, fabric, tabfocus


PROFILES = ("1.20.1", "1.21.1", "1.21.11", "26.1.2")
FRAMES = {"visual-parent"}
CHECKS = FRAMES | {"visual-world"}
CONFIG = "net.neoforged.neoforge.client.gui.ConfigurationScreen"


def screens(mc, is_fabric):
    views = {"visual-parent": "net.minecraft.client.gui.screens.PauseScreen"}
    if mc != "1.21.11":
        views["visual-modern"] = "org.embeddedt.modernfix.screen.ModernFixConfigScreen"
        views["visual-help"] = "org.embeddedt.modernfix.screen.ModernFixOptionInfoScreen"
    if not is_fabric and mc != "1.20.1":
        if mc != "1.21.1":
            views["visual-files"] = CONFIG
        views.update(dict.fromkeys(("visual-weather", "visual-rain", "visual-snow"),
                                   CONFIG + "$ConfigurationSectionScreen"))
    return views


def inputs(mc, loader):
    mods = {}
    if mc != "1.21.11":
        mods["modernfix"] = "modernfix"
    if loader == "neoforge":
        mods["simple-weather"] = "simple_weather"
    files = catalogfiles.inputs(mc, loader, mods, {}, ("Native", "Shared"))
    if loader == "fabric":
        files.append(building.mod_menu(mc))
    if mc in ("1.21.11", "26.1.2"):
        pin = tabfocus.PINS["26.1.2"]["volumetrics"] if mc == "26.1.2" else {
            "project": 1240222, "file": 7315369, "path": "mods/volumetrics-1.0.6.jar", "size": 68840,
            "sha512": "7374ef244fb86209543d557eb3c80836dbfcda693a04029fc7e3f295656b8800"
                      "a227afc4c481159e5ae569c1ac091bc9d94562dc94cf63f82d6a83d4542d4fcd"}
        files.append(dict(mod="volumetrics", project_id=str(pin["project"]), version_id=str(pin["file"]),
                          filename=pin["path"].split("/")[-1], size=pin["size"], curseforge=True, sha512=pin["sha512"]))
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {}
    for pin in files:
        if pin["mod"] == "modernfix":
            version = pin["filename"].split("-", 2)[2][:-4].replace("-mc", "+mc")
        else:
            version = pin["filename"].removeprefix(pin["mod"] + "-")[:-4]
        expected[pin["mod"]] = version
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
