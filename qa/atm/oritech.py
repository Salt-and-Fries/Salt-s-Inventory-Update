"""Oritech 1.2 on either 1.21.1 loader and 2.0 on the ATM11 pack lock."""

from . import pack


MOD = "oritech"
SCREEN = "rearth.oritech.client.ui."
PROFILES = ("1.21.1", "26.1.2")
FABRIC = (
    ("4sYI62kA", "ktXwClJB", "oritech-fabric-1.21.1-1.2.14.jar",
     "1a397f2fb3fe2b11615802d09f6ea8e66e86f6a77c57f739b056347bdcc78950"
     "7b09526dfc26c52c69d00e658a17338d5de9f8b66c32269d7c2fbda11ad3f951"),
    ("lhGA9TYQ", "WklfM1A0", "architectury-13.0.12-fabric.jar",
     "e436b24aa54f9401bd0c3bfff95fd8df1fe44ebb7ea6e41aca0b337e09413265"
     "fbf96761065b8d7ebf3fabe45bd0fad0dee43d302efbf43e7bb8853dc9c821af"),
    ("b1ZV3DIJ", "JfyYsWKP", "athena-fabric-1.21.1-4.0.6.jar",
     "6fec9964e4ce654f3b0c7fd849e34ce28aaeed15557dc253bbef59c577add7b9"
     "6fe2fb454ece6183aec8356bcfd8d9c7327f48ced154f48b75c78043dea7eb10"),
    ("8BmcQJ2H", "RqHzSFlo", "geckolib-fabric-1.21.1-4.9.6.jar",
     "5ae4a66aee1e1e1d9d1c03ffd6b5adc81f59c5b572a34c0c9e10ae91032afb0b"
     "2f01f8b2af5d45fc700c48c7a3752c06d0b7c7f2132703871fe14332816d91d9"),
)

# The first release used field-derived menu names. Version 2 explicitly
# registers its own IDs, including several renamed machines.
SHARED = ("pulverizer", "basic_generator", "powered_furnace", "placer", "destroyer", "fertilizer",
          "lava_generator", "bio_generator", "fuel_generator", "assembler", "foundry", "centrifuge",
          "steam_engine", "atomic_forge", "refinery", "tainted_refinery")


NATIVE = {"ori-control", "ori-proxy", "ori-reactor", "ori-modifier"}


def peripherals(mc):
    old = mc == "1.21.1"
    station = "augment_application_block" if old else "cybernetic_augmentation_center"
    parts = {
        "catalyst": ("enchantment_catalyst_block" if old else "arcane_catalyst", "catalyst"),
        "enchanter": ("enchanter_block", "enchanter") if old else ("stabilized_enchanter", "stabilized_enchanter"),
        "accelerator": ("accelerator_controller" if old else "particle_accelerator", "accelerator"),
        "fuel": ("reactor_fuel_port", "fuel_port"),
        "coolant": ("reactor_absorber_port" if old else "reactor_coolant_absorber_port", "fuel_port"),
        "filter": ("item_filter_block" if old else "item_filter", "item_filter"),
        "control": ("machine_redstone_addon" if old else "control_unit_addon", "redstone_addon"),
        "augmenter": (station, "augmenter_inv"),
        "proxy": ("machine_inventory_proxy_addon", "inventory_proxy"),
        "reactor": ("reactor_controller" if old else "nuclear_reactor_controller", "reactor"),
        "modifier": (station, "modifier"),
    }
    return {"ori-" + label: (MOD + ":" + block, MOD + ":" + menu + "_screen")
            for label, (block, menu) in parts.items()}


def routes(mc, scenario="oritech"):
    if scenario == "oriparts":
        return peripherals(mc)
    if mc == "1.21.1":
        blocks = {"small_tank_block": "tank", "small_storage_block": "storage",
                  "charger_block": "charger", "drone_port_block": "drone",
                  "unstable_container": "unstable_container", "power_pole_block": "power_pole",
                  "treefeller_block": "treefeller", "laser_arm_block": "laser", "shrinker_block": "shrinker",
                  "fragment_forge_block": "grinder", "cooler_block": "cooler"}
        blocks.update({name + "_block": name for name in SHARED})
        # FertilizerBlockEntity uses DESTROYER_SCREEN on both 1.21.1 loaders.
        blocks["fertilizer_block"] = "destroyer"
    else:
        blocks = {"portable_tank": "tank", "portable_energy_storage": "storage",
                  "equipment_charger": "equipmentcharger", "drone_port": "drone",
                  "schrodingers_safe": "schrodingers_safe", "energy_transmission_pole": "energy_transmission_pole",
                  "tree_cutter": "tree_cutter", "enderic_laser": "laser", "addon_splicer": "addon_splicer",
                  "fragment_forge": "fragment_forge", "industrial_chiller": "industrial_chiller"}
        blocks.update({name: name for name in SHARED})
    return {"ori-" + block: ("oritech:" + block, "oritech:" + name + ("" if name == "fragment_forge" else "_screen"))
            for block, name in blocks.items()}


def stage(mc, game):
    source = "atm10" if mc == "1.21.1" else "atm11"
    lock = pack.read_lock(source)
    index = {entry["project"]: entry for entry in lock["files"]}
    # 2.0.0-exp17 constructs GeoItem instances despite only declaring Athena.
    pins = [index[1030830], index[841890], index[388172]]
    if source == "atm10":
        pins.append(index[419699])
        required = {MOD: "1.2.14", "athena": "4.0.6", "architectury": "13.0.12", "geckolib": "4.9.6"}
    else:
        required = {MOD: "2.0.0-exp17", "athena": "4.7.3", "geckolib": "5.5.3"}
    for pin in pins:
        pack.download(pin, game)
    return lock["neoforge"], required, {"source": source, "files": pins}
