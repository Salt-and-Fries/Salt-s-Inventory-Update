package com.salts_inventory_update.compat.nativewindows;

import com.direwolf20.buildinggadgets2.common.network.packets.PacketRequestCopyData;
import com.direwolf20.buildinggadgets2.common.network.packets.PacketSendPasteBatches;
import com.direwolf20.buildinggadgets2.common.network.packets.PacketUpdateTemplateManager;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.LegacyContexts;
import com.salts_inventory_update.compat.ResourceIds;
import io.netty.buffer.Unpooled;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.network.NetworkDirection;

final class BuildingControls {
    private BuildingControls() {}

    static void bind(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerNativePayload(type, ResourceIds.of(GadgetMenus.BUILDING, "main_network_channel"),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            if (!BuildingManager.active(context)) return;
            var player = context.player();
            var connection = LegacyContexts.play(player.connection.connection, NetworkDirection.PLAY_TO_SERVER);
            var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            try {
                // Building Gadgets 2 1.0.8 uses one SimpleChannel for the editor and world actions.
                switch (buffer.readVarInt()) {
                    case 7 -> {
                        // An uncached preview uses the same SimpleChannel as world actions.
                        // Verify both keys against this manager before reading world data.
                        if (buffer.readableBytes() != 32) return;
                        var id = buffer.readUUID();
                        var revision = buffer.readUUID();
                        if (!matches(context.menu(), 0, id, revision) && !matches(context.menu(), 1, id, revision)) return;
                        PacketRequestCopyData.handle(new PacketRequestCopyData(id, revision), () -> connection);
                        return;
                    }
                    case 11 -> {
                        var pos = buffer.readBlockPos();
                        int mode = buffer.readInt();
                        var name = buffer.readUtf(50);
                        if (buffer.isReadable() || !BuildingManager.accepts(context.menu(), pos, mode, name)) return;
                        var packet = new PacketUpdateTemplateManager(pos, mode, name);
                        DesktopSessions.withSessionTransition(player, context.sessionId(),
                                () -> PacketUpdateTemplateManager.handle(packet, () -> connection));
                    }
                    case 13 -> {
                        if (!context.menu().getSlot(1).hasItem()) return;
                        var id = buffer.readUUID();
                        int count = buffer.readInt();
                        int index = buffer.readInt();
                        if (index < 0 || index >= count || !buffer.isReadable() || buffer.readableBytes() > 30000) return;
                        // The upstream world-data assembler retains this chunk until the last arrives.
                        var chunk = new FriendlyByteBuf(buffer.readBytes(buffer.readableBytes()));
                        var packet = new PacketSendPasteBatches(id, count, index, chunk);
                        DesktopSessions.withSessionTransition(player, context.sessionId(),
                                () -> PacketSendPasteBatches.handle(packet, () -> connection));
                    }
                    default -> { context.reject("Unknown template manager control"); return; }
                }
            } finally {
                buffer.release();
            }
            context.broadcastChanges();
        });
    }

    private static boolean matches(AbstractContainerMenu menu, int slot, UUID id, UUID revision) {
        var stack = menu.getSlot(slot).getItem();
        // GadgetNBT's getters create missing UUIDs. A read request must not mutate the stack.
        var tag = stack.getTag();
        return !stack.isEmpty() && tag != null && tag.hasUUID("uuid") && tag.hasUUID("copyuuid")
                && id.equals(tag.getUUID("uuid")) && revision.equals(tag.getUUID("copyuuid"));
    }
}
