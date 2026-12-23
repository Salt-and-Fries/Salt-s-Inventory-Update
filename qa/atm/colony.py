"""The ATM10 colony builder suite and its separately published Forge releases."""

from . import pack

PROFILES = ("1.20.1", "1.21.1")
FORGE = (
    (522992, 7541343, "blockui-1.20.1-1.0.193.jar", 391010,
     "a2f2cbedda37dfa9f4a5848acf01fac220b4b5f764d4343ad6967a1c9d66ab51"
     "a2ed4e34b487ebf66106a52387cf8288d1d0b2c0f813dccb042b8c24fd219b73"),
    (527361, 7585567, "domum_ornamentum-1.20.1-1.0.296-universal.jar", 1141555,
     "1f86a7d864f685598d3d5e9b79f194fa9fa07fb17657302f7e17f27f40017cb1"
     "ea043e6bc43793283a17489e20021c05562e32c438578e8645f54eebb5b77db8"),
    (245506, 10457983, "minecolonies-1.20.1-1.1.1332.jar", 77826112,
     "b30e81e8a416e5e8ceecd98d4001e2c67d842fe8e4891f4e7e9782eccd53bad6"
     "e62f64ccf5601120c898a6a49119b9a3a12f65608d3cb021f2d4ddae05db4a73"),
    (303278, 5204918, "multipiston-1.20-1.2.43-RELEASE.jar", 38718,
     "2b11a84e4a94c937b0198413595a5992c0e1912da98fc0120bbd9e067924bcfe"
     "5648cb8ead1a0e1c2ccad61e412975c43857248036708c40a1fb52ad471d5502"),
    (298744, 10458658, "structurize-1.20.1-1.0.826.jar", 1130256,
     "92a7eb6dda889ce65eb185e5f594edd5688d2855b443035b74d99a2b7c60c75d"
     "2834982bd5e375df01a524f6cfb0320d8381ed0d76d078ec7b0c1829fbf86921"),
)

BLOCKS = {
    "colony-rack": "minecolonies:blockminecoloniesrack",
    "colony-grave": "minecolonies:blockminecoloniesgrave",
    "colony-cutter": "domum_ornamentum:architectscutter",
}
MENUS = {
    "colony-rack": "minecolonies:rack_inv",
    "colony-grave": "minecolonies:grave_inv",
    "colony-cutter": "domum_ornamentum:architects_cutter",
}
SETTLEMENT = {
    "colony-building": "minecolonies:building_inv",
    "colony-citizen": "minecolonies:citizen_inv",
    "colony-crafting": "minecolonies:crafting_building",
    "colony-furnace": "minecolonies:crafting_furnace",
    "colony-brewing": "minecolonies:crafting_brewingstand",
}
BLOCK_UI = {
    "colony-piston": "multipiston:multipistonblock",
    "colony-range": "multipiston:multipistonblock",
    "colony-shape": "structurize:shapetool",
}
SCREENS = {
    "minecolonies": "com.minecolonies.core.client.gui.containers.",
    "domum_ornamentum": "com.ldtteam.domumornamentum.client.screens.ArchitectsCutterScreen",
}


def stage(mc, game):
    if mc == "1.20.1":
        files = [dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)
                 for project, file, name, size, digest in FORGE]
        expected = {"blockui": "1.20.1-1.0.193", "domum_ornamentum": "1.20.1-1.0.296",
                    "minecolonies": "1.20.1-1.1.1332", "multipiston": "1.20-1.2.43-RELEASE",
                    "structurize": "1.20.1-1.0.826"}
        source, loader = "forge", "47.4.0"
    else:
        source = "atm10"
        lock = pack.read_lock(source)
        projects = {pin[0] for pin in FORGE}
        files = [pin for pin in lock["files"] if pin["project"] in projects]
        loader = lock["neoforge"]
        expected = {"blockui": "1.0.212-1.21.1-snapshot", "domum_ornamentum": "1.0.237-snapshot",
                    "minecolonies": "1.1.1446-1.21.1-snapshot", "multipiston": "1.2.58-1.21.1",
                    "structurize": "1.0.840-1.21.1"}
    for pin in files:
        pack.download(pin, game)
    return loader, expected, {"source": source, "files": files}
