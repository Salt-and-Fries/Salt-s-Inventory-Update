"""Visual options accessed via the loader's mod settings factories."""
from . import building, catalogfiles, fabric, modoptions


PROFILES = ("1.20.1", "1.21.1", "1.21.11")
FRAMES = {"display-parent"}
CHECKS = FRAMES | {"display-world"}


def screens(mc, is_fabric, desktop):
    views = {"display-parent": "net.minecraft.client.gui.screens.PauseScreen"}
    if is_fabric:
        if desktop:
            views.update(dict.fromkeys(("display-model", "display-model-search"), "dev.isxander.yacl3.gui.YACLScreen"))
    else:
        package = "de.nekeras.borderless." + ("" if mc == "1.20.1" else "neoforge.")
        views.update(dict.fromkeys(("display-border", "display-changed", "display-reopen"),
                                   package + "client.gui.ConfigScreen"))
    return views


def inputs(mc, loader):
    projects = {}
    if mc != "1.21.11":
        projects["model-gap-fix"] = "modelfix"
    if loader == "fabric":
        projects["yacl"] = modoptions.YACL
    else:
        projects["borderless"] = "borderlesswindow"
    files = catalogfiles.inputs(mc, loader, projects, {}, ("Native", "Shared"))
    if loader == "fabric":
        files.append(building.mod_menu(mc))
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {"borderlesswindow": {"1.20.1": "1.20-1.6.0", "1.21.1": "1.21.1-1.7.5_1",
                                     "1.21.11": "1.21.11-1.7.6"}[mc]}
    if mc != "1.21.11":
        expected["modelfix"] = "1.15" if mc == "1.20.1" else "1.21-1.10"
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(file, game) for file in files]}
