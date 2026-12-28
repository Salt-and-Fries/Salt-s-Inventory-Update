"""Classic assembly, world-space workbench and key-accessed storage share one physical table."""
from . import pack

PROFILES = ("1.21.1", "26.1.2")
MOD = "hephaestus_tools"
PREFIX = MOD + ":"
PACKAGE = "com.titammods.hephaestus_tools.tables.screen."
ROUTES = {"ht-classic": ("arsenal_table", "ArsenalTableScreen"),
          "ht-storage": ("forge_storage", "ForgeStorageScreen"),
          "ht-modern": ("arsenal_workbench", "WorkbenchScreen")}
BLOCKS = dict.fromkeys(ROUTES, PREFIX + "arsenal_table")
CHOICES = {"ht-tool", "ht-modify", "ht-mastery", "ht-build"}
DRAWER = {"ht-expanded", "ht-compact"}
ASSEMBLY = {"ht-preview", "ht-crafted"}
FRAMES = set(BLOCKS) | CHOICES | DRAWER | ASSEMBLY
CHECKS = {"ht-modern", "ht-camera", "ht-restored"} | {name + "-authority" for name in CHOICES}
CHECKS.add("ht-crafted-authority")
CHECKS.update(state + "-" + suffix for state in DRAWER for suffix in ("count", "authority", "clear", "rows"))
CHECKS.update(label + "-" + suffix for label in ("ht-classic", "ht-storage")
              for suffix in ("menu-type", "slot-count", "api-definition", "captured-session", "session-closed", "inventory"))
EXTRA = {
    10182494: {"project": 1862541, "file": 10182494, "path": "mods/titamlib-neoforge-26.1.2-1.0.3.jar",
               "size": 53288, "sha512": "3974c1c6e48902b890e2d6d0491adca2b9e40a6d25e5df596bf12f4ef4fa910a"
                                       "db7270f6c378684d39beb631d709d01dc67abe8902fd925e391bfb11e01ad4fc"},
    10198508: {"project": 1725286, "file": 10198508, "path": "mods/hephaestus_tools-neoforge-26.1.2-1.1.0.jar",
               "size": 3167840, "sha512": "f7ffebbe04c51fa171599df4412139dd9225f656c4bb1442445bc9e6a9d917d3"
                                       "13fd03c4e137d23525d2f434776410529571f3e3d051b630d1ba32a4fc03033c"},
    10315360: {"project": 1862541, "file": 10315360, "path": "mods/titamlib-neoforge-1.21.1-1.0.3.jar",
               "size": 48955, "sha512": "e845f8f26c71352152285441d35034be2338701573fa6e5490fdacc312d8f348"
                                       "dd7f7f06df785fabe20aa11ab4f80b251fd4e5e54ce243e87640b4ea4a24fdc4"},
    10401373: {"project": 1725286, "file": 10401373, "path": "mods/hephaestus_tools-neoforge-1.21.1-1.1.0.jar",
               "size": 2635994, "sha512": "14d5589fae85b55ce5968589864fa51601c75697ba5deeef98de9b20430f1c3d"
                                       "fb07365c02d8549300a30ca751314341ef0a19de018ac34aaa39b8a1c24b7fa6"},
    10493512: {"project": 1283899, "file": 10493512, "path": "mods/PlayerAnimationLibNeoforge-1.1.7-mc.1.21.1.jar",
               "size": 1157606, "sha512": "a7dd0fc4042799a3e5c537c21bd32fc8bd4b74212df64c74712fe0aa5418bef2"
                                       "7257900dd7aa1297c6f28b45f36a77c7e7118e4704d7adc03d89b7893db743b4"},
}


def stage(version, game, update=False):
    older = version == "1.21.1"
    lock = pack.read_lock("atm10" if older else "atm11")
    if older:
        files = [EXTRA[i] for i in (10401373, 10315360, 10493512)]
    else:
        pins = {f["project"]: f for f in lock["files"]}
        files = [pins[1283899]]
        if update:
            files.extend((EXTRA[10198508], EXTRA[10182494]))
        else:
            files.append(pins[1725286])
    for pin in files:
        pack.download(pin, game)
    expected = {MOD: "1.1.0" if older or update else "1.0.14",
                "player_animation_library": "1.1.7+mc.1.21.1" if older else "1.3.1+mc.26.x"}
    if older or update:
        expected["titamlib"] = "1.0.3"
    return lock["neoforge"], expected, {"files": files}
