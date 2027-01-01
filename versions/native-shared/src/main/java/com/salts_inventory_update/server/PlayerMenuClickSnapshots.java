package com.salts_inventory_update.server;

import com.salts_inventory_update.internal.desktop.DesktopPassiveMetadata;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Server-thread history of player states published before the cursor is usable. */
final class PlayerMenuClickSnapshots {
    private static final int LIMIT = 32;
    private static final long MAX_AGE_NANOS = 2_000_000_000L;
    private final LinkedHashMap<Integer, Snapshot> snapshots = new LinkedHashMap<>();

    // Native cursor packets update the inventory menu but not the desktop. A mod can
    // move an item through its own packet even when no detached menu is present.
    private int cursorRevision = -1;
    private int observedRevision = -1;
    private ItemStack publishedCursor = ItemStack.EMPTY;

    boolean needsCursorUpdate(AbstractContainerMenu inventory, AbstractContainerMenu active, boolean hasSessions) {
        boolean changed = active == inventory && !ItemStack.matches(publishedCursor, inventory.getCarried());
        if (!hasSessions && !changed) {
            expireIdle();
            // Inventory-only workspaces receive normal vanilla slot revisions.
            // A stable revision must never rescan the inventory or refresh a proof.
            if (active == inventory && inventory.getStateId() != observedRevision) {
                observedRevision = inventory.getStateId();
                if (!snapshots.containsKey(observedRevision) && DesktopPassiveMetadata.applicable(inventory.slots)) {
                    inventory.broadcastChanges();
                    observedRevision = inventory.getStateId();
                    remember(observedRevision, inventory.slots, inventory.getCarried(), System.nanoTime(), true);
                }
            }
            return false;
        }
        // Publish passive host changes before comparing revisions. Vanilla may assign a
        // revision during broadcast and an immutable snapshot may allocate another.
        rememberPublished(inventory, System.nanoTime());
        return changed || inventory.getStateId() != cursorRevision;
    }

    /** The immutable copy queued for the client also survives expiration of the replay history. */
    ItemStack publishCursor(AbstractContainerMenu menu) {
        cursorRevision = menu.getStateId();
        publishedCursor = menu.getCarried().copy();
        return publishedCursor;
    }

    void rememberPublished(AbstractContainerMenu menu, long now) {
        // Vanilla assigns new revisions while publishing slot/cursor changes.
        // Capture only after that publication, before SIU exposes its cursor.
        menu.broadcastChanges();
        // Modern vanilla cursor-only packets do not always advance stateId.
        // Never attach changed contents to an already immutable publication.
        Snapshot previous;
        while ((previous = snapshots.get(menu.getStateId())) != null
                && !previous.matches(menu.slots, menu.getCarried())) {
            menu.incrementStateId();
        }
        if (previous != null && (previous.passiveOnly || now - previous.publishedAt > MAX_AGE_NANOS)) {
            // An unchanged, freshly published revision can reuse the immutable stacks.
            snapshots.remove(menu.getStateId());
            snapshots.put(menu.getStateId(), new Snapshot(previous.slots, previous.contents, previous.carried, now, false));
        }
        remember(menu.getStateId(), menu.slots, menu.getCarried(), now);
    }

    void remember(int revision, List<Slot> slots, ItemStack carried, long now) {
        remember(revision, slots, carried, now, false);
    }

    private void remember(int revision, List<Slot> slots, ItemStack carried, long now, boolean passiveOnly) {
        expire(now);
        // A revision identifies one immutable published state, even if an
        // upstream item has changed again before its next native broadcast.
        if (snapshots.containsKey(revision)) return;
        List<ItemStack> contents = new ArrayList<>(slots.size());
        for (Slot slot : slots) contents.add(slot.getItem().copy());
        snapshots.put(revision, new Snapshot(List.copyOf(slots), List.copyOf(contents), carried.copy(), now, passiveOnly));
        while (snapshots.size() > LIMIT) snapshots.remove(snapshots.keySet().iterator().next());
    }

    boolean permits(int revision, int clicked, List<Slot> slots, ItemStack carried,
                    ItemStack clientCarried, Predicate<Slot> lockedSource, long now) {
        return clicked >= 0 && matchesPublished(revision, clicked, slots, carried, clientCarried, lockedSource, now, false);
    }

    // Picking up mined drops can advance the inventory while a held tool is on its
    // way back to an empty slot. Only unrelated additions to ordinary storage commute
    // with that deposit. Never reinterpret a pickup, swap, or changed cursor.
    boolean permitsCursorDeposit(int revision, int clicked, List<Slot> slots, ItemStack carried,
                                 ItemStack clientCarried, Predicate<Slot> storage, long now) {
        Snapshot snapshot = snapshots.get(revision);
        if (snapshot == null || snapshot.passiveOnly || now - snapshot.publishedAt < 0
                || now - snapshot.publishedAt > MAX_AGE_NANOS || slots.size() != snapshot.slots.size()
                || carried.isEmpty() || !ItemStack.matches(snapshot.carried, carried)
                || !ItemStack.matches(snapshot.carried, clientCarried)) return false;
        if (clicked != AbstractContainerMenu.SLOT_CLICKED_OUTSIDE
                && (clicked < 0 || clicked >= slots.size() || !storage.test(slots.get(clicked))
                    || !snapshot.contents.get(clicked).isEmpty() || slots.get(clicked).hasItem())) return false;
        boolean added = false;
        for (int i = 0; i < slots.size(); i++) {
            Slot slot = slots.get(i);
            if (slot != snapshot.slots.get(i)) return false;
            ItemStack before = snapshot.contents.get(i), current = slot.getItem();
            if (ItemStack.matches(before, current)) continue;
            if (i == clicked || !storage.test(slot) || current.isEmpty() || current.getCount() <= before.getCount()
                    || !before.isEmpty() && !ItemStack.matches(before.copyWithCount(current.getCount()), current)) return false;
            added = true;
        }
        return added;
    }

    // A charging, locked terminal can advance the player revision in flight.
    // A shift-click carries no cursor proof, so both cursors must be empty and
    // the only difference must be metadata on a different, still locked item.
    boolean permitsQuickMove(int revision, int sourceSlot, boolean fromPlayer, List<Slot> slots,
                             ItemStack carried, Predicate<Slot> lockedSource, long now) {
        return sourceSlot >= 0 && matchesPublished(revision, fromPlayer ? sourceSlot : -1, slots,
                carried, ItemStack.EMPTY, lockedSource, now, true);
    }

    private boolean matchesPublished(int revision, int clicked, List<Slot> slots, ItemStack carried,
                                     ItemStack clientCarried, Predicate<Slot> lockedSource, long now,
                                     boolean requireLockedChange) {
        Snapshot snapshot = snapshots.get(revision);
        if (snapshot == null || now - snapshot.publishedAt < 0 || now - snapshot.publishedAt > MAX_AGE_NANOS
                || snapshot.passiveOnly && requireLockedChange
                || clicked >= slots.size() || slots.size() != snapshot.slots.size()
                || !ItemStack.matches(snapshot.carried, carried)
                || !ItemStack.matches(snapshot.carried, clientCarried)) return false;
        boolean lockedChange = false;
        boolean passiveChange = false;
        for (int i = 0; i < slots.size(); i++) {
            Slot slot = slots.get(i);
            if (slot != snapshot.slots.get(i)) return false;
            ItemStack before = snapshot.contents.get(i), current = slot.getItem();
            if (ItemStack.matches(before, current)) continue;
            if (i == clicked || before.isEmpty() || current.isEmpty()
                    || before.getItem() != current.getItem() || before.getCount() != current.getCount()) return false;
            if (lockedSource.test(slot)) lockedChange = true;
            else if (!requireLockedChange && DesktopPassiveMetadata.matches(before, current)) passiveChange = true;
            else return false;
        }
        // An idle snapshot is evidence only of a passive update to another stack.
        return requireLockedChange ? lockedChange : !snapshot.passiveOnly || passiveChange;
    }

    void expireIdle() {
        if (!snapshots.isEmpty()) expire(System.nanoTime());
    }

    // Insertions follow publication order. Once the oldest live entry is
    // reached, every later entry is still within the same replay window.
    void expire(long now) {
        var entries = snapshots.values().iterator();
        while (entries.hasNext() && now - entries.next().publishedAt > MAX_AGE_NANOS) {
            entries.remove();
        }
    }

    void clear() {
        snapshots.clear();
        cursorRevision = -1;
        observedRevision = -1;
        publishedCursor = ItemStack.EMPTY;
    }

    private record Snapshot(List<Slot> slots, List<ItemStack> contents, ItemStack carried, long publishedAt, boolean passiveOnly) {
        boolean matches(List<Slot> current, ItemStack cursor) {
            if (current.size() != slots.size() || !ItemStack.matches(carried, cursor)) return false;
            for (int i = 0; i < current.size(); i++) {
                if (current.get(i) != slots.get(i) || !ItemStack.matches(contents.get(i), current.get(i).getItem())) return false;
            }
            return true;
        }
    }
}
