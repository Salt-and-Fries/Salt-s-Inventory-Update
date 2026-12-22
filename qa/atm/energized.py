"""Energized Power 3.0.13. A registry id is not necessarily a physical block."""
from . import pack


STATIONS = (
    "powered_furnace", "advanced_powered_furnace", "elite_powered_furnace",
    "crusher", "coal_engine", "battery_box", "advanced_battery_box",
    "fluid_filler", "fluid_transposer", "xp_storage_small",
    "metal_press", "press_mold_maker", "auto_stonecutter", "auto_crafter",
    "advanced_auto_crafter", "elite_auto_crafter", "item_silo_small",
    "solar_panel_1", "time_controller", "weather_controller", "teleporter",
    "advanced_charger", "advanced_crusher", "advanced_fluid_pump", "advanced_minecart_charger",
    "advanced_minecart_uncharger", "advanced_pulverizer", "advanced_uncharger", "alloy_furnace",
    "assembling_machine", "auto_press_mold_maker", "block_placer", "charger",
    "charging_station", "compressor", "configurable_ehv_transformer", "configurable_hv_transformer",
    "configurable_lv_transformer", "configurable_mv_transformer", "configurable_uhv_transformer", "creative_battery_box",
    "creative_fluid_tank", "creative_item_silo", "crystal_growth_chamber", "drain",
    "ehv_transformer_1_to_n", "ehv_transformer_3_to_3", "ehv_transformer_n_to_1", "elite_battery_box",
    "elite_charger", "elite_minecart_charger", "elite_minecart_uncharger", "elite_uncharger",
    "energizer", "express_conveyor_sorter_loader", "express_item_conveyor_belt_loader", "fast_conveyor_sorter_loader",
    "fast_item_conveyor_belt_loader", "filtration_plant", "fluid_drainer", "fluid_freezer",
    "fluid_pump", "fluid_tank_large", "fluid_tank_medium", "heat_generator",
    "hv_transformer_1_to_n", "hv_transformer_3_to_3", "hv_transformer_n_to_1", "induction_smelter",
    "item_conveyor_belt_loader", "item_conveyor_sorter_loader", "item_silo_giant", "item_silo_large",
    "item_silo_medium", "item_silo_tiny", "lightning_generator", "lv_transformer_1_to_n",
    "lv_transformer_3_to_3", "lv_transformer_n_to_1", "minecart_charger", "minecart_uncharger",
    "mv_transformer_1_to_n", "mv_transformer_3_to_3", "mv_transformer_n_to_1", "plant_growth_chamber",
    "pulverizer", "sawmill", "solar_panel_2", "solar_panel_3",
    "solar_panel_4", "solar_panel_5", "solar_panel_6", "solar_panel_7",
    "stone_liquefier", "stone_solidifier", "thermal_generator", "turbo_conveyor_sorter_loader",
    "turbo_item_conveyor_belt_loader", "uhv_transformer_1_to_n", "uhv_transformer_3_to_3", "uhv_transformer_n_to_1",
    "uncharger", "xp_storage_giant", "xp_storage_large", "xp_storage_medium",
    "xp_storage_tiny", "fluid_tank_small",
)
ITEMS = {"energy-" + key: "energizedpower:" + key for key in ("inventory_charger", "inventory_teleporter")}
CARTS = {"energy-minecart_" + tier + "battery_box": "energizedpower:minecart_" + tier + "battery_box"
         for tier in ("", "advanced_", "elite_")}
CONTROLS = {"energy-control-" + action: "energizedpower:" + station
            for station, actions in (("powered_furnace", ("redstone", "comparator", "upgrade", "io", "top", "restore")),
                                     ("fluid_tank_small", ("fill", "drain")),
                                     ("advanced_fluid_pump", tuple(f"pump-{tank}-{action}"
                                                                  for tank in range(4) for action in ("fill", "drain"))),
                                     ("auto_crafter", ("match", "extract", "overflow")))
            for action in actions}


# The MV block names predate voltage prefixes. The sorters use loader menu IDs.
def block_for(key):
    if key.startswith("mv_transformer_"):
        return key.removeprefix("mv_")
    if key == "item_conveyor_sorter_loader":
        return "item_conveyor_belt_sorter"
    return key.replace("_conveyor_sorter_loader", "_item_conveyor_belt_sorter")


BLOCKS = {"energy-" + key: "energizedpower:" + block_for(key) for key in STATIONS}


def stage(game):
    lock = pack.read_lock("atm11")
    pin, = [entry for entry in lock["files"] if entry["project"] == 782147]
    pack.download(pin, game)
    return lock["neoforge"], {"energizedpower": "3.0.13+26.1.x-neoforge"}, {
        "source": "atm11", "files": [pin], "blocks": BLOCKS,
    }
