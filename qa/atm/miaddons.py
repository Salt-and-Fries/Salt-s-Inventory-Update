"""ATM10 MI machines, both addon namespaces and Overdrive's AE2-enabled hatches."""
from . import pack

PROFILES = ("1.21.1",)
ROOT = "aztech.modern_industrialization.client."
MI = "modern_industrialization:"
EI = "extended_industrialization:"
IO = "industrialization_overdrive:"
BLOCKS = {"mi-hammer": MI + "forge_hammer", "mi-furnace": MI + "electric_furnace",
          "mi-transformer": EI + "universal_transformer", "mi-array": EI + "processing_array",
          "mi-beacon": EI + "electric_beacon", "mi-solar": EI + "lv_solar_panel",
          "mi-tesla": EI + "tesla_coil", "mi-multi": IO + "multi_processing_array"}
BLOCKS.update({"mi-" + kind + "-" + flow: IO + "me_" + kind + "_" + flow + "_hatch"
               for kind in ("item", "fluid", "mixed") for flow in ("input", "output")})
FRAMES = set(BLOCKS)
CHECKS = {name + "-" + step for name in BLOCKS for step in
          ("menu-type", "api-definition", "inventory", "layout", "session-closed")}


for hatch in [name for name in BLOCKS if name.endswith(("-input", "-output"))]:
    CHECKS.update((hatch + "-priority", hatch + "-server"))
    FRAMES.add(hatch + "-adjusted")


def menu(label):
    return MI + ("forge_hammer" if label == "mi-hammer" else "machine")


def screen(label):
    return ROOT + ("blocks.forgehammer.ForgeHammerScreen" if label == "mi-hammer" else "machines.gui.MachineScreen")


def stage(version, game):
    lock = pack.read_lock("atm10")
    files = [next(row for row in lock["files"] if row["project"] == project)
             for project in (405388, 1068418, 1089065, 1067672, 1173950, 223794, 957920)]
    expected = {"modern_industrialization": "2.5.14", "extended_industrialization": "1.16.5-1.21.1",
                "industrialization_overdrive": "1.15.3+1.21.1", "tesseract_api": "1.12.24-1.21.1",
                "guideme": "21.1.22", "ae2": "19.2.20", "glodium": "1.21-2.2-neoforge"}
    for record in files:
        pack.download(record, game)
    return lock["neoforge"], expected, {"files": files}
