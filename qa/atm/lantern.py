"""Torchmaster's range displays and slotless 1.21.1 Feral Flare Lantern."""
from . import pack

PROFILES = ("1.20.1", "1.21.1")
BLOCKS = {"torch-lantern": "torchmaster:feral_flare_lantern"}
LANTERN = {*BLOCKS, "torch-changed", "torch-restored"}
CONTROLS = {"torch-lantern-" + field for field in ("menu-type", "api-definition", "captured-session", "session-closed")}
CONTROLS.update({"torch-changed-server", "torch-restored-server"})
LIGHTS = ("megatorch", "dreadlamp")
EDITOR = "net.xalcon.torchmaster.client.gui.EntityBlockingLightSettingsScreen"
SETTINGS = {"torch-" + name + "-" + state: "torchmaster:" + name for name in LIGHTS
            for state in ("open", "enable", "color", "reopen", "disable")}
FRAMES = {"torch-" + name + "-inventory" for name in LIGHTS}
CHECKS = {"torch-" + name + "-" + state for name in LIGHTS for state in ("back", "no-session")}


def world(version):
    suffixes = ("show", "tint", "hide") if version == "1.20.1" else ("volume",)
    return {"torch-" + name + "-" + state for name in LIGHTS for state in suffixes}


def stage(version, game):
    if version == "1.20.1":
        pin = {"project": 254268, "file": 5849456, "path": "mods/torchmaster-20.1.9.jar", "size": 119348,
               "sha512": "9d813c615bd084d7115d542aab5394911e0c403c6ef0a986aa7cbe25a887d59c"
                         "5f0145c91997b4a1c025c2c790889e0a1b19f9814fc3e7c4312c5433a7976e0f"}
        pack.download(pin, game)
        return "47.4.0", {"torchmaster": "20.1.9"}, {"files": [pin]}
    lock = pack.read_lock("atm10")
    pin = next(file for file in lock["files"] if file["project"] == 254268)
    pack.download(pin, game)
    return lock["neoforge"], {"torchmaster": "21.1.13"}, {"files": [pin]}
