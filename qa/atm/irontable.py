"""Iron's Lib transmog table, including the embedded player armor column."""
from . import catalogfiles, fabric

PROFILES = {"1.20.1": "4.8.6", "1.21.1": "4.9.6", "26.1.2": "5.5.3"}
BLOCKS = {"iron-table": "irons_lib:transmog_table"}
SCREEN = "io.redspace.ironslib.transmog.block.transmog_table.TransmogTableScreen"
STATES = {"iron-input", "iron-worn", "iron-returned"}
SELECTIONS = {"iron-style", "iron-apply", "iron-clear", "iron-remove"}
STATUE = {"statue-open", "statue-pose", "statue-flip", "statue-reopen"}
TABLE = set(BLOCKS) | STATES | SELECTIONS | {"iron-scroll", "iron-dye", "iron-hex", "iron-reset"}
FRAMES = TABLE | STATUE
CHECKS = STATUE | {"statue-server", "statue-dismiss", "statue-clean", "iron-table-layout", "iron-table-armor-icons", "iron-hex-focus", "iron-hex", "iron-recolor", "iron-table-menu-type", "iron-table-captured-session", "iron-table-session-closed"}
CHECKS.update(name + "-server" for name in STATES | SELECTIONS)
CHECKS.update({"iron-scroll", "iron-top", "iron-dye", "iron-reset"})


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    pins = catalogfiles.inputs(mc, loader, {"irons-lib": "irons_lib", "geckolib": "geckolib"}, {})
    expected = {"irons_lib": mc + "-2.5.0", "geckolib": PROFILES[mc]}
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in pins]}
