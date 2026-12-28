"""JEI plugin tabs, layout widgets and shared recipes through the installed browser."""
from . import building, catalogfiles, fabric, overlays, pack

PROFILES = building.PROFILES
SHARING = {"1.21.1": "1.21.1-1.0.3", "26.1.2": "26.1.2-1.1.3", "26.2": "26.2-2.0.1"}
PROFESSIONS = {"1.20.1": "3.0.1", "1.21.1": "4.0.5", "1.21.11": "10.0.0",
               "26.1.2": "11.0.2", "26.2": "12.0.0", "26.3": "13.0.0"}
ARCHAEOLOGY = {"1.20.1": "1.20.1-1.0.4", "1.21.1": "1.21.1-1.2.0", "26.1.2": "26.1.2-1.3.0"}
FRAMES = {"tabs-" + name for name in ("profession", "breed", "tame", "trust", "temper", "duplicate", "transform")}
PREFERENCES = {"tabs-preferences", "tabs-save", "tabs-unsave", "tabs-order-bookmarked", "tabs-order-craftable",
               "tabs-order-bookmarked-restore", "tabs-order-craftable-restore"}
CHECKS = PREFERENCES | {"tabs-close", "tabs-adjust", "tabs-grow", "tabs-shrink", "tabs-left", "tabs-right", "tabs-collapse"}


def views(mc, loader):
    pages = FRAMES.copy()
    if loader != "fabric" and mc in ARCHAEOLOGY:
        pages.update(("tabs-brush", "tabs-sniff"))
        if mc != "1.20.1":
            pages.add("tabs-template")
    if mc in SHARING:
        pages.add("tabs-share")
    return pages


def inputs(mc, loader):
    projects = {"just-enough-professions-jep": "justenoughprofessions", "justenoughbreeding": "justenoughbreeding"}
    if mc in SHARING:
        projects["just-enough-recipe-sharing"] = "justenoughrecipesharing"
        if loader == "fabric":
            # JERS references AutoConfig during initialization without declaring the dependency.
            projects["cloth-config"] = "cloth-config"
    if loader != "fabric" and mc in ARCHAEOLOGY:
        projects["just-enough-archaeology"] = "jearchaeology"
        if mc != "1.20.1":
            projects["smithing-template-viewer"] = "smithingtemplateviewer"
    return catalogfiles.inputs(mc, loader, projects, {})


def browser_inputs(mc, game, extra=()):
    if mc in overlays.PACKS:
        lock = pack.read_lock(overlays.PACKS[mc])
        runtime = lock["neoforge"]
        browser = [f for f in lock["files"] if f["project"] in (238222, 1689768, *extra)]
        for pin in browser:
            pack.download(pin, game)
        expected = ({"jei": "19.76.1.484", "mezz_config": "0.7.5"} if mc == "1.21.1"
                    else {"jei": "29.54.0.123", "mezz_config": "0.7.6"})
        receipt = {"files": browser, "source": overlays.PACKS[mc], "artifacts": []}
    else:
        runtime, expected, browser = overlays.locked_browser(mc, game)
        receipt = {"artifacts": browser}
    return runtime, expected, receipt


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    runtime, expected, receipt = browser_inputs(mc, game)
    expected["justenoughprofessions"] = PROFESSIONS[mc]
    expected["justenoughbreeding"] = {"1.20.1": "3.1.2", "1.21.1": "3.3.1"}.get(mc, "3.4.1")
    if mc in SHARING:
        expected["justenoughrecipesharing"] = SHARING[mc]
    if mc in ARCHAEOLOGY:
        expected["jearchaeology"] = ARCHAEOLOGY[mc]
        if mc != "1.20.1":
            expected["smithingtemplateviewer"] = "1.0.4" if mc == "1.21.1" else "1.1.0"
    receipt["artifacts"].extend(fabric.artifact(pin, game) for pin in inputs(mc, loader))
    return runtime, expected, receipt
