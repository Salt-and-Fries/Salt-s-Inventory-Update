"""Apply a real modifier before comparing the Jade and stored-item views."""
from . import pack, tooltips

PROFILES = ("1.21.1", "26.1.2")
WORLD = {"cage-plain", "cage-stats"}
INVENTORY = {"cage-hint", "cage-shift", "cage-release"}
FRAMES = WORLD | INVENTORY
CHECKS = FRAMES | {"cage-burn", "cage-copy", "cage-closed", "cage-server"}


def stage(mc, game):
    source = tooltips.PROFILES[mc]
    lock = pack.read_lock(source)
    files = [pin for pin in lock["files"] if pin["project"] in (324717, 283644, 986583)]
    if len(files) != 3:
        raise ValueError("Missing Jade, Placebo or Apothic Spawners")
    for pin in files:
        pack.download(pin, game)
    old = mc == "1.21.1"
    expected = {"jade": tooltips.PACK_JADE[mc], "placebo": "9.9.4" if old else "10.0.2",
                "apothic_spawners": "1.4.0" if old else "2.0.1"}
    return lock["neoforge"], expected, {"source": source, "files": files}
