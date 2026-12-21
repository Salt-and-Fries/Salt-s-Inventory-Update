package com.salts_inventory_update.inventory;

import com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Shared backing storage. Target adapters supply the native stack, tick and drop rules. */
public abstract class ExtraInventoryStorage implements Container {
    protected final Player owner;
    protected NonNullList<ItemStack> items = NonNullList.create();

    ExtraInventoryStorage(Player owner) {
        this.owner = owner;
    }

    protected abstract boolean sameVariant(ItemStack first, ItemStack second);
    protected abstract int stackLimit(ItemStack stack);
    protected abstract void drop(ItemStack stack);

    public final Player owner() {
        return owner;
    }

    public final void resize(int size) {
        int count = InventoryExpansion.clampSlotCount(size);
        if (items.size() == count) return;
        NonNullList<ItemStack> resized = NonNullList.withSize(count, ItemStack.EMPTY);
        for (int i = 0, n = Math.min(count, items.size()); i < n; i++) resized.set(i, items.get(i));
        items = resized;
        setChanged();
    }

    /** The owner sizes storage and attaches menu slots before applying a snapshot. */
    public final void loadSnapshot(List<ItemStack> stacks) {
        for (int i = 0; i < items.size(); i++) {
            items.set(i, i < stacks.size() ? stacks.get(i).copy() : ItemStack.EMPTY);
        }
        setChanged();
    }

    public final void copyFrom(PlayerExtraInventory other, boolean copyContents) {
        if (copyContents) loadSnapshot(other.items);
        else clearContent();
    }

    public final List<ItemStack> snapshot() {
        List<ItemStack> snapshot = new ArrayList<>(items.size());
        for (ItemStack item : items) snapshot.add(item.copy());
        return snapshot;
    }

    public final boolean insert(ItemStack stack) {
        if (stack.isEmpty() || items.isEmpty()) return false;
        int originalCount = stack.getCount();
        boolean stackable = stack.isStackable();
        int firstEmpty = -1;
        for (int i = 0; i < items.size() && !stack.isEmpty(); i++) {
            ItemStack target = items.get(i);
            if (target.isEmpty()) {
                if (firstEmpty < 0) firstEmpty = i;
                if (!stackable) break;
            } else if (stackable && sameVariant(target, stack)) {
                int moved = Math.min(stack.getCount(), stackLimit(target) - target.getCount());
                if (moved > 0) {
                    target.grow(moved);
                    stack.shrink(moved);
                }
            }
        }
        if (firstEmpty >= 0) {
            for (int i = firstEmpty; i < items.size() && !stack.isEmpty(); i++) {
                if (!items.get(i).isEmpty()) continue;
                int moved = Math.min(stack.getCount(), stackLimit(stack));
                items.set(i, stack.copyWithCount(moved));
                stack.shrink(moved);
            }
        }
        if (stack.getCount() == originalCount) return false;
        setChanged();
        return true;
    }

    public final int clearOrCountMatchingItems(Predicate<ItemStack> predicate, int maxCount, boolean simulate) {
        int count = 0;
        for (ItemStack stack : items) {
            int remaining = maxCount <= 0 ? maxCount : maxCount - count;
            count += ContainerHelper.clearOrCountMatchingItems(stack, predicate, remaining, simulate);
            if (maxCount > 0 && count >= maxCount) break;
        }
        if (!simulate && count > 0) setChanged();
        return count;
    }

    public final void dropAll() {
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (!stack.isEmpty()) {
                drop(stack);
                items.set(i, ItemStack.EMPTY);
            }
        }
        setChanged();
    }

    @Override public final int getContainerSize() {
        return items.size();
    }

    @Override public final boolean isEmpty() {
        for (ItemStack stack : items) if (!stack.isEmpty()) return false;
        return true;
    }

    @Override public final ItemStack getItem(int slot) {
        return slot >= 0 && slot < items.size() ? items.get(slot) : ItemStack.EMPTY;
    }

    @Override public final ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(items, slot, amount);
        if (!removed.isEmpty()) setChanged();
        return removed;
    }

    @Override public final ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override public final void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= items.size()) return;
        if (!stack.isEmpty()) stack.setCount(Math.min(stack.getCount(), stackLimit(stack)));
        items.set(slot, stack);
        setChanged();
    }

    @Override public final void setChanged() {
        // The recipe book watches the vanilla inventory's revision, including
        // the extra ingredients contributed by fillStackedContents.
        PhysicalPlayerInventory.get(owner).setChanged();
    }

    @Override public final boolean stillValid(Player player) {
        return player == owner;
    }

    @Override public final void clearContent() {
        java.util.Collections.fill(items, ItemStack.EMPTY);
        setChanged();
    }
}
