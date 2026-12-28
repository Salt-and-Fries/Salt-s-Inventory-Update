"""Jupiter and Cristel settings, a Towns and Towers config, shared controls and pack presentation."""
from . import building, catalogfiles, fabric, villages

PROFILES = building.PROFILES
OPENGL = "editorsgl-26.3"
FRAMES = {"editor-packs"}
CHECKS = {"editor-parent", "editor-packs", "editor-packs-native", "editor-packs-close", "editor-exit"}


def verify_backend(profile, log):
    backend = {OPENGL: "OpenGL", "editors-26.3": "Vulkan"}.get(profile)
    if backend:
        with log.open(encoding="utf8", errors="replace") as lines:
            if not any(f"Using graphics backend {backend}" in line for line in lines):
                raise RuntimeError(f"The {profile} comparison requires {backend}")


def screens(mc, fabric_loader):
    result = {"editor-packs": "net.minecraft.client.gui.screens.packs.PackSelectionScreen"}
    if mc.startswith("26."):
        result["editor-refresh"] = result["editor-packs"]
        if not fabric_loader and mc in ("26.1.2", "26.3"):
            result["editor-stream"] = ""
        if not fabric_loader:
            result["editor-particles"] = "net.neoforged.neoforge.client.gui.ConfigurationScreen"
    if mc in ("1.20.1", "1.21.1") or fabric_loader:
        result["editor-widgets"] = "org.siu.fixture.LibraryControls"
    if mc == "1.21.1":
        result.update(dict.fromkeys(("editor-discord", "editor-patreon"), result["editor-widgets"]))
    if fabric_loader and mc != "1.20.1":
        result["editor-scroll"] = result["editor-widgets"]
    if mc != "1.20.1":
        result.update(dict.fromkeys(("editor-cristel", "editor-towns"), "me.shedaniel.clothconfig2.gui.ClothConfigScreen"))
    if mc != "1.21.11":
        result.update(dict.fromkeys(("editor-list", "editor-jupiter"), "com.iafenvoy.jupiter.render.internal.JupiterConfigListScreen"))
        result.update(dict.fromkeys(("editor-local", "editor-changed"), "com.iafenvoy.jupiter.render.screen.SingleConfigScreen"))
    return result


def checks(mc, fabric_loader):
    views = screens(mc, fabric_loader)
    result = set(views) | {name + "-native" for name in views}
    if "editor-stream" in views:
        result.add("editor-stream-visible")
    if "editor-particles" in views:
        result.add("editor-particles-close")
    if "editor-widgets" in views:
        result.add("editor-widgets-close")
    if "editor-scroll" in views:
        result.add("editor-scroll-back")
    if mc in ("1.20.1", "1.21.1"):
        result.update(("editor-increment", "editor-decrement"))
    if mc != "1.20.1":
        result.update(("editor-cristel-close", "editor-towns-close"))
    if mc != "1.21.11":
        result.update(("editor-filter", "editor-restore", "editor-back", "editor-list-close"))
    return result


def inputs(mc, loader):
    projects = {"cristel-lib": "cristellib", "cobweb": "cobweb", "valhelsia-core": "valhelsia_core"}
    if mc != "1.21.11":
        projects["epherolib"] = "epherolib"
    if loader == "fabric" and mc != "1.20.1":
        projects["cyclops-core"] = "cyclopscore"
    if mc != "1.20.1":
        projects["cloth-config"] = "cloth-config" if loader == "fabric" else "cloth_config"
    if mc != "1.21.11":
        projects["jupiter"] = "jupiter"
    if loader == "neoforge" and mc.startswith("26."):
        projects["magic-particles-lib"] = "magicparticleslib"
    if loader == "fabric" and mc == "1.20.1":
        projects["valkyrielib"] = "valkyrielib"
    files = catalogfiles.inputs(mc, loader, projects, {"DeN9TEO5": "valkyrielib-fabric-1.20.1-4.0.4.0.jar"})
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
    expected["cobweb"] = "2.2.0" if mc.startswith("26.") else "1.0.1" if mc == "1.20.1" else "1.4.0"
    expected["valhelsia_core"] = {"1.20.1": "1.1.2", "1.21.1": "1.1.6", "1.21.11": "1.1.5",
                                  "26.3": "1.1.9"}.get(mc, "1.1.7")
    if mc != "1.21.11":
        expected["epherolib"] = {"1.20.1": "0.1.2", "1.21.1": "1.2.0"}.get(mc, "1.3.0")
    for pin in files:
        name = pin["filename"][:-4]
        if pin["mod"] == "magicparticleslib":
            expected["magicparticleslib"] = name.rsplit("-", 1)[1]
        elif pin["mod"] == "jupiter":
            expected["jupiter"] = name.split("-")[1]
        elif pin["mod"] == "cloth_config":
            expected["cloth_config"] = name.removesuffix("-" + loader).rsplit("-", 1)[1]
    runtime = "26.3.0.119" if mc == "26.3" else catalogfiles.runtime(mc, loader)
    return runtime, expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
