"""The ATM11 AE2 meteorite override publishes a NeoForge settings button."""
from . import ae2, pack

PROFILES = ("26.1.2",)
LIST = "net.neoforged.neoforge.client.gui.modlist.ModListScreen"
VIEWS = {"craters-mod": LIST, "craters-settings": "net.neoforged.neoforge.client.gui.ConfigurationScreen",
         "craters-return": LIST}
FRAMES = set(VIEWS)
CHECKS = FRAMES | {"craters-filter", "craters-done", "craters-world"}


def stage(mc, game):
    source, versions = ae2.PINS[mc]
    lock = pack.read_lock(source)
    projects = {223794, 1173950, 1535626}
    files = [pin for pin in lock["files"] if pin["project"] in projects]
    if {pin["project"] for pin in files} != projects:
        raise ValueError("Incomplete AE2, GuideME and No More Craters inputs")
    for pin in files:
        pack.download(pin, game)
    expected = {"ae2": versions["ae2"], "guideme": versions["guideme"], "nomorecraters": "1.0.0"}
    return lock["neoforge"], expected, {"source": source, "files": files}
