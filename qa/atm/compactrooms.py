"""Compact Machines preview, guide and experimental room upgrades."""
from . import pack

PROFILES = ("1.20.1", "1.21.1")
FRAMES = {"room-preview"}
CHECKS = {"room-enter", "room-exit", "room-preview"}
DEVICE = "compactmachines:personal_shrinking_device"
MENU = "compactmachines:room_upgrades"
ROOT = "dev.compactmods.machines."


def screens(mc):
    if mc == "1.20.1":
        return {"room-guide": ROOT + "client.gui.PersonalShrinkingDeviceScreen",
                "room-preview": ROOT + "room.client.MachineRoomScreen"}
    return {"room-preview": ROOT + "client.room.MachineRoomScreen",
            "room-isolated": ROOT + "room.ui.upgrades.RoomUpgradeScreen",
            "room-upgrades": ROOT + "room.ui.upgrades.RoomUpgradeScreen"}


def stage(mc, game):
    if mc == "1.20.1":
        source, runtime, version = "forge", "47.4.0", "6.0.3"
        jar = dict(project=224218, file=6000230, path="mods/compactmachines-forge-6.0.3.jar", size=678631,
                   sha512="7b550233ae8422252e673cfe48180c6c594b365626d201b4f2b3a7ea005f490e"
                          "56eb618d309c38bdc5db26ecbebabffdeef2c3609e02508a213762cef1298cc3")
    else:
        lock = pack.read_lock("atm10")
        source, runtime, version = "atm10", lock["neoforge"], "7.0.89"
        jar = next(entry for entry in lock["files"] if entry["project"] == 224218)
    pack.download(jar, game)
    return runtime, {"compactmachines": version}, {"source": source, "files": [jar]}
