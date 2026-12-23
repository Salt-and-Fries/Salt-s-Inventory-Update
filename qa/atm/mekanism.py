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


PAGES = {
    "mek-miner-settings": "digital_miner_config", "mek-miner-return": "digital_miner",
    "mek-drive-frequency": "qio_frequency_select_tile", "mek-drive-return": "qio_drive_array",
}


def menu(label):
    block = label.removeprefix("mek-")
    name = ("factory" if block.endswith("_factory") else
            "personal_storage_block" if block.startswith("personal_") else block.removeprefix("basic_"))
    return "mekanism:" + name


def stage(version, game):
    lock = pack.read_lock("atm10")
    pin, = [f for f in lock["files"] if f["path"] == f"mods/Mekanism-{version}-10.7.19.85.jar"]
    pack.download(pin, game)
    return lock["neoforge"], {"mekanism": "10.7.19"}, {"source": "atm10", "files": [pin]}
