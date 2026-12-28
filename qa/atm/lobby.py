"""Native server list with local compatibility replies and the account method chooser."""
from . import building, catalogfiles, fabric

PROFILES = building.PROFILES
MODRINTH = {
    "auZ4x8at": "BetterCompatibilityChecker-3.0.1-build.58+mc1.20.jar",
    "gatP97QZ": "BetterCompatibilityChecker-fabric-4.0.1+mc1.20.1.jar",
}
FRAMES = {"lobby-match", "lobby-mismatch", "lobby-return"}
CHECKS = FRAMES | {"front-scale", "lobby-list", "front-joined"}


def screens(mc, loader):
    views = dict.fromkeys(("lobby-match", "lobby-mismatch"), "net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen")
    views["lobby-return"] = "net.minecraft.client.gui.screens.TitleScreen"
    if loader != "forge":
        package = "impl.gui" if mc == "1.20.1" else "api.gui.screen"
        views["lobby-auth"] = f"me.axieum.mcmod.authme.{package}.AuthMethodScreen"
        views["lobby-cancel"] = views["lobby-match"]
        views["lobby-disconnected"] = "net.minecraft.client.gui.screens.DisconnectedScreen"
        views["lobby-relogin"] = views["lobby-auth"]
        views["lobby-restored"] = views["lobby-match"]
    return views


def inputs(mc, loader):
    projects = {"better-compatibility-checker": "bcc"}
    # BCC 21.1.8 references IConfigSpec at entry without declaring the Fabric port.
    if mc == "1.21.1" and loader == "fabric":
        projects["forge-config-api-port"] = "forgeconfigapiport"
    if loader != "forge":
        projects["auth-me"] = "authme"
        if mc == "1.20.1":
            projects["cloth-config"] = "cloth-config"
        else:
            projects.update({"resourceful-config": "resourcefulconfig", "resourceful-lib": "resourcefullib"})
    return catalogfiles.inputs(mc, loader, projects, MODRINTH, ("Native", "Shared"))


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {pin["mod"]: pin["filename"][:-4].rsplit("-", 1)[1] for pin in files}
    if loader == "forge":
        expected["bcc"] = "3.0.1-build.58+mc1.20"
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
