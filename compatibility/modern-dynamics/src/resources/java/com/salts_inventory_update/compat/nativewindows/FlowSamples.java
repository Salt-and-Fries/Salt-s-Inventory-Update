package com.salts_inventory_update.compat.nativewindows;

import dev.technici4n.moderndynamics.gui.menu.FluidAttachedIoMenu;
import dev.technici4n.moderndynamics.gui.menu.ItemAttachedIoMenu;
import dev.technici4n.moderndynamics.packets.SetFluidResource;
import dev.technici4n.moderndynamics.packets.SetItemResource;
import net.minecraft.resources.Identifier;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class FlowSamples {
    private FlowSamples() {}

    static Identifier channel(String path) {
        return Identifier.fromNamespaceAndPath(FlowMenus.MOD, path);
    }

    static void send(DesktopServerSessionContext<AbstractContainerMenu, Object[]> context, int index) {
        if (context.menu() instanceof ItemAttachedIoMenu menu) {
            context.sendToClient(SetItemResource.TYPE.id(),
                    new SetItemResource(menu.containerId, index, menu.attachment.getFilter(index)),
                    SetItemResource.STREAM_CODEC);
        } else {
            var menu = (FluidAttachedIoMenu) context.menu();
            context.sendToClient(SetFluidResource.TYPE.id(),
                    new SetFluidResource(menu.containerId, index, menu.attachment.getFilter(index)),
                    SetFluidResource.STREAM_CODEC);
        }
    }

    static void register(MenuType<AbstractContainerMenu> type, boolean item) {
        if (item) FlowPackets.route(type, SetItemResource.TYPE.id().getPath(), SetItemResource.STREAM_CODEC,
                SetItemResource::syncId, (menu, packet) -> {
            int index = packet.configIdx();
            if (menu instanceof ItemAttachedIoMenu items && index >= 0 && index < items.attachment.getFilterSize())
                items.setFilter(index, packet.resource(), false);
        });
        else FlowPackets.route(type, SetFluidResource.TYPE.id().getPath(), SetFluidResource.STREAM_CODEC,
                SetFluidResource::syncId, (menu, packet) -> {
            int index = packet.configIdx();
            if (menu instanceof FluidAttachedIoMenu fluids && index >= 0 && index < fluids.attachment.getFilterSize())
                fluids.setFilter(index, packet.resource(), false);
        });
    }
}
