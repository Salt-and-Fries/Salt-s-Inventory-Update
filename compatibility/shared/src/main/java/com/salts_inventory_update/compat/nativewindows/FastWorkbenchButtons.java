package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopRecipeBookButtons;
import java.lang.invoke.MethodHandles;
import net.minecraft.world.inventory.Slot;

/** FastWorkbench hides standard vanilla widgets at screen init. SIU draws its own three toggles. */
final class FastWorkbenchButtons {
    private FastWorkbenchButtons() {}

    static void initialize() {
        try {
            var type = Class.forName("dev.shadowsoffire.fastbench.FastBench");
            var setting = MethodHandles.publicLookup().findStaticVarHandle(type, "removeBookButton", boolean.class);
            // This slot intentionally ignores set(). FastWorkbench's separate RecipePayload
            // has no container id and only targets native screens. Use SIU's per-menu result.
            var result = Class.forName("dev.shadowsoffire.fastbench.util.CraftResultSlotExt").asSubclass(Slot.class);
            DesktopMenuFactories.synchronizeResult(result, 0);
            DesktopRecipeBookButtons.suppressWhile(() -> (boolean) setting.get());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve FastWorkbench recipe book preference", failure);
        }
    }
}
