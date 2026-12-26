"""Simple Magnets with both coils and an advanced handheld magnet."""
from . import pack

PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
BLOCKS = {"magnet-" + prefix: "simplemagnets:" + prefix + "_demagnetization_coil"
          for prefix in ("basic", "advanced")}
ITEMS = {"magnet-held": "simplemagnets:advancedmagnet"}
MENUS = {"magnet-basic": "simplemagnets:demagnetization_coil_container",
         "magnet-advanced": "simplemagnets:filtered_demagnetization_coil_container",
         "magnet-held": "simplemagnets:container"}
FRAMES = set(MENUS) | {name + "-changed" for name in MENUS} | {name + "-axis" for name in BLOCKS}
CHECKS = {name + "-" + action for name in MENUS for action in
          ("captured-session", "menu-type", "title", "server-change", "server-restore")}
for panel in ("magnet-held", "magnet-advanced"):
    FRAMES.update({panel + "-filter", panel + "-reopened", panel + "-scale-3"})
    CHECKS.add(panel + "-persisted")
    CHECKS.update(panel + "-filter-" + action for action in ("copy", "server", "clear"))
CHECKS.update({"magnet-basic-isolated", "magnet-held-client-lock", "magnet-held-server-lock", "magnet-held-released"})

PACK_COIL = "magnet-advanced"
PACK_FRAMES = {label for label in FRAMES if label.startswith(PACK_COIL)}
PACK_CHECKS = {label for label in CHECKS if label.startswith(PACK_COIL)}


def check_pack(mods):
    if mods.get("simplemagnets") != "1.1.13" or mods.get("supermartijn642corelib") != "1.1.29":
        raise RuntimeError("Unexpected Simple Magnets or Core Lib release")


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pins = []
    for project in (394140, 438332, 454372):
        pin, = [f for f in lock["files"] if f["project"] == project]
        pack.download(pin, game)
        pins.append(pin)
    return lock["neoforge"], {"simplemagnets": "1.1.13", "supermartijn642corelib": "1.1.29"}, {
        "source": PROFILES[version], "files": pins}
