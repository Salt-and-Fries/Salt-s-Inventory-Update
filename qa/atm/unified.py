"""Exercise Almost Unified's JEI decorator with duplicate data recipes in the hosted observer."""
from . import catalogfiles, fabric, overlays, pack

PROFILES = ("1.20.1", "1.21.1")
FRAMES = {"tabs-unified", "tabs-unified-badge", "tabs-unified-away"}
CHECKS = {"tabs-unified-recipe", "tabs-unified-clearance", "tabs-unified-server", "tabs-close"} | (FRAMES - {"tabs-unified"})


def inputs(mc, loader):
    return catalogfiles.inputs(mc, loader, {"almostunified": "almostunified"}, {})


def stage(mc, game, *, atm=False):
    if mc == "1.20.1":
        runtime, expected, browser = overlays.locked_browser(mc, game)
        receipt = {"artifacts": browser}
    else:
        lock = pack.read_lock("atm10")
        runtime = lock["neoforge"]
        expected = {"jei": "19.76.1.484", "mezz_config": "0.7.5"}
        projects = {238222, 1689768}
        if atm:
            projects.add(633823)
        pins = [pin for pin in lock["files"] if pin["project"] in projects]
        for pin in pins:
            pack.download(pin, game)
        receipt = {"files": pins, "source": "atm10", "artifacts": []}
    if not atm:
        pin, = inputs(mc, "forge" if mc == "1.20.1" else "neoforge")
        receipt["artifacts"].append(fabric.artifact(pin, game))
    expected["almostunified"] = mc + "-" + ("0.11.0" if mc == "1.20.1" else "1.4.2" if atm else "1.5.0")
    return runtime, expected, receipt


class Pack:
    PROFILES = ("1.21.1",)
    CHECKS = CHECKS
    FRAMES = FRAMES

    @staticmethod
    def stage(mc, game):
        return stage(mc, game, atm=True)
