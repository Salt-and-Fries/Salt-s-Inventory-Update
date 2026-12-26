package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeInventoryScroll;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Restore the publisher's inventory branch when the player grid lives in a separate window. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.grid.screen.AbstractGridScreen", remap = false)
abstract class RefinedGridScrollMixin implements DesktopNativeInventoryScroll {
    @Invoker(value = "mouseScrolledInInventory", remap = false)
    protected abstract void siu$scrollInventory(boolean up, Slot slot);

    @Override public boolean desktopInventoryScrolled(Slot slot, double horizontal, double vertical, boolean shiftDown) {
        if (!shiftDown) return false;
        // The game converts the vertical delta to a horizontal one on macOS.
        siu$scrollInventory((horizontal != 0 ? horizontal : vertical) < 0, slot);
        return true;
    }
}
