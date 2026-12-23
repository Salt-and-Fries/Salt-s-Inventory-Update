"""Hostile Neural Networks machines and the worn or held Deep Learner."""

from . import pack

PROFILES = {"1.20.1": (None, "5.3.3", "8.6.3"), "1.21.1": ("atm10", "6.6.0", "9.9.4"),
            "26.1.2": ("atm11", "7.1.0", "10.0.2")}
FORGE = [
    {"project": 552574, "file": 5895036, "path": "mods/HostileNeuralNetworks-1.20.1-5.3.3.jar",
     "size": 273495, "sha512": "b9d2ae44efd361eb91822f51f50644820f908425953e5b4d4f2a9c3c55e7f432"
                               "75e1e3dbc8d8f40ca2d3b6a078ff6aa45127372874aaef4bd3d91c5cc25e285a"},
    {"project": 283644, "file": 6274231, "path": "mods/Placebo-1.20.1-8.6.3.jar",
     "size": 282474, "sha512": "c23990465e26336f476c3b05a897bcf0c8660ae7338756b325f6bf81d0dee34b"
                               "609474c62293f394acac818637ab03f92c776d104c8b8e86f3786395f5c4d623"},
]
ITEMS = {"neural-deep_learner": "hostilenetworks:deep_learner"}
SCREENS = {"sim_chamber": "SimChamberScreen", "loot_fabricator": "LootFabScreen",
           "deep_learner": "DeepLearnerScreen", "data_center": "DataCenterScreen"}
PACKAGE = "dev.shadowsoffire.hostilenetworks.gui."


def blocks(version):
    return {"neural-" + key: "hostilenetworks:" + key for key in SCREENS
            if key != "deep_learner" and (key != "data_center" or version != "1.20.1")}


def stage(version, game):
    source, release, placebo = PROFILES[version]
    if source:
        lock = pack.read_lock(source)
        pins = {entry["project"]: entry for entry in lock["files"]}
        files = [pins[283644], pins[552574]]
        runtime = lock["neoforge"]
    else:
        files = FORGE
        runtime = "47.4.0"
    for pin in files:
        pack.download(pin, game)
    return runtime, {"hostilenetworks": release, "placebo": placebo}, {"source": source, "files": files}
