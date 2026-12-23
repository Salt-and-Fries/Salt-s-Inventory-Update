package com.salts_inventory_update.compat.nativewindows;

import dev.technici4n.moderndynamics.gui.menu.FluidAttachedIoMenu;
import dev.technici4n.moderndynamics.gui.menu.ItemAttachedIoMenu;
import dev.technici4n.moderndynamics.packets.SetFluidVariant;
import dev.technici4n.moderndynamics.packets.SetItemVariant;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class FlowSamples {
    private FlowSamples() {}

    static void register(MenuType<AbstractContainerMenu> type, boolean item) {
        if (item) FlowMenus.route(type, SetItemVariant.TYPE, SetItemVariant.STREAM_CODEC,
                SetItemVariant::syncId, (menu, packet) -> {
            int index = packet.configIdx();
            if (menu instanceof ItemAttachedIoMenu items && index >= 0 && index < items.attachment.getFilterSize())
                items.setFilter(index, packet.variant(), false);
        });
        else FlowMenus.route(type, SetFluidVariant.TYPE, SetFluidVariant.STREAM_CODEC,
                SetFluidVariant::syncId, (menu, packet) -> {
            int index = packet.configIdx();
            if (menu instanceof FluidAttachedIoMenu fluids && index >= 0 && index < fluids.attachment.getFilterSize())
                fluids.setFilter(index, packet.variant(), false);
        });
    }
}
