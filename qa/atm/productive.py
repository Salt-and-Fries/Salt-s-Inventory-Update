"""Productive machines and their publisher-bundled ProductiveLib releases."""
from . import pack

PACKS = {"1.21.1": "atm10", "26.1.2": "atm11"}
PROFILES = ("1.20.1", *PACKS)
BEES = "productivebees"
TREES = "productivetrees"
METALS = "productivemetalworks"
FARMS = "productivefarming"
PROJECTS = {BEES: 377897, TREES: 867074, METALS: 1184570, FARMS: 944463}
SCREEN_PACKAGES = {
    BEES: "cy.jdkdigital.productivebees.container.gui.",
    TREES: "cy.jdkdigital.productivetrees.inventory.screen.",
    METALS: "cy.jdkdigital.productivemetalworks.client.screen.",
    FARMS: "cy.jdkdigital.productivefarming.inventory.screen.",
}
EXTRA = {
    ("1.20.1", BEES): (5566102, "productivebees-1.20.1-12.6.0.jar", 4956306,
                       "5079bf8ed7e73149a0c6f78026506f32c91ca392f402f52beb40140d7c7d08e4"
                       "0a27e463dc8b34d06c5f8f50599be0dd7dd71cc0b86f78d039c48424c2329951"),
    ("1.20.1", TREES): (5486574, "productivetrees-1.20.1-0.2.6.jar", 14696872,
                        "dc169bb8c8ecd3901d0291aab11fa454263f48e6f58fcfb60eedce730dd8031a"
                        "d82d22a4b85219dc1352e9e45440a628f1114fb906b52aecde3b0c4cb1c89b25"),
    ("1.21.1", FARMS): (8455057, "productivefarming-1.21.1-0.5.3.jar", 5223800,
                        "6c699bbe2f0c91b9706852e8fa79ec7148e35f759d84cbbbe12ec1a6c3c38025"
                        "9400cce3aa54d4c4b5286075f690f65455d1f2e4ff19349c61e800f8998ac38a"),
}


def blocks(version):
    bees = ["advanced_oak_beehive", "centrifuge", "powered_centrifuge", "heated_centrifuge", "bottler",
            "feeder", "incubator", "catcher", "honey_generator", "gene_indexer", "breeding_chamber", "cryo_stasis"]
    if version == "26.1.2":
        bees.append("bee_squisher")
    cases = {"pb-" + name: BEES + ":" + name for name in bees}
    cases["pb-expansion_box_oak"] = BEES + ":expansion_box_oak"
    cases["pb-feeder-double"] = BEES + ":feeder"
    cases.update({"pt-" + name: TREES + ":" + name for name in ("sawmill", "stripper", "wood_worker", "pollen_sifter")})
    if version != "1.20.1":
        cases["pm-foundry"] = METALS + ":black_foundry_controller"
        cases["pm-large"] = METALS + ":blue_foundry_controller"
        cases.update({"pf-" + name: FARMS + ":" + name for name in ("feeding_trough", "farm_controller")})
    return cases


def inactive(version):
    return {"pt-wood_worker"} if version == "1.20.1" else {"pt-wood_worker", "pb-cryo_stasis"}


def transfers(version):
    common = ("pb-gene_indexer", "pb-feeder-double", "pt-stripper")
    return common + (("pb-cryo_stasis",) if version == "1.20.1" else ("pf-farm_controller", "pm-large"))


def states(version):
    extra = {"pb-simulated": "pb-expansion_box_oak"}
    extra.update({label + "-ready": label for label in transfers(version)})
    if version == "1.20.1":
        extra["pb-search"] = "pb-cryo_stasis"
    if version != "1.20.1":
        extra.update({"pm-tanks": "pm-foundry", "pm-priority": "pm-foundry"})
    return extra


def menu(block):
    return {BEES + ":advanced_oak_beehive": BEES + ":advanced_beehive",
            BEES + ":expansion_box_oak": BEES + ":advanced_beehive",
            METALS + ":blue_foundry_controller": METALS + ":foundry_controller",
            METALS + ":black_foundry_controller": METALS + ":foundry_controller"}.get(block, block)


def screen(block):
    mod, name = menu(block).split(":")
    if name.endswith("_centrifuge"):
        name = "centrifuge"
    return SCREEN_PACKAGES[mod] + name.title().replace("_", "").replace("WoodWorker", "Woodworker") + "Screen"


def stage(version, game):
    lock = pack.read_lock(PACKS[version]) if version in PACKS else None
    by_project = {p["project"]: p for p in lock["files"]} if lock else {}
    files, expected = [], {}
    for mod, project in PROJECTS.items():
        if version == "1.20.1" and mod not in (BEES, TREES):
            continue
        if (version, mod) in EXTRA:
            file, name, size, sha = EXTRA[version, mod]
            pin = {"project": project, "file": file, "path": "mods/" + name, "size": size, "sha512": sha}
        else:
            pin = by_project[project]
        pack.download(pin, game)
        files.append(pin)
        expected[mod] = pin["path"].removeprefix("mods/" + mod + "-").removesuffix(".jar")
    return lock["neoforge"] if lock else "47.4.0", expected, {"source": PACKS.get(version, "productive"), "files": files}
