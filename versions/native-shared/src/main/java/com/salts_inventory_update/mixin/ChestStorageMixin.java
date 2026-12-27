package com.salts_inventory_update.mixin;

import com.salts_inventory_update.internal.desktop.DesktopSortSlots;
import net.minecraft.world.inventory.ChestMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Per-menu storage policy for vanilla chest windows backed by shared menu types. */
@Mixin(ChestMenu.class)
public abstract class ChestStorageMixin implements DesktopSortSlots.ChestPolicy {
    @Unique private boolean salts_inventory_update$manualChest;

    @Override public void salts_inventory_update$markManualChest() {
        salts_inventory_update$manualChest = true;
    }

    @Override public boolean salts_inventory_update$manualChest() {
        return salts_inventory_update$manualChest;
    }
}
