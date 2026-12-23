package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.util.function.Supplier;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;

/** Legacy card requests have no menu ID. Accept them solely through the
 * authenticated desktop route and the actual stack that opened this editor. */
final class ForceCard {
    private ForceCard() {}

    static void apply(DesktopServerPayloadContext<AbstractContainerMenu> context,
                      FriendlyByteBuf data, boolean save, Supplier<ItemStack> reader) {
        var player = context.player();
        var menu = context.menu();
        if (!context.visible() || player.isSpectator() || !menu.stillValid(player)
                || DesktopSessions.activeNetworkMenu(player).orElse(null) != menu
                || !(menu instanceof DesktopNativeItemSource source)) return;
        var card = source.desktopSourceItem(player);
        if (card.isEmpty() || (player.getMainHandItem() != card && player.getOffhandItem() != card)
                || !ForceCraftMenus.CARD.id.equals(BuiltInRegistries.ITEM.getKey(card.getItem()).toString())) return;
        var matrix = (CraftingContainer) ForeignMenuAccess.invoke(menu, "getCraftMatrix");
        if (matrix.getContainerSize() != 9) return;
        if (save) {
            if (data.isReadable()) throw new IllegalArgumentException("Trailing ForceCraft save bytes");
            // Re-run the publisher's server recipe and limited-crafting checks.
            // Never persist an output supplied by the client or a stale preview.
            menu.slotsChanged(matrix);
            var result = menu.getSlot(0).getItem();
            if (result.isEmpty()) return;
            var samples = NonNullList.withSize(9, ItemStack.EMPTY);
            for (int i = 0; i < samples.size(); i++) samples.set(i, matrix.getItem(i).copy());
            ForceCardMessages.save(card, samples, result.copy());
            player.getInventory().setChanged();
        } else {
            var samples = read(data, reader);
            for (int i = 0; i < samples.size(); i++) matrix.setItem(i, samples.get(i));
        }
        context.broadcastChanges();
    }

    static NonNullList<ItemStack> read(FriendlyByteBuf data, Supplier<ItemStack> reader) {
        if (data.readInt() != 10) throw new IllegalArgumentException("Expected result and nine samples");
        reader.get(); // Discard the browser's preview.
        var samples = NonNullList.withSize(9, ItemStack.EMPTY);
        for (int i = 0; i < samples.size(); i++) {
            var sample = reader.get();
            if (!sample.isEmpty()) samples.set(i, sample.copyWithCount(1));
        }
        if (data.isReadable()) throw new IllegalArgumentException("Trailing ForceCraft recipe bytes");
        return samples;
    }
}
