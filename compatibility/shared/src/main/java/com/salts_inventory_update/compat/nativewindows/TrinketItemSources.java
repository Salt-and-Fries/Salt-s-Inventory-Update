package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.compat.EquipmentSlotLeases;
import java.util.function.BooleanSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Both Trinkets APIs expose the backing inventory in the player's real equipment slot. */
public final class TrinketItemSources {
    private static final EquipmentSlotLeases<Integer> ACTIVE = new EquipmentSlotLeases<>();

    private TrinketItemSources() {}

    public static boolean locked(Slot slot) {
        return ACTIVE.locked(slot.container, slot.getContainerSlot());
    }

    public static DesktopExternalItemSources.Lease acquire(Player player, Slot slot, ItemStack original, BooleanSupplier valid) {
        var owner = slot.container;
        int index = slot.getContainerSlot();
        return ACTIVE.acquire(owner, index, () -> index < owner.getContainerSize()
                && (!(player instanceof net.minecraft.server.level.ServerPlayer) || owner.getItem(index) == original)
                && valid.getAsBoolean());
    }

    static DesktopExternalItemSources.Lease acquire(Player player, ItemStack original, int index, BooleanSupplier valid) {
        for (var slot : player.inventoryMenu.slots) {
            if (slot.container != player.getInventory() && slot.getContainerSlot() == index && slot.getItem() == original) {
                return acquire(player, slot, original, valid);
            }
        }
        throw new IllegalStateException("No Trinkets slot for equipped item at index " + index);
    }
}
