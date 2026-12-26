package com.salts_inventory_update.compat.nativewindows.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.compat.nativewindows.NativePointer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** The result is a button as well as a ghost slot. The original screen sends
 * the clear command for the correct machine or linked scanner on right press. */
@Pseudo
@Mixin(targets = {
        "mcjty.rftoolsstorage.modules.modularstorage.client.GuiModularStorage",
        "mcjty.rftoolsstorage.modules.scanner.client.GuiStorageScanner"
}, remap = false)
abstract class McJtyClearMixin extends AbstractContainerScreen<AbstractContainerMenu>
        implements DesktopNativeWidgetInput {
    protected McJtyClearMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        if (button != InputConstants.MOUSE_BUTTON_RIGHT || !context.inventoryAvailable()
                || context.minecraft().player.isSpectator()) return false;
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null || !point.regionId().equals("pattern")) return false;
        for (var cell : context.nativeView().slots()) {
            if (cell.player() || !cell.active() || !DesktopNativeRegion.contains(cell.bounds(), point.x(), point.y()))
                continue;
            var slot = menu.getSlot(cell.menuSlotId());
            if (!slot.getClass().getName().equals("mcjty.lib.container.GhostOutputSlot")) return false;
            NativePointer.click(this, leftPos + point.x(), topPos + point.y(), button, false);
            return true;
        }
        return false;
    }
}
