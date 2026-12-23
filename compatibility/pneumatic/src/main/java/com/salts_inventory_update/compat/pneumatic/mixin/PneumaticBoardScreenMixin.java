package com.salts_inventory_update.compat.pneumatic.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "me.desht.pneumaticcraft.client.gui.SecurityStationHackingScreen", remap = false)
abstract class PneumaticBoardScreenMixin extends AbstractContainerScreen<AbstractContainerMenu>
        implements DesktopNativeWidgetInput {
    protected PneumaticBoardScreenMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null || context.model() != menu) return false;
        int index = ((DesktopNativeSlotGeometry) this).desktopSlotAt(point.x(), point.y());
        if (index < 0) return false;
        // Nodes are actions on left, right and middle press. They cannot be moved.
        var slot = menu.getSlot(index);
        if (slot.hasItem() && button >= 0 && button <= 2)
            slotClicked(slot, index, button, ClickType.PICKUP);
        return true;
    }
}
