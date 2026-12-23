package com.salts_inventory_update.compat.nativewindows;

import com.direwolf20.laserio.common.network.packets.*;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.LegacyContexts;
import com.salts_inventory_update.compat.ResourceIds;
import com.salts_inventory_update.compat.SaltsInventoryCompatibilityForge;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.network.NetworkDirection;

final class LaserMessages {
    private LaserMessages() {}

    static WrappedInventorySlots inventory() { return SaltsInventoryCompatibilityForge.ITEM_SLOTS; }

    static void bind(String name, MenuType<AbstractContainerMenu> type) {
        if (name.equals("card_holder")) return;
        DesktopServerApi.registerNativePayload(type, ResourceIds.of(LaserMenus.MOD, "main_network_channel"),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var bytes = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            try {
                int action = bytes.readVarInt();
                bytes.markReaderIndex();
                if (!matches(name, context, action, bytes)) return;
                bytes.resetReaderIndex();
                var network = LegacyContexts.play(context.player().connection.connection, NetworkDirection.PLAY_TO_SERVER);
                var handle = switch (action) {
                    case 0 -> {
                        var message = PacketUpdateCard.decode(bytes);
                        yield (Runnable) () -> PacketUpdateCard.Handler.handle(message, () -> network);
                    }
                    case 1 -> {
                        var message = PacketUpdateRedstoneCard.decode(bytes);
                        yield (Runnable) () -> PacketUpdateRedstoneCard.Handler.handle(message, () -> network);
                    }
                    case 2 -> {
                        var message = PacketUpdateFilter.decode(bytes);
                        yield (Runnable) () -> PacketUpdateFilter.Handler.handle(message, () -> network);
                    }
                    case 3 -> {
                        var message = PacketOpenCard.decode(bytes);
                        yield (Runnable) () -> PacketOpenCard.Handler.handle(message, () -> network);
                    }
                    case 4 -> {
                        var message = PacketOpenFilter.decode(bytes);
                        yield (Runnable) () -> PacketOpenFilter.Handler.handle(message, () -> network);
                    }
                    case 5 -> {
                        var message = PacketGhostSlot.decode(bytes);
                        yield (Runnable) () -> PacketGhostSlot.Handler.handle(message, () -> network);
                    }
                    case 6 -> {
                        var message = PacketOpenNode.decode(bytes);
                        yield (Runnable) () -> PacketOpenNode.Handler.handle(message, () -> network);
                    }
                    case 7 -> {
                        var message = PacketUpdateFilterTag.decode(bytes);
                        yield (Runnable) () -> PacketUpdateFilterTag.Handler.handle(message, () -> network);
                    }
                    case 8 -> {
                        var message = PacketChangeColor.decode(bytes);
                        yield (Runnable) () -> PacketChangeColor.Handler.handle(message, () -> network);
                    }
                    case 9 -> {
                        var message = PacketCopyPasteCard.decode(bytes);
                        yield (Runnable) () -> PacketCopyPasteCard.Handler.handle(message, () -> network);
                    }
                    default -> throw new IllegalArgumentException("Unexpected LaserIO action");
                };
                if (!bytes.isReadable()) LaserActions.apply(context, action == 9, handle);
            } finally {
                bytes.release();
            }
        });
    }

    // 1.6.8 has one SimpleChannel. Admit only the editor family and validate
    // the slot or face at the start of the packet before calling its decoder.
    private static boolean matches(String name, DesktopServerPayloadContext<AbstractContainerMenu> context,
                                   int action, FriendlyByteBuf bytes) {
        var menu = context.menu();
        return switch (action) {
            case 0 -> LaserActions.filters(name) || name.equals("card_energy");
            case 1 -> name.equals("card_redstone");
            case 2 -> LaserActions.filters(name) || name.equals("filter_basic") || name.equals("filter_count");
            case 3 -> LaserActions.card(menu, bytes.readInt(), bytes.readBlockPos());
            case 4 -> LaserActions.filter(menu, bytes.readInt());
            case 5 -> LaserActions.ghost(menu, bytes.readInt());
            case 6 -> LaserActions.node(context, bytes.readBlockPos(), bytes.readByte());
            case 7 -> name.equals("filter_nbt") || name.equals("filter_tag");
            case 8 -> {
                var position = bytes.readBlockPos();
                bytes.readInt(); // packed ARGB
                yield LaserActions.color(menu, position, bytes.readInt());
            }
            case 9 -> LaserActions.cloner(context, bytes.readInt());
            default -> false;
        };
    }
}
