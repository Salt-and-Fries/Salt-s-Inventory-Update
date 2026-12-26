"""Isolated Ad Astra and Giselle Addon machines using the actual publisher menu IDs."""
import json
from pathlib import Path

from . import pack

PROFILES = ("1.20.1", "1.21.1")
ASTRA = "ad_astra"
GISELLE = "ad_astra_giselle_addon"
PACKAGES = {ASTRA: "earth.terrarium.adastra.client.screens.machines.",
            GISELLE: "ad_astra_giselle_addon.client.screen."}
# Counts include the native 36 player cells, except on the inventory-free sensor.
SLOTS = {
    "ada-coal_generator": 38, "ada-compressor": 39, "ada-etrionic_blast_furnace": 45,
    "ada-nasa_workbench": 51, "ada-fuel_refinery": 41, "ada-cryo_freezer": 40,
    "ada-oxygen_loader": 41, "ada-water_pump": 37, "ada-solar_panel": 37,
    "ada-oxygen_distributor": 39, "ada-gravity_normalizer": 37,
    "gis-automation_nasa_workbench": 52, "gis-fuel_loader": 38, "gis-gravity_normalizer": 37,
    "gis-rocket_sensor": 0,
}
BLOCKS = {key: (ASTRA if key.startswith("ada-") else GISELLE) + ":" + key[4:] for key in SLOTS}
STATES = {"ada-redstone": "ada-coal_generator", "ada-gravity": "ada-gravity_normalizer",
          "gis-length": "gis-gravity_normalizer", "gis-invert": "gis-rocket_sensor",
          "ada-preview": "ada-nasa_workbench", "ada-crafted": "ada-nasa_workbench",
          "gis-supplied": "gis-fuel_loader"}
DRAWERS = {"ada-gear": "ada-coal_generator", "ada-face": "ada-coal_generator", "ada-reset": "ada-coal_generator",
           "gis-gear": "gis-rocket_sensor"}
VEHICLES = {"ada-rocket": ("ad_astra:tier_1_rocket", 46), "ada-rover": ("ad_astra:tier_1_rover", 54),
            "ada-lander": ("ad_astra:lander", 47)}
PLANETS = ("ada-planets", "ada-page-1", "ada-page-2")
FRAMES = set(BLOCKS).union(STATES, DRAWERS, VEHICLES, PLANETS, {"gis-face", "gis-reset", "ada-suit", "ada-radio", "ada-volume", "ada-flag", "gis-can"})
CHECKS = {name + "-" + suffix for name in BLOCKS
          for suffix in ("captured-session", "route", "slot-count", "window-size-positive", "session-closed")}
CHECKS.update(label + "-server" for label in STATES)
CHECKS.update(name + "-" + suffix for name in VEHICLES
              for suffix in ("route", "cargo", "collected", "server", "invalidated"))
CHECKS.update(prefix + suffix for prefix in ("ada", "gis") for suffix in ("-gear-closed", "-face-server", "-reset-server"))
CHECKS.update({"ada-flag-native", "gis-can-idle", "gis-can-server", "gis-refresh-server"})
CHECKS.update({"ada-planets-native", "ada-return-1", "ada-return-0", "ada-closed", "ada-radio-native", "ada-suit-resumed"})


def menu(block):
    return block + "_menu" if block.startswith(ASTRA + ":") else block


def screen(block):
    namespace, kind = block.split(":")
    return PACKAGES[namespace] + kind.title().replace("_", "") + "Screen"


def pins(target):
    return json.loads(Path(__file__).with_suffix(".json").read_bytes())[target]


def stage(version, game):
    if version == "1.21.1":
        lock = pack.read_lock("atm10")
        index = {pin["project"]: pin for pin in lock["files"]}
        files = [index[p] for p in (635042, 714958, 570073, 714059, 1028211)]
        expected = {ASTRA: "1.16.26", GISELLE: "8.9", "resourcefullib": "3.0.12",
                    "resourcefulconfig": "3.0.11", "common_storage_lib": "0.0.10"}
        runtime = lock["neoforge"]
    else:
        files = pins(version + "-forge")
        expected = {ASTRA: "1.15.21", GISELLE: "6.30", "resourcefullib": "2.1.29",
                    "resourcefulconfig": "2.1.3", "botarium": "2.3.4"}
        runtime = "47.4.0"
    for pin in files:
        pack.download(pin, game)
    return runtime, expected, {"files": files}
