"""Fzzy Config's client commands and a QA-only provider using the public API."""
from . import building, catalogfiles, fabric, pack

PROFILES = building.PROFILES
SCREENS = dict.fromkeys(("fzzy-root", "fzzy-detail"), "me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreen")
SCREENS.update(dict.fromkeys(("fzzy-configure", "fzzy-subscope", "fzzy-reload"),
                             "net.minecraft.client.gui.screens.ChatScreen"))
FRAMES = set(SCREENS)
CHECKS = FRAMES | {name + "-native" for name in FRAMES} | {
    "fzzy-register", "fzzy-configure-chat", "fzzy-root-close", "fzzy-subscope-chat", "fzzy-detail-close",
    "fzzy-reload-chat", "fzzy-reloaded"}
FABRIC_KOTLIN = {
    "mod": "fabric-language-kotlin", "project_id": "Ha28R6CL", "version_id": "5gm6MHc3",
    "filename": "fabric-language-kotlin-1.14.4+kotlin.2.5.0.jar",
    "sha512": "abba59557a24f1a8d01d5d34106bea4ab3af5e20a3329ca09ec838247105eacdc"
              "adf8c6bbf8c94a7849623df6b28efab17dd6fbe3729a57c83af982db6e9aac7",
}


def inputs(mc, loader):
    if mc == "1.21.1" and loader == "neoforge":
        # The pack file is identical to the audit's Modrinth jRuOkBAG.
        pin, = (file for file in pack.read_lock("atm10")["files"] if file["project"] == 1005914)
        return [archive(pin, "fzzy_config")]
    return catalogfiles.inputs(mc, loader, {"fzzy-config": "fzzy_config"}, {})


def archive(pin, mod):
    return dict(project_id=str(pin["project"]), version_id=str(pin["file"]), mod=mod, curseforge=True,
                filename=pin["path"].removeprefix("mods/"), size=pin["size"], sha512=pin["sha512"])


def kotlin(mc, loader):
    if loader == "fabric":
        return FABRIC_KOTLIN
    if loader == "forge":
        return dict(project_id="351264", version_id="9695363", mod="kotlinforforge", curseforge=True,
                    filename="kotlinforforge-4.13.0-all.jar", size=8131545,
                    sha512="1a49bac34deb37bb21f8238deb121ab0bcd3dd03c4232da7fb49d7f9e14823c6"
                           "22f70c782d32069b85528371c534ae81dbdc17be5a578a8fcc635709e1792f90")
    lock = pack.read_lock("atm10" if mc == "1.21.1" else "atm11")
    pin, = (file for file in lock["files"] if file["project"] == 351264)
    return archive(pin, "kotlinforforge")


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    files.append(kotlin(mc, loader))
    expected = {"fzzy_config": files[0]["filename"].removeprefix("fzzy_config-").removesuffix(".jar"),
                "kotlinforforge": files[1]["filename"].split("-")[1]}
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
