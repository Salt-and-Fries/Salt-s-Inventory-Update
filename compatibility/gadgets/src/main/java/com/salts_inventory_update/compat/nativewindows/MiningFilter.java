package com.salts_inventory_update.compat.nativewindows;

import com.direwolf20.mininggadgets.common.containers.FilterContainer;
import com.direwolf20.mininggadgets.common.containers.GhostSlot;
import com.direwolf20.mininggadgets.common.items.MiningGadget;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The first 36 entries are player inventory wrappers. Only the final 27 are filter samples. */
record MiningFilter(WrappedInventorySlots inventory) implements DesktopMenuBindings.SlotAccess {
    @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
    @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) { return slot instanceof GhostSlot; }
    @Override public boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot, Inventory player) {
        return inventory.isPlayerInventorySlot(menu, slot, player);
    }

    static void bind(MenuType<AbstractContainerMenu> type, WrappedInventorySlots slots, boolean openingData) {
        DesktopMenuBindings.register(type, new MiningFilter(slots), openingData, null, null, slots);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DesktopItemSources.register(type, (player, menu) -> {
            var original = MiningGadget.getGadget(player);
            var inventory = player.getInventory();
            if (original.isEmpty()) return null;
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                if (inventory.getItem(i) != original) continue;
                var item = original.getItem();
                return new DesktopItemSources.Source(i, GadgetMenus.FILTER + "/" + i, original,
                        current -> player instanceof ServerPlayer ? current == original : current.is(item));
            }
            throw new IllegalStateException("Missing filter gadget");
        });
        // Keep native reconstruction. NeoForge needs the publisher's registry buffer,
        // while the Forge filter accepts a zero-byte writer.
        DesktopServerApi.registerNativePayload(type, BuiltInRegistries.MENU.getKey(type),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            if (!context.visible() || context.player().isSpectator()
                    || !(context.menu() instanceof FilterContainer) || context.data().length != 1) return;
            int cell = context.data()[0];
            if (cell < 0 || cell >= 27 || context.menu().slots.size() != 63) return;
            var slot = context.menu().getSlot(36 + cell);
            var cursor = context.carriedStack();
            if (!(slot instanceof GhostSlot) || !cursor.isEmpty() && !slot.mayPlace(cursor)) return;
            slot.set(cursor.isEmpty() ? ItemStack.EMPTY : cursor.copyWithCount(1));
            context.broadcastChanges();
        });
    }
}
