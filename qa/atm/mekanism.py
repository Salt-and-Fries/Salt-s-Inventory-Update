"""Mekanism stations in the ATM10 release. Keys distinguish shared menu factories."""

from . import pack

STATIONS = (
    "crusher", "enrichment_chamber", "energized_smelter", "precision_sawmill", "combiner",
    "metallurgic_infuser", "purification_chamber", "osmium_compressor", "chemical_injection_chamber",
    "chemical_crystallizer", "chemical_dissolution_chamber", "chemical_infuser", "chemical_oxidizer",
    "chemical_washer", "electrolytic_separator", "isotopic_centrifuge", "pressurized_reaction_chamber",
    "rotary_condensentrator", "solar_neutron_activator", "antiprotonic_nucleosynthesizer",
    "pigment_extractor", "pigment_mixer", "painting_machine", "nutritional_liquifier",
    "basic_energy_cube", "basic_fluid_tank", "basic_chemical_tank",
    "basic_smelting_factory", "advanced_enriching_factory", "elite_combining_factory", "ultimate_crushing_factory",
    "fuelwood_heater", "resistive_heater", "laser_amplifier", "laser_tractor_beam",
    "electric_pump", "fluidic_plenisher", "formulaic_assemblicator", "oredictionificator",
    "personal_barrel", "personal_chest", "security_desk", "modification_station", "logistical_sorter",
    "dimensional_stabilizer", "digital_miner", "seismic_vibrator", "quantum_entangloporter",
    "teleporter", "qio_drive_array", "qio_importer", "qio_exporter", "qio_redstone_adapter", "qio_dashboard",
)
BLOCKS = {"mek-" + block: "mekanism:" + block for block in STATIONS}


GENERATORS = (
    "advanced_solar_generator", "bio_generator", "gas_burning_generator", "heat_generator",
    "solar_generator", "wind_generator",
)
MORE_MACHINES = (
    "ambient_gas_collector", "chemical_replicator", "cnc_lathe", "cnc_rolling_mill", "cnc_stamper",
    "fluid_replicator", "planting_station", "presser", "recycler", "replicator", "solar_heat_generator",
    "large_antiprotonic_nucleosynthesizer", "large_chemical_infuser", "large_electrolytic_separator",
    "large_gas_burning_generator", "large_heat_generator", "large_pigment_mixer",
    "large_rotary_condensentrator", "large_solar_neutron_activator", "large_wind_generator",
    "wireless_charging_station", "wireless_transmission_station", "basic_mid_chemical_tank",
    "basic_recycling_factory", "advanced_crystallizing_factory",
)
BLOCKS.update({"mek-gen-" + block: "mekanismgenerators:" + block for block in GENERATORS})
BLOCKS.update({"mek-mm-" + block: "mekmm:" + block for block in MORE_MACHINES})

STRUCTURES = {
    "mek-formed-tank": ("dynamic_tank", "dynamic_tank"),
    "mek-formed-matrix": ("induction_casing", "induction_matrix"),
    "mek-formed-boiler": ("boiler_casing", "thermoelectric_boiler"),
    "mek-formed-evaporation": ("thermal_evaporation_controller", "thermal_evaporation_controller"),
    "mek-formed-sps": ("sps_casing", "sps_casing"),
}
GENERATOR_STRUCTURES = {
    "mek-formed-logic-fission": ("fission_reactor_logic_adapter", "fission_reactor_logic_adapter"),
    "mek-formed-logic-fusion": ("fusion_reactor_logic_adapter", "fusion_reactor_logic_adapter"),
    "mek-formed-turbine": ("turbine_casing", "industrial_turbine"),
    "mek-formed-fusion": ("fusion_reactor_controller", "fusion_reactor_controller"),
    "mek-formed-fission": ("fission_reactor_casing", "fission_reactor"),
}
BLOCKS.update({label: "mekanism:" + pair[0] for label, pair in STRUCTURES.items()})
BLOCKS.update({label: "mekanismgenerators:" + pair[0] for label, pair in GENERATOR_STRUCTURES.items()})
STRUCTURES.update(GENERATOR_STRUCTURES)

PAGES = {
    "mek-matrix-stats": "matrix_stats", "mek-matrix-main": "induction_matrix",
    "mek-boiler-stats": "boiler_stats", "mek-boiler-main": "thermoelectric_boiler",
    "mek-miner-settings": "digital_miner_config", "mek-miner-return": "digital_miner",
    "mek-drive-frequency": "qio_frequency_select_tile", "mek-drive-return": "qio_drive_array",
}


PAGES = {label: "mekanism:" + menu_id for label, menu_id in PAGES.items()}
PAGES.update({
    "mek-turbine-stats": "mekanismgenerators:turbine_stats",
    "mek-turbine-main": "mekanismgenerators:industrial_turbine",
    "mek-fission-stats": "mekanismgenerators:fission_reactor_stats",
    "mek-fission-main": "mekanismgenerators:fission_reactor",
    "mek-fusion-heat": "mekanismgenerators:fusion_reactor_heat",
    "mek-fusion-fuel": "mekanismgenerators:fusion_reactor_fuel",
    "mek-fusion-stats": "mekanismgenerators:fusion_reactor_stats",
    "mek-fusion-main": "mekanismgenerators:fusion_reactor_controller",
})


def menu(label):
    namespace, block = BLOCKS[label].split(":")
    if label in STRUCTURES:
        return f"{namespace}:{STRUCTURES[label][1]}"
    if namespace == "mekmm":
        name = {"basic_mid_chemical_tank": "chemical_tank", "basic_recycling_factory": "factory",
                "advanced_crystallizing_factory": "advanced_factory"}.get(block, block)
        return f"{namespace}:{name}"
    if namespace == "mekanismgenerators":
        return BLOCKS[label]
    name = ("factory" if block.endswith("_factory") else
            "personal_storage_block" if block.startswith("personal_") else block.removeprefix("basic_"))
    return "mekanism:" + name


DEVICES = {"mek-held-" + path: "mekanism:" + path for path in (
    "personal_chest", "personal_barrel", "dictionary", "portable_teleporter", "portable_qio_dashboard", "seismic_reader",
)}
DEVICE_SCREENS = {
    "mekanism:personal_chest": "mekanism.client.gui.item.GuiPersonalStorageItem",
    "mekanism:personal_barrel": "mekanism.client.gui.item.GuiPersonalStorageItem",
    "mekanism:dictionary": "mekanism.client.gui.item.GuiDictionary",
    "mekanism:portable_teleporter": "mekanism.client.gui.item.GuiPortableTeleporter",
    "mekanism:portable_qio_dashboard": "mekanism.client.gui.qio.GuiPortableQIODashboard",
    "mekanism:seismic_reader": "mekanism.client.gui.item.GuiSeismicReader",
}
ROBIT = {"mek-robit-" + page: "mekanism:" + page + "_robit"
         for page in ("crafting", "inventory", "smelting", "repair", "main")}
DEVICE_PAGES = {"mek-portable-frequency": "mekanism:qio_frequency_select_item",
                "mek-portable-return": "mekanism:portable_qio_dashboard"}


def stage(version, game, devices=False):
    lock = pack.read_lock("atm10")
    pins = []
    jars = [f"Mekanism-{version}-10.7.19.85.jar"]
    expected = {"mekanism": "10.7.19"}
    if not devices:
        jars.extend([f"MekanismGenerators-{version}-10.7.19.85.jar", f"mekmm-{version}-1.4.2.jar"])
        expected.update({"mekanismgenerators": "10.7.19", "mekmm": "1.4.2"})
    for filename in jars:
        pin, = [f for f in lock["files"] if f["path"] == "mods/" + filename]
        pack.download(pin, game)
        pins.append(pin)
    return lock["neoforge"], expected, {"source": "atm10", "files": pins}
