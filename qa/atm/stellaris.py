"""Stellaris 1.4 and 2.0. The engineering station and laboratory are multi-page on 2.0."""
import json
from pathlib import Path

from . import pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = {"1.21.1": "1.4.25", "26.1.2": "2.0.11"}
MOD = "stellaris"
PREFIX = {"1.21.1": "com.st0x0ef.stellaris.client.screens.", "26.1.2": "org.exodusstudio.stellaris.client.screens."}
ITEMS = {"st-tablet": MOD + ":tablet"}
FRAMES = {"st-burning"}
CHECKS = {"st-coal-server"}


def routes(version):
    modern = version == "26.1.2"
    routes = {}

    def page(block, screen, slots, menu=None, label=None):
        routes["st-" + (label or block)] = (MOD + ":" + block, MOD + ":" + (menu or block),
                                           PREFIX[version] + screen + "Screen", slots)

    page("coal_generator", "CoalGenerator", 37)
    page("diesel_generator", "DieselGenerator", 38)
    page("vacuumator", "Vacuumator" if modern else "Vacumator", 41)
    page("fuel_refinery", "FuelRefinery", 42)
    page("oxygen_distributor", "OxygenDistributor", 38 if modern else 37)
    page("solar_panel", "SkyPanel" if modern else "SolarPanel", 37, "sky_panel" if modern else None)
    page("power_bank_t1" if modern else "t1_bank", "PowerBank", 38, "power_bank", "bank")
    page("fluid_tank_t1" if modern else "t1_tank", "FluidTank", 38, "fluid_tank", "tank")
    page("pumpjack", "Pumpjack", 38, "pumpjack" if modern else "pumpjack_menu")
    page("antenna", "Antenna", 36, "antenna_menu")
    if modern:
        page("star_light_panel", "SkyPanel", 37, "sky_panel")
        page("electrolyzer", "Electrolyzer", 40)
        page("cargo_unloader", "CargoUnloader", 66)
        page("blender", "Blender", 46)
        page("engineering_station", "engineering_station.RocketStation", 51, "rocket_station")
        page("laboratory", "laboratory.Research", 38, "laboratory_research")
        page("gravity_manipulator", "GravityManipulator", 0)
        page("electric_light", "ElectricLight", 0)
        page("tablet", "tablet.MainTablet", 0)
    else:
        page("radioactive_generator", "RadioactiveGenerator", 37)
        page("water_separator", "WaterSeparator", 40)
        page("upgrade_station", "UpgradeStation", 39)
        page("rocket_station", "RocketStation", 51)
        page("tablet", "tablet.TabletMain", 0, "tablet_menu")
    return routes


def tabs(version):
    if version != "26.1.2":
        return {}
    engineering = MOD + ":engineering_station"
    lab = MOD + ":laboratory"
    group = PREFIX[version] + "engineering_station."
    research = PREFIX[version] + "laboratory."
    return {
        "st-engine_upgrade": (engineering, MOD + ":engine_upgrade", group + "EngineUpgraderScreen", 39),
        "st-station_plan": (engineering, MOD + ":space_station_planner", group + "SpaceStationPlannerScreen", 46),
        "st-selected": (engineering, MOD + ":space_station_planner", group + "SpaceStationPlannerScreen", 46),
        "st-rocket_return": (engineering, MOD + ":rocket_station", group + "RocketStationScreen", 51),
        "st-vaccine": (lab, MOD + ":laboratory_vaccine", research + "VaccineScreen", 41),
        "st-research_return": (lab, MOD + ":laboratory_research", research + "ResearchScreen", 38),
    }


def production(version):
    stations = routes(version) | tabs(version)
    if version == "1.21.1":
        return {"st-suit-output": stations["st-upgrade_station"]}
    return {"st-plan-funded": stations["st-station_plan"], "st-plan-checked": stations["st-station_plan"],
            "st-plan-output": stations["st-station_plan"],
            "st-research-progress": stations["st-research_return"], "st-research-output": stations["st-research_return"],
            "st-research-occupied": stations["st-research_return"], "st-research-retry": stations["st-research_return"]}


def tablet(version):
    if version == "1.21.1":
        entry = (MOD + ":tablet_menu", PREFIX[version] + "tablet.TabletEntryScreen", 0)
        return {"st-section": entry, "st-article": entry, "st-section-back": entry,
                "st-home": routes(version)["st-tablet"][1:]}
    home = (MOD + ":tablet", PREFIX[version] + "tablet.MainTabletScreen", 0)
    planets = (MOD + ":planet_selection_menu", PREFIX[version] + "tablet.application.planets.PlanetSelectionAppScreen", 0)
    reader = (MOD + ":sd_card_reader", PREFIX[version] + "tablet.application.sd.SDCardReaderApplicationScreen", 37)
    return {
        "st-wiki": (MOD + ":wiki", PREFIX[version] + "tablet.application.wiki.WikiApplicationScreen", 0),
        "st-stats": (MOD + ":tablet", PREFIX[version] + "tablet.application.stats.StatsApplicationScreen", 0),
        "st-planets": planets, "st-planet-info": planets, "st-planets-return": home,
        "st-wiki-return": home, "st-reader": reader, "st-loaded": reader, "st-reader-return": home,
    }


def blocks(version):
    return {label: route[0] for label, route in routes(version).items() if label not in ITEMS}


def stage(version, game):
    lock = pack.read_lock("atm11" if version == "26.1.2" else "atm10")
    expected = {MOD: PROFILES[version]}
    if version == "26.1.2":
        projects = (1036270, 419699, 1096636, 1165185, 1294777)
        expected.update(architectury="20.2.19", sky_aesthetics="2.2.0", potentials="0.11.2", exoconfig="0.3.6")
    else:
        projects = (419699,)
        expected.update(architectury="13.0.12", sky_aesthetics="2.0.13-beta", potentials="0.7.1")
    files = [next(row for row in lock["files"] if row["project"] == project) for project in projects]
    for pin in PINS[version].get("neoforge", []):
        files.append(dict(project=int(pin["project_id"]), file=int(pin["version_id"]), path="mods/" + pin["filename"],
                          size=pin["size"], sha512=pin["sha512"]))
    for record in files:
        pack.download(record, game)
    return lock["neoforge"], expected, {"files": files}
