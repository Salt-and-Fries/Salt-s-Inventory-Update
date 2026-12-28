"""Published categories alongside vanilla Tools, operator contributions and Jonn's trophy editor."""
from zipfile import ZipFile

from . import catalogfiles, catalogitems, fabric

PROFILES = ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2", "26.3")
BBL = {"1.21.1": "1.3.22", "26.2": "12.6.4"}
PAM = {"pams-harvestcraft-2-crops": "pamhc2crops", "pams-harvestcraft-2-trees": "pamhc2trees",
       "pams-harvestcraft-2-food-core": "pamhc2foodcore", "pams-harvestcraft-2-food-extended": "pamhc2foodextended"}
MODRINTH = {"5JLhfU3B": "bblcore-26.1.2-12.6.4.jar",
            "8Jv3MDxv": "pamhc2foodextended-NEOFORGE-1.21.1-1.0.0.jar",
            "JTmc4qdX": "trophymanager-26.1.2-3.1.0.jar"}
FRAMES = {"operator-hidden", "operator-shown"}
CHECKS = {"operator-hidden", "operator-off-state", "operator-shown", "operator-restore"}


def projects(mc):
    mods = PAM.copy() if mc in ("1.20.1", "1.21.1", "26.2") else {}
    if mc != "26.2":
        mods["geore"] = "geore"
    if mc in ("1.20.1", "1.21.1", "26.1.2"):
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
    if "jonns-trophies" not in projects(mc):
        return {}, set()
    labels = {"trophy-open", "trophy-edit", "trophy-reopen", "trophy-check"}
    current = mc == "26.1.2"
    labels.add("trophy-reset" if current else "trophy-preview")
    screens = dict.fromkeys(labels, "cy.jdkdigital.trophymanager.client.gui.TrophyScreen")
    screens["trophy-apply"] = ""
    if not current:
        screens["trophy-cancel"] = ""
    checks = {"trophy-select", "trophy-place", "trophy-server", "trophy-authority", "trophy-finish"}
    if not current:
        screens["trophy-refresh"] = screens["trophy-open"]
        checks.update(("trophy-reedit", "trophy-interrupt", "trophy-remote"))
    return screens, checks | screens.keys()


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    mods = projects(mc)
    # These two standalone library releases have no Routers consumer in the audit.
    if mc in BBL:
        mods["bbl-core"] = "bblcore"
    files = catalogfiles.inputs(mc, loader, mods, MODRINTH, ("Shared", "Native"))
    artifacts = [fabric.artifact(pin, game) for pin in files]
    expected = {}
    for pin in files:
        name = pin["filename"][:-4]
        if pin["mod"] == "bblcore":
            expected["bblcore"] = BBL[mc]
        elif pin["mod"] == "geore":
            release = name.rsplit("-", 1)[1]
            with ZipFile(game / "mods" / pin["filename"]) as jar:
                if f"Implementation-Version: {release}".encode() not in jar.read("META-INF/MANIFEST.MF").splitlines():
                    raise RuntimeError("Unexpected GeOre release in " + name)
            expected["geore"] = "0.0NONE" if loader == "forge" else release
        elif mc == "1.20.1" and pin["version_id"] == "5147171":
            # Forge's named remap omits the manifest version behind ${file.jarVersion}.
            with ZipFile(game / "mods" / pin["filename"]) as jar:
                if b"Implementation-Version: 1.0.1" not in jar.read("META-INF/MANIFEST.MF").splitlines():
                    raise RuntimeError("Unexpected Food Extended version in file 5147171")
            expected[pin["mod"]] = "0.0NONE"
        elif pin["mod"] == "xtonesreworked" and mc == "1.20.1":
            # 5907303 has a loader suffix in its filename, but mods.toml declares 1.0.4.
            expected[pin["mod"]] = "1.0.4"
        elif pin["mod"] in PAM.values():
            expected[pin["mod"]] = name.rsplit("-", 1)[1]
        else:
            expected[pin["mod"]] = name.split("-", 1)[1]
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": artifacts}
