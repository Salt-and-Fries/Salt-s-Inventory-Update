"""Creature options and item-drop settings through the registered configuration factories."""
from . import building, catalogfiles, fabric

PROFILES = building.PROFILES
PREVIEWS = {"tiny-plain", "tiny-ghost", "tiny-away", "tiny-return", "tiny-place"}
FRAMES = {"options-mobs", "options-search", "options-reopen"}
CHECKS = FRAMES | {"options-parent", "options-clear", "options-mobs-return", "options-close", "options-world"}
CHECKS.update(name + "-native" for name in FRAMES)
CHECKS.update(PREVIEWS | {"tiny-confirm"})
YACL = "yet_another_config_lib_v3"


def has_tiny_screen(mc, fabric_loader):
    return mc != "1.20.1" and not (fabric_loader and mc == "1.21.11")


def screens(mc, fabric_loader):
    views = dict.fromkeys(FRAMES, "dev.isxander.yacl3.gui.YACLScreen")
    if fabric_loader and mc.startswith("1."):
        views["options-drops"] = "me.shedaniel.clothconfig2.gui.ClothConfigScreen"
    elif mc != "1.20.1":
        views["options-drops"] = "net.neoforged.neoforge.client.gui.ConfigurationScreen$ConfigurationSectionScreen"
    if has_tiny_screen(mc, fabric_loader):
        views["options-tiny"] = "net.neoforged.neoforge.client.gui.ConfigurationScreen$ConfigurationSectionScreen"
    return views


def tiny_version(mc, loader):
    return {
        "1.20.1": ("Iw9m0qyq", "w8rtb21z"), "1.21.1": ("yYulbmLe", "I0hloNa8"),
        "1.21.11": ("Dkl241i7", "coqlCYox"), "26.1.2": ("ZsNSdx2p", "10jhqaKw"),
        "26.2": ("lIMP1v5v", "i7mOHI7y"), "26.3": ("dhwJPGcj", "SnXilijt"),
    }[mc][loader == "fabric"]


def inputs(mc, loader):
    projects = {"variants-and-ventures": "variantsandventures", "get-it-together-drops": "getittogetherdrops",
                "yacl": YACL}
    if loader == "fabric":
        if mc.startswith("1."):
            projects["cloth-config"] = "cloth-config"
        if mc != "1.21.11":
            projects["forge-config-api-port"] = "forgeconfigapiport"
    projects["tinymultiblocklib"] = "tinymultiblocklib"
    port = "neo" if loader == "neoforge" else loader
    release = "3.1" if mc == "1.21.11" else "4.0.1"
    filename = f"tiny-multiblock-lib-{port}-{mc}-{release}.jar"
    files = catalogfiles.inputs(mc, loader, projects, {tiny_version(mc, loader): filename}, ("Native", "Shared"))
    if loader == "fabric":
        files.append(building.mod_menu(mc))
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    yacl, = (pin["filename"] for pin in files if pin["mod"] == YACL)
    drops, = (pin["filename"] for pin in files if pin["mod"] == "getittogetherdrops")
    expected = {"variantsandventures": "1.0.31", "getittogetherdrops": drops[:-4].rsplit("-", 1)[1],
                YACL: yacl[:-4].split("-", 1)[1].replace("-26.", "+26.")}
    expected["tinymultiblocklib"] = "3.1" if mc == "1.21.11" else "4.0.1"
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
