package com.salts_inventory_update.compat.logistics;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import me.almana.logisticsnetworks.network.SyncNetworkListPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class LogisticsEditor extends LogisticsWindows.Editor {
    LogisticsEditor(String name) { super(name); }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        ResourceLocation channel, byte[] data) {
        if (channel.equals(SyncNetworkListPayload.TYPE.id())) receive(context, data);
    }
}
