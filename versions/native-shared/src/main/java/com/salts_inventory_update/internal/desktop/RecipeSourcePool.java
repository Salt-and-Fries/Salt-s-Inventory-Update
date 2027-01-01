package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.inventory.InventoryExpansion;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** Collect each physical ingredient slot once from the caller's visible, authorized menus. */
public final class RecipeSourcePool {
    private final Player player;
    private final Set<PhysicalSlotKey> excluded;
    private final Map<PhysicalSlotKey, Slot> slots = new LinkedHashMap<>();

    public RecipeSourcePool(Player player, Set<PhysicalSlotKey> excluded) {
        this.player = player;
        this.excluded = excluded;
    }

    public void collect(AbstractContainerMenu menu) {
        if (!DesktopSortSlots.manualOnly(menu)) collect(menu, false, null);
    }

    /** Grid replacement can return ingredients to unused player storage, never to empty work slots. */
    public void collectPlayerInventoryForTransfer() {
        collect(player.inventoryMenu, true, null);
    }

    /** Keep each storage slot's owning menu for returns. Work slots can only supply ingredients. */
    public void collectForTransfer(AbstractContainerMenu menu, Map<Slot, AbstractContainerMenu> storage) {
        if (menu == player.inventoryMenu || !DesktopSortSlots.manualOnly(menu))
            collect(menu, menu == player.inventoryMenu, storage);
    }

    public static boolean returnStorage(Player player, AbstractContainerMenu menu, Slot slot) {
        return slot.container == player.getInventory() || InventoryExpansion.isExtraSlot(slot)
            || DesktopSortSlots.storageSlot(menu, slot);
    }

    private void collect(AbstractContainerMenu menu, boolean includeFreeStorage, Map<Slot, AbstractContainerMenu> storage) {
        for (int i = 0, size = DesktopMenuBindings.size(menu); i < size; i++) {
            Slot slot = DesktopMenuBindings.slot(menu, i);
            if (slot == null) continue;
            if (!slot.hasItem() && !(includeFreeStorage
                && (slot.container == player.getInventory() || InventoryExpansion.isExtraSlot(slot)))) continue;
            if (DesktopMenuBindings.isVirtualSlot(menu, slot)
                || !ContextualRecipeSources.eligible(player, slot, includeFreeStorage)) continue;
            var key = PhysicalSlotKey.of(menu, slot);
            if (key.owner() == null || key.index() < 0 || excluded.contains(key) || slots.putIfAbsent(key, slot) != null) continue;
            if (storage != null && returnStorage(player, menu, slot)) storage.put(slot, menu);
        }
    }

    public List<Slot> slots() {
        return List.copyOf(slots.values());
    }
}
