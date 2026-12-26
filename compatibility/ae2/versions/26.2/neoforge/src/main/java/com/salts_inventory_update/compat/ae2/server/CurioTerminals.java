package com.salts_inventory_update.compat.ae2.server;

import appeng.menu.locator.ItemMenuHostLocator;
import appeng.menu.locator.MenuLocators;
import java.lang.reflect.Method;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/** Curios 16 combines only functional stacks, in getCurios() group order, for AE2's flat slot IDs. */
public final class CurioTerminals {
    private CurioTerminals() {}

    public static ItemStack resolve(Player player, int index, ItemStack snapshot) {
        var inventory = CuriosApi.getCuriosInventory(player).orElse(null);
        if (inventory == null || index < 0) return ItemStack.EMPTY;
        for (var group : inventory.getCurios().values()) {
            var stacks = group.getStacks();
            if (index < stacks.getSlots()) {
                if (!inventory.isSlotActive(group.getIdentifier(), index)) return ItemStack.EMPTY;
                var current = stacks.getStackInSlot(index);
                return ItemStack.isSameItemSameComponents(current, snapshot) ? current : ItemStack.EMPTY;
            }
            index -= stacks.getSlots();
        }
        return ItemStack.EMPTY;
    }

    /** Ask WTLib itself which cards are installed and AE2 to encode and validate the locator. */
    public static ItemMenuHostLocator find(Player player, Object definition) {
        var inventory = CuriosApi.getCuriosInventory(player).orElse(null);
        if (inventory == null) return null;
        try {
            Method accepts = Class.forName("de.mari_023.ae2wtlib.api.terminal.WUTHandler")
                    .getMethod("hasTerminal", ItemStack.class, definition.getClass());
            int index = 0;
            ItemMenuHostLocator fallback = null;
            for (var group : inventory.getCurios().values()) {
                var stacks = group.getStacks();
                for (int slot = 0; slot < stacks.getSlots(); slot++, index++) {
                    var stack = stacks.getStackInSlot(slot);
                    if (stack.isEmpty() || !inventory.isSlotActive(group.getIdentifier(), slot)
                            || !(boolean) accepts.invoke(null, stack, definition)) continue;
                    var locator = MenuLocators.forCurioSlot(index);
                    if (locator.locateItem(player) != stack) continue;
                    if (stack.getItem().getClass().getName().equals("de.mari_023.ae2wtlib.api.terminal.ItemWUT"))
                        return locator;
                    if (fallback == null) fallback = locator;
                }
            }
            return fallback;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect WTLib 26.2 terminal cards", failure);
        }
    }
}
