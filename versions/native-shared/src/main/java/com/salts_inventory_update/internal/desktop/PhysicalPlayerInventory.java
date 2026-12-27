package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.mixin.accessor.PlayerInventoryAccessor;
import java.util.function.IntConsumer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

/** Slot ownership and item interaction must use the actual inventory even
 * when a cosmetic mod supplies an appearance copy during GUI rendering. */
public final class PhysicalPlayerInventory {
    private PhysicalPlayerInventory() { }
    public static Inventory get(Player player) {
        return player instanceof PlayerInventoryAccessor access
            ? access.salts_inventory_update$getPhysicalInventory() : player.getInventory();
    }

    /** Resolve an inventory slot in another menu, including loader-backed slot aliases. */
    public static int physicalSlotIndexInMenu(AbstractContainerMenu sourceMenu, Slot sourceSlot,
                                              AbstractContainerMenu targetMenu) {
        int size = DesktopMenuBindings.size(targetMenu);
        for (int slotIndex = 0; slotIndex < size; slotIndex++) {
            Slot candidate = DesktopMenuBindings.slot(targetMenu, slotIndex);
            if (candidate != null && DesktopMenuBindings.isSamePhysicalSlot(sourceMenu, sourceSlot, targetMenu, candidate))
                return slotIndex;
        }
        return -1;
    }

    /**
     * A native quick move owns the action once invoked, including non-consuming
     * actions such as setting a ghost filter. Fall back only before dispatch.
     */
    public static boolean dispatchQuickMove(AbstractContainerMenu menu, Inventory inventory,
                                            int sourceIndex, IntConsumer move) {
        var handler = DesktopServerApi.findWindowHandler(menu.getType());
        if (handler == null || !handler.usesNativePlayerInventoryQuickMove(menu)) return false;
        for (int index = 0; index < menu.slots.size(); index++) {
            var slot = menu.slots.get(index);
            if (DesktopMenuBindings.isPlayerInventorySlot(menu, slot, inventory)
                    && DesktopMenuBindings.physicalIndex(menu, slot) == sourceIndex) {
                move.accept(index);
                return true;
            }
        }
        return false;
    }
}
