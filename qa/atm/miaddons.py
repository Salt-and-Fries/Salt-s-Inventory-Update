"""ATM10 MI machines, both addon namespaces and Overdrive's AE2-enabled hatches."""
from . import ftb, pack

PROFILES = ("1.21.1",)
ROOT = "aztech.modern_industrialization.client."
MI = "modern_industrialization:"
EI = "extended_industrialization:"
IO = "industrialization_overdrive:"
BLOCKS = {"mi-hammer": MI + "forge_hammer", "mi-furnace": MI + "electric_furnace",
          "mi-reactor": MI + "nuclear_reactor", "mi-tank": MI + "large_tank",
          "mi-bronze": MI + "bronze_fluid_input_hatch",
          "mi-transformer": EI + "universal_transformer", "mi-array": EI + "processing_array",
          "mi-beacon": EI + "electric_beacon", "mi-solar": EI + "lv_solar_panel",
          "mi-tesla": EI + "tesla_coil", "mi-multi": IO + "multi_processing_array"}
BLOCKS.update({"mi-" + kind + "-" + flow: IO + "me_" + kind + "_" + flow + "_hatch"
               for kind in ("item", "fluid", "mixed") for flow in ("input", "output")})


JEI_BLOCKS = {"mi-ghost": MI + "electric_furnace", "mi-wiremill": MI + "electric_wiremill"}
JEI_DESKTOP = {"mi-prelocked": MI + "electric_wiremill", **JEI_BLOCKS}


def blocks(mc):
    if mc == "1.20.1":
        return {k: v for k, v in BLOCKS.items() if v.startswith(MI)}
    return BLOCKS


def checks(mc):
    return {name + "-" + step for name in blocks(mc) for step in
            ("menu-type", "api-definition", "inventory", "layout", "no-sidebar", "session-closed")}


CRAFTING = {"mi-hammer-loaded", "mi-hammer-selected", "mi-furnace-loaded", "mi-furnace-stalled",
            "mi-furnace-smelted", "mi-furnace-extract", "mi-furnace-input", "mi-furnace-all", "mi-furnace-lower55"}
COIL = {"mi-tesla-" + name: "mi-tesla" for name in ("expanded", "color", "restored", "folded")}
CONTROL_CHECKS = {"mi-furnace-" + key + "-server" for key in
                  ("extract", "off", "mode", "input", "done", "all", "unlocked", "lower63", "lower55", "raise63", "raise64")}
PIPES = {f"mi-pipe-{kind}{suffix}": kind for kind in ("item", "fluid")
         for suffix in ("", "-configured", "-reopen", "-cleared")}
PIPE_CHECKS = {label + suffix for label in PIPES for suffix in ("-inventory", "-layout")}
PIPE_CHECKS.update(f"mi-pipe-{kind}-{action}" for kind in ("item", "fluid")
                   for action in ("bidirectional", "priority", "copy", "server", "clear", "reopen-server", "reopen-close"))
PIPE_CHECKS.add("mi-pipe-item-deny")
PIPE_CHECKS.update(label + suffix for label in CRAFTING for suffix in ("-inventory", "-layout"))
PIPE_CHECKS.update(f"mi-{machine}-{action}" for machine in ("hammer", "furnace")
                   for action in ("insert", "output", "withdraw", "paid"))

HATCHES = {name for name in BLOCKS if name.endswith(("-input", "-output"))}
REACTOR = {"mi-reactor-" + key: "mi-reactor" for key in (
    "formed", "broken", "repaired", "temperature", "absorption", "spectrum", "reverse", "tile")}
WATER = {"mi-tank-expanded": "mi-tank", "mi-tank-larger": "mi-tank", "mi-tank-smaller": "mi-tank", "mi-tank-folded": "mi-tank",
         "mi-tank-formed": "mi-tank", "mi-tank-filled": "mi-tank", "mi-reactor-filled": "mi-reactor",
         "mi-bronze-fill": "mi-bronze", "mi-bronze-drain": "mi-bronze"}
STRUCTURES = ("mi-array", "mi-beacon", "mi-multi")
SHAPE_FRAMES = {key + suffix: key for key in STRUCTURES for suffix in ("-formed", "-broken", "-repaired")}
SHAPE_FRAMES["mi-beacon-powered"] = "mi-beacon"
SHAPE_FRAMES.update({key + suffix: key for key in ("mi-array", "mi-multi")
                     for suffix in ("-installed", "-running", "-complete")})
EDITORS = ("mi-item-input-amount-editor", "mi-fluid-input-amount-editor", "mi-item-output-priority-editor")
EDITOR_FRAMES = {key + suffix for key in EDITORS for suffix in ("", "-incremented", "-typed", "-restored")}


def menu(label):
    return MI + ("forge_hammer" if label == "mi-hammer" else "machine")


def screen(label, mc):
    package = "aztech.modern_industrialization." if mc == "1.20.1" else ROOT
    return package + ("blocks.forgehammer.ForgeHammerScreen" if label == "mi-hammer" else "machines.gui.MachineScreen")


def stage(version, game, *, jei_only=False):
    lock = pack.read_lock("atm10")
    projects = (405388, 1173950) if jei_only else (405388, 1068418, 1089065, 1067672, 1173950, 223794, 957920)
    files = [next(row for row in lock["files"] if row["project"] == project) for project in projects]
    expected = {"modern_industrialization": "2.5.14", "extended_industrialization": "1.16.5-1.21.1",
                "industrialization_overdrive": "1.15.3+1.21.1", "tesseract_api": "1.12.24-1.21.1",
                "guideme": "21.1.22", "ae2": "19.2.20", "glodium": "1.21-2.2-neoforge"}
    for record in files:
        pack.download(record, game)
    if jei_only:
        return lock["neoforge"], {key: expected[key] for key in ("modern_industrialization", "guideme")}, {"files": files}
    runtime, sidebar, receipt = ftb.stage(version, game)
    return runtime, {**expected, **sidebar}, {"files": files + receipt["files"]}
