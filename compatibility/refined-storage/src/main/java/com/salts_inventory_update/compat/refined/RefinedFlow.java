package com.salts_inventory_update.compat.refined;

import com.ultramega.refinedflowanalytics.network.MenuState;
import com.ultramega.refinedflowanalytics.network.MenuStateUpdateMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class RefinedFlow {
    private RefinedFlow() {}

    static void bind(MenuType<AbstractContainerMenu> type) {
        RefinedWindows.bind(type, MenuStateUpdateMessage.TYPE, MenuStateUpdateMessage.STREAM_CODEC, (packet, ctx) -> {
            if (packet.state() instanceof MenuState.SnapshotRequest || packet.state() instanceof MenuState.DetailedRequest)
                packet.handleServer((ServerPlayer) ctx.getPlayer());
        });
    }

    static void updates() {
        RefinedUpdates.register(MenuStateUpdateMessage.TYPE, MenuStateUpdateMessage.class,
                MenuStateUpdateMessage.STREAM_CODEC, (packet, ctx) -> {
                    var menu = ctx.getPlayer().containerMenu;
                    if (packet.containerId() == menu.containerId && menu instanceof RefinedFlowSession session
                            && (packet.state() instanceof MenuState.Snapshot || packet.state() instanceof MenuState.DetailedSnapshot))
                        session.siu$receiveFlow(packet);
                });
    }
}
