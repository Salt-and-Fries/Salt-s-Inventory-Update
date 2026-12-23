package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import io.netty.buffer.Unpooled;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

final class ArsLecternWire {
    static final ResourceLocation SNAPSHOT = new ResourceLocation("salts_inventory_compat", "ars/terminal");
    // Ars Nouveau 4.12.7 Networking.registerMessages, immediately after ServerToClientStoragePacket.
    private static final int CLIENT_STORAGE = 35;

    private ArsLecternWire() {}

    static void register(MenuType<AbstractContainerMenu> type) {
        DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = context -> {
            if (!ArsLectern.authorized(context)) return;
            var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            try {
                if (buffer.readVarInt() != CLIENT_STORAGE) return;
                var tag = buffer.readNbt();
                if (tag != null && !buffer.isReadable() && tag.size() == 1) receive(context, tag);
            } finally {
                buffer.release();
            }
        };
        DesktopServerApi.registerNativePayload(type, new ResourceLocation("ars_nouveau", "network"), handler);
    }

    private static void receive(DesktopServerPayloadContext<AbstractContainerMenu> context, CompoundTag tag) {
        var menu = context.menu();
        Runnable apply = () -> ForeignMenuAccess.invoke(menu, "receive", new Class<?>[]{CompoundTag.class}, tag);
        if (tag.get("interaction") instanceof CompoundTag interaction) {
            int action = interaction.getInt("action");
            if (!interaction.contains("action", 3) || action < 0 || action > 5) return;
            if (interaction.contains("id")) {
                var sync = ArsLectern.member(menu, "sync");
                Object stack = ((Map<?, ?>) ArsLectern.member(sync, "idMap2")).get(interaction.getInt("id"));
                if (stack == null || !(((Map<?, ?>) ArsLectern.member(sync, "items")).get(stack)
                        instanceof Long count) || count <= 0) return;
                interaction.putLong("qty", count);
            }
            ArsLectern.interact(context, action == 2, apply);
            return;
        }
        if (tag.get("termData") instanceof CompoundTag preferences) {
            var settings = preferences.getCompound("sortSettings");
            if (!ArsLectern.validSettings(menu, settings.getInt("controlMode"), settings.getInt("sortType"),
                    settings.getInt("searchType"), preferences.contains("selectedTab")
                            ? preferences.getString("selectedTab") : null)) return;
        } else if (tag.get("i") instanceof ListTag grid) {
            if (!validRecipe(context, grid)) return;
        } else if (!tag.contains("search", 8) || tag.getString("search").length() > 100) return;
        apply.run();
        context.broadcastChanges();
    }

    private static boolean validRecipe(DesktopServerPayloadContext<AbstractContainerMenu> context, ListTag grid) {
        if (grid.size() > 9 || grid.isEmpty() || !context.carriedStack().isEmpty()) return false;
        int used = 0;
        for (var entry : grid) {
            if (!(entry instanceof CompoundTag cell)) return false;
            int slot = cell.getByte("s");
            int count = cell.getByte("l");
            if (slot < 0 || slot > 8 || (used & 1 << slot) != 0 || count < 0 || count > 9) return false;
            used |= 1 << slot;
            for (int i = 0; i < count; i++) {
                var stack = ItemStack.of(cell.getCompound("i" + i));
                if (stack.isEmpty() || DesktopItemSources.anyLockedSourceMatches(
                        context.player(), source -> source.is(stack.getItem()))) return false;
            }
        }
        return true;
    }

    static byte[] encode(ServerPlayer player, Object packet, int kind) {
        var buffer = new FriendlyByteBuf(Unpooled.buffer(256, 16 * 1024 * 1024));
        try {
            buffer.writeNbt((CompoundTag) ArsLectern.member(packet, "tag"));
            byte[] data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            return data;
        } finally {
            buffer.release();
        }
    }

    static void update(AbstractContainerMenu menu, Object screen, net.minecraft.world.entity.player.Player player, byte[] data) {
        var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        try {
            var tag = buffer.readNbt();
            if (tag == null || buffer.isReadable()) throw new IllegalArgumentException("Invalid terminal update");
            // Match ServerToClientStoragePacket. The screen forwards to its
            // menu and invalidates the displayed list, even for an empty query.
            ForeignMenuAccess.invoke(screen, "receive", new Class<?>[]{CompoundTag.class}, tag);
        } finally {
            buffer.release();
        }
    }
}
