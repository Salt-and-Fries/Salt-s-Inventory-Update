"""Use a formed XyCraft valve to move a real bucket of water in and out."""

from .xycraft import MOD, PROFILES, stage

BLOCKS = {"xy-tank": MOD + ":valve"}
FRAMES = {"xy-tank", "xy-filled", "xy-drained"}
CHECKS = {"xy-tank-" + phase for phase in ("menu-type", "api-definition", "captured-session",
                                             "session-closed", "layout", "form")}
CHECKS.update(("xy-filled-server", "xy-drained-server", "xy-restored-server"))
