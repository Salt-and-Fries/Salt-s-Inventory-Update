"""Additional Enchanted Miner with each pack's Scala language loader."""
import json
from pathlib import Path
from . import pack

MOD = "quarryplus"
PROFILES = ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2", "26.3")
PACKAGE = "com.yogpc.qp.machine."
FILTER = "quarryplus:filter_module"
FILTER_MENU = "quarryplus:gui_filter_module"
LEGACY = "com.yogpc.qp.machines."
FILTER_ROWS = {"maximum-module": 6, "expanded-module": 4, "filter-module": 2}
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
CLASSIC = {
    "placer_plus": "placer.PlacerScreen",
    "remote_placer": "placer.RemotePlacerScreen",
    "filler": "filler.FillerScreen",
    "adv_quarry": "advquarry.AdvQuarryScreen",
    "flex_marker": "marker.ScreenFlexMarker",
    "marker16": "marker.Screen16Marker",
    "y_setter": "misc.YSetterScreen",
}
FORGE = {
    "mover": "mover.MoverScreen",
    "book_mover": "bookmover.BookMoverScreen",
    "solid_fuel_quarry": "quarry.SFQuarryScreen",
    "workbench": "workbench.ScreenWorkbench",
    "adv_pump": "advpump.AdvPumpScreen",
    "quarry_module": "module.ScreenQuarryModule",
    "creative_generator": "misc.CreativeGeneratorScreen",
    "mini_quarry": "mini_quarry.MiniQuarryScreen",
}


def screens(mc, loader):
    if mc == "1.20.1":
        cases = CLASSIC | ({"quarry": "quarry.QuarryScreen"} if loader == "fabric" else FORGE)
        return {name: LEGACY + screen for name, screen in cases.items()}
    cases = {name: PACKAGE + screen for name, screen in SCREENS.items()}
    if loader == "fabric":
        del cases["quarry_module"]
        cases["quarry"] = "com.yogpc.qp.fabric.machine.quarry.QuarryScreenFabric"
    return cases


def items(mc, loader):
    if mc == "1.20.1" and loader == "fabric":
        return {}
    return dict.fromkeys(FILTER_ROWS, FILTER)


def module_pages(mc, loader):
    if mc == "1.20.1" or loader == "fabric":
        return {}
    return {"quarry-" + name + "-modules": PACKAGE + SCREENS["quarry_module"] for name in ("adv_quarry", "adv_pump")}


def changes(mc, loader):
    controls = CONTROLS
    if loader == "fabric":
        controls = ("remote_placer", "y_setter", "quarry") if mc == "1.20.1" else CONTROLS + ("quarry",)
    return {"quarry-" + name + "-" + suffix: screen for name, screen in screens(mc, loader).items()
            if name in controls for suffix in ("changed", "restored")}


def blocks(mc, loader):
    return {"quarry-" + name: MOD + ":" + ("quarry" if name in ("quarry_module", "y_setter") else name)
            for name in screens(mc, loader)}


def pins(mc, loader):
    lock = json.loads(Path(__file__).with_name("quarry.json").read_bytes())
    return [lock["artifacts"][key] for key in lock["targets"][mc][loader]]


def stage(version, game):
    if version not in ("1.21.1", "26.1.2"):
        from . import fabric
        loader = "forge" if version == "1.20.1" else "neoforge"
        runtime = "47.4.0"
        if loader == "neoforge":
            target, = [t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                       if t["minecraft"] == version and t["loader"] == loader]
            runtime = target["qa_runtime"]["neoforge"]
        files = pins(version, loader)
        return runtime, {MOD: files[0]["release"]}, {
            "source": "modrinth", "artifacts": [fabric.artifact(pin, game) for pin in files]}
    source, release = ("atm10", "21.1.171") if version == "1.21.1" else ("atm11", "26.12.173")
    lock = pack.read_lock(source)
    published = {entry["project"]: entry for entry in lock["files"]}
    files = [published[320926], published[282837]]
    for entry in files:
        pack.download(entry, game)
    return lock["neoforge"], {MOD: release}, {"source": source, "files": files}
