package com.salts_inventory_update.compat.enderio;

import com.enderio.enderio.content.filters.redstone.RedstoneCountFilterMenu;
import com.enderio.enderio.content.filters.redstone.RedstoneDoubleChannelFilterMenu;
import com.enderio.enderio.content.filters.redstone.RedstoneTimerFilterMenu;
import com.enderio.enderio.foundation.network.packets.ServerboundCountFilterPacket;
import com.enderio.enderio.foundation.network.packets.ServerboundDoubleChannelPacket;
import com.enderio.enderio.foundation.network.packets.ServerboundTimerFilterPacket;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Native packets carry no menu ID. Edit the server menu's locked filter,
 * leaving the live count and activity state under server control. */
final class RedstoneBinding {
    private RedstoneBinding() {}

    static void bind(MenuType<AbstractContainerMenu> type, String path) {
        switch (path) {
            case "redstone_timer_filter" -> DesktopServerApi.registerNativePayload(type, ServerboundTimerFilterPacket.TYPE.id(), context -> {
                if (!(context.menu() instanceof RedstoneTimerFilterMenu menu) || !context.visible()
                        || context.player().isSpectator() || !menu.stillValid(context.player())) return;
                var packet = DesktopPayloadCodecs.decode(context.player().registryAccess(),
                        ServerboundTimerFilterPacket.STREAM_CODEC, context.data());
                if (packet.maxTicks() < 0) {
                    context.reject("Negative timer interval");
                    return;
                }
                menu.getFilter().setMaxTicks(packet.maxTicks());
                context.broadcastChanges();
            });
            case "redstone_count_filter" -> DesktopServerApi.registerNativePayload(type, ServerboundCountFilterPacket.TYPE.id(), context -> {
                if (!(context.menu() instanceof RedstoneCountFilterMenu menu) || !context.visible()
                        || context.player().isSpectator() || !menu.stillValid(context.player())) return;
                var packet = DesktopPayloadCodecs.decode(context.player().registryAccess(),
                        ServerboundCountFilterPacket.STREAM_CODEC, context.data());
                if (packet.maxCount() < 0) {
                    context.reject("Negative counter limit");
                    return;
                }
                menu.getFilter().setMaxCount(packet.maxCount());
                menu.getFilter().setChannel(packet.channel1());
                context.broadcastChanges();
            });
            case "redstone_and_filter" -> DesktopServerApi.registerNativePayload(type, ServerboundDoubleChannelPacket.TYPE.id(), context -> {
                if (!(context.menu() instanceof RedstoneDoubleChannelFilterMenu menu) || !context.visible()
                        || context.player().isSpectator() || !menu.stillValid(context.player())) return;
                var packet = DesktopPayloadCodecs.decode(context.player().registryAccess(),
                        ServerboundDoubleChannelPacket.STREAM_CODEC, context.data());
                menu.getChannels().setChannels(packet.channel1(), packet.channel2());
                context.broadcastChanges();
            });
            default -> throw new IllegalArgumentException("Unrecognized redstone filter " + path);
        }
    }
}
