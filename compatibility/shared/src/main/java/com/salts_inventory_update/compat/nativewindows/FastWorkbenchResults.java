package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import net.minecraft.world.inventory.ResultSlot;

/** The publisher ignores result slot writes and its recipe payload has no session id. */
final class FastWorkbenchResults {
    private FastWorkbenchResults() {}

    static void initialize() {
        try {
            var type = Class.forName("dev.shadowsoffire.fastbench.util.CraftResultSlotExt",
                    false, FastWorkbenchResults.class.getClassLoader()).asSubclass(ResultSlot.class);
            DesktopMenuBindings.registerCraftingResultSlot(type);
        } catch (ClassNotFoundException failure) {
            throw new IllegalStateException("Cannot resolve FastWorkbench crafting output", failure);
        }
    }
}
