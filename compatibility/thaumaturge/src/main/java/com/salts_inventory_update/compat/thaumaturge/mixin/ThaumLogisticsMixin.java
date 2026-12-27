package com.salts_inventory_update.compat.thaumaturge.mixin;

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

/** All 81 cells select an order line through the publisher's screen.slotClicked. */
@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.client.screen.golem.GolemLogisticsScreen", remap = false)
abstract class ThaumLogisticsMixin extends AbstractContainerScreen<AbstractContainerMenu> implements DesktopNativeWidgetInput {
    protected ThaumLogisticsMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null || context.model() != menu) return false;
        for (var cell : context.nativeView().slots()) {
            if (!cell.active() || !DesktopNativeRegion.contains(cell.bounds(), point.x(), point.y())) continue;
            var entry = menu.getSlot(cell.menuSlotId());
            if (!entry.hasItem() || !context.carriedStack().isEmpty()) return true;
            var previous = hoveredSlot;
            hoveredSlot = entry;
            try {
                NativePointer.click(this, leftPos + point.x(), topPos + point.y(), button, false);
            } finally {
                hoveredSlot = previous;
            }
            return true;
        }
        return false;
    }
}
