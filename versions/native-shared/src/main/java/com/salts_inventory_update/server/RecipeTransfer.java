package com.salts_inventory_update.server;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import com.salts_inventory_update.api.server.desktop.DesktopTransferDecision;
import com.salts_inventory_update.protocol.BoundedTransferPlanner;
import com.salts_inventory_update.protocol.DesktopProtocol;

/** Inventory simulation shared by contextual crafting and server-approved recipe transfers. */
final class RecipeTransfer {
    private RecipeTransfer() {}

    record Requirement(Slot targetSlot, List<ItemStack> alternatives) {}

    record Simulation(Map<Slot, ItemStack> sourceStacks, Map<Slot, ItemStack> targetStacks,
                      Map<Slot, ItemStack> originals) {
        Simulation(Map<Slot, ItemStack> sources, Map<Slot, ItemStack> targets) {
            this(sources, targets, snapshot(sources.keySet(), targets.keySet()));
        }

        // Contextual crafting owns a larger transaction that includes result extraction.
        void apply() {
            verify(originals);
            writeStacks();
        }

        private void writeStacks() {
            sourceStacks.forEach(this::write);
            targetStacks.forEach(this::write);
            verify(sourceStacks);
            verify(targetStacks);
        }

        private void write(Slot slot, ItemStack stack) {
            ItemStack original = originals.get(slot);
            if (ItemStack.matches(original, stack)) return;
            if (!ItemStack.matches(original, slot.getItem())) {
                throw new IllegalStateException("Recipe transfer callback changed a pending slot");
            }
            RecipeVariant.write(slot, stack);
        }

        boolean commit() {
            if (!unchanged(originals)) return false;
            try {
                writeStacks();
                return true;
            } catch (RuntimeException failure) {
                rollback(failure);
                throw failure;
            }
        }

        private static boolean unchanged(Map<Slot, ItemStack> stacks) {
            for (var entry : stacks.entrySet()) {
                if (!ItemStack.matches(entry.getValue(), entry.getKey().getItem())) return false;
            }
            return true;
        }

        private static void verify(Map<Slot, ItemStack> stacks) {
            if (!unchanged(stacks)) throw new IllegalStateException("Recipe transfer slot changed unexpectedly");
        }

        private void rollback(RuntimeException failure) {
            // A grid replacement can move items in both directions. Remove all extra
            // items before replenishing any depleted slot, including on failed writes.
            for (var entry : originals.entrySet()) {
                try {
                    Slot slot = entry.getKey();
                    ItemStack before = entry.getValue();
                    ItemStack current = slot.getItem();
                    if (current.isEmpty()) continue;
                    if (before.isEmpty() || !RecipeVariant.same(before, current)) {
                        RecipeVariant.write(slot, ItemStack.EMPTY);
                    } else if (current.getCount() > before.getCount()) {
                        RecipeVariant.write(slot, before);
                    }
                } catch (RuntimeException cleanup) {
                    if (cleanup != failure) failure.addSuppressed(cleanup);
                }
            }
            try {
                // If a slot refuses removal, only restore units actually missing from
                // the transaction. Other ingredient variants can still recover fully.
                Map<RecipeVariant, Long> missing = new HashMap<>();
                for (var entry : originals.entrySet()) {
                    ItemStack current = entry.getKey().getItem();
                    ItemStack before = entry.getValue();
                    if (!before.isEmpty()) missing.merge(new RecipeVariant(before), (long) before.getCount(), Long::sum);
                    if (!current.isEmpty()) missing.merge(new RecipeVariant(current), -(long) current.getCount(), Long::sum);
                }
                for (var entry : originals.entrySet()) {
                    try {
                        ItemStack before = entry.getValue();
                        ItemStack current = entry.getKey().getItem();
                        if (before.isEmpty() || (!current.isEmpty() && !RecipeVariant.same(before, current))) continue;
                        RecipeVariant variant = new RecipeVariant(before);
                        long available = missing.getOrDefault(variant, 0L);
                        if (available <= 0) continue;
                        int amount = (int) Math.min(available, before.getCount() - current.getCount());
                        if (amount <= 0) continue;
                        missing.put(variant, available - amount);
                        RecipeVariant.write(entry.getKey(), before.copyWithCount(current.getCount() + amount));
                    } catch (RuntimeException cleanup) {
                        if (cleanup != failure) failure.addSuppressed(cleanup);
                    }
                }
                verify(originals);
            } catch (RuntimeException cleanup) {
                if (cleanup != failure) failure.addSuppressed(cleanup);
            }
        }
    }

    private static Map<Slot, ItemStack> snapshot(Iterable<Slot> sources, Iterable<Slot> targets) {
        Map<Slot, ItemStack> originals = new LinkedHashMap<>();
        for (Slot slot : sources) originals.put(slot, slot.getItem().copy());
        for (Slot slot : targets) originals.put(slot, slot.getItem().copy());
        return originals;
    }

    static @Nullable List<Requirement> resolve(AbstractContainerMenu menu, DesktopTransferDecision decision) {
        // An allowed decision already guarantees distinct targets inside the approved destination set.
        List<Requirement> resolved = new ArrayList<>(decision.requirements().size());
        for (var requirement : decision.requirements()) {
            if (requirement.targetSlotId() >= menu.slots.size()) return null;
            Slot slot = menu.slots.get(requirement.targetSlotId());
            List<ItemStack> alternatives = requirement.alternatives().stream()
                .filter(stack -> !stack.isEmpty())
                .map(stack -> stack.copyWithCount(requirement.count()))
                .toList();
            if (alternatives.isEmpty()) return null;
            resolved.add(new Requirement(slot, alternatives));
        }
        return resolved;
    }

    static @Nullable Simulation simulate(Player player, List<Slot> recipeSlots, List<Requirement> requirements,
                                         List<Slot> sourceSlots, boolean maxTransfer, int maximumCrafts) {
        if (maximumCrafts < 1 || maximumCrafts > DesktopProtocol.MAX_TRANSFER_CRAFTS
            || requirements.isEmpty() || requirements.size() > DesktopProtocol.MAX_TRANSFER_REQUIREMENTS) return null;

        Map<Slot, ItemStack> originals = snapshot(sourceSlots, recipeSlots);
        if (originals.size() != sourceSlots.size() + recipeSlots.size()) return null;
        Map<Slot, ItemStack> sources = new LinkedHashMap<>();
        for (Slot slot : sourceSlots) sources.put(slot, originals.get(slot).copy());
        Map<Slot, ItemStack> targets = new LinkedHashMap<>();
        for (Slot slot : recipeSlots) targets.put(slot, originals.get(slot).copy());
        Map<Slot, Requirement> bySlot = new HashMap<>();
        for (Requirement requirement : requirements) {
            Slot target = requirement.targetSlot();
            if (!targets.containsKey(target) || bySlot.put(target, requirement) != null) return null;
        }

        boolean clearGrid = false;
        for (Slot slot : recipeSlots) {
            ItemStack stack = targets.get(slot);
            if (stack.isEmpty()) continue;
            if (!slot.mayPickup(player)) return null;
            Requirement requirement = bySlot.get(slot);
            if (requirement == null || !slot.mayPlace(stack) || stack.getCount() > capacity(slot, stack)
                || requirement.alternatives().stream().noneMatch(item -> RecipeVariant.same(item, stack))) {
                clearGrid = true;
            }
        }
        if (clearGrid) {
            for (Slot slot : recipeSlots) {
                ItemStack moving = targets.put(slot, ItemStack.EMPTY);
                if (!insert(sourceSlots, sources, moving)) return null;
            }
        }

        Map<RecipeVariant, Integer> supply = new LinkedHashMap<>();
        for (ItemStack stack : sources.values()) {
            if (stack.isEmpty()) continue;
            RecipeVariant key = new RecipeVariant(stack);
            long count = (long) supply.getOrDefault(key, 0) + stack.getCount();
            if (count > Integer.MAX_VALUE) return null;
            supply.put(key, (int) count);
        }

        int totalAlternatives = 0;
        List<BoundedTransferPlanner.Requirement<RecipeVariant>> inputs = new ArrayList<>(requirements.size());
        for (Requirement requirement : requirements) {
            Slot slot = requirement.targetSlot();
            List<ItemStack> alternatives = requirement.alternatives();
            if (alternatives.isEmpty()) return null;
            ItemStack existing = targets.get(slot);
            int units = alternatives.get(0).getCount();
            Map<RecipeVariant, Integer> limits = new LinkedHashMap<>();
            int largest = 0;
            for (ItemStack alternative : alternatives) {
                if (alternative.isEmpty() || alternative.getCount() != units) return null;
                if (!existing.isEmpty() && !RecipeVariant.same(existing, alternative)) continue;
                int limit = capacity(slot, alternative);
                if (limit < units || !slot.mayPlace(alternative)) continue;
                limits.put(new RecipeVariant(alternative), limit);
                if (limits.size() > DesktopProtocol.MAX_ALTERNATIVES_PER_REQUIREMENT) return null;
                largest = Math.max(largest, limit);
            }
            totalAlternatives += limits.size();
            if (limits.isEmpty() || totalAlternatives > DesktopProtocol.MAX_TRANSFER_ALTERNATIVES) return null;
            maximumCrafts = Math.min(maximumCrafts, largest / units);
            inputs.add(new BoundedTransferPlanner.Requirement<>(
                inputs.size(), units, existing.getCount(), List.copyOf(limits.keySet()), limits));
        }

        var planner = new BoundedTransferPlanner<>(RecipeVariant.COMPARATOR);
        var plan = maxTransfer ? planner.planMaximum(supply, inputs, maximumCrafts) : planner.planExact(supply, inputs, 1);
        if (plan.isEmpty()) return null;
        for (var allocation : plan.get().allocations()) {
            if (allocation.units().size() != 1) return null;
            Slot slot = requirements.get(allocation.targetId()).targetSlot();
            var selected = allocation.units().entrySet().iterator().next();
            if (!consume(sources, selected.getKey(), selected.getValue())) return null;
            int count = targets.get(slot).getCount() + selected.getValue();
            ItemStack result = selected.getKey().withCount(count);
            if (count > capacity(slot, result) || !slot.mayPlace(result)) return null;
            targets.put(slot, result);
        }
        return new Simulation(sources, targets, originals);
    }

    private static int capacity(Slot slot, ItemStack stack) {
        return Math.min(stack.getMaxStackSize(), slot.getMaxStackSize(stack));
    }

    static boolean consume(Map<Slot, ItemStack> sourceStacks, RecipeVariant variant, int amount) {
        if (amount <= 0) {
            return amount == 0;
        }
        int remaining = amount;
        for (ItemStack stack : sourceStacks.values()) {
            if (stack.isEmpty() || !variant.matches(stack)) {
                continue;
            }
            int consumed = Math.min(stack.getCount(), remaining);
            stack.shrink(consumed);
            remaining -= consumed;
            if (remaining == 0) {
                return true;
            }
        }
        return false;
    }

    static boolean insert(List<Slot> sourceSlots, Map<Slot, ItemStack> sourceStacks, ItemStack moving) {
        if (moving.isEmpty()) {
            return true;
        }

        if (moving.isStackable()) {
            for (Slot slot : sourceSlots) {
                if (moving.isEmpty()) {
                    return true;
                }
                ItemStack existing = sourceStacks.getOrDefault(slot, ItemStack.EMPTY);
                if (existing.isEmpty() || !RecipeVariant.same(existing, moving) || !slot.mayPlace(moving)) {
                    continue;
                }
                int limit = Math.min(existing.getMaxStackSize(), slot.getMaxStackSize(existing));
                int moved = Math.min(moving.getCount(), Math.max(0, limit - existing.getCount()));
                if (moved <= 0) {
                    continue;
                }
                existing.grow(moved);
                moving.shrink(moved);
            }
        }

        for (Slot slot : sourceSlots) {
            if (moving.isEmpty()) {
                return true;
            }
            ItemStack existing = sourceStacks.getOrDefault(slot, ItemStack.EMPTY);
            if (!existing.isEmpty() || !slot.mayPlace(moving)) {
                continue;
            }
            int moved = Math.min(moving.getCount(), Math.min(moving.getMaxStackSize(), slot.getMaxStackSize(moving)));
            if (moved <= 0) {
                continue;
            }
            sourceStacks.put(slot, moving.copyWithCount(moved));
            moving.shrink(moved);
        }
        return moving.isEmpty();
    }
}
