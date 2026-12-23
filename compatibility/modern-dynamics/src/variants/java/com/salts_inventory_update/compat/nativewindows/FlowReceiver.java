package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import dev.technici4n.moderndynamics.packets.SetFluidVariant;
import dev.technici4n.moderndynamics.packets.SetItemVariant;
import dev.technici4n.moderndynamics.gui.menu.FluidAttachedIoMenu;
import dev.technici4n.moderndynamics.gui.menu.ItemAttachedIoMenu;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

interface FlowReceiver extends DesktopNativeTemplate<AbstractContainerMenu, Void> {
    @Override default void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                         ResourceLocation channel, byte[] data) {
        var level = context.minecraft().level;
        if (level == null) return;
        if (context.model() instanceof ItemAttachedIoMenu menu && channel.equals(SetItemVariant.TYPE.id())) {
            var change = DesktopPayloadCodecs.decode(level.registryAccess(), SetItemVariant.STREAM_CODEC, data);
            if (change.syncId() == menu.containerId && change.configIdx() >= 0 && change.configIdx() < 15)
                menu.setFilter(change.configIdx(), change.variant(), false);
        } else if (context.model() instanceof FluidAttachedIoMenu menu && channel.equals(SetFluidVariant.TYPE.id())) {
            var change = DesktopPayloadCodecs.decode(level.registryAccess(), SetFluidVariant.STREAM_CODEC, data);
            if (change.syncId() == menu.containerId && change.configIdx() >= 0 && change.configIdx() < 15)
                menu.setFilter(change.configIdx(), change.variant(), false);
        }
    }
}
