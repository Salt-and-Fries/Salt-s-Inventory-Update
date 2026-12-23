package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.mekanism.mixin.FrequencyIdentityAccess;
import mekanism.common.lib.frequency.FrequencyType;
import mekanism.common.network.to_server.PacketItemGuiInteract;
import mekanism.common.network.to_server.button.PacketItemButtonPress;
import mekanism.common.network.to_server.button.PacketItemButtonPress.ClickedItemButton;
import mekanism.common.network.to_server.frequency.PacketSetItemFrequency;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

import static com.salts_inventory_update.compat.mekanism.HeldDevices.accessible;
import static com.salts_inventory_update.compat.mekanism.HeldDevices.hand;

final class HeldControls {
    private HeldControls() {}

    static void bind(MenuType<AbstractContainerMenu> type, String path, boolean portable, boolean selector) {
        DesktopServerApi.registerNativePayload(type, PacketItemGuiInteract.TYPE.id(), context -> {
            var player = context.player();
            if (!context.visible() || player.isSpectator() || !accessible(player, context.menu())) return;
            var click = DesktopPayloadCodecs.decode(player.registryAccess(), PacketItemGuiInteract.STREAM_CODEC, context.data());
            if (click.hand() != hand(context.menu()) || (!portable
                    && click.interaction() == PacketItemGuiInteract.ItemGuiInteraction.TARGET_DIRECTION_BUTTON)) {
                context.reject("Wrong held device control");
                return;
            }
            click.interaction().consume(player.getItemInHand(click.hand()), player, click.extra());
            context.broadcastChanges();
        });

        if (selector || path.equals("portable_teleporter")) {
            var frequencyType = selector ? FrequencyType.QIO : FrequencyType.TELEPORTER;
            DesktopServerApi.registerNativePayload(type, PacketSetItemFrequency.TYPE.id(), context -> {
                var player = context.player();
                if (!context.visible() || player.isSpectator() || !accessible(player, context.menu())) return;
                var packet = DesktopPayloadCodecs.decode(player.registryAccess(),
                        PacketSetItemFrequency.STREAM_CODEC, context.data());
                var identity = (FrequencyIdentityAccess) (Object) packet.data();
                if (packet.currentHand() != hand(context.menu()) || identity.siu$frequencyType() != frequencyType) {
                    context.reject("Frequency does not belong to the held device");
                    return;
                }
                packet.handle(new ServerPayloadContext(player.connection, packet.type().id()));
                context.broadcastChanges();
            });
        }

        if (!portable && !selector) return;
        DesktopServerApi.registerNativePayload(type, PacketItemButtonPress.TYPE.id(), context -> {
            var player = context.player();
            if (!context.visible() || !accessible(player, context.menu())) return;
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(),
                    PacketItemButtonPress.STREAM_CODEC, context.data());
            var next = portable ? ClickedItemButton.QIO_FREQUENCY_SELECT : ClickedItemButton.BACK_BUTTON;
            if (packet.hand() != hand(context.menu()) || packet.buttonClicked() != next) {
                context.reject("Wrong portable QIO destination");
                return;
            }
            DesktopSessions.withSessionTransition(player, context.sessionId(),
                    () -> packet.handle(new ServerPayloadContext(player.connection, packet.type().id())));
        });
    }
}
