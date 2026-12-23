"""The two packs use unrelated mods with the namespace chisel."""
from . import pack

PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
PINS = {"1.21.1": (551763, 419699, 1208896), "26.1.2": (225236, 1568397)}
ITEMS = {"1.21.1": "chisel:chisel", "26.1.2": "chisel:chisel_iron"}
MENUS = {"1.21.1": "chisel:chisel_screen_handler", "26.1.2": "chisel:chisel"}
SCREENS = {"1.21.1": "com.periut.chisel.gui.ChiselScreen", "26.1.2": "io.github.chiselteam.chisel.client.gui.ChiselScreen"}
AUTO = {"carving-auto": "chisel:auto_chisel"}
FRAMES = {"carving-tool", "carving-loaded", "carving-selected"}
CHECKS = {"carving-tool-" + action for action in ("captured-session", "menu-type", "server-lock", "client-lock", "released")}
CHECKS.add("carving-server")


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pins = []
    for project in PINS[version]:
        pin, = [f for f in lock["files"] if f["project"] == project]
        pack.download(pin, game)
        pins.append(pin)
    expected = ({"chisel": "2.0.1+mc1.21.1", "architectury": "13.0.12", "cryonicconfig": "1.0.0+mc1.21.11"}
                if version == "1.21.1" else {"chisel": "26.1.2.22", "ctm": "26.1.2.14"})
    return lock["neoforge"], expected, {"source": PROFILES[version], "files": pins}
