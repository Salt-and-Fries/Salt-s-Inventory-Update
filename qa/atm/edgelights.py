"""Simply Light's native edge switches and the original color variants of Luminax."""
from . import catalogfiles, catalogitems, fabric

PROFILES = ("1.20.1", "1.21.1")
FRAMES, CHECKS = catalogitems.transfers(("simplylight",))
EDITOR = {"edge-open", "edge-change", "edge-reopen", "edge-restore"}
SCREEN = "com.flanks255.simplylight.gui.EdgeEditorGUI"


def inputs(mc, loader):
    projects = {"simply-light": "simplylight"}
    if loader != "fabric":
        projects["luminax"] = "luminax"
    return catalogfiles.inputs(mc, loader, projects, {"4GevHoQn": "luminax-1.3.1_neoforge_1.21.1.jar"}, ("Native",))


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    expected = ({"simplylight": "1.20.1-1.4.6-build.50", "luminax": "1.3.0"} if loader == "forge"
                else {"simplylight": "1.5.3", "luminax": "1.3.1"})
    artifacts = [fabric.artifact(pin, game) for pin in inputs(mc, loader)]
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": artifacts}
