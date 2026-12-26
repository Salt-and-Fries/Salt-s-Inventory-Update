"""Bumblezone block, item and player action fixtures for both published ports."""
from . import pack

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
BLOCKS = {"bz-cocoon": "the_bumblezone:honey_cocoon", "bz-flower": "the_bumblezone:crystalline_flower"}
CASE = "the_bumblezone:buzzing_briefcase"
ITEMS = {"bz-case": CASE}
MENUS = {"bz-cocoon": "the_bumblezone:strict_9x2", "bz-flower": BLOCKS["bz-flower"], "bz-case": CASE}
FRAMES = {"bz-cocoon-loaded", "bz-flower-tier", "bz-flower-search", "bz-flower-selected",
          "bz-case-ready", "bz-case-reopen", "bz-case-empty"}
ESSENCE = {"essence-hud", "essence-inventory", "essence-clear"}
TRAVEL = {"hive-loading", "hive-arrival", "hive-inventory"}
CHECKS = {"bz-cocoon-server", "bz-cocoon-return", "bz-flower-server", "bz-case-controlled",
          "bz-flower-stable", "bz-flower-isolated", *(f"bz-flower-order-{i}" for i in range(4)),
          "bz-case-conserved", "bz-case-released", "bz-case-unlocked", "bz-case-invalidated"}

FABRIC = {
    "1.20.1": [
        {"project_id": "363949", "version_id": "9914052", "curseforge": True,
         "filename": "the_bumblezone-7.20.1-1.20.1-fabric.jar", "size": 83290293, "sha512":
         "4c67f7e3e8f6f407e09cf393fdc3a45646bf33f39b985e2732b075db00ed0890"
        "242922879c8dda488439005b623cd6be524a2dcd5a2a5cfe48caba790ff90a8a"},
        {"project_id": "codAaoxh", "version_id": "rXX4FCV8", "filename": "midnightlib-fabric-1.9.3+1.20.1.jar",
         "sha512": "a35f2fb5f186622c437afbff5887a67191453926f187455216302647a9b2699c"
        "8e3fc1c9152deda1dd02f212a7986f50daf6fe3fe53e5d57baaab3b468e11f05"},
    ],
    "1.21.1": [
        {"project_id": "363949", "version_id": "10073222", "curseforge": True,
         "filename": "the_bumblezone-7.20.3-1.21.1-fabric.jar", "size": 83602346, "sha512":
         "7ab006b9ffd074d5594b099143f585a04921fc02a268e53be771527d72c1d062"
        "32decabf47c89aa35cce8c61484a6d80cea7a025a5e715bcaa61a92dc1b08839"},
        {"project_id": "codAaoxh", "version_id": "JMnltNRl", "filename": "midnightlib-fabric-1.10.1+1.21.1.jar",
         "sha512": "6a5e4f0c99f7e03578e53dfccfb1371b9fe7c5323164caa3ac55661ed5640e75"
        "c3d118b6069d8333b480db456822b31aa911487387f2cca4ffce1ed740df94ba"},
    ],
    "26.1.2": [
        {"project_id": "363949", "version_id": "9947100", "curseforge": True,
         "filename": "the_bumblezone-7.19.9-26.1.2-fabric.jar", "size": 84405483, "sha512":
         "fd3c2a487ffad8fc935fc74ccdb5aef3c2f76fca599d38bda9c64f43b8e10710"
        "4fb56408062099e04ce4b468fa550ece90f57180a265ab60627cfc7eb6871697"},
        {"project_id": "codAaoxh", "version_id": "4gNt9yH7", "filename": "midnightlib-fabric-1.10.1+26.1.jar",
         "sha512": "0a875fbd8ebd849b926b68a2013d7b619c643e0e40e7a936d26714901d81160a"
        "b6f0bdc4662751558f34a48cb3aa6713548895e00730dc1a0c87895a0c9f8032"},
    ],
}


def stage(mc, game):
    if mc == "1.20.1":
        pin = {"project": 362479, "file": 9914082, "path": "mods/the_bumblezone-7.20.1-1.20.1-forge.jar",
               "size": 83315287, "sha512":
               "563d8357fca4b7f622bfbac533ca38c71b9915686a5fa0fd6fabda0ccfd933f6"
               "af43b692a5d74d20414b43e46f72ec1ed4e5e71259e9d0b35a069d4765dccaab"}
        runtime, source = "47.4.0", "curseforge"
    else:
        source = {"1.21.1": "atm10", "26.1.2": "atm11"}[mc]
        lock = pack.read_lock(source)
        pin, = [file for file in lock["files"] if file["project"] == 362479]
        runtime = lock["neoforge"]
    pack.download(pin, game)
    release, target = pin["path"].removeprefix("mods/the_bumblezone-").removesuffix(".jar").split("-", 1)
    return runtime, {"the_bumblezone": release + "+" + target}, {"source": source, "files": [pin]}
