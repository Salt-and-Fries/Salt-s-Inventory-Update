package com.salts_inventory_update.server;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopStorageAction;
import com.salts_inventory_update.internal.desktop.DesktopItemSourceLocks;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Intersect a storage contribution with the same eligible, deduplicated slots as the built-in sort. */
final class StorageActions {
    private StorageActions() {}

    private record Match(AbstractContainerMenu menu, Slot slot, ItemStack initial) {}

    private static void dropMatching(ServerPlayer player, AbstractContainerMenu menu, List<Slot> storage,
                                     DesktopStorageAction.DropMatching request,
                                     BiPredicate<ItemStack, ItemStack> sameItem,
                                     BiPredicate<AbstractContainerMenu, Integer> drop) {
        var inventory = player.inventoryMenu;
        var stack = inventory.getCarried().copy();
        if (stack.isEmpty() || player.isCreative() || player.isSpectator()
                || DesktopItemSourceLocks.matchesLockedSource(player, stack)) return;
        var matches = new ArrayList<Match>();
        if (menu != inventory) for (var slot : storage) {
            if (slot.hasItem() && sameItem.test(stack, slot.getItem()))
                matches.add(new Match(menu, slot, slot.getItem().copy()));
        }
        for (var slot : inventory.slots) {
            int i = slot.getContainerSlot();
            if (slot.container == player.getInventory() && i >= 0 && i < 36 && request.playerSlots().test(i)
                    && slot.hasItem() && sameItem.test(stack, slot.getItem()))
                matches.add(new Match(inventory, slot, slot.getItem().copy()));
        }
        // Never throw a fresh stack produced by a preceding menu callback.
        if (!ItemStack.matches(stack, inventory.getCarried())) return;
        if (!drop.test(inventory, AbstractContainerMenu.SLOT_CLICKED_OUTSIDE)) return;
        dropMatches(player, menu, matches, drop);
    }

    private static void dropFromSlot(ServerPlayer player, AbstractContainerMenu menu, List<Slot> storage,
                                     DesktopStorageAction.DropFromSlot request,
                                     BiPredicate<ItemStack, ItemStack> sameItem,
                                     BiPredicate<AbstractContainerMenu, Integer> drop) {
        if (!player.inventoryMenu.getCarried().isEmpty() || player.isCreative() || player.isSpectator()) return;
        var anchor = DesktopMenuBindings.slot(menu, request.slotId());
        if (anchor == null || anchor.index != request.slotId() || !anchor.hasItem()) return;
        boolean inventory = menu == player.inventoryMenu;
        var stack = anchor.getItem().copy();
        var matches = new ArrayList<Match>();
        boolean found = false;
        for (var slot : inventory ? menu.slots : storage) {
            if (inventory) {
                int i = slot.getContainerSlot();
                if (slot.container != player.getInventory() || i < 0 || i >= 36 || !request.playerSlots().test(i)) continue;
            }
            if (slot == anchor) found = true;
            else if (slot.hasItem() && sameItem.test(stack, slot.getItem()))
                matches.add(new Match(menu, slot, slot.getItem().copy()));
        }
        if (!found) return;
        var first = new Match(menu, anchor, stack);
        if (!menu.stillValid(player) || !eligible(player, first) || !drop.test(menu, request.slotId()) || anchor.hasItem()) return;
        dropMatches(player, menu, matches, drop);
    }

    private static boolean eligible(ServerPlayer player, Match match) {
        var slot = match.slot();
        return DesktopMenuBindings.slot(match.menu(), slot.index) == slot && slot.isActive()
            && !DesktopMenuBindings.isVirtualSlot(match.menu(), slot) && slot.mayPickup(player)
            && !DesktopItemSourceLocks.isSlotLocked(player, slot) && ItemStack.matches(match.initial(), slot.getItem());
    }

    private static void dropMatches(ServerPlayer player, AbstractContainerMenu menu, List<Match> matches,
                                    BiPredicate<AbstractContainerMenu, Integer> drop) {
        for (var match : matches) {
            if (!player.inventoryMenu.getCarried().isEmpty() || !menu.stillValid(player)) return;
            if (eligible(player, match) && !drop.test(match.menu(), match.slot().index)) return;
        }
    }

    interface Move {
        void transfer(Slot source, boolean toStorage, List<Slot> targets, boolean onePerSource);
    }

    static void execute(ServerPlayer player, AbstractContainerMenu menu, DesktopStorageAction.Request request,
                        List<Slot> eligible, BiPredicate<ItemStack, ItemStack> sameItem,
                        BiConsumer<List<Slot>, Comparator<ItemStack>> sort, Move move,
                        BiPredicate<AbstractContainerMenu, Integer> drop) {
        List<Slot> storage = eligible;
        var range = request.storageRange();
        if (range != null) {
            var available = Collections.newSetFromMap(new IdentityHashMap<Slot, Boolean>());
            available.addAll(eligible);
            storage = new ArrayList<>();
            int size = DesktopMenuBindings.size(menu);
            for (int index : range) {
                if (index < 0 || index >= size) continue;
                var slot = DesktopMenuBindings.slot(menu, index);
                if (available.remove(slot)) storage.add(slot);
            }
        }
        if (request instanceof DesktopStorageAction.DropMatching matching) {
            dropMatching(player, menu, storage, matching, sameItem, drop);
            return;
        }
        if (request instanceof DesktopStorageAction.DropFromSlot source) {
            dropFromSlot(player, menu, storage, source, sameItem, drop);
            return;
        }
        if (storage.isEmpty()) return;
        if (request instanceof DesktopStorageAction.Sort order) {
            sort.accept(storage, order.order());
            return;
        }
        var transfer = (DesktopStorageAction.Transfer) request;
        var inventory = new ArrayList<Slot>();
        for (Slot slot : player.inventoryMenu.slots) {
            int index = slot.getContainerSlot();
            if (slot.container != player.getInventory() || index < 0 || index >= (menu == player.inventoryMenu ? 9 : 36) || !slot.isActive()
                    || DesktopItemSourceLocks.isSlotLocked(player, slot) || !transfer.playerSlots().test(index)) continue;
            inventory.add(slot);
        }
        var sources = transfer.toStorage() ? inventory : storage;
        var targets = transfer.toStorage() ? storage : inventory;
        if (targets.isEmpty()) return;
        var sourceMenu = transfer.toStorage() ? player.inventoryMenu : menu;
        // Match against the original contents. Never transfer new work produced by a slot callback.
        var initial = sources.stream().map(slot -> slot.getItem().copy()).toList();
        var existing = targets.stream().filter(Slot::hasItem).map(slot -> slot.getItem().copy()).toList();
        for (int i = 0; i < sources.size(); i++) {
            var stack = initial.get(i);
            if (stack.isEmpty() || transfer.matchingOnly() && existing.stream().noneMatch(item -> sameItem.test(stack, item))) continue;
            var source = sources.get(i);
            if (!menu.stillValid(player) || !player.inventoryMenu.getCarried().isEmpty()
                    || !ItemStack.matches(stack, source.getItem())) return;
            if (!source.isActive() || !source.mayPickup(player) || DesktopItemSourceLocks.isSlotLocked(player, source)
                    || !DesktopMenuBindings.allowsTargetedQuickMoveSource(sourceMenu, source)
                    || DesktopMenuBindings.repeatedQuickMoveLimit(sourceMenu, source, stack) <= 0) continue;
            move.transfer(source, transfer.toStorage(), targets, transfer.onePerSource());
        }
    }
}
