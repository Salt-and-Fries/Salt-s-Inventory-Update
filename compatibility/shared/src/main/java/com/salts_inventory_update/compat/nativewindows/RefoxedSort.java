package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Use the publisher's per-player categories, rules and comparator. No client-provided item data. */
final class RefoxedSort {
    static final int SLOTS = 36;
    private final Method categories, rules, locked, allowedOrder, sort;
    private final Predicate<ItemStack> protectedItem;

    static Class<?> type(String name) throws ClassNotFoundException {
        return Class.forName("invtweaks." + name, false, RefoxedSort.class.getClassLoader());
    }

    static RefoxedSort bind(boolean legacy) {
        return bind(legacy, stack -> false);
    }

    static RefoxedSort bind(boolean legacy, Predicate<ItemStack> protectedItem) {
        try {
            return new RefoxedSort(legacy, protectedItem);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Unsupported Inventory Tweaks sorting API", error);
        }
    }

    private RefoxedSort(boolean legacy, Predicate<ItemStack> protectedItem) throws ReflectiveOperationException {
        this.protectedItem = protectedItem;
        var config = type("config.InvTweaksConfig");
        var sorting = type("util.Sorting");
        categories = config.getMethod("getPlayerCats", Player.class);
        rules = config.getMethod("getPlayerRules", Player.class);
        var ruleset = rules.getReturnType();
        if (legacy) {
            locked = ruleset.getMethod("catToInventorySlots", String.class);
            allowedOrder = null;
            sort = sorting.getMethod("playerSortServer", ServerPlayer.class, Map.class, ruleset, IntList.class);
        } else {
            locked = sorting.getMethod("lockedPlayerSlots", Player.class, ruleset);
            allowedOrder = sorting.getMethod("orderFromRanks", Player.class, boolean.class, List.class);
            sort = sorting.getMethod("playerSortServer", ServerPlayer.class, Map.class, ruleset, IntList.class, Comparator.class);
        }
    }

    // One signed rank per ordinary inventory slot. -1 denotes no rank. Legacy has no ranking option.
    static boolean valid(byte[] ranks, boolean legacy) {
        if (legacy) return ranks.length == 1 && ranks[0] == 0;
        if (ranks.length != SLOTS) return false;
        for (byte rank : ranks) if (rank < -1 || rank >= SLOTS) return false;
        return true;
    }

    private IntArrayList reserved(ServerPlayer player, Object ruleset) throws ReflectiveOperationException {
        IntArrayList reserved = new IntArrayList();
        if (allowedOrder == null) {
            for (String rule : List.of("/LOCKED", "/FROZEN")) {
                var values = (IntList) locked.invoke(ruleset, rule);
                if (values != null) reserved.addAll(values);
            }
        } else {
            reserved.addAll((IntList) locked.invoke(null, player, ruleset));
        }
        for (int i = 0; i < SLOTS; i++) {
            var slot = player.inventoryMenu.getSlot(i < 9 ? 36 + i : i);
            if (!slot.isActive() || slot.container != player.getInventory() || !slot.mayPickup(player)
                    || protectedItem.test(slot.getItem()) || DesktopItemSources.isInventorySlotLocked(player, i)) reserved.add(i);
        }
        // The native implementation uses binary search, including in category and fallback passes.
        reserved.sort((it.unimi.dsi.fastutil.ints.IntComparator) null);
        return reserved;
    }

    IntList lockedSlots(ServerPlayer player) throws ReflectiveOperationException {
        return reserved(player, rules.invoke(null, player));
    }

    void handle(ServerPlayer player, byte[] ranks) {
        if (!valid(ranks, allowedOrder == null) || player.isCreative() || player.isSpectator()
                || player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty()) return;
        try {
            var cats = categories.invoke(null, player);
            var ruleset = rules.invoke(null, player);
            var excluded = reserved(player, ruleset);
            if (allowedOrder == null) {
                sort.invoke(null, player, cats, ruleset, excluded);
            } else {
                var order = new IntArrayList(SLOTS);
                for (byte rank : ranks) order.add(rank);
                sort.invoke(null, player, cats, ruleset, excluded, allowedOrder.invoke(null, player, true, order));
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot sort player inventory with Inventory Tweaks", failure);
        }
    }
}
