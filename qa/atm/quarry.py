"""Additional Enchanted Miner with each pack's Scala language loader."""
from . import pack

MOD = "quarryplus"
PROFILES = ("1.21.1", "26.1.2")
PACKAGE = "com.yogpc.qp.machine."
FILTER = "quarryplus:filter_module"
FILTER_MENU = "quarryplus:gui_filter_module"
FILTER_SCREEN = PACKAGE + "module.FilterModuleScreen"
ITEMS = {"filter-module": FILTER}
SCREENS = {
    "mover": "mover.MoverScreen",
    "placer_plus": "placer.PlacerScreen",
    "remote_placer": "placer.RemotePlacerScreen",
    "solid_fuel_quarry": "quarry.SolidFuelQuarryScreen",
    "quarry_module": "module.ModuleScreen",
    "adv_pump": "advpump.AdvPumpScreen",
    "adv_quarry": "advquarry.AdvQuarryScreen",
    "chunk_marker": "marker.ChunkMarkerScreen",
    "flexible_marker": "marker.FlexibleMarkerScreen",
    "debug_storage": "storage.DebugStorageScreen",
    "y_setter": "misc.YSetterScreen",
}


CONTROLS = ("remote_placer", "chunk_marker", "flexible_marker", "adv_pump", "adv_quarry", "y_setter")
CHANGES = {"quarry-" + name + "-" + suffix: PACKAGE + SCREENS[name]
           for name in CONTROLS for suffix in ("changed", "restored")}


def blocks():
    return {"quarry-" + name: MOD + ":" + ("quarry" if name in ("quarry_module", "y_setter") else name)
            for name in SCREENS}


def stage(version, game):
    source, release = ("atm10", "21.1.171") if version == "1.21.1" else ("atm11", "26.12.173")
    lock = pack.read_lock(source)
    pins = {entry["project"]: entry for entry in lock["files"]}
    files = [pins[320926], pins[282837]]
    for entry in files:
        pack.download(entry, game)
    return lock["neoforge"], {MOD: release}, {"source": source, "files": files}
