"""Railcraft Reborn on both ATM releases and the legacy Forge branch."""

from . import pack


PROFILES = ("1.20.1", "1.21.1", "26.1.2")
MOD = "railcraft"
SCREEN = "mods.railcraft.client.gui.screen.inventory."
FORGE = {
    "project": 901491, "file": 8044082, "path": "mods/railcraft-reborn-1.20.1-1.1.11.jar",
    "size": 5255381, "sha512": "12ba8349f3d71d430a2c6cb84828c843a1ab3f2ee053b5900bd4953dd29a0fc1"
                              "150cd321583e9b2b7c4f24462b5a53c8a4ca5eb53d89278df8f73ee331beb27f",
}
VERSIONS = {"1.20.1": "1.1.11", "1.21.1": "1.2.19", "26.1.2": "1.4.15"}
MACHINES = ("manual_rolling_machine", "powered_rolling_machine", "feed_station", "cart_dispenser",
            "train_dispenser", "item_loader", "item_unloader", "advanced_item_loader", "advanced_item_unloader",
            "fluid_loader", "fluid_unloader", "sheep_detector", "locomotive_detector", "advanced_detector",
            "item_detector", "tank_detector", "routing_detector", "switch_track_router")
ENGINES = ("hobbyist_steam_engine", "commercial_steam_engine", "industrial_steam_engine")
TRACKS = ("iron_routing_track", "iron_dumping_track")
WORKS = {
    "steam_oven": "steam_oven", "crusher": "crusher", "steam_turbine": "steam_turbine",
    "coke_oven_bricks": "coke_oven", "blast_furnace_bricks": "blast_furnace",
    "water_tank_siding": "water_tank_siding", "white_iron_tank_wall": "tank", "white_steel_tank_wall": "tank",
    "solid_fueled_firebox": "solid_fueled_steam_boiler", "fluid_fueled_firebox": "fluid_fueled_steam_boiler",
}
CARTS = ("energy_minecart", "tank_minecart", "track_layer", "track_relayer", "track_undercutter",
         "tunnel_bore", "steam_locomotive", "electric_locomotive", "creative_locomotive")
ALIASES = {
    **dict.fromkeys(("item_loader", "item_unloader", "advanced_item_loader", "advanced_item_unloader"), "item_manipulator"),
    "fluid_loader": "fluid_manipulator", "fluid_unloader": "fluid_manipulator",
    "commercial_steam_engine": "steam_engine", "industrial_steam_engine": "steam_engine",
    "switch_track_router": "switch_track_routing", "iron_routing_track": "routing_track",
    "iron_dumping_track": "dumping_track",
}


def routes(mc, scenario):
    if scenario == "railworks":
        return {"rail-formed-" + name: (MOD + ":" + name, MOD + ":" + menu) for name, menu in WORKS.items()}
    stations = ("item_loader",) if scenario == "railfilters" else MACHINES + (() if mc == "1.20.1" else ENGINES) + TRACKS
    return {"rail-" + name: (MOD + ":" + name, MOD + ":" + ALIASES.get(name, name)) for name in stations}


def carts(mc):
    names = CARTS if mc == "1.20.1" else CARTS + ("cargo_minecart", "diesel_locomotive")
    return {"railcart-" + name: MOD + ":" + name for name in names}


def editors(mc):
    screens = {
        "train_detector": "TrainDetector", "signal_capacitor_box": "SignalCapacitorBox",
        "iron_launcher_track": "LauncherTrack", "iron_embarking_track": "EmbarkingTrack",
        "signal_controller_box": "SignalControllerBox", "analog_signal_controller_box": "AnalogSignalControllerBox",
        "signal_receiver_box": "ActionSignalBox", "switch_track_motor": "SwitchTrackMotor",
        "golden_ticket": "GoldenTicket", "routing_table_book": "RoutingTableBook",
    }
    if mc != "1.20.1":
        screens.update(iron_delayed_locking_track="DelayedLockingTrack", iron_messenger_track="MessengerTrack")
    return screens


def editor_frames(mc):
    frames = {}
    for name, screen in editors(mc).items():
        views = {"": screen, "-edit": screen, "-reopen": screen}
        if name == "golden_ticket":
            views.update(dict.fromkeys(("-help", "-discard", "-restored"), screen))
        if name == "routing_table_book":
            for page in ("help", "title"):
                views["-" + page] = screen + page.title() if mc == "26.1.2" else screen
            views["-named"] = views["-retitle"] = views["-title"]
            views["-revision"] = views["-revised"] = screen
        for suffix, view in views.items():
            frames["edit-" + name + suffix] = (MOD + ":" + name, "mods.railcraft.client.gui.screen." + view + "Screen")
    return frames


def stage(mc, game):
    if mc == "1.20.1":
        source, loader, pin = "forge", "47.4.0", FORGE
    else:
        source = "atm10" if mc == "1.21.1" else "atm11"
        lock = pack.read_lock(source)
        loader = lock["neoforge"]
        pin, = (entry for entry in lock["files"] if entry["project"] == FORGE["project"])
    pack.download(pin, game)
    return loader, {MOD: VERSIONS[mc]}, {"source": source, "files": [pin]}


class VoidChest:
    """Only the 1.21.1 and 26.1.2 releases register this auto-emptying 27-cell block."""
    PROFILES = ("1.21.1", "26.1.2")
    BLOCKS = {"void-control": "minecraft:barrel", "void-chest": "railcraft:void_chest"}
    stage = staticmethod(stage)
