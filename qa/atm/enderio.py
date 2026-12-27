"""Ender IO stations reached through a real block use packet on the pack builds."""
from . import pack


FORGE = {"project": 64578, "file": 7726916, "path": "mods/EnderIO-1.20.1-6.2.18-beta-all.jar",
         "size": 8086393, "sha512": "343b5b06a5dd2d8c0d08743229a153d75d19f6587f6a6b4d3a26873cf754d24c2f9e8a113e168f4b1258a10f132d9f820feb6a030bd111ab5377916a64dcb9dc"}
# ATM11 includes Endergy. For 1.21.1 use the audited standalone release.
ENDERGY = {"project": 304346, "file": 8017169, "path": "mods/enderio_endergy-8.0.1-alpha.jar",
           "size": 112583, "sha512": "b833ce76389618b03d10c4db84a5e25d69f960e0cb6b4dbdceadd76718c2a2daac4632b2e77db42134e103ae048389532b1354c0c0ffe0bfcda3b83f6001d720"}
PROFILES = {"1.21.1": ("atm10", "8.2.15-beta"), "26.1.2": ("atm11", "9.0.8-alpha")}
FILTERS = {"eio-" + item: "enderio:" + item for item in (
    "basic_item_filter", "advanced_item_filter", "big_item_filter", "big_advanced_item_filter",
    "limited_item_filter", "basic_fluid_filter", "basic_soul_filter", "redstone_timer_filter",
    "redstone_counting_filter", "redstone_and_filter", "redstone_or_filter", "redstone_nor_filter",
    "redstone_nand_filter", "redstone_xor_filter", "redstone_xnor_filter",
)}


def filters(version):
    if version == "1.20.1":
        legacy = {"eio-entity_filter": "enderio:entity_filter"}
        return {**legacy, **{k: v for k, v in FILTERS.items()
                             if k.startswith("eio-redstone_") or k in EDITED_FILTERS or k == "eio-basic_item_filter"}}
    if version == "1.21.1":
        return {**FILTERS, "eio-basic_chemical_filter": "enderio:basic_chemical_filter"}
    return FILTERS


SIGNALS = {
    "eio-signal-ticks": "enderio:redstone_timer_filter",
    "eio-signal-count": "enderio:redstone_counting_filter",
    "eio-signal-color": "enderio:redstone_counting_filter",
    "eio-signal-first": "enderio:redstone_and_filter",
    "eio-signal-second": "enderio:redstone_and_filter",
}
EDITED_FILTERS = {"eio-advanced_item_filter", "eio-basic_fluid_filter"}


def edited_filters(version):
    return EDITED_FILTERS | {"eio-entity_filter"} if version == "1.20.1" else EDITED_FILTERS


def filter_menu(item, version):
    if version == "1.20.1":
        if item in ("enderio:basic_item_filter", "enderio:advanced_item_filter"):
            return "enderio:item_filter"
        if item == "enderio:basic_fluid_filter":
            return "enderio:fluid_filter"
    if item == "enderio:basic_chemical_filter":
        return "enderio:chemical_filter"
    if item == "enderio:redstone_counting_filter":
        return "enderio:redstone_count_filter"
    if item.startswith("enderio:redstone_") and item != "enderio:redstone_timer_filter":
        return "enderio:redstone_and_filter"
    return item


EXTENSIONS = {"eio-conduit-" + name: "enderio:conduit"
              for name in ("chemical", "chemical-changed", "chemical-return", "heat", "heat-changed")}
EXTENSIONS["eio-conduit-chemical-filter"] = "enderio:chemical_filter"
BUNDLE = {"eio-conduit-" + kind: "enderio:" + ("basic_item_filter" if kind == "filter" else "conduit")
          for kind in ("item", "energy", "filter", "return")}
CONTROLS = {"eio-endergy", "eio-endergy-tooltip", "eio-picker", "eio-control-mode", "eio-control-redstone", "eio-control-io", "eio-control-io-closed"}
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


def blocks(version):
    if version != "1.20.1":
        return BLOCKS
    later = {"wireless_charger", "vat", "farming_station", "attractor_obelisk", "inhibitor_obelisk",
             "relocator_obelisk", "weather_obelisk"}
    legacy = {name: block for name, block in BLOCKS.items() if name[4:] not in later}
    legacy["eio-primitive_alloy_smelter"] = "enderio:primitive_alloy_smelter"
    return legacy


def controls(version):
    if version == "1.20.1":
        return {"eio-control-io", "eio-control-io-closed", "eio-conduit-item", "eio-conduit-energy", "eio-conduit-loaded"}
    return CONTROLS | set(BUNDLE)


def stage(version, game, *, with_filters=False):
    if version == "1.20.1":
        pack.download(FORGE, game)
        return "47.4.0", {"enderio": "6.2.18-beta"}, {
            "source": "curseforge-standalone", "files": [FORGE], "blocks": blocks(version),
        }
    profile, release = PROFILES[version]
    lock = pack.read_lock(profile)
    pin, = [row for row in lock["files"] if row["project"] == 64578]
    files = [pin]
    mods = {"enderio": release, "endercore": release, "enderio_modded_conduits": release}
    if not with_filters:
        if version == "1.21.1":
            files.append(ENDERGY)
            mods["enderio_endergy"] = "8.0.1-alpha"
        else:
            endergy, = [row for row in lock["files"] if row["project"] == 304346]
            files.append(endergy)
            mods["enderio_endergy"] = "9.0.1-alpha"
    if with_filters and version == "1.21.1":
        # The pack's chemical filter lives in Ender IO's bundled Mekanism extension.
        mekanism, = [row for row in lock["files"] if row["project"] == 268560]
        files.append(mekanism)
        mods["mekanism"] = "10.7.19"
    for file in files:
        pack.download(file, game)
    return lock["neoforge"], mods, {"source": profile, "files": files, "blocks": BLOCKS}
