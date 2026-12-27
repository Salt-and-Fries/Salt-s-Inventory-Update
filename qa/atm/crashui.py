"""Crash Utilities' operator tools include a player inventory with no registered MenuType."""
from . import bhearts, pack

PINS = {
    "1.20.1": {"project": 371813, "file": 4716086, "path": "mods/crashutilities-8.1.4.jar",
                "size": 233000, "sha512": "64228adb77ac2c38bc65f47de5086200e42c5a8e918289e66e65108ddf970706"
                                        "64022830c1eafaddacbf715804f3abc8eda775c93784cfa848d1a4298a45035e"},
    "1.21.1": {"project": 371813, "file": 5993450, "path": "mods/crashutilities-9.0.4.jar",
                "size": 225310, "sha512": "b728916508cdbb866331173599c79edb0a4e90548d57f197f2b441e34b1a7e8a"
                                        "47c214c182c4ffb713ee9b8bc19579902e584a71c1053978d9fecda585cb33b3"},
    "26.1.2": {"project": 371813, "file": 7923031, "path": "mods/crashutilities-10.0.1.jar",
                "size": 232222, "sha512": "310b4f52a1e3e19426e23ca24ccb3e4590c75fed7d731fef7a42b9456923ff8d"
                                        "8d3793104bd40c9661460c70ab99159617aa19c86bc3d1487d60e795634708bc"},
}
PROFILES = tuple(PINS)
VERSIONS = {"1.20.1": "8.1.4", "1.21.1": "9.0.4", "26.1.2": "10.0.1"}
BLOCKS = {}
SCREENS = {"cu-dashboard": "com.darkere.crashutils.Screens.CUScreen",
           "cu-player": "com.darkere.crashutils.Screens.PlayerInvScreen",
           "cu-open": "net.minecraft.client.gui.screens.inventory.ContainerScreen",
           "cu-ender": "net.minecraft.client.gui.screens.inventory.ContainerScreen"}
for route in ("ender", "open", "view"):
    for suffix in ("", "-reopen"):
        SCREENS[f"cu-guest-{route}{suffix}"] = SCREENS["cu-player" if route == "view" else f"cu-{route}"]
FRAMES = set(SCREENS)
CHECKS = {"cu-dashboard", "cu-player", "cu-open", "cu-ender", "cu-native", "cu-conserved"}
CHECKS.update(f"cu-guest-{route}{suffix}" for route in ("ender", "open", "view")
              for suffix in ("-take", "-store", "-server", "-reopen-server", "-reopen-close"))


def stage(version, game):
    pin = PINS[version]
    pack.download(pin, game)
    runtime = "47.4.0" if version == "1.20.1" else pack.read_lock("atm10" if version == "1.21.1" else "atm11")["neoforge"]
    return runtime, {"crashutilities": VERSIONS[version]}, {"files": [pin]}


class Curios:
    PROFILES = ("1.21.1", "26.1.2")
    BLOCKS = BLOCKS
    FRAMES = FRAMES
    CHECKS = CHECKS

    @staticmethod
    def stage(version, game):
        runtime, expected, receipt = stage(version, game)
        lock = pack.read_lock("atm10" if version == "1.21.1" else "atm11")
        pin = next(row for row in lock["files"] if row["project"] == 309927)
        pack.download(pin, game)
        expected["curios"] = "9.6.1+1.21.1" if version == "1.21.1" else "15.0.1+26.1.2"
        receipt["files"].append(pin)
        return runtime, expected, receipt


class Slots(Curios):
    @staticmethod
    def stage(version, game):
        runtime, expected, receipt = stage(version, game)
        _, equipment, additions = bhearts.stage(version, game)
        expected.update(equipment)
        receipt["files"].extend(additions["files"])
        return runtime, expected, receipt
