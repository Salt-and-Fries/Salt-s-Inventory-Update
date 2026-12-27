"""Witchery workstations, NeoForge inventory locks and creative groups."""

from . import pack


PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
PORT = {"project": 1125946, "file": 10229313, "path": "mods/witchery-0.5.43-mc1.21.1.jar", "size": 9435962,
        "sha512": "fc6cfb31e18e59096e30afacd1e173eb004e60f5f033813c7c549d06556fb489"
                  "d8b684b2f3e3769cb42f51f28ce2e1447141bcc16ef0ac93525ce603ec4fa0a0"}
# The older Fabric mod has four screens and no NeoForge curses or banner UI.
SCREENS = "dev.sterner.witchery.client.screen."
MACHINES = {
    "cov-oven": ("witchery:copper_witches_oven", "witchery:oven_menu", "OvenScreen"),
    "cov-wheel": ("witchery:spinning_wheel", "witchery:spinning_wheel_menu", "SpinningWheelScreen"),
    "cov-distillery": ("witchery:distillery", "witchery:distillery_menu", "DistilleryScreen"),
    "cov-altar": ("witchery:altar", "witchery:altar_menu", "AltarScreen"),
}


SLOTS = {"cov-altar": 0, "cov-oven": 41, "cov-wheel": 41, "cov-distillery": 43}
ACTIVE = {name + "-active": name for name in MACHINES if name != "cov-altar"}
ACTIVE.update({"cov-oven-burning": "cov-oven", "cov-oven-finished": "cov-oven"})
POWERED = ("cov-wheel", "cov-distillery")
ACTIVE.update({name + "-" + state: name for name in POWERED for state in ("processing", "finished")})


def machines(loader):
    if loader == "fabric":
        return MACHINES
    # Both NeoForge generations dropped the _menu suffix on the wheel.
    block, _, screen = MACHINES["cov-wheel"]
    return {**MACHINES, "cov-wheel": (block, block, screen)}


INVENTORY = {"witchery-locked", "witchery-unlocked"}
CREATIVE = {"witchery-category", "witchery-search"}
FRAMES = INVENTORY | CREATIVE | {"witchery-scrolled"}
CHECKS = {"witchery-registered", "witchery-refused", "witchery-moved", "witchery-server", "witchery-icons",
          "witchery-tab", "witchery-wheeled", "creative-tab-search-matches-hit", "witchery-result", "witchery-labels", "witchery-clean"}


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pins = {entry["project"]: entry for entry in lock["files"]}
    legacy = version == "1.21.1"
    files = [pins[key] for key in (309927, 351264, 538392, 936015)]
    files.append(PORT if legacy else pins[1125946])
    for pin in files:
        pack.download(pin, game)
    expected = {"lithostitched": "1.8.1", "curios": "9.6.1+1.21.1" if legacy else "15.0.1+26.1.2",
                "kotlinforforge": "5.13.0" if legacy else "6.6.0", "modonomicon": "1.123.4" if legacy else "2.26.0",
                "witchery": "0.5.43+mc1.21.1" if legacy else "0.6.5+mc26.1.2"}
    return lock["neoforge"], expected, {"source": PROFILES[version], "files": files}
