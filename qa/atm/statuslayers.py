"""Spider Overhaul web overlay and Colorful Hearts HUD, config and return paths."""
from . import building, catalogfiles, fabric

PROFILES = building.PROFILES
FRAMES = {"effects-clear", "effects-active", "effects-character", "effects-expired"}
CHECKS = {"effects-clear", "effects-active", "effects-character", "effects-expired", "effects-return"}
HEARTS = {"1.20.1": "4.3.16", "1.21.1": "10.5.9", "1.21.11": "21.11.0",
          "26.1.2": "26.1.2.0", "26.2": "26.2.0.0"}


def screens(mc):
    pages = {}
    if mc != "1.21.11":
        pages["effects-spiders"] = "me.shedaniel.clothconfig2.gui.ClothConfigScreen"
    if mc != "26.3":
        config = "terrails.colorfulhearts.config.screen."
        pages["effects-colors"] = config + "ConfigurationScreen"
        for name in ("health", "absorption"):
            pages["effects-" + name] = config + "ColorSelectionScreen"
    return pages


def inputs(mc, loader):
    projects = {}
    if mc != "26.3":
        projects["colorful-hearts"] = "colorfulhearts"
    # Fabric 1Utnq2NN crashes in LivingEntity even without SIU (52230405399).
    # Keep testing the independent Colorful Hearts release on both 1.21.11 loaders.
    if mc != "1.21.11":
        projects["spider-overhaul"] = "spider-overhaul" if loader == "fabric" else "spider_overhaul"
        projects["cloth-config"] = "cloth-config" if loader == "fabric" else "cloth_config"
    files = catalogfiles.inputs(mc, loader, projects, {}, ("Shared", "Native"))
    if loader == "fabric":
        files.append(building.mod_menu(mc))
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {}
    if mc != "26.3":
        expected["colorfulhearts"] = HEARTS[mc]
    if mc != "1.21.11":
        cloth = next(pin["filename"] for pin in files if pin["mod"] == "cloth_config")
        expected["cloth_config"] = cloth.removesuffix(".jar").removesuffix("-" + loader).rsplit("-", 1)[1]
        release = "Forge-v1.20" if loader == "forge" else "NeoForge-v" + mc[:4]
        expected["spider_overhaul"] = "0.1.1-" + release
    return catalogfiles.runtime(mc, loader), expected, {
        "artifacts": [fabric.artifact(pin, game) for pin in files]}
