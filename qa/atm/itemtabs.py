"""Published categories alongside vanilla Tools, operator contributions and Jonn's trophy editor."""
from . import catalogfiles, catalogitems, fabric

PROFILES = ("1.20.1", "1.21.1", "26.1.2", "26.2")
PAM = {"pams-harvestcraft-2-crops": "pamhc2crops", "pams-harvestcraft-2-trees": "pamhc2trees",
       "pams-harvestcraft-2-food-core": "pamhc2foodcore", "pams-harvestcraft-2-food-extended": "pamhc2foodextended"}
MODRINTH = {"8Jv3MDxv": "pamhc2foodextended-NEOFORGE-1.21.1-1.0.0.jar",
            "JTmc4qdX": "trophymanager-26.1.2-3.1.0.jar"}
FRAMES = {"operator-hidden", "operator-shown"}
CHECKS = {"operator-hidden", "operator-off-state", "operator-shown", "operator-restore"}


def projects(mc):
    mods = {} if mc == "26.1.2" else PAM.copy()
    if mc != "26.2":
        mods["jonns-trophies"] = "trophymanager"
    if mc in ("1.20.1", "1.21.1"):
        mods["shiny"] = "shiny"
        mods["xtones-reworked"] = "xtonesreworked"
    if mc == "1.21.1":
        mods["chroma-carvings"] = "chromacarvings"
    return mods


def additional(mc):
    return catalogitems.transfers(projects(mc).values())


def controls(mc):
    if mc == "26.2":
        return {}, set()
    labels = {"trophy-open", "trophy-edit", "trophy-reopen", "trophy-check"}
    current = mc == "26.1.2"
    labels.add("trophy-reset" if current else "trophy-preview")
    screens = dict.fromkeys(labels, "cy.jdkdigital.trophymanager.client.gui.TrophyScreen")
    screens["trophy-apply"] = ""
    if not current:
        screens["trophy-cancel"] = ""
    checks = {"trophy-select", "trophy-place", "trophy-server", "trophy-authority", "trophy-finish"}
    return screens, checks | screens.keys()


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = catalogfiles.inputs(mc, loader, projects(mc), MODRINTH, ("Shared", "Native"))
    expected = {}
    for pin in files:
        name = pin["filename"][:-4]
        if pin["mod"] == "xtonesreworked" and mc == "1.20.1":
            expected[pin["mod"]] = name.split("-", 1)[1].split("_", 1)[0]
        elif pin["mod"] in PAM.values():
            expected[pin["mod"]] = name.rsplit("-", 1)[1]
        else:
            expected[pin["mod"]] = name.split("-", 1)[1]
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
