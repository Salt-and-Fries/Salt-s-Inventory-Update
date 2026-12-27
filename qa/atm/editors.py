"""Jupiter and Cristel Lib through their own launcher entries and a Towns and Towers config."""
from . import building, catalogfiles, fabric, villages

PROFILES = building.PROFILES
FRAMES = {"editor-packs"}
CHECKS = {"editor-parent", "editor-packs", "editor-packs-native", "editor-packs-close", "editor-exit"}


def screens(mc):
    result = {"editor-packs": "net.minecraft.client.gui.screens.packs.PackSelectionScreen"}
    if mc != "1.20.1":
        result.update(dict.fromkeys(("editor-cristel", "editor-towns"), "me.shedaniel.clothconfig2.gui.ClothConfigScreen"))
    if mc != "1.21.11":
        result.update(dict.fromkeys(("editor-list", "editor-jupiter"), "com.iafenvoy.jupiter.render.internal.JupiterConfigListScreen"))
        result.update(dict.fromkeys(("editor-local", "editor-changed"), "com.iafenvoy.jupiter.render.screen.SingleConfigScreen"))
    return result


def checks(mc):
    views = screens(mc)
    result = set(views) | {name + "-native" for name in views}
    if mc != "1.20.1":
        result.update(("editor-cristel-close", "editor-towns-close"))
    if mc != "1.21.11":
        result.update(("editor-filter", "editor-restore", "editor-back", "editor-list-close"))
    return result


def inputs(mc, loader):
    projects = {"cristel-lib": "cristellib"}
    if mc != "1.20.1":
        projects["cloth-config"] = "cloth-config" if loader == "fabric" else "cloth_config"
    if mc != "1.21.11":
        projects["jupiter"] = "jupiter"
    files = catalogfiles.inputs(mc, loader, projects, {})
    # The same universal files are used by the village interactions on both loaders.
    files.append(dict(villages.PINS[villages.FABRIC[mc][1]], mod="t_and_t"))
    if loader == "fabric":
        files.append(building.mod_menu(mc))
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {"cristellib": {"1.20.1": "1.1.6", "1.21.1": "3.1.7", "1.21.11": "3.1.7"}.get(mc, "3.1.13"),
                # See villages.Data.stage for file 4923828 on the named Forge classpath.
                "t_and_t": {"1.20.1": "0.0NONE", "1.21.11": "1.13.9", "26.3": "1.13.13"}.get(mc, "1.13.11")}
    for pin in files:
        name = pin["filename"][:-4]
        if pin["mod"] == "jupiter":
            expected["jupiter"] = name.split("-")[1]
        elif pin["mod"] == "cloth_config":
            expected["cloth_config"] = name.removesuffix("-" + loader).rsplit("-", 1)[1]
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
