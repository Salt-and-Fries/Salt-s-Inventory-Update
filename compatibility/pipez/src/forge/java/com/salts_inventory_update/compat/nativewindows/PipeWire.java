package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.compat.nativewindows.PipeSessions.Control;
import de.maxhenkel.pipez.corelib.net.Message;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import com.salts_inventory_update.compat.ResourceIds;
import com.salts_inventory_update.compat.LegacyContexts;
import net.minecraftforge.network.NetworkDirection;

final class PipeWire {
    private static final Control[] TYPES = Control.values();

    static void register(MenuType<AbstractContainerMenu> type, boolean editor) {
        DesktopServerApi.registerNativePayload(type, ResourceIds.of(PipeSessions.MOD, "default"),
                c -> PipeSessions.receive(c, null));
    }

    static Control control(Control channel, FriendlyByteBuf data) {
        int id = data.readVarInt();
        return id < 0 || id >= TYPES.length ? null : TYPES[id];
    }

    static Message<?> decode(Message<?> packet, FriendlyByteBuf bytes, ServerPlayer player) {
        return packet.fromBytes(bytes);
    }

    static void execute(Message<?> packet, ServerPlayer player) {
        packet.executeServerSide(LegacyContexts.play(player.connection.connection, NetworkDirection.PLAY_TO_SERVER));
    }
}
