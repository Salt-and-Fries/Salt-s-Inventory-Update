package com.salts_inventory_update.compat.nativewindows;

import dev.technici4n.moderndynamics.gui.menu.FluidAttachedIoMenu;
import dev.technici4n.moderndynamics.gui.menu.ItemAttachedIoMenu;
import dev.technici4n.moderndynamics.packets.SetFluidVariant;
import dev.technici4n.moderndynamics.packets.SetItemVariant;
import net.minecraft.resources.ResourceLocation;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class FlowSamples {
    private FlowSamples() {}

    static ResourceLocation channel(String path) {
        return ResourceLocation.fromNamespaceAndPath(FlowMenus.MOD, path);
    }

    static void send(DesktopServerSessionContext<AbstractContainerMenu, Object[]> context, int index) {
        if (context.menu() instanceof ItemAttachedIoMenu menu) {
            context.sendToClient(SetItemVariant.TYPE.id(),
                    new SetItemVariant(menu.containerId, index, menu.attachment.getFilter(index)),
                    SetItemVariant.STREAM_CODEC);
        } else {
            var menu = (FluidAttachedIoMenu) context.menu();
            context.sendToClient(SetFluidVariant.TYPE.id(),
                    new SetFluidVariant(menu.containerId, index, menu.attachment.getFilter(index)),
                    SetFluidVariant.STREAM_CODEC);
        }
    }

    static void register(MenuType<AbstractContainerMenu> type, boolean item) {
        if (item) FlowPackets.route(type, SetItemVariant.TYPE.id().getPath(), SetItemVariant.STREAM_CODEC,
                SetItemVariant::syncId, (menu, packet) -> {
            int index = packet.configIdx();
            if (menu instanceof ItemAttachedIoMenu items && index >= 0 && index < items.attachment.getFilterSize())
                items.setFilter(index, packet.variant(), false);
        });
        else FlowPackets.route(type, SetFluidVariant.TYPE.id().getPath(), SetFluidVariant.STREAM_CODEC,
                SetFluidVariant::syncId, (menu, packet) -> {
            int index = packet.configIdx();
            if (menu instanceof FluidAttachedIoMenu fluids && index >= 0 && index < fluids.attachment.getFilterSize())
                fluids.setFilter(index, packet.variant(), false);
        });
    }
}
