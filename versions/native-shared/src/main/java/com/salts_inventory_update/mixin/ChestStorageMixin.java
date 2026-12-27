package com.salts_inventory_update.mixin;

import com.salts_inventory_update.internal.desktop.DesktopSortSlots;
import net.minecraft.world.inventory.ChestMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Per-menu display policy for vanilla chest windows backed by shared menu types. */
@Mixin(ChestMenu.class)
public abstract class ChestStorageMixin implements DesktopSortSlots.ClientChest {
    @Unique private boolean salts_inventory_update$manualChest;

    @Override public void salts_inventory_update$setManualChest(boolean manual) {
        salts_inventory_update$manualChest = manual;
    }

    @Override public boolean salts_inventory_update$manualChest() {
        return salts_inventory_update$manualChest;
    }
}
