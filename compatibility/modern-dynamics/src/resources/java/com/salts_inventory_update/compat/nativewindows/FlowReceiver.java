package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import dev.technici4n.moderndynamics.packets.SetFluidResource;
import dev.technici4n.moderndynamics.packets.SetItemResource;
import dev.technici4n.moderndynamics.gui.menu.FluidAttachedIoMenu;
import dev.technici4n.moderndynamics.gui.menu.ItemAttachedIoMenu;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;

interface FlowReceiver extends DesktopNativeTemplate<AbstractContainerMenu, Void> {
    @Override default void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                         Identifier channel, byte[] data) {
        var level = context.minecraft().level;
        if (level == null) return;
        if (context.model() instanceof ItemAttachedIoMenu menu && channel.equals(SetItemResource.TYPE.id())) {
            var change = DesktopPayloadCodecs.decode(level.registryAccess(), SetItemResource.STREAM_CODEC, data);
            if (change.syncId() == menu.containerId && change.configIdx() >= 0 && change.configIdx() < 15)
                menu.setFilter(change.configIdx(), change.resource(), false);
        } else if (context.model() instanceof FluidAttachedIoMenu menu && channel.equals(SetFluidResource.TYPE.id())) {
            var change = DesktopPayloadCodecs.decode(level.registryAccess(), SetFluidResource.STREAM_CODEC, data);
            if (change.syncId() == menu.containerId && change.configIdx() >= 0 && change.configIdx() < 15)
                menu.setFilter(change.configIdx(), change.resource(), false);
        }
    }
}
