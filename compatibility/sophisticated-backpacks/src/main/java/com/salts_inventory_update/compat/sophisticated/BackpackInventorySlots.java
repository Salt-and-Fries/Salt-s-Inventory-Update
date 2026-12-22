package com.salts_inventory_update.compat.sophisticated;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import org.jspecify.annotations.Nullable;

/** The native open request carries a physical slot. The resulting menu carries a handler-local index. */
public final class BackpackInventorySlots {
    private BackpackInventorySlots() {}

    public static @Nullable String handler(int slot) {
        if (slot >= 0 && slot < Inventory.INVENTORY_SIZE) return PlayerInventoryProvider.MAIN_INVENTORY;
        if (slot == Inventory.SLOT_OFFHAND) return PlayerInventoryProvider.OFFHAND_INVENTORY;
        if (slot == chestSlot()) return PlayerInventoryProvider.ARMOR_INVENTORY;
        return null;
    }

    static int physical(String handler, int slot) {
        return switch (handler) {
            case PlayerInventoryProvider.MAIN_INVENTORY -> slot >= 0 && slot < Inventory.INVENTORY_SIZE ? slot : -1;
            case PlayerInventoryProvider.OFFHAND_INVENTORY -> slot == 0 ? Inventory.SLOT_OFFHAND : -1;
            // The worn-item provider uses a single slot. The Fabric ports also pass
            // the armor list index when opening directly from a hovered chest slot.
            case PlayerInventoryProvider.ARMOR_INVENTORY ->
                    slot == 0 || slot == chestSlot() - Inventory.INVENTORY_SIZE ? chestSlot() : -1;
            default -> -1;
        };
    }

    private static int chestSlot() {
        return EquipmentSlot.CHEST.getIndex(Inventory.INVENTORY_SIZE);
    }
}
