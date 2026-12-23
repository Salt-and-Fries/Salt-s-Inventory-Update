package com.salts_inventory_update.compat.pneumatic;

import java.util.List;

final class PneumaticMachines {
    static final List<String> NATIVE = List.of(
            "programmer", "remote", "remote_editor", "amadron", "amadron_add_trade", "inventory_searcher", "item_searcher");

    static final List<String> TYPES = List.of(
            "air_compressor", "advanced_air_compressor", "liquid_compressor", "advanced_liquid_compressor",
            "electrostatic_compressor", "thermal_compressor", "flux_compressor", "solar_compressor",
            "vacuum_pump", "vacuum_trap", "pneumatic_dynamo", "aerial_interface", "air_cannon",
            "assembly_controller", "charging_station", "elevator", "gas_lift", "kerosene_lamp",
            "liquid_hopper", "omnidirectional_hopper", "pneumatic_door_base", "pressure_chamber_interface",
            "programmable_controller", "refinery", "sentry_turret", "thermopneumatic_processing_plant",
            "universal_sensor", "uv_light_box", "etching_tank", "fluid_tank", "reinforced_chest", "smart_chest",
            "tag_workbench", "fluid_mixer", "pressurized_spawner", "spawner_extractor", "creative_compressor",
            "creative_compressed_iron_block", "security_station_main", "security_station_hacking", "pressure_chamber_valve",
            "charging_armor", "charging_drone", "charging_jackhammer", "charging_minigun", "charging_amadron",
            "jackhammer_setup", "minigun_magazine", "logistics_frame_provider",
            "logistics_frame_storage", "logistics_frame_requester");

    private PneumaticMachines() {}

    static boolean frameTarget(boolean held, int trackingId, int packetId) {
        return held ? packetId == -1 : packetId >= 0 && packetId == trackingId;
    }

    static boolean editsText(String name) {
        return name.equals("elevator") || name.equals("sentry_turret") || name.equals("universal_sensor");
    }
}
