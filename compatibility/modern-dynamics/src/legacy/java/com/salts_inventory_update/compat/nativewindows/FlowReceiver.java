package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.ResourceIds;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.minecraft.network.FriendlyByteBuf;
import dev.technici4n.moderndynamics.gui.menu.FluidAttachedIoMenu;
import dev.technici4n.moderndynamics.gui.menu.ItemAttachedIoMenu;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

interface FlowReceiver extends DesktopNativeTemplate<AbstractContainerMenu, Void> {
    @Override default void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                         ResourceLocation channel, byte[] data) {
        if (!channel.equals(ResourceIds.of(FlowMenus.MOD, "filter_sample"))) return;
        var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        try {
            int index = buffer.readUnsignedByte();
            if (index >= 15) return;
            if (context.model() instanceof ItemAttachedIoMenu items)
                items.setFilter(index, ItemVariant.fromPacket(buffer), false);
            else if (context.model() instanceof FluidAttachedIoMenu fluids)
                fluids.setFilter(index, FluidVariant.fromPacket(buffer), false);
        } finally {
            buffer.release();
        }
    }
}
