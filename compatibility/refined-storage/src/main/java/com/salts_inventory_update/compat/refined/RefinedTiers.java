package com.salts_inventory_update.compat.refined;

import java.util.ArrayList;
import java.util.List;

/** Each tier registers a distinct menu. Extra Disks uses the base RS storage menus. */
final class RefinedTiers {
    static final List<String> CRAFTERS = List.of("iron_crafter", "gold_crafter", "diamond_crafter", "netherite_crafter");

    private RefinedTiers() {}

    static List<String> menus(List<String> base) {
        var menus = new ArrayList<>(base);
        menus.add("interdimensionalwirelesstransmitter:interdimensional_wireless_transmitter");
        for (String tier : List.of("elite", "ultra", "mega", "creative")) {
            for (String part : List.of("importer", "exporter", "constructor", "destructor", "interface",
                    "disk_interface", "autocrafter")) {
                menus.add("cabletiers:" + tier + "_" + part);
            }
        }
        for (String crafter : CRAFTERS) menus.add("extrastorage:" + crafter);
        menus.add("extrastorage:advanced_importer");
        menus.add("extrastorage:advanced_exporter");
        for (int size = 256; size <= 16384; size *= 4) {
            menus.add("extrastorage:block_" + size + "k");
            menus.add("extrastorage:block_" + size * 64 + "b_fluid");
        }
        return List.copyOf(menus);
    }
}
