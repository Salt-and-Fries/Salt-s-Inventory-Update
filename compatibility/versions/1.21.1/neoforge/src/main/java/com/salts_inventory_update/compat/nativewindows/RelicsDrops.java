package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Relics' packet only accepts the active vanilla menu. SIU has already authenticated
 * the desktop menu, so let the same server deposit operation take from its real slot. */
public final class RelicsDrops {
    private RelicsDrops() {}

    public static void initialize() throws ReflectiveOperationException {
        Class<?> bag;
        try {
            bag = Class.forName("it.hurts.sskirillss.relics.items.AstralSatchelItem", false, RelicsDrops.class.getClassLoader());
        } catch (ClassNotFoundException olderRelics) {
            return;
        }
        var active = bag.getMethod("isActive", Player.class);
        var locked = bag.getMethod("isLocked", Player.class, Slot.class);
        var deposit = bag.getMethod("deposit", Player.class, ItemStack.class, boolean.class, Slot.class);
        DesktopServerApi.registerDropHandler((player, menu, slot, whole) -> {
            try {
                if (!(boolean) active.invoke(null, player)) return false;
                // Never fall back to a world toss while inside Astral Space. The satchel
                // checks capacity before calling safeTake on the original slot.
                if (player.isSpectator() || (slot != null && (slot.isFake() || !slot.isActive()
                        || DesktopMenuBindings.isVirtualSlot(menu, slot)
                        || !slot.mayPickup(player) || DesktopItemSources.isSlotLocked(player, slot)
                        || (boolean) locked.invoke(null, player, slot)))) return true;
                var stack = slot == null ? menu.getCarried() : slot.getItem();
                if (!stack.isEmpty()) deposit.invoke(null, player, stack, whole, slot);
                return true;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot deposit a desktop item into Astral Storage", failure);
            }
        });
    }
}
