"""Fishing equipment, power and dimensional storage using matching publisher releases."""
from . import gadgets, pack, pipez

NETWORK = ("1.21.1", "26.1.2")

PROJECTS = {"aquaculture": 60028, "dimstorage": 353882, "edivadlib": 638508, "charginggadgets": 399757}
RUNTIME = {"1.20.1": "47.4.0", "1.21.11": "21.11.42", "26.2": "26.2.0.95", "26.3": "26.3.0.119"}
VERSIONS = {
    "1.20.1": {"aquaculture": "2.5.7", "charginggadgets": "1.11.0", "dimstorage": "8.0.1", "edivadlib": "2.0.1"},
    "1.21.1": {"aquaculture": "2.7.22", "charginggadgets": "1.14.1", "dimstorage": "9.1.1", "edivadlib": "3.0.0"},
    "1.21.11": {"aquaculture": "2.8.10", "dimstorage": "9.4.0", "edivadlib": "3.5.0"},
    "26.1.2": {"aquaculture": "2.9.4", "charginggadgets": "1.16.1", "dimstorage": "10.0.2", "edivadlib": "4.0.1"},
    "26.2": {"aquaculture": "2.10.2"},
    "26.3": {"aquaculture": "2.11.3", "dimstorage": "10.1.2", "edivadlib": "4.1.1"},
}
PROFILES = tuple(VERSIONS)
PINS = {
    "1.20.1": {
        "aquaculture": ("Aquaculture-1.20.1-2.5.7.jar", 7331172, 601839,
                "0ce772a8c8379ab5c38b6a6db05d57d5c1764c97d66102ea1ca57e98011dcc62"
                "94f38523f0b34ba9f571ff591c9c6e40c5f6ddcaea32b60dac6bd570093b4ed3"),
        "charginggadgets": ("charginggadgets-1.11.0.jar", 4617304, 67599,
                "c525a92b1d13c71e0210aedf496b926165bc8bd592e49f11fc6a96e7d352b5d5"
                "e14844c31417fe8de6428d0dbf2d6fd033f9d6d22dfd817d7479ac13ea695c92"),
        "dimstorage": ("DimStorage-1.20.1-8.0.1.jar", 4717497, 173589,
                "99bba8966296de3d781c9651136ec7e73a3965f03de20fe2bcc6f5cf72a618ce"
                "123be9c232df24625ce650244b8269c0600287f5af18d7b735be4860f3b0c254"),
        "edivadlib": ("EdivadLib-1.20.1-2.0.1.jar", 4717006, 14561,
                "1cfd9460c73fd7633bac7df8820f6a8c787a6cb7f28b4a847a4e80d078c87eed"
                "30bc54d1ebb68f0a2052a4d2deed97d610ee8d8ccc909b7dd7e87415e09bf104"),
    },
    "1.21.11": {
        "aquaculture": ("Aquaculture-1.21.11-2.8.10.jar", 9426758, 657347,
                "db9a41f1adabcc38c0207b9e138de6df13e043f0392ba9841d352be4c76e8af2"
                "0e7db8f202f64af38c0e32cb39665ccce827f7e2e5f178860e90f551649acb28"),
        "dimstorage": ("DimStorage-1.21.11-9.4.0.jar", 7381543, 184473,
                "2cebebac01019bc6dddade2a7dd733867c86d59790a044c863a89946a2f091fe"
                "8d04f150f75421602b05614c646dee624a243589328a934e1a148098d3bbb711"),
        "edivadlib": ("EdivadLib-1.21.11-3.5.0.jar", 7335710, 13531,
                "383d5be8fceccd7ed9e3ecc3e4ec7dfd570e2686a645a020998cf46f854b873f"
                "6a72187645ab72937f58271831abb0a0c48bbc0c01399ea4d3caff432f964557"),
    },
    "26.2": {
        "aquaculture": ("Aquaculture-26.2-2.10.2.jar", 9426619, 682360,
                "b50d9126067e47afb419f364dfc086596a2c8c0db6251e3dd730ca6f2a9d5e2c"
                "9e5a1eaf87042f33469fbcd28988b066537057e9331bb6d74adc053ea15a33aa"),
    },
    "26.3": {
        "aquaculture": ("Aquaculture-26.3-2.11.3.jar", 9631135, 688117,
                "c3e4efc9de0c1468a772dd63bb16b902bf0d4e20a9b194e49a2f0aada9a64fee"
                "b93a38e3c1ef51d86c2f731e9adca8c4338394a11306fa57e79654792b3f6b32"),
        "dimstorage": ("DimStorage-26.3-10.1.2.jar", 9354876, 190287,
                "5e2f7945315fc85b05a4a3a1445c300c26c391b0ab52a90e8383141b804cd328"
                "2c406613b93e536a020e105ca1a18e5da20ed77f6888727c0a4b8f95741a1934"),
        "edivadlib": ("EdivadLib-26.3-4.1.1.jar", 9221330, 14102,
                "c618d6dd84c9422e94eec53b89962cf36f26432e899b95e3695e2206c0ecb5bb"
                "e7870261a48afee14d9ea1dc571e0712ba83db445967e6edd3d9dc2f61b97d17"),
    },
}
SCREENS = {
    "aquaculture:tackle_box": "com.teammetallurgy.aquaculture.client.gui.screen.TackleBoxScreen",
    "charginggadgets:charging_station": "com.direwolf20.charginggadgets.blocks.chargingstation.ChargingStationScreen",
    "dimstorage:dimensional_chest": "edivad.dimstorage.client.screen.ScreenDimChest",
    "dimstorage:dimensional_tank": "edivad.dimstorage.client.screen.ScreenDimTank",
    "dimstorage:dimensional_tablet": "edivad.dimstorage.client.screen.ScreenDimTablet",
}


def routes(version):
    return {"eq-" + source.split(":")[1]: source for source in SCREENS
            if source.split(":")[0] in VERSIONS[version]}


def blocks(version):
    return {label: source for label, source in routes(version).items() if not source.endswith("_tablet")}


def frames(version):
    result = {}
    for label, block in routes(version).items():
        if not block.endswith("_tank"):
            result[label + "-active"] = label
        if block.startswith("dimstorage:") and not block.endswith("_tablet"):
            result[label + "-settings"] = label
            result[label + "-changed"] = label
        if block.endswith(":tackle_box"):
            for state in ("hook", "last-cell", "quick-move", "rigged", "stowed", "restored"):
                result[label + "-" + state] = label
        if block.endswith(":charging_station"):
            result[label + "-laser"] = label
            result[label + "-returned"] = label
        if block.endswith(":dimensional_tank"):
            result[label + "-filled"] = label
            result[label + "-channel-42"] = label
            result[label + "-channel-1"] = label
            if version in NETWORK:
                result[label + "-drained"] = label
        if version in NETWORK and block.endswith(":dimensional_tablet"):
            result[label + "-nether"] = label
            result[label + "-withdrawn"] = label
    return result


def menu(block):
    return block + "_container" if block == "charginggadgets:charging_station" else block


def stage(version, game):
    expected = VERSIONS[version].copy()
    if version in RUNTIME:
        runtime = RUNTIME[version]
        files = [{"project": PROJECTS[mod], "file": number, "path": "mods/" + file, "size": size, "sha512": digest}
                 for mod, (file, number, size, digest) in PINS[version].items()]
        pins = {entry["project"]: entry for entry in gadgets.FORGE}
    else:
        lock = pack.read_lock("atm10" if version == "1.21.1" else "atm11")
        runtime = lock["neoforge"]
        pins = {entry["project"]: entry for entry in lock["files"]}
        files = [pins[PROJECTS[mod]] for mod in VERSIONS[version]]
    if "charginggadgets" in expected:
        files.append(pins[gadgets.MINE_PROJECT])
        expected[gadgets.MINE] = gadgets.MINE_VERSIONS[version]
    for pin in files:
        pack.download(pin, game)
    if version in NETWORK:
        _, pipe_version, pipe = pipez.stage(version, game)
        expected.update(pipe_version)
        files.extend(pipe["files"])
    return runtime, expected, {"files": files}
