"""PneumaticCraft machines, including the four tanks sharing one editor."""
from . import pack


PROFILES = ("1.20.1", "1.21.1")
MOD = "pneumaticcraft"
PREFIX = MOD + ":"
PKG = "me.desht.pneumaticcraft.client.gui."
FORGE = {"project": 281849, "file": 8411196,
         "path": "mods/pneumaticcraft-repressurized-6.0.23+mc1.20.1.jar", "size": 10790934,
         "sha512": "9f014a367d2e76b84207d7b74507eb1c60b246cbaee51198142c02fec95c7e03"
                   "4482df0af51eddf835bab97ea2bb0ff1539da3d8988f890886e154c9860960cb"}


MACHINES = (
    "air_compressor", "advanced_air_compressor", "liquid_compressor", "advanced_liquid_compressor",
    "electrostatic_compressor", "thermal_compressor", "flux_compressor", "solar_compressor",
    "vacuum_pump", "vacuum_trap", "pneumatic_dynamo", "aerial_interface", "air_cannon",
    "assembly_controller", "charging_station", "elevator_base", "gas_lift", "kerosene_lamp",
    "liquid_hopper", "omnidirectional_hopper", "pneumatic_door_base", "pressure_chamber_interface",
    "programmable_controller", "refinery", "sentry_turret", "thermopneumatic_processing_plant",
    "universal_sensor", "uv_light_box", "etching_tank", "small_tank", "medium_tank", "large_tank",
    "huge_tank", "reinforced_chest", "smart_chest", "tag_workbench", "fluid_mixer",
    "pressurized_spawner", "spawner_extractor", "creative_compressor", "creative_compressed_iron_block",
    "security_station", "pressure_chamber_valve",
)
BLOCKS = {"pnc-" + path: PREFIX + path for path in MACHINES}
STATION = "pnc-charging_station"
CHEST = "pnc-reinforced_chest"
FRAMES = {STATION + "-upgrades": STATION, STATION + "-redstone": STATION,
          CHEST + "-item": CHEST, CHEST + "-leave": CHEST}
MENUS = {"elevator_base": "elevator", "security_station": "security_station_main",
         **dict.fromkeys(("small_tank", "medium_tank", "large_tank", "huge_tank"), "fluid_tank")}
SCREENS = {"refinery": "RefineryControllerScreen", "pressure_chamber_valve": "PressureChamberScreen",
           "uv_light_box": "UVLightBoxScreen", "security_station_main": "SecurityStationInventoryScreen"}


def menu(block):
    path = block.removeprefix(PREFIX)
    return PREFIX + MENUS.get(path, path)


def screen(block, version):
    name = menu(block).removeprefix(PREFIX)
    if name == "thermopneumatic_processing_plant" and version == "1.21.1":
        return PKG + "ThermoPlantScreen"
    return PKG + SCREENS.get(name, name.title().replace("_", "") + "Screen")


def stage(version, game):
    if version == "1.20.1":
        runtime, source, pin, expected = "47.4.0", "forge", FORGE, "6.0.23+mc1.20.1"
    else:
        source, expected = "atm10", "8.2.24"
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        pin = next(entry for entry in lock["files"] if entry["project"] == 281849)
    pack.download(pin, game)
    return runtime, {MOD: expected}, {"source": source, "files": [pin]}
