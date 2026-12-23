package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.compat.dank.DankContents;
import com.salts_inventory_update.compat.dank.DankVersion;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = {"tfar.dankstorage.client.screens.CDankStorageScreen",
        "tfar.dankstorage.client.screens.DankStorageScreen",
        "tfar.dankstorage.client.screens.DankScreen"}, remap = false)
abstract class DankScreenMixin implements DesktopNativeSlotDecorations {
    @Override public boolean desktopDecorateEmptySlot(int index) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        return menu instanceof DankContents bag && bag.siu$dankLocked(index);
    }

    @Override public boolean desktopRenderOccupiedSlot(DesktopRenderContext<?, ?> context, int index, int x, int y) {
        if (!(context.model() instanceof DankContents menu) || index < 0 || index >= menu.siu$dankRows() * 9) return false;
        var slot = context.menuSlot(index);
        if (slot == null) return false;
        var stack = slot.getItem();
        if (stack.getCount() <= 1 && !menu.siu$dankLocked(index)) return false;
        DankVersion.paint(context, stack, x, y, index);
        return true;
    }
}
