"""Mekanism stations in ATM10 and the standalone Forge lineage."""

from . import fabric, forge, pack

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

# Only twelve menu types are registered by the final 1.20.1 More Machine
# port. Its jar also carries unregistered work-in-progress block assets.
FORGE_MACHINES = frozenset((
    "ambient_gas_collector", "cnc_lathe", "cnc_rolling_mill", "cnc_stamper",
    "fluid_replicator", "planting_station", "recycler", "replicator", "wireless_charging_station",
    "basic_mid_chemical_tank", "basic_recycling_factory", "advanced_crystallizing_factory",
))


def blocks(version):
    if version != "1.20.1":
        return BLOCKS
    return {label: block for label, block in BLOCKS.items()
            if not label.startswith("mek-mm-") or label.removeprefix("mek-mm-") in FORGE_MACHINES}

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


def pages(version):
    if version == "1.20.1":
        return PAGES
    return PAGES | {"mek-mm-settings": "mekmm:wireless_transmission_station_config",
                    "mek-mm-return": "mekmm:wireless_transmission_station"}


def wireless_edits(version):
    edits = {"mek-mm-" + target + "-" + state: "mekmm:wireless_charging_station"
             for target in ("equipment", "inventory", "curios") for state in ("on", "off")}
    if version == "1.21.1":
        edits.update({"mek-mm-" + name: "mekmm:wireless_transmission_station_config"
                      for name in ("energy", "fluids", "chemicals", "items", "heat")})
    return edits


def wireless_frames(version):
    return {name: menu for name, menu in wireless_edits(version).items()
            if name.startswith("mek-mm-curios-") or name == "mek-mm-heat"}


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
CRAFTING = "mek-portable-crafting"


def stage_forge(directory, devices, reference):
    pins = [forge.MEKANISM]
    expected = {"mekanism": "10.4.16"}
    if not devices:
        pins.append((268566, 6552914, "MekanismGenerators-1.20.1-10.4.16.80.jar", 1054586,
                     "f377ddd719cc5df6b09c81b16467da5ca6645237270c6f81556304585ebaee79"
                     "030613783418a7b100ed6695857d17ce2d83ecfd123abf309e78ea3c0c2d1d12"))
        expected.update(mekanismgenerators="10.4.16", mekmm="1.1.2")
    files = [dict(project=project, file=file, path="mods/" + name, size=size, sha512=sha)
             for project, file, name, size, sha in pins]
    for pin in files:
        pack.download(pin, directory)
    artifacts = forge.artifacts(directory, files)
    addons = []
    # Forge 10.4.16 initializes add-on categories too late without JEI. The
    # original requires it to render the fission screen. Keep the desktop
    # machine run JEI-free to exercise that previously broken order.
    if devices or reference:
        addons.append({"project_id": "u6dRKJwZ", "version_id": "ruHSy16N", "filename": "jei-1.20.1-forge-15.20.0.127.jar",
                 "sha512": "131854c53f9c16376bf6428fc9f99435dbe16d13c9de9c8d7a8cbaa362f3b40e"
                           "50a8d30bf1fffad95bfa568e42d5dcd8febdc9b7a0da5956a96b36f12251e8a5"})
        expected.update(jei="15.20.0.127")
    if not devices:
        addons.append({"project_id": "qDJXZJTz", "version_id": "4jmSX8kC", "filename": "mekmm-1.20.1-1.1.2.jar",
                 "sha512": "3e062cb4cfe3a87d27677d5c04381460d04b3331204a8d44ecba8107aefac4c9"
                           "7f2abd46483d64c69fa71eee7a43fb19d54827cd0f9da429416895e650b71090"})
    for addon in addons:
        path = directory / "mods" / addon["filename"]
        fabric.download(addon, path)
        artifacts.append({"coordinate": f"maven.modrinth:{addon['project_id']}:{addon['version_id']}",
                          "filename": path.name, "path": str(path), "sha512": addon["sha512"]})
    return "47.4.0", expected, artifacts


def stage(version, game, devices=False):
    lock = pack.read_lock("atm10")
    pins = []
    jars = [f"Mekanism-{version}-10.7.19.85.jar"]
    expected = {"mekanism": "10.7.19"}
    if devices:
        jars.extend(["jei-1.21.1-neoforge-19.76.1.484.jar", "mezz_config-1.21.1-neoforge-0.7.5-standalone.jar"])
        expected.update(jei="19.76.1.484", mezz_config="0.7.5")
    else:
        jars.extend([f"MekanismGenerators-{version}-10.7.19.85.jar", f"mekmm-{version}-1.4.2.jar"])
        expected.update({"mekanismgenerators": "10.7.19", "mekmm": "1.4.2"})
    for filename in jars:
        pin, = [f for f in lock["files"] if f["path"] == "mods/" + filename]
        pack.download(pin, game)
        pins.append(pin)
    return lock["neoforge"], expected, {"source": "atm10", "files": pins}
