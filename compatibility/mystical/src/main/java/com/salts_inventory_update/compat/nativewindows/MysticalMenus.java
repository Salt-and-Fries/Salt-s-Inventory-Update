package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.List;

public final class MysticalMenus {
    static final String AGRICULTURE = "mysticalagriculture";
    static final String AUTOMATION = "mysticalautomation";
    static final List<String> MACHINES = List.of("tinkering_table", "enchanter", "reprocessor",
            "soul_extractor", "harvester", "soulium_spawner", "furnace", "ore_infuser");
    static final List<String> AUTOMATED = List.of("infuser", "crafter", "farmer", "fertilizer",
            "infusion_altarnator", "awakening_altarnator", "enchanternator");

    private MysticalMenus() {}

    static boolean selectable(int selection) { return selection >= 1 && selection <= 5; }

    static boolean hasRecipe(String name) {
        return switch (name) {
            case "crafter", "infusion_altarnator", "awakening_altarnator", "enchanternator" -> true;
            default -> false;
        };
    }

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(AGRICULTURE, MysticalMenus::install));
    }

    static void install() {
        for (String name : MACHINES) CucumberMenus.bind(AGRICULTURE + ":" + name, menu -> menu.slots.size());
    }
}
