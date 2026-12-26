"""Publisher menus for EP 2.15 and 3.0. The native menu and block IDs can differ."""
import json
from pathlib import Path

from . import fabric, pack


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
V2 = {"1.20.1", "1.21.11"}
GUIDE = ("energy-book", "energy-book-next", "energy-book-back", "energy-book-lectern", "energy-book-lectern-next")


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
            for station, actions in (("powered_furnace", ("redstone", "comparator", "upgrade", "io", "top", "restore",
                                                           "smelt", "stone")),
                                     ("fluid_tank_small", ("fill", "drain")),
                                     ("creative_fluid_tank", ("select-water", "clear-water")),
                                     ("stone_solidifier", tuple(f"solidifier-{tank}-{action}"
                                                                for tank in range(2) for action in ("fill", "drain"))),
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
PACK_RELEASE = "3.0.13+26.1.x-neoforge"
FURNACE = "energy-powered_furnace"
FURNACE_CONTROLS = {name for name, owner in CONTROLS.items() if owner == BLOCKS[FURNACE]}
PATTERNS = {label + "-" + action: owner for label, owner in BLOCKS.items()
            if label.endswith("auto_crafter") for action in ("pattern", "cycle")}


def blocks(mc):
    if mc not in V2:
        return BLOCKS
    # EPMenuTypes in 2.15 predates the XP stores, elite tier and UHV machines.
    return {label: block for label, block in BLOCKS.items()
            if not label.startswith(("energy-xp_storage_", "energy-elite_", "energy-turbo_", "energy-uhv_"))
            and label not in ("energy-configurable_uhv_transformer", "energy-fluid_freezer", "energy-solar_panel_7")}


def carts(mc):
    return {key: menu for key, menu in CARTS.items() if mc not in V2 or key != "energy-minecart_elite_battery_box"}


def controls(mc):
    if mc not in V2:
        return CONTROLS | PATTERNS
    # 2.15 has no side I/O or bucket transfer, but the creative selector is clickable.
    cycles = {label: owner for label, owner in PATTERNS.items() if not label.startswith("energy-elite_")}
    return cycles | {"energy-control-" + key: CONTROLS["energy-control-" + key]
                     for key in ("redstone", "comparator", "upgrade", "smelt", "stone", "match", "extract", "overflow",
                                 "select-water", "clear-water")}


def stage_catalog(mc, destination, expected, receipt):
    """Use the existing Forge and NeoForge JEI pins. Fabric and newer ports also run without JEI."""
    if mc == "1.21.11":
        from . import fts
        for pin in fts.pins(mc):
            if pin["project"] in (238222, 1689768):
                pack.download(pin, destination)
                receipt["files"].append(pin)
        expected.update({mod: fts.PROFILES[mc][1][mod] for mod in ("jei", "mezz_config")})
    elif mc in ("1.20.1", "1.21.1", "26.1.2"):
        from . import catalog
        catalog.stage(mc, destination, expected, receipt)


def stage(mc, game):
    if mc == "26.1.2":
        lock = pack.read_lock("atm11")
        pin, = [entry for entry in lock["files"] if entry["project"] == 782147]
        release, runtime, source = PACK_RELEASE, lock["neoforge"], "atm11"
    else:
        loader = "forge" if mc == "1.20.1" else "neoforge"
        entry = PINS[mc][loader]
        release, source = entry["release"], "curseforge"
        pin = dict(project=int(entry["project_id"]), file=int(entry["version_id"]),
                   path="mods/" + entry["filename"], size=entry["size"], sha512=entry["sha512"])
        runtime = "47.4.0"
        if loader == "neoforge":
            target, = (t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                       if t["minecraft"] == mc and t["loader"] == loader)
            runtime = target["qa_runtime"]["neoforge"]
    pack.download(pin, game)
    return runtime, {"energizedpower": release}, {"source": source, "files": [pin], "blocks": blocks(mc)}
