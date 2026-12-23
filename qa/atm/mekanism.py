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
BLOCKS.update({label: "mekanism:" + pair[0] for label, pair in STRUCTURES.items()})

PAGES = {
    "mek-matrix-stats": "matrix_stats", "mek-matrix-main": "induction_matrix",
    "mek-boiler-stats": "boiler_stats", "mek-boiler-main": "thermoelectric_boiler",
    "mek-miner-settings": "digital_miner_config", "mek-miner-return": "digital_miner",
    "mek-drive-frequency": "qio_frequency_select_tile", "mek-drive-return": "qio_drive_array",
}


def menu(label):
    if label in STRUCTURES:
        return "mekanism:" + STRUCTURES[label][1]
    namespace, block = BLOCKS[label].split(":")
    if namespace == "mekmm":
        name = {"basic_mid_chemical_tank": "chemical_tank", "basic_recycling_factory": "factory",
                "advanced_crystallizing_factory": "advanced_factory"}.get(block, block)
        return f"{namespace}:{name}"
    if namespace == "mekanismgenerators":
        return BLOCKS[label]
    name = ("factory" if block.endswith("_factory") else
            "personal_storage_block" if block.startswith("personal_") else block.removeprefix("basic_"))
    return "mekanism:" + name


def stage(version, game):
    lock = pack.read_lock("atm10")
    pins = []
    for filename in (f"Mekanism-{version}-10.7.19.85.jar", f"MekanismGenerators-{version}-10.7.19.85.jar",
                     f"mekmm-{version}-1.4.2.jar"):
        pin, = [f for f in lock["files"] if f["path"] == "mods/" + filename]
        pack.download(pin, game)
        pins.append(pin)
    expected = {"mekanism": "10.7.19", "mekanismgenerators": "10.7.19", "mekmm": "1.4.2"}
    return lock["neoforge"], expected, {"source": "atm10", "files": pins}
