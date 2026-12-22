"""Energized Power 3.0.13. A registry id is not necessarily a physical block."""
from . import pack


STATIONS = (
    "powered_furnace", "advanced_powered_furnace", "elite_powered_furnace",
    "crusher", "coal_engine", "battery_box", "advanced_battery_box",
    "fluid_tank_small", "fluid_filler", "fluid_transposer", "xp_storage_small",
    "metal_press", "press_mold_maker", "auto_stonecutter", "auto_crafter",
    "advanced_auto_crafter", "elite_auto_crafter", "item_silo_small",
    "solar_panel_1", "time_controller", "weather_controller", "teleporter",
)
CONTROLS = {"energy-control-" + action: "energizedpower:" + station
            for station, actions in (("powered_furnace", ("redstone", "comparator", "upgrade", "io", "top", "restore")),
                                     ("auto_crafter", ("match", "extract", "overflow")))
            for action in actions}
BLOCKS = {"energy-" + key: "energizedpower:" + key for key in STATIONS}


def stage(game):
    lock = pack.read_lock("atm11")
    pin, = [entry for entry in lock["files"] if entry["project"] == 782147]
    pack.download(pin, game)
    return lock["neoforge"], {"energizedpower": "3.0.13+26.1.x-neoforge"}, {
        "source": "atm11", "files": [pin], "blocks": BLOCKS,
    }
