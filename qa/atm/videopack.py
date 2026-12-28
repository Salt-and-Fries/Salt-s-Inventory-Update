"""Video controls with the exact renderer and shader pack files in each ATM release."""
from . import fabric, pack


PROFILES = ("1.21.1", "26.1.2")
VIDEO = "net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen"
SHADERS = "net.irisshaders.iris.gui.screen.ShaderPackScreen"
SCREENS = {"video-options": "net.minecraft.client.gui.screens.options.OptionsScreen",
           "video-sodium": VIDEO, "video-extra": VIDEO, "video-packs": SHADERS,
           "video-filter": SHADERS, "video-inventory": "net.minecraft.client.gui.screens.inventory.InventoryScreen"}
FRAMES = set(SCREENS)
CHECKS = FRAMES | {"video-return", "video-pause", "video-exit", "video-close", "video-restore", "video-world"}
PROJECTS = {394468: "sodium", 447673: "sodium_extra", 455508: "iris", 915902: "euphoria_patcher", 1583035: "iris_search"}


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
