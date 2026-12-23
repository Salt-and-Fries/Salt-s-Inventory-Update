package com.salts_inventory_update.compat.nativewindows;

import com.direwolf20.buildinggadgets2.common.network.data.SendPastePayload;
import com.direwolf20.buildinggadgets2.common.network.data.UpdateTemplateManagerPayload;
import com.direwolf20.buildinggadgets2.common.network.handler.PacketSendPaste;
import com.direwolf20.buildinggadgets2.common.network.handler.PacketUpdateTemplateManager;
import com.direwolf20.buildinggadgets2.util.GadgetNBT;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

final class BuildingControls {
    private BuildingControls() {}

    static void bind(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerNativePayload(type, UpdateTemplateManagerPayload.TYPE.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            if (!BuildingManager.active(context)) return;
            var player = context.player();
            var message = DesktopPayloadCodecs.decode(player.registryAccess(),
                    UpdateTemplateManagerPayload.STREAM_CODEC, context.data());
            if (!BuildingManager.accepts(context.menu(), message.blockPos(), message.mode(), message.templateName())) return;
            if (message.mode() == 0 && !context.menu().getSlot(1).hasItem()) {
                // No paper means rename the current gadget. 26.x ResourceHandlerSlot
                // returns a copy, so the publisher's in-place mutation disappears.
                var slot = context.menu().getSlot(0);
                var stack = slot.getItem().copy();
                GadgetNBT.setTemplateName(stack, message.templateName());
                slot.set(stack);
                context.broadcastChanges();
                return;
            }
            var packetContext = new ServerPayloadContext(player.connection, message.type().id());
            DesktopSessions.withSessionTransition(player, context.sessionId(),
                    () -> PacketUpdateTemplateManager.get().handle(message, packetContext));
            context.broadcastChanges();
        });
        DesktopServerApi.registerNativePayload(type, SendPastePayload.TYPE.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            if (!BuildingManager.active(context) || !context.menu().getSlot(1).hasItem()) return;
            var player = context.player();
            var message = DesktopPayloadCodecs.decode(player.registryAccess(),
                    SendPastePayload.STREAM_CODEC, context.data());
            var packetContext = new ServerPayloadContext(player.connection, message.type().id());
            DesktopSessions.withSessionTransition(player, context.sessionId(),
                    () -> PacketSendPaste.get().handle(message, packetContext));
            context.broadcastChanges();
        });
    }
}
