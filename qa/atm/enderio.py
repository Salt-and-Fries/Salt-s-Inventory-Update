"""Ender IO stations reached through a real block use packet on the pack builds."""
from . import pack


PROFILES = {"1.21.1": ("atm10", "8.2.15-beta"), "26.1.2": ("atm11", "9.0.8-alpha")}
CONTROLS = {"eio-control-mode", "eio-control-redstone", "eio-control-io", "eio-control-io-closed"}
BLOCKS = {
    "eio-" + menu: "enderio:" + {"slice_n_splice": "slice_and_splice",
                                "capacitor_bank": "basic_capacitor_bank"}.get(menu, menu)
    for menu in (
        "alloy_smelter", "sag_mill", "stirling_generator", "wired_charger", "wireless_charger",
        "fluid_tank", "painting_machine", "slice_n_splice", "soul_binder", "soul_engine", "crafter",
        "powered_spawner", "enchanter", "impulse_hopper", "vacuum_chest", "xp_vacuum", "vat",
        # The NIARD requires Ender IO's experimental feature pack, absent in default worlds.
        "capacitor_bank", "farming_station", "drain", "attractor_obelisk", "aversion_obelisk",
        "inhibitor_obelisk", "relocator_obelisk", "weather_obelisk", "xp_obelisk", "travel_anchor",
    )
}


def stage(game, version):
    profile, release = PROFILES[version]
    lock = pack.read_lock(profile)
    pin, = [row for row in lock["files"] if row["project"] == 64578]
    pack.download(pin, game)
    return lock["neoforge"], {"enderio": release, "endercore": release}, {
        "source": profile, "files": [pin], "blocks": BLOCKS,
    }
