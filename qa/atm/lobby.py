"""Native server list with local compatibility replies and the account method chooser."""
from . import building, catalogfiles, fabric, pack

PROFILES = building.PROFILES
MODRINTH = {
    "auZ4x8at": "BetterCompatibilityChecker-3.0.1-build.58+mc1.20.jar",
    "gatP97QZ": "BetterCompatibilityChecker-fabric-4.0.1+mc1.20.1.jar",
}
FRAMES = {"lobby-match", "lobby-mismatch", "lobby-return"}
CHECKS = FRAMES | {"front-scale", "lobby-list", "front-joined"}


def screens(mc, loader, accounts=False):
    views = dict.fromkeys(("lobby-match", "lobby-mismatch"), "net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen")
    views["lobby-return"] = "net.minecraft.client.gui.screens.TitleScreen"
    neoauth = accounts and mc in ("1.20.1", "1.21.1")
    if loader != "forge" or neoauth:
        package = "impl.gui" if mc == "1.20.1" else "api.gui.screen"
        views["lobby-auth"] = f"me.axieum.mcmod.authme.{package}.AuthMethodScreen"
        if neoauth:
            views["lobby-auth"] = "com.mrbysco.neoauth.impl.gui.AuthMethodScreen"
        views["lobby-cancel"] = views["lobby-match"]
        views["lobby-disconnected"] = "net.minecraft.client.gui.screens.DisconnectedScreen"
        views["lobby-relogin"] = views["lobby-auth"]
        views["lobby-restored"] = views["lobby-match"]
    if accounts:
        views["lobby-title"] = views["lobby-return"]
        if loader == "neoforge":
            views["lobby-client"] = "net.neoforged.neoforge.client.gui.ConfigurationScreen$ConfigurationSectionScreen"
    return views


def inputs(mc, loader, accounts=False, packed=False):
    projects = {"better-compatibility-checker": "bcc"}
    # BCC 21.1.8 references IConfigSpec at entry without declaring the Fabric port.
    if mc == "1.21.1" and loader == "fabric":
        projects["forge-config-api-port"] = "forgeconfigapiport"
    if accounts:
        projects["unrestricted"] = "unrestricted"
        if mc in ("1.20.1", "1.21.1") and not packed:
            projects["neoauth"] = "neo_auth"
    if loader != "forge" and (not accounts or mc == "26.1.2"):
        projects["auth-me"] = "authme"
        if mc == "1.20.1":
            projects["cloth-config"] = "cloth-config"
        else:
            projects.update({"resourceful-config": "resourcefulconfig", "resourceful-lib": "resourcefullib"})
    return catalogfiles.inputs(mc, loader, projects, MODRINTH, ("Native", "Shared"))


def stage(mc, game, accounts=False, packed=False):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader, accounts, packed)
    expected = {pin["mod"]: pin["filename"][:-4].rsplit("-", 1)[1] for pin in files}
    if loader == "forge":
        expected["bcc"] = "3.0.1-build.58+mc1.20"
    if accounts:
        expected["unrestricted"] = mc + "-1.0.0"
    receipt = {"artifacts": [fabric.artifact(pin, game) for pin in files]}
    if packed:
        lock = pack.read_lock("atm10")
        pin, = [pin for pin in lock["files"] if pin["project"] == 1140741]
        pack.download(pin, game)
        receipt.update(files=[pin], source="atm10")
        expected["neo_auth"] = "1.0.1"
        return lock["neoforge"], expected, receipt
    return catalogfiles.runtime(mc, loader), expected, receipt


class Accounts:
    PROFILES = ("1.20.1", "1.21.1", "26.1.2")
    FRAMES = FRAMES
    CHECKS = CHECKS | {"lobby-settings-return"}

    @staticmethod
    def stage(mc, game):
        return stage(mc, game, accounts=True)


class PackAccounts(Accounts):
    PROFILES = ("1.21.1",)

    @staticmethod
    def stage(mc, game):
        return stage(mc, game, accounts=True, packed=True)
