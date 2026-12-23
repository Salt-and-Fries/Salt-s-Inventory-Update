package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

final class ArsLecternWire {
    static final ResourceLocation SNAPSHOT = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "ars/terminal");

    private ArsLecternWire() {}

    private enum Packet {
        OPEN("ServerToClientStoragePacket"), ITEMS("UpdateStorageItemsPacket"), SETTINGS("SetTerminalSettingsPacket"),
        SEARCH("ClientSearchPacket"), CLICK("ClientSlotClick"), TRANSFER("ClientTransferHandlerPacket");

        final ResourceLocation id;
        final StreamCodec<RegistryFriendlyByteBuf, Object> codec;

        @SuppressWarnings("unchecked")
        Packet(String name) {
            try {
                var type = Class.forName(ArsLectern.PACKETS + name);
                id = ((CustomPacketPayload.Type<?>) type.getField("TYPE").get(null)).id();
                codec = (StreamCodec<RegistryFriendlyByteBuf, Object>) type
                        .getField(name.equals("ClientSlotClick") ? "STREAM_CODEC" : "CODEC").get(null);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Missing terminal packet " + name, error);
            }
        }

        static Packet reply(int kind) {
            return switch (kind) {
                case 1 -> OPEN;
                case 2 -> ITEMS;
                case 3 -> SETTINGS;
                default -> throw new IllegalArgumentException("Unknown terminal update " + kind);
            };
        }

        Object decode(RegistryFriendlyByteBuf buffer) {
            Object packet = codec.decode(buffer);
            if (buffer.isReadable()) throw new IllegalArgumentException("Trailing data in " + id);
            return packet;
        }
    }

    static void register(MenuType<AbstractContainerMenu> type) {
        for (var action : List.of(Packet.CLICK, Packet.SEARCH, Packet.SETTINGS, Packet.TRANSFER)) {
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = context -> {
                if (!ArsLectern.authorized(context)) return;
                var buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(context.data()), context.player().registryAccess());
                try {
                    receive(context, action, action.decode(buffer));
                } finally {
                    buffer.release();
                }
            };
            DesktopServerApi.registerNativePayload(type, action.id, handler);
        }
    }

    private static void receive(DesktopServerPayloadContext<AbstractContainerMenu> context, Packet kind, Object packet) {
        var menu = context.menu();
        switch (kind) {
            case CLICK -> {
                var action = (Enum<?>) ArsLectern.member(packet, "action");
                var stack = ((Optional<?>) ArsLectern.member(packet, "stack")).orElse(null);
                if (stack != null && !((Map<?, ?>) ArsLectern.member(menu, "itemLongMap")).containsKey(stack)) return;
                ArsLectern.interact(context, action.name().equals("SPACE_CLICK"), () -> {
                    // Upstream uses player.containerMenu only to route the packet.
                    // Invoke the same handler on this authenticated menu instead.
                    try {
                        var stored = Class.forName(ArsLectern.ROOT + "client.container.StoredItemStack");
                        ForeignMenuAccess.invoke(menu, "onInteract",
                                new Class<?>[]{ServerPlayer.class, stored, action.getDeclaringClass(), boolean.class},
                                context.player(), stack, action, ArsLectern.member(packet, "pullOne"));
                    } catch (ClassNotFoundException failure) {
                        throw new IllegalStateException("Missing terminal item type", failure);
                    }
                });
                return;
            }
            case SETTINGS -> {
                var settings = ArsLectern.member(packet, "settings");
                var tab = (String) ArsLectern.member(packet, "selectedTab");
                if (!ArsLectern.validSettings(menu, (int) ForeignMenuAccess.invoke(settings, "controlMode"),
                        (int) ForeignMenuAccess.invoke(settings, "sortType"),
                        (int) ForeignMenuAccess.invoke(settings, "searchType"), tab)) return;
                ForeignMenuAccess.invoke(menu, "receiveSettings", new Class<?>[]{settings.getClass(), String.class}, settings, tab);
            }
            case SEARCH -> {
                var search = (String) ArsLectern.member(packet, "string");
                if (search.length() > 100) return;
                ForeignMenuAccess.invoke(menu, "receiveClientSearch", new Class<?>[]{String.class}, search);
            }
            case TRANSFER -> {
                var grid = (List<?>) ArsLectern.member(packet, "stacks");
                if (grid.isEmpty() || grid.size() > 9 || !context.carriedStack().isEmpty()) return;
                for (var cell : grid) {
                    if (!(cell instanceof List<?> choices)) return;
                    for (var choice : choices) {
                        if (!(choice instanceof ItemStack stack) || DesktopItemSources.anyLockedSourceMatches(
                                context.player(), source -> source.is(stack.getItem()))) return;
                    }
                }
                ForeignMenuAccess.invoke(menu, "onTransferHandler", new Class<?>[]{List.class}, grid);
            }
            default -> throw new IllegalArgumentException("Unexpected action " + kind);
        }
        context.broadcastChanges();
    }

    static byte[] encode(ServerPlayer player, Object packet, int kind) {
        var buffer = DesktopPayloadCodecs.wrap(Unpooled.buffer(256, 16 * 1024 * 1024), player.registryAccess());
        try {
            buffer.writeByte(kind);
            Packet.reply(kind).codec.encode(buffer, packet);
            byte[] data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            return data;
        } finally {
            buffer.release();
        }
    }

    static void update(AbstractContainerMenu menu, Object screen, Player player, byte[] data) {
        var buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(data), player.registryAccess());
        try {
            var kind = Packet.reply(buffer.readUnsignedByte());
            Object packet = kind.decode(buffer);
            switch (kind) {
                case OPEN -> ForeignMenuAccess.invoke(screen, "receiveServerSettings",
                        new Class<?>[]{String.class, List.class}, ArsLectern.member(packet, "searchString"),
                        ArsLectern.member(packet, "tabNames"));
                case ITEMS -> ForeignMenuAccess.invoke(screen, "updateItems", new Class<?>[]{List.class},
                        ArsLectern.member(packet, "stacks"));
                case SETTINGS -> {
                    var settings = ArsLectern.member(packet, "settings");
                    ForeignMenuAccess.invoke(screen, "receiveSettings", new Class<?>[]{settings.getClass()}, settings);
                }
                default -> throw new IllegalArgumentException("Unexpected update " + kind);
            }
        } finally {
            buffer.release();
        }
    }
}
