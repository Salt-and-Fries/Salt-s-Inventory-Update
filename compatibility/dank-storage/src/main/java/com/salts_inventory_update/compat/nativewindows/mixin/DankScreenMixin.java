package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.compat.dank.DankVersion;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import tfar.dankstorage.menu.DankMenu;

@Pseudo
@Mixin(targets = {"tfar.dankstorage.client.screens.DankStorageScreen",
        "tfar.dankstorage.client.screens.DankScreen"}, remap = false)
abstract class DankScreenMixin implements DesktopNativeSlotDecorations {
    @Override public boolean desktopDecorateEmptySlot(int index) {
        var menu = (DankMenu) ((AbstractContainerScreen<?>) (Object) this).getMenu();
        return index >= 0 && index < menu.dankInventory.slotCount() && menu.dankInventory.hasGhostItem(index);
    }

    @Override public boolean desktopRenderOccupiedSlot(DesktopRenderContext<?, ?> context, int index, int x, int y) {
        if (!(context.model() instanceof DankMenu menu) || index < 0 || index >= menu.dankInventory.slotCount()) return false;
        var stack = menu.getSlot(index).getItem();
        if (stack.getCount() <= 1 && !menu.dankInventory.hasGhostItem(index)) return false;
        DankVersion.paint(context, stack, x, y, index);
        return true;
    }
}
