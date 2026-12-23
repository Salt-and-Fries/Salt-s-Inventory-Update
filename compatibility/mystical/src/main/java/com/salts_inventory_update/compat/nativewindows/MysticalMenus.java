package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class MysticalMenus {
    static final String AGRICULTURE = "mysticalagriculture";
    static final String AUTOMATION = "mysticalautomation";
    static final List<String> MACHINES = List.of("tinkering_table", "enchanter", "reprocessor",
            "soul_extractor", "harvester", "soulium_spawner", "furnace", "ore_infuser");
    static final List<String> AUTOMATED = List.of("infuser", "crafter", "farmer", "fertilizer",
            "infusion_altarnator", "awakening_altarnator", "enchanternator");
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();

    private MysticalMenus() {}

    static boolean selectable(int selection) { return selection >= 1 && selection <= 5; }

    static boolean hasRecipe(String name) {
        return switch (name) {
            case "crafter", "infusion_altarnator", "awakening_altarnator", "enchanternator" -> true;
            default -> false;
        };
    }

    public static boolean hosted(MenuType<?> type) { return INSTALLED.contains(type); }

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(AGRICULTURE, MysticalMenus::install));
    }

    static void install() {
        for (String name : MACHINES) bind(AGRICULTURE + ":" + name, menu -> menu.slots.size());
    }

    static synchronized MenuType<AbstractContainerMenu> bind(String id, DesktopMenuBindings.SlotAccess slots) {
        var type = NativeMenuSupport.type(id);
        if (type == null || !INSTALLED.add(type)) return null;
        NativeMenuSupport.bindNative(type, true, slots, null);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        return type;
    }
}
