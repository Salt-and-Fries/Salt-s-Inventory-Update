package com.salts_inventory_update.compat.dire.mixin;

import com.direwolf20.justdirethings.common.containers.ToolSettingContainer;
import com.direwolf20.justdirethings.common.containers.slots.FilterBasicSlot;
import com.direwolf20.justdirethings.common.containers.slots.InventoryHolderSlot;
import com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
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

/** Delegate sample, tool-choice and control-click actions to the actual screen.
 * Preserve the desktop's cursor and normal slot dispatch for real transfers. */
@Pseudo
@Mixin(targets = {
        "com.direwolf20.justdirethings.client.screens.basescreens.BaseMachineScreen",
        "com.direwolf20.justdirethings.client.screens.ToolSettingScreen"
}, remap = false)
abstract class DireSlotMixin extends AbstractContainerScreen<AbstractContainerMenu> implements DesktopNativeWidgetInput {
    protected DireSlotMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        if (context.model() != menu) return false;
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null) return false;
        for (var cell : context.nativeView().slots()) {
            if (!cell.active() || !DesktopNativeRegion.contains(cell.bounds(), point.x(), point.y())) continue;
            var slot = menu.getSlot(cell.menuSlotId());
            boolean select = menu instanceof ToolSettingContainer && slot.getItem().getItem() instanceof ToggleableTool;
            boolean save = slot instanceof InventoryHolderSlot && button == 0
                    && context instanceof DesktopInputContext<?, ?> input && input.ctrlDown();
            if (!select && !save && !(slot instanceof FilterBasicSlot)) return false;
            var previous = hoveredSlot;
            var carried = menu.getCarried();
            hoveredSlot = slot;
            menu.setCarried(context.carriedStack().copy());
            try {
                NativePointer.click(this, leftPos + point.x(), topPos + point.y(), button, false);
            } finally {
                menu.setCarried(carried);
                hoveredSlot = previous;
            }
            return true;
        }
        return false;
    }
}
