package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import io.netty.buffer.Unpooled;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.common.network.to_client.container.PacketUpdateContainer;
import mekanism.common.network.to_client.qio.PacketUpdateItemViewer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class MachinePayloads {
    static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "mekanism/tiles");
    private QioStream qioStream;

    static void registerFactories(Iterable<MenuType<?>> types) {
        for (var type : types) registerFactory(type);
    }

    private static void registerFactory(MenuType<?> type) {
        if (!MekanismMachines.requiresOpeningData(type)) return;
        DesktopMenuFactories.register(type, (minecraft, player, id, data) -> {
            var buf = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(data), player.registryAccess());
            try {
                return type.create(id, player.getInventory(), buf);
            } finally {
                buf.release();
            }
        });
    }

    void receive(DesktopWindowContext<AbstractContainerMenu, Void> context, ResourceLocation channel, byte[] data) {
        var player = context.minecraft().player;
        if (player == null) return;
        if (context.model() instanceof QIOItemViewerContainer dashboard && channel.equals(PacketUpdateItemViewer.TYPE.id())) {
            if (qioStream == null) qioStream = new QioStream();
            qioStream.receive(dashboard, player.registryAccess(), data);
            return;
        }
        if (!channel.equals(PacketUpdateContainer.TYPE.id()) || !(context.model() instanceof MekanismContainer menu)) return;
        var packet = DesktopPayloadCodecs.decode(player.registryAccess(), PacketUpdateContainer.STREAM_CODEC, data);
        if (packet.windowId() == menu.containerId)
            for (var field : packet.data()) field.handleWindowProperty(menu);
    }
}
