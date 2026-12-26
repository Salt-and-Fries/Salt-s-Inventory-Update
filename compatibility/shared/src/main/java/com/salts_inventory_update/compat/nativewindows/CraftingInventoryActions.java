package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.compat.nativewindows.CraftingGridActions.Action;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Native Crafting Tweaks operations whose receivers look up player.containerMenu. */
final class CraftingInventoryActions {
    private final Method gridId;
    private final Receiver compress, transfer, craft;
    private final Object[] types = new Object[Action.ALL.length];

    CraftingInventoryActions(Class<?> grid) throws ReflectiveOperationException {
        gridId = grid.getMethod("getId");
        var type = Class.forName(CraftingGridActions.ROOT + "CompressType");
        for (var action : Action.ALL) {
            if (action.compression()) types[action.ordinal()] = type.getField(action.name()).get(null);
        }
        compress = Receiver.bind("CompressMessage", int.class, type);
        transfer = Receiver.bind("TransferStackMessage", gridId.getReturnType(), int.class);
        craft = Receiver.bind("CraftStackMessage", int.class);
    }

    private record Receiver(Constructor<?> message, Method handler) {
        static Receiver bind(String name, Class<?>... arguments) throws ReflectiveOperationException {
            var type = Class.forName(CraftingGridActions.ROOT + "network." + name);
            return new Receiver(type.getConstructor(arguments), type.getMethod("handle", ServerPlayer.class, type));
        }

        void run(ServerPlayer player, Object... arguments) throws ReflectiveOperationException {
            handler.invoke(null, player, message.newInstance(arguments));
        }
    }

    boolean craftStack(ServerPlayer player) throws ReflectiveOperationException {
        var cursor = player.inventoryMenu.getCarried();
        var result = player.inventoryMenu.getSlot(0);
        if (!result.hasItem() || !result.mayPickup(player)) return false;
        if (!cursor.isEmpty() && (!matches(cursor, result.getItem())
                || cursor.getCount() + result.getItem().getCount() > cursor.getMaxStackSize())) return false;
        craft.run(player, 0);
        return true;
    }

    boolean apply(ServerPlayer player, AbstractContainerMenu menu, Object grid, Action action, int source)
            throws ReflectiveOperationException {
        // A player inventory index has a different menu slot on the table.
        // Resolve that slot again on the server, excluding output, equipment
        // and non-player containers regardless of the supplied index.
        Slot anchor = null;
        for (var slot : menu.slots) {
            if (slot.container == player.getInventory() && slot.getContainerSlot() == source) {
                anchor = slot;
                break;
            }
        }
        if (anchor == null || !available(player, anchor)) return false;
        if ((action == Action.COMPRESS_ALL || action == Action.DECOMPRESS_ALL)
                && DesktopItemSources.hasLockedSourceInRange(player, 0, player.getInventory().getContainerSize()))
            return false;
        var previous = player.containerMenu;
        if (previous != player.inventoryMenu && previous != menu) return false;
        player.containerMenu = menu;
        try {
            if (action.compression()) {
                compress.run(player, anchor.index, types[action.ordinal()]);
            } else {
                var id = gridId.invoke(grid);
                var reference = anchor.getItem().copy();
                transfer.run(player, id, anchor.index);
                if (action == Action.TRANSFER_ALL) {
                    for (var slot : menu.slots) {
                        if (slot != anchor && slot.container == player.getInventory() && slot.getContainerSlot() >= 0
                                && slot.getContainerSlot() < 36 && available(player, slot) && matches(reference, slot.getItem()))
                            transfer.run(player, id, slot.index);
                    }
                }
            }
            return true;
        } finally {
            if (player.containerMenu == menu) player.containerMenu = previous;
        }
    }

    private static boolean available(ServerPlayer player, Slot slot) {
        return slot.hasItem() && slot.isActive() && slot.mayPickup(player) && !DesktopItemSources.isSlotLocked(player, slot);
    }

    private static boolean matches(ItemStack a, ItemStack b) {
        return a.is(b.getItem()) && ItemStack.matches(a.copyWithCount(1), b.copyWithCount(1));
    }
}
