package com.salts_inventory_update.server;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;

/** A physical slot and its pre-callback and expected contents for one inventory transaction. */
final class SlotMutationPlan {
    private final AbstractContainerMenu menu;
    private final Slot slot;
    private final Object physicalOwner;
    private final int physicalIndex;
    private final ItemStack before;
    private ItemStack expected;

    SlotMutationPlan(AbstractContainerMenu menu, Slot slot, ItemStack before) {
        this(menu, slot, DesktopMenuBindings.physicalOwner(menu, slot),
            DesktopMenuBindings.physicalIndex(menu, slot), before);
    }

    SlotMutationPlan(AbstractContainerMenu menu, Slot slot, Object owner, int index, ItemStack before) {
        this.menu = menu;
        this.slot = slot;
        this.physicalOwner = owner;
        this.physicalIndex = index;
        this.before = before.copy();
        // Never pass either stored snapshot to arbitrary menu callbacks.
        this.expected = this.before;
    }

    AbstractContainerMenu menu() { return menu; }
    Slot slot() { return slot; }
    Object physicalOwner() { return physicalOwner; }
    int physicalIndex() { return physicalIndex; }
    ItemStack before() { return before.copy(); }
    ItemStack expected() { return expected.copy(); }
    void expect(ItemStack stack) { expected = stack.copy(); }

    boolean matchesBefore() { return ItemStack.matches(before, slot.getItem()); }
    boolean matchesExpected() { return ItemStack.matches(expected, slot.getItem()); }
    boolean unchanged() { return ItemStack.matches(before, expected); }
    int countChange() { return expected.getCount() - before.getCount(); }

    boolean stillBound() {
        return matchesPhysicalSlot(menu, slot, physicalOwner, physicalIndex);
    }

    boolean claim(IdentityHashMap<Object, Set<Integer>> seen) {
        return stillBound() && rememberPhysicalSlot(seen, physicalOwner, physicalIndex);
    }

    static boolean matchesPhysicalSlot(AbstractContainerMenu menu, Slot slot, Object owner, int index) {
        return DesktopMenuBindings.physicalOwner(menu, slot) == owner
            && DesktopMenuBindings.physicalIndex(menu, slot) == index;
    }

    static boolean rememberPhysicalSlot(IdentityHashMap<Object, Set<Integer>> slots,
                                        AbstractContainerMenu menu, Slot slot) {
        return rememberPhysicalSlot(slots, DesktopMenuBindings.physicalOwner(menu, slot),
            DesktopMenuBindings.physicalIndex(menu, slot));
    }

    static boolean rememberPhysicalSlot(IdentityHashMap<Object, Set<Integer>> slots,
                                        @Nullable Object owner, int index) {
        return owner != null && index >= 0 && slots.computeIfAbsent(owner, ignored -> new HashSet<>()).add(index);
    }
}
