"""Video controls with the exact renderer and shader pack files in each ATM release."""
import json
from pathlib import Path

from . import catalogfiles, fabric, pack


PROFILES = ("1.21.1", "26.1.2")
VIDEO = "net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen"
SHADERS = "net.irisshaders.iris.gui.screen.ShaderPackScreen"
SCREENS = {"video-options": "net.minecraft.client.gui.screens.options.OptionsScreen",
           "video-sodium": VIDEO, "video-extra": VIDEO, "video-packs": SHADERS,
           "video-filter": SHADERS, "video-inventory": "net.minecraft.client.gui.screens.inventory.InventoryScreen"}
FRAMES = set(SCREENS)
CHECKS = FRAMES | {"video-return", "video-pause", "video-exit", "video-close", "video-restore", "video-world"}
PROJECTS = {394468: "sodium", 447673: "sodium_extra", 455508: "iris", 915902: "euphoria_patcher", 1583035: "iris_search"}


def screens(mc, scenario):
    if mc != "1.20.1":
        return SCREENS
    legacy = ("org.embeddedt.embeddium.gui.EmbeddiumVideoOptionsScreen" if scenario == "oculus"
              else "me.jellysquid.mods.sodium.client.gui.SodiumOptionsGUI")
    return {**SCREENS, "video-sodium": legacy, "video-extra": legacy,
            "video-options": "net.minecraft.client.gui.screens.OptionsScreen"}


def stage(mc, game):
    legacy = mc == "1.21.1"
    lock = pack.read_lock("atm10" if legacy else "atm11")
    expected = {"sodium": "0.8.13+mc1.21.1" if legacy else "0.9.2+mc26.1.2",
                "sodium_extra": "0.9.5+mc" + mc,
                "iris": "1.8.14-beta.1+mc1.21.1" if legacy else "1.11.4+mc26.1.2",
                "euphoria_patcher": "1.11.7-r5.10.1-neoforge", "iris_search": "1.9.0-neoforge"}
    artifacts, shaders = [], []
    for pin in lock["files"]:
        if pin["path"].startswith("shaderpacks/"):
            pack.download(pin, game)
            shaders.append(pin)
        elif pin["project"] in PROJECTS:
            artifacts.append(fabric.artifact(dict(project_id=str(pin["project"]), version_id=str(pin["file"]),
                filename=pin["path"].split("/")[1], size=pin["size"], mod=PROJECTS[pin["project"]],
                curseforge=True, sha512=pin["sha512"]), game))
    if len(artifacts) != len(expected) or len(shaders) != (4 if legacy else 6):
        raise ValueError("Incomplete ATM graphics profile")
    return lock["neoforge"], expected, {"artifacts": artifacts, "shaderpacks": shaders}


class Settings:
    PROFILES = PROFILES
    FRAMES = {"shader-selected", "shader-settings", "shader-bloom"}
    CHECKS = FRAMES | {"front-scale", "shader-list", "shader-patched", "shader-search", "shader-return",
                       "shader-off", "front-joined"}
    stage = staticmethod(stage)


# Sodium 0.9.4 excludes Iris <= 1.11.4 on these two versions. Test the
# audited renderer pair separately, and the compatible pair with Iris.
IRIS_RENDERERS = json.loads(Path(__file__).with_name("iris-renderers.json").read_bytes())


def inputs(mc, loader, *, sodium_only=False):
    renderers = {"sodium": "sodium", "sodium-extra": "sodium-extra" if loader == "fabric" else "sodium_extra"}
    if sodium_only:
        return catalogfiles.inputs(mc, loader, renderers, {}, ("Native",))
    projects = {"irisshaders": "iris", "iris-search": "iris_search", "euphoria-patches": "euphoria_patcher"}
    if mc not in IRIS_RENDERERS:
        projects.update(renderers)
    files = catalogfiles.inputs(mc, loader, projects, {}, ("Native",))
    return files + IRIS_RENDERERS.get(mc, {}).get(loader, [])


def shaders(game):
    # The newer pack supplies six original entries, enough to expose the
    # search field even before Euphoria generates the two patched versions.
    files = [pin for pin in pack.read_lock("atm11")["files"] if pin["path"].startswith("shaderpacks/")]
    for pin in files:
        pack.download(pin, game)
    return files


class Standalone:
    PROFILES = ("1.21.1", "1.21.11", "26.1.2", "26.2", "26.3")
    CHECKS = CHECKS
    FRAMES = FRAMES

    @staticmethod
    def stage(mc, game):
        files = inputs(mc, "neoforge")
        iris = {"1.21.1": "1.8.14-beta.1", "1.21.11": "1.10.8", "26.1.2": "1.11.4",
                "26.2": "1.11.4", "26.3": "1.12.3"}
        expected = {"sodium": ("0.8.15" if mc.startswith("1.") else "0.9.4") + "+mc" + mc,
                    "sodium_extra": ("0.9.7" if mc in ("1.21.1", "26.3") else "0.9.6") + "+mc" + mc,
                    "iris": iris[mc] + "+mc" + mc, "iris_search": "1.9.0-neoforge",
                    "euphoria_patcher": "1.11.8-r5.10.1-neoforge"}
        if mc in IRIS_RENDERERS:
            expected.update(sodium="0.9.2+mc" + mc, sodium_extra="0.9.5+mc" + mc)
        runtime = pack.read_lock("atm10")["neoforge"] if mc == "1.21.1" else catalogfiles.runtime(mc, "neoforge")
        return runtime, expected, {
            "artifacts": [fabric.artifact(pin, game) for pin in files], "shaderpacks": shaders(game)}


class Oculus:
    PROFILES = ("1.20.1",)
    FRAMES = FRAMES - {"video-extra"}
    CHECKS = CHECKS - {"video-extra"}

    @staticmethod
    def stage(mc, game):
        from . import colorwheel
        files = catalogfiles.inputs(mc, "forge", {"iris-search": "iris_search",
                                    "euphoria-patches": "euphoria_patcher"}, {}, ("Native",))
        files.extend(pin for pin in colorwheel.pins(mc, "forge")
                     if pin["filename"].startswith(("oculus-", "embeddium-")))
        expected = {"oculus": "1.8.0", "embeddium": "0.3.31+mc1.20.1",
                    "iris_search": "1.9.0-forge", "euphoria_patcher": "1.11.8-r5.10.1-forge"}
        return "47.4.0", expected, {"artifacts": [fabric.artifact(pin, game) for pin in files],
                                   "shaderpacks": shaders(game)}


class Sodium:
    PROFILES = tuple(IRIS_RENDERERS)
    FRAMES = FRAMES - {"video-packs", "video-filter"}
    CHECKS = CHECKS - {"video-packs", "video-filter", "video-exit"}

    @staticmethod
    def stage(mc, game):
        files = inputs(mc, "neoforge", sodium_only=True)
        expected = {"sodium": "0.9.4+mc" + mc, "sodium_extra": "0.9.6+mc" + mc}
        # 26.1.2.99 embeds MixinExtras 0.5.4, which breaks on a published
        # redirect before title. ATM11's 26.1.2.130 supplies 0.5.5.
        runtime = pack.read_lock("atm11")["neoforge"] if mc == "26.1.2" else catalogfiles.runtime(mc, "neoforge")
        return runtime, expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
