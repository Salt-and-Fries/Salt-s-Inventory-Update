package com.salts_inventory_update.compat.nativewindows.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.compat.nativewindows.McJtyWindows;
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
        if (button != InputConstants.MOUSE_BUTTON_RIGHT || !(menu instanceof McJtyWindows.StorageList storage)
                || !context.inventoryAvailable()
                || context.minecraft().player.isSpectator()) return false;
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null || !point.regionId().equals("pattern")) return false;
        // The storage unit subclasses GhostOutputSlot. Resolve the live output
        // by its publisher inventory index rather than relying on the slot class.
        var output = storage.getSlotByInventoryAndIndex("grid", 0);
        if (!output.isActive() || menu.getSlot(output.index) != output
                || point.x() < output.x - 1 || point.x() >= output.x + 17
                || point.y() < output.y - 1 || point.y() >= output.y + 17) return false;
        NativePointer.click(this, leftPos + point.x(), topPos + point.y(), button, false);
        return true;
    }
}
