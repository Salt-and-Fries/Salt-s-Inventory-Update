package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopItemInspector;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import java.nio.ByteBuffer;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Shared validation for an already authenticated desktop payload. */
public final class ItemInspections {
    public static final String CHANNEL = "item_inspection";
    private static final Map<Item, DesktopItemInspector> INSPECTORS = new IdentityHashMap<>();

    private ItemInspections() {}

    public static synchronized void register(Item item, DesktopItemInspector inspector) {
        Objects.requireNonNull(item);
        Objects.requireNonNull(inspector);
        if (INSPECTORS.putIfAbsent(item, inspector) != null) {
            throw DesktopRegistrationScope.conflict("Item inspector already registered for " + item);
        }
        DesktopRegistrationScope.onRollback(() -> {
            synchronized (ItemInspections.class) {
                INSPECTORS.remove(item, inspector);
            }
        });
    }

    public static void dispatch(ServerPlayer player, AbstractContainerMenu menu, byte[] data, Predicate<Slot> realSlot) {
        if (data.length != Integer.BYTES || player.containerMenu != player.inventoryMenu) return;
        ItemStack carried = player.inventoryMenu.getCarried();
        if (carried.isEmpty()) return;
        DesktopItemInspector inspector;
        synchronized (ItemInspections.class) {
            inspector = INSPECTORS.get(carried.getItem());
        }
        if (inspector == null || DesktopItemSourceLocks.matchesLockedSource(player, carried)) return;
        int id = ByteBuffer.wrap(data).getInt();
        if (id == -1 && menu == player.inventoryMenu) {
            inspector.inspect(player, carried.copy(), ItemStack.EMPTY);
        } else if (id >= 0 && id < menu.slots.size() && id < DesktopMenuBindings.size(menu)) {
            Slot slot = menu.getSlot(id);
            if (slot.index != id || DesktopMenuBindings.slot(menu, id) != slot
                    || DesktopMenuBindings.isVirtualSlot(menu, slot) || slot instanceof ResultSlot || !realSlot.test(slot)
                    || !slot.isActive() || !slot.hasItem() || !slot.mayPickup(player)
                    || DesktopItemSourceLocks.isSlotLocked(player, slot)) return;
            inspector.inspect(player, carried.copy(), slot.getItem().copy());
        }
    }
}
