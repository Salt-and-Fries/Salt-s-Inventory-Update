package com.salts_inventory_update.compat.nativewindows;

import dev.technici4n.moderndynamics.gui.menu.FluidAttachedIoMenu;
import dev.technici4n.moderndynamics.gui.menu.ItemAttachedIoMenu;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.compat.ResourceIds;
import net.minecraft.network.FriendlyByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class FlowSamples {
    private FlowSamples() {}

    private record Sample<T>(int index, T variant) {}

    static void send(DesktopServerSessionContext<AbstractContainerMenu, Object[]> context, int index) {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buffer.writeByte(index);
            if (context.menu() instanceof ItemAttachedIoMenu menu) menu.attachment.getFilter(index).toPacket(buffer);
            else ((FluidAttachedIoMenu) context.menu()).attachment.getFilter(index).toPacket(buffer);
            byte[] data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            context.sendToClient(ResourceIds.of(FlowMenus.MOD, "filter_sample"), data);
        } finally {
            buffer.release();
        }
    }

    static void register(MenuType<AbstractContainerMenu> type, boolean item) {
        if (item) FlowPackets.route(type, "set_item_variant",
                buf -> new Sample<>(buf.readInt(), ItemVariant.fromPacket(buf)), (menu, packet) -> {
            int index = packet.index();
            if (menu instanceof ItemAttachedIoMenu items && index >= 0 && index < items.attachment.getFilterSize())
                items.setFilter(index, packet.variant(), false);
        });
        else FlowPackets.route(type, "set_fluid_variant",
                buf -> new Sample<>(buf.readInt(), FluidVariant.fromPacket(buf)), (menu, packet) -> {
            int index = packet.index();
            if (menu instanceof FluidAttachedIoMenu fluids && index >= 0 && index < fluids.attachment.getFilterSize())
                fluids.setFilter(index, packet.variant(), false);
        });
    }
}
