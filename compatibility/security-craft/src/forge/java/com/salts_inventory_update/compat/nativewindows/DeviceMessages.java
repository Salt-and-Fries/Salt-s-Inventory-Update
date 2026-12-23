package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.LegacyContexts;
import com.salts_inventory_update.compat.ResourceIds;
import io.netty.buffer.Unpooled;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.network.server.SetGhostSlot;
import net.geforcemods.securitycraft.network.server.SetKeycardUses;
import net.geforcemods.securitycraft.network.server.SyncKeycardSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.network.NetworkDirection;

final class DeviceMessages {
    private DeviceMessages() {}

    // Resolve the publisher's discriminator only once its channel is live.
    private static final class Id {
        static final int FILTER = id(new SetGhostSlot(0, net.minecraft.world.item.ItemStack.EMPTY));
        static final int USES = id(new SetKeycardUses(BlockPos.ZERO, 1));
        static final int SETTINGS = id(new SyncKeycardSettings(BlockPos.ZERO, new boolean[5], 0, false, ""));

        private static int id(Object example) {
            var buffer = new FriendlyByteBuf(Unpooled.buffer());
            try {
                SecurityCraft.CHANNEL.encodeMessage(example, buffer);
                return buffer.readUnsignedByte();
            } finally {
                buffer.release();
            }
        }
    }

    static void scanner(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerNativePayload(type, ResourceIds.of("securitycraft", "securitycraft"),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var bytes = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            try {
                if (bytes.readUnsignedByte() != Id.FILTER) {
                    context.reject("Unknown scanner action");
                    return;
                }
                int index = bytes.readVarInt();
                var stack = bytes.readItem();
                if (bytes.isReadable() || stack.isEmpty()) {
                    context.reject("Expected a single scanner sample");
                    return;
                }
                var sender = LegacyContexts.play(context.player().connection.connection, NetworkDirection.PLAY_TO_SERVER);
                var sample = new SetGhostSlot(index, stack.copyWithCount(1));
                SecurityCraftMenus.scanner(context, index, () -> sample.handle(() -> sender));
            } finally {
                bytes.release();
            }
        });
    }

    static void reader(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerNativePayload(type, ResourceIds.of("securitycraft", "securitycraft"),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var bytes = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            try {
                int id = bytes.readUnsignedByte();
                // Both upstream encoders put the destination first. Rewind
                // before letting the matching publisher decoder read it.
                bytes.markReaderIndex();
                var pos = bytes.readBlockPos();
                bytes.resetReaderIndex();
                var sender = LegacyContexts.play(context.player().connection.connection, NetworkDirection.PLAY_TO_SERVER);
                Runnable action;
                if (id == Id.USES) {
                    var packet = new SetKeycardUses(bytes);
                    action = () -> packet.handle(() -> sender);
                } else if (id == Id.SETTINGS) {
                    var packet = new SyncKeycardSettings(bytes);
                    action = () -> packet.handle(() -> sender);
                } else {
                    context.reject("Unknown reader action");
                    return;
                }
                if (bytes.isReadable()) {
                    context.reject("Trailing bytes in reader action");
                    return;
                }
                SecurityCraftMenus.reader(context, pos, action);
            } finally {
                bytes.release();
            }
        });
    }
}
