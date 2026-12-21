package com.salts_inventory_update.server;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Recovery for one failed transaction. The native session owns network scope, slot writes
 * and cursor publication. This class owns physical identity, callback order and accounting.
 */
final class SlotRollback {
    @FunctionalInterface
    interface Restorer {
        void restore(AbstractContainerMenu menu, Slot slot, ItemStack snapshot, String description);
    }

    private final AbstractContainerMenu cursorMenu;
    private final Consumer<ItemStack> writeCursor;
    private final Restorer restorer;
    private final BiPredicate<ItemStack, ItemStack> sameItem;
    private @Nullable RuntimeException failure;

    SlotRollback(AbstractContainerMenu cursorMenu, Consumer<ItemStack> writeCursor,
                 Restorer restorer, BiPredicate<ItemStack, ItemStack> sameItem) {
        this.cursorMenu = cursorMenu;
        this.writeCursor = writeCursor;
        this.restorer = restorer;
        this.sameItem = sameItem;
    }

    void rollbackDrag(List<SlotMutationPlan> plans, ItemStack carriedBefore, boolean clone) {
        boolean bound = restoreTargets(plans, "drag target");
        restoreGestureCursor(plans, carriedBefore, false, clone, bound);
    }

    void rollbackPickupAll(List<SlotMutationPlan> plans, ItemStack carriedBefore) {
        boolean bound = restoreTargets(plans, "pickup-all source");
        restoreGestureCursor(plans, carriedBefore, true, false, bound);
    }

    private void restoreGestureCursor(List<SlotMutationPlan> plans, ItemStack before,
                                      boolean pickup, boolean clone, boolean bound) {
        // Only the modern multi-menu gestures use this path. Detached cursors are cleared
        // by publication. A detached menu callback may change a target during that clear.
        Balance balance = measure(plans, before, pickup);
        ItemStack expected = gestureCursor(before, pickup, clone, bound, balance);
        restoreCursor(expected, pickup ? "Pickup-all" : "Drag", true);
        Balance verified = measure(plans, before, pickup);
        ItemStack corrected = balance.equals(verified) ? expected : gestureCursor(before, pickup, clone, bound, verified);
        try {
            if (!ItemStack.matches(corrected, cursorMenu.getCarried())) cursorMenu.setCarried(corrected.copy());
            if (!ItemStack.matches(corrected, cursorMenu.getCarried())) {
                record(new IllegalStateException("Gesture cursor reconciliation failed"));
            }
        } catch (RuntimeException exception) {
            record(exception);
        }
        finish();
    }

    private static ItemStack gestureCursor(ItemStack before, boolean pickup, boolean clone,
                                           boolean bound, Balance balance) {
        ItemStack cursor = before.copy();
        if (pickup) {
            int available = Math.max(0, cursor.getMaxStackSize() - cursor.getCount());
            if (balance.known()) cursor.grow(Math.min(available, balance.count()));
        } else if (!clone) {
            cursor.shrink(bound && balance.known() ? balance.count() : before.getCount());
        }
        return cursor;
    }

    void rollbackQuickMoveTransaction(SlotMutationPlan source, ItemStack carriedBefore, List<SlotMutationPlan> plans) {
        ItemStack before = source.before();
        boolean bound = restoreTargets(plans, "quick-move target");
        restoreSource(source, before, bound, measure(plans, before, false));
        // Both the source and the cursor callbacks can rewrite targets. Reconcile after both.
        restoreCursor(carriedBefore, "Quick-move", false);
        restoreSource(source, before, bound, measure(plans, before, false));
        Balance verified = measure(plans, before, false);
        try {
            ItemStack expected = remaining(before, bound, verified);
            if (!ItemStack.matches(carriedBefore, cursorMenu.getCarried())) {
                record(new IllegalStateException("Quick-move source callback modified the cursor"));
                cursorMenu.setCarried(carriedBefore.copy());
            }
            if (expected == null || !source.stillBound() || !ItemStack.matches(expected, source.slot().getItem())) {
                record(new IllegalStateException("Quick-move rollback could not establish a balanced source/targets transaction"));
            } else if (verified.count() != 0) {
                record(new IllegalStateException("Quick-move rollback retained a balanced partial transfer"));
            }
        } catch (RuntimeException exception) {
            record(exception);
        }
        finish();
    }

    private boolean restoreTargets(List<SlotMutationPlan> plans, String description) {
        boolean bound = true;
        IdentityHashMap<Object, Set<Integer>> restored = new IdentityHashMap<>();
        for (int index = plans.size() - 1; index >= 0; index--) {
            SlotMutationPlan plan = plans.get(index);
            try {
                if (!plan.claim(restored)) {
                    bound = false;
                    record(new IllegalStateException("Rebound or aliased " + description));
                    continue;
                }
            } catch (RuntimeException exception) {
                bound = false;
                record(exception);
                continue;
            }
            try {
                if (!plan.matchesBefore()) {
                    restorer.restore(plan.menu(), plan.slot(), plan.before(), description);
                }
            } catch (RuntimeException exception) {
                // A failed read is also a failed callback. Continue restoring the other snapshots.
                record(exception);
            }
        }
        return bound;
    }

    private record Balance(int count, boolean known) {}

    // Measure after all callbacks. A later restoration can touch an earlier physical slot.
    private Balance measure(List<SlotMutationPlan> plans, ItemStack item, boolean pickup) {
        IdentityHashMap<Object, Set<Integer>> measured = new IdentityHashMap<>();
        long count = 0;
        boolean known = true;
        for (SlotMutationPlan plan : plans) {
            try {
                if (!plan.stillBound()) {
                    known = false;
                    continue;
                }
                if (!SlotMutationPlan.rememberPhysicalSlot(measured, plan.physicalOwner(), plan.physicalIndex())) {
                    record(new IllegalStateException("Aliased physical slot during rollback"));
                    continue;
                }
                ItemStack before = plan.before();
                ItemStack current = plan.slot().getItem();
                if (ItemStack.matches(before, current)) continue;
                if (pickup) {
                    // A callback can move items between sources. Offset losses with all matching
                    // gains before granting any cursor credit, including gains into empty slots.
                    count += observedSourceLoss(before, current, item);
                } else {
                    int gain = observedTargetGain(before, current, item);
                    if (gain < 0) known = false;
                    else count += gain;
                }
            } catch (RuntimeException exception) {
                known = false;
                record(exception);
            }
        }
        if (!known) record(new IllegalStateException("Unverifiable physical slot balance during rollback"));
        return new Balance((int) Math.min(Integer.MAX_VALUE, Math.max(0L, count)), known);
    }

    private int observedSourceLoss(ItemStack before, ItemStack current, ItemStack item) {
        int previous = !before.isEmpty() && sameItem.test(item, before) ? before.getCount() : 0;
        int retained = !current.isEmpty() && sameItem.test(item, current) ? current.getCount() : 0;
        return previous - retained;
    }

    private int observedTargetGain(ItemStack before, ItemStack current, ItemStack item) {
        if (current.isEmpty() || !sameItem.test(item, current)) return -1;
        if (before.isEmpty()) return current.getCount();
        return sameItem.test(before, current) ? current.getCount() - before.getCount() : -1;
    }

    private static @Nullable ItemStack remaining(ItemStack before, boolean bound, Balance credit) {
        if (!bound || !credit.known() || credit.count() > before.getCount()) return null;
        ItemStack expected = before.copy();
        expected.shrink(credit.count());
        return expected;
    }

    private void restoreSource(SlotMutationPlan source, ItemStack before, boolean bound, Balance credit) {
        try {
            if (!source.stillBound()) {
                record(new IllegalStateException("Quick-move source changed physical identity"));
                return;
            }
            // Never replenish the source behind unmeasurable or excessive target credit.
            ItemStack expected = remaining(before, bound, credit);
            if (expected == null) expected = ItemStack.EMPTY;
            if (!ItemStack.matches(expected, source.slot().getItem())) {
                restorer.restore(source.menu(), source.slot(), expected, "quick-move source");
            }
        } catch (RuntimeException exception) {
            record(exception);
        }
    }

    private void restoreCursor(ItemStack expected, String operation, boolean publish) {
        try {
            if (publish || !ItemStack.matches(expected, cursorMenu.getCarried())) writeCursor.accept(expected.copy());
            if (!ItemStack.matches(expected, cursorMenu.getCarried())) {
                throw new IllegalStateException(operation + " cursor rollback could not be verified");
            }
        } catch (RuntimeException exception) {
            record(exception);
        }
    }

    private void record(RuntimeException exception) {
        if (failure == null) failure = exception;
        else if (failure != exception) failure.addSuppressed(exception);
    }

    private void finish() {
        if (failure != null) throw failure;
    }
}
