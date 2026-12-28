"""JourneyMap's world keys, fullscreen layers and local waypoint store."""
from . import building, catalogfiles, fabric

PROFILES = building.PROFILES
UI = "journeymap.client.ui."
SCREENS = {
    "journey-about": UI + "dialog.about.AboutScreen",
    "journey-map": UI + "fullscreen.Fullscreen",
    "journey-zoom": UI + "fullscreen.Fullscreen",
    "journey-popup": UI + "fullscreen.menu.FullScreenPopupMenu",
    "journey-editor": UI + "waypointmanager.waypoint.WaypointEditor",
    "journey-name": UI + "waypointmanager.waypoint.WaypointEditor",
    "journey-manager": UI + "waypointmanager.WaypointManager",
}
FRAMES = set(SCREENS) | {"journey-hud", "journey-character", "journey-return"}
CHECKS = FRAMES | {"journey-parent", "journey-exit", "journey-save", "journey-close",
                   "journey-focus", "journey-dismiss", "journey-unzoom", "journey-reopen", "journey-release"}
CHECKS.update(name + "-native" for name in SCREENS)


def inputs(mc, loader):
    return catalogfiles.inputs(mc, loader, {"journeymap": "journeymap"}, {}, ("Native",))


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    pin, = inputs(mc, loader)
    version = pin["filename"].removeprefix("journeymap-" + loader + "-").removesuffix(".jar")
    return catalogfiles.runtime(mc, loader), {"journeymap": version}, {
        "artifacts": [fabric.artifact(pin, game)]}
