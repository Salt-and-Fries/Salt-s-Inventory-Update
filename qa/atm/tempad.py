"""TemPad 2.x opens a standalone map. 3.x adds inventory-bearing app and device menus."""
from . import pack

PROFILES = ("1.20.1", "1.21.1")
EDITOR = {"tp-create", "tp-name"}
TRAVEL = EDITOR | {"tp-saved", "tp-selected"}
PALETTE = {"tp-palette", "tp-hue"}
COLORS = PALETTE | {"tp-tinted"}
STATION = {"tp-station", "tp-station-select", "tp-station-reopened"}
CARD = {"tp-wallet-map", "tp-wallet-find", "tp-wallet-select"}
FRAMES = {"tp-map"} | TRAVEL
CHECKS = {"tp-map-return", "tp-map-menu", "tp-travel-return"} | {f"{name}-standalone" for name in TRAVEL}
MAP = "tempad:tempad"
WALLET = "tempad:card_wallet"
METRONOME = "tempad:metronome"
ROOT = "earth.terrarium.tempad.client.screen."
LEGACY = "me.codexadrian.tempad.client.gui.ConsolidatedScreen"
ROUTES = {"tp-wallet": (WALLET, "tempad:wallet", ROOT + "WalletScreen", 54),
          "tp-metronome": (METRONOME, METRONOME, ROOT + "MetronomeScreen", 44),
          "tp-map": (MAP, "tempad:teleport", ROOT + "tempad.TeleportScreen", 36)}
PINS = {
    5515064: (514923, "tempad-forge-1.20.1-2.3.4.jar", 194421,
              "03b240ab5677361b9eb593e982922cb6ac1d122d55aa1c8e926193b8f71c2f5f"
              "5adaeb95550d705eb10dbd3df95344c0da281a7b660d216d24c1f08bcaea9aca"),
    5515065: (514923, "tempad-fabric-1.20.1-2.3.4.jar", 190984,
              "2fd9ce9e211cf35a5cb83dbd070960e65b27da3ea256d150d0c15e63f55c46f6"
              "c3b42a2fb30adcf5f47c21d282a751261bcdfdb0911d6250f5bc46cfff792b17"),
    5659871: (570073, "resourcefullib-forge-1.20.1-2.1.29.jar", 432753,
              "8dbe951d431545a7d18081a8b11a52a248e6d8ff9862ae6462b0f5a6f57ff523"
              "af12704c3adb071ae99a7c5c1dd895bd7875dea59f9c4956c1597a668b6e8820"),
    5659872: (570073, "resourcefullib-fabric-1.20.1-2.1.29.jar", 431646,
              "d3fcf5440c9359ee84cdec6ab198a6b2e10e5b1939995d2b12837ffdaa1f82d3"
              "caa80b14107cf02380718c65f20672b1faca3a498d2b41d79c79de34b2f7189b"),
    6223996: (714059, "resourcefulconfig-fabric-1.20.1-2.1.3.jar", 135078,
              "858a1730846637c42333793d8531ef98574bfff343703e2d8637d4bc8a4ed35e"
              "1fcab2bb67e263277165e3469fcb8dfe77acae7d91512b26e9fec5157e51d9ec"),
    6231176: (714059, "resourcefulconfig-forge-1.20.1-2.1.3.jar", 136923,
              "2e05fe27529d00d7808a83dbe0c475a0fb96a20ebfd5c9767f4cc8dcd9a865e2"
              "0a18de41fb9ed710e5cd2e0211c30303b43c1f22702af1d50ee7212ad83a54d3"),
}


def fabric_pins():
    return [dict(project_id=str(project), version_id=str(file), filename=name, curseforge=True,
                 size=size, sha512=digest)
            for file in (5515065, 5659872, 6223996) for project, name, size, digest in [PINS[file]]]


def stage(version, game):
    if version == "1.20.1":
        runtime = "47.4.0"
        files = [dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)
                 for file in (5515064, 5659871, 6231176) for project, name, size, digest in [PINS[file]]]
        expected = dict(tempad="2.3.4", resourcefullib="2.1.29", resourcefulconfig="2.1.3")
    else:
        lock = pack.read_lock("atm10")
        runtime = lock["neoforge"]
        files = [next(row for row in lock["files"] if row["project"] == project)
                 for project in (514923, 570073, 714059, 351264)]
        expected = dict(tempad="3.0.4", resourcefullib="3.0.12", resourcefulconfig="3.0.11",
                        kotlinforforge="5.13.0", olympus="1.0.18")
    for file in files:
        pack.download(file, game)
    return runtime, expected, {"files": files}
