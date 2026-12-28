"""The zurrtum Fabric port has its own menus and network handlers."""
from pathlib import Path
import json

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
ROOT = "com.zurrtum.create.client.content."
STANDALONE = json.loads(Path(__file__).with_name("flycolor.json").read_bytes())
FAN = {"fly-jei-ending": "minecraft:chorus_fruit", "fly-jei-freezing": "minecraft:blue_ice",
       "fly-jei-sanding": "minecraft:polished_andesite", "fly-jei-coloring": "minecraft:red_wool"}
PAGES = {
    "flycolor": {**FAN, "fly-jei-automated": "minecraft:red_wool"},
    "flyjei": {**FAN, "fly-jei-grinding": "create:experience_nugget", "fly-jei-printing": "minecraft:written_book"},
}
PONDER = {"fly-breath": "minecraft:dragon_breath", "fly-grind": "create_enchantment_industry:mechanical_grindstone"}


def ponder_scenes(scenario, mc, loader=None):
    if scenario == "scriptponder":
        return {"script-ponder": "minecraft:diamond"}
    if scenario in ("dragonworks", "dragonpack"):
        scenes = {"dragon-breath": "minecraft:dragon_breath"}
        if loader == "forge":
            scenes["dragon-guide"] = "create_enchantment_industry:enchanting_guide"
        else:
            scenes["dragon-grind"] = "create_enchantment_industry:mechanical_grindstone"
        return scenes
    if scenario == "kinetic":
        return {} if loader == "fabric" else {"kinetic-ponder": "create_hypertube:hypertube"}
    if scenario == "technica":
        return {"technica-ponder": "ars_technica:source_engine" if mc == "1.20.1" else "ars_technica:source_motor"}
    if scenario == "flycolor":
        return {"fly-breath": PONDER["fly-breath"]}
    scenes = {"fly-press": "create:mechanical_press"} if scenario in ("create", "fly") else {}
    if scenario in ("fly", "flyjei") and mc in STANDALONE:
        scenes.update(PONDER)
    return scenes


BLOCKS = {
    "fly-toolbox": ("red_toolbox", "toolbox", "equipment.toolbox.ToolboxScreen"),
    "fly-cannon": ("schematicannon", "schematicannon", "schematics.cannon.SchematicannonScreen"),
    "fly-table": ("schematic_table", "schematic_table", "schematics.table.SchematicTableScreen"),
    "fly-frog": ("package_frogport", "package_port", "logistics.packagePort.PackagePortScreen"),
    "fly-post": ("red_postbox", "package_port", "logistics.packagePort.PackagePortScreen"),
    "fly-categories": ("stock_ticker", "stock_keeper_category", "logistics.stockTicker.StockKeeperCategoryScreen"),
    "fly-stock": ("blaze_burner", "stock_keeper_request", "logistics.stockTicker.StockKeeperRequestScreen"),
    "fly-request": ("redstone_requester", "redstone_requester", "logistics.redstoneRequester.RedstoneRequesterScreen"),
    "fly-gauge": ("factory_gauge", "factory_panel_set_item", "logistics.factoryBoard.FactoryPanelSetItemScreen"),
    "fly-blueprint": ("crafting_blueprint", "crafting_blueprint", "equipment.blueprint.BlueprintScreen"),
}
ITEMS = {
    "fly-filter": ("filter", "filter", "logistics.filter.FilterScreen"),
    "fly-attribute": ("attribute_filter", "attribute_filter", "logistics.filter.AttributeFilterScreen"),
    "fly-package": ("package_filter", "package_filter", "logistics.filter.PackageFilterScreen"),
    "fly-controller": ("linked_controller", "linked_controller", "redstone.link.controller.LinkedControllerScreen"),
    "fly-schedule": ("schedule", "schedule", "trains.schedule.ScheduleScreen"),
}


def sources(routes):
    return {label: "create:" + record[0] for label, record in routes.items()}
