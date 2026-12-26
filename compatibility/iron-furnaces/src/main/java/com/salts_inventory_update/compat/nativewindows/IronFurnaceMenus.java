package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import ironfurnaces.container.slots.SlotIronFurnaceInputFactory;
import java.util.List;

/** All 13 tiers and the heater read a BlockPos. The older loaders wrap the
 * player's 36 slots in an InvWrapper with a shared placeholder container. */
public final class IronFurnaceMenus {
    static final String MOD = "ironfurnaces";
    static final List<String> PATHS = List.of("iron_furnace", "copper_furnace", "silver_furnace",
            "gold_furnace", "diamond_furnace", "emerald_furnace", "obsidian_furnace", "crystal_furnace",
            "netherite_furnace", "million_furnace", "allthemodium_furnace", "vibranium_furnace",
            "unobtainium_furnace", "heater");

    private IronFurnaceMenus() {}

    public static void install(WrappedInventorySlots slots) {
        if (!DesktopEnvironment.isModLoaded(MOD)) return;
        CompatibilityRegistrations.register(MOD, () -> {
            // A targeted withdrawal may extract ordinary recipe inputs. Output
            // and augment callbacks still belong to native quick-move only.
            var factory = new WrappedInventorySlots(slots.owner(), slots.index(), (menu, slot) ->
                slot.index >= 7 && slot.index < 13 && slot instanceof SlotIronFurnaceInputFactory && slot.isActive());
            for (var path : PATHS) {
                var type = NativeMenuSupport.type(MOD + ":" + path);
                if (type == null) continue;
                factory.bind(type);
                DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            }
        });
    }
}
