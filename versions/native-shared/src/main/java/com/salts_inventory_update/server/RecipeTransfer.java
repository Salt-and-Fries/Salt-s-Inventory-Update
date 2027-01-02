package com.salts_inventory_update.server;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.function.ToIntBiFunction;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import com.salts_inventory_update.api.server.desktop.DesktopTransferDecision;
import com.salts_inventory_update.internal.desktop.ContextualCookingAvailability;
import com.salts_inventory_update.protocol.BoundedTransferPlanner;
import com.salts_inventory_update.protocol.DesktopProtocol;

/** Inventory simulation shared by contextual crafting and server-approved recipe transfers. */
final class RecipeTransfer {
    private RecipeTransfer() {}

    record Requirement(Slot targetSlot, List<ItemStack> alternatives) {}
    /** Storage limits apply only to displaced ingredients. The recipe grid keeps its own limits. */
    record Sources(List<Slot> slots, Collection<Slot> storage, ToIntBiFunction<Slot, ItemStack> returnCapacity) {
        Sources(List<Slot> slots, Collection<Slot> storage) {
            this(slots, storage, RecipeTransfer::capacity);
        }
    }

    static final class Simulation {
        private final Map<Slot, ItemStack> originals = new LinkedHashMap<>();
        private final Map<Slot, ItemStack> sourceStacks = new LinkedHashMap<>();
        private final Map<Slot, ItemStack> targetStacks = new LinkedHashMap<>();
        private boolean committed;

        Simulation(List<Slot> sources, List<Slot> targets) {
            snapshot(sources, sourceStacks);
            snapshot(targets, targetStacks);
        }

        private void snapshot(List<Slot> slots, Map<Slot, ItemStack> planned) {
            for (Slot slot : slots) {
                ItemStack before = slot.getItem().copy();
                originals.put(slot, before);
                planned.put(slot, before.copy());
            }
        }

        Map<Slot, ItemStack> sourceStacks() { return sourceStacks; }
        Map<Slot, ItemStack> targetStacks() { return targetStacks; }
        boolean committed() { return committed; }

        private void write(Slot slot, ItemStack stack, BiConsumer<Slot, ItemStack> writer) {
            ItemStack original = originals.get(slot);
            if (ItemStack.matches(original, stack)) return;
            if (!ItemStack.matches(original, slot.getItem())) {
                throw new IllegalStateException("Recipe transfer callback changed a pending slot");
            }
            writer.accept(slot, stack);
            if (!ItemStack.matches(stack, slot.getItem()))
                throw new IllegalStateException("Recipe transfer slot refused its planned stack");
        }

        boolean commit() {
            return commit(RecipeVariant::write);
        }

        /** A native result slot can require removal callbacks instead of a direct assignment. */
        boolean commit(BiConsumer<Slot, ItemStack> writer) {
            if (committed || !unchanged(originals)) return false;
            try {
                sourceStacks.forEach((slot, stack) -> write(slot, stack, writer));
                targetStacks.forEach((slot, stack) -> write(slot, stack, writer));
                verify(sourceStacks);
                verify(targetStacks);
                committed = true;
                return true;
            } catch (RuntimeException failure) {
                try {
                    rollback();
                } catch (RuntimeException cleanup) {
                    if (failure != cleanup) failure.addSuppressed(cleanup);
                }
                throw failure;
            }
        }

        // A stale plan performed no writes. Never restore its old snapshot over a newer inventory.
        void restore() {
            if (!committed) return;
            committed = false;
            rollback();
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

        private static RuntimeException recordFailure(@Nullable RuntimeException failure, RuntimeException cleanup) {
            if (failure == null) return cleanup;
            if (failure != cleanup) failure.addSuppressed(cleanup);
            return failure;
        }

        private void rollback() {
            RuntimeException failure = null;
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
                    failure = recordFailure(failure, cleanup);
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
                        failure = recordFailure(failure, cleanup);
                    }
                }
                verify(originals);
            } catch (RuntimeException cleanup) {
                failure = recordFailure(failure, cleanup);
            }
            if (failure != null) throw failure;
        }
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
        return simulate(player, recipeSlots, requirements, new Sources(sourceSlots, sourceSlots), maxTransfer, maximumCrafts, false);
    }

    static @Nullable Simulation simulate(Player player, List<Slot> recipeSlots, List<Requirement> requirements,
                                         Sources pool, boolean maxTransfer, int maximumCrafts) {
        return simulate(player, recipeSlots, requirements, pool, maxTransfer, maximumCrafts, false);
    }

    /** A second click adds one more batch. A partial grid can itself supply the missing cells. */
    static @Nullable Simulation crafting(Player player, List<Slot> grid, List<Requirement> requirements,
                                        Sources sources, boolean maximum, boolean gridMatches) {
        int limit = DesktopProtocol.MAX_TRANSFER_CRAFTS;
        if (!maximum) {
            int present = gridMatches ? grid.stream().filter(Slot::hasItem)
                .mapToInt(slot -> slot.getItem().getCount()).min().orElse(0) : 0;
            if (present < limit) limit = present + 1;
        }
        Simulation plan = simulate(player, grid, requirements, sources, true, limit);
        int staged = batches(plan, requirements);
        if (staged >= limit || grid.stream().noneMatch(Slot::hasItem)) return plan;
        // Even a complete recipe can be unbalanced. Prefer leaving stacks in place on a tie.
        Simulation balanced = simulate(player, grid, requirements, sources, true, limit, true);
        return batches(balanced, requirements) > staged ? balanced : plan;
    }

    private static int batches(@Nullable Simulation plan, List<Requirement> requirements) {
        if (plan == null) return 0;
        int count = Integer.MAX_VALUE;
        for (Requirement input : requirements) {
            count = Math.min(count, plan.targetStacks().get(input.targetSlot()).getCount() / input.alternatives().get(0).getCount());
        }
        return count;
    }

    private static @Nullable Simulation simulate(Player player, List<Slot> recipeSlots, List<Requirement> requirements,
                                                 Sources pool, boolean maxTransfer, int maximumCrafts,
                                                 boolean redistributeGrid) {
        if (maximumCrafts < 1 || maximumCrafts > DesktopProtocol.MAX_TRANSFER_CRAFTS
            || requirements.isEmpty() || requirements.size() > DesktopProtocol.MAX_TRANSFER_REQUIREMENTS) return null;

        List<Slot> sourceSlots = pool.slots();
        var simulation = new Simulation(sourceSlots, recipeSlots);
        if (simulation.originals.size() != sourceSlots.size() + recipeSlots.size()) return null;
        var sources = simulation.sourceStacks();
        var targets = simulation.targetStacks();
        Map<Slot, Requirement> bySlot = new HashMap<>();
        for (Requirement requirement : requirements) {
            Slot target = requirement.targetSlot();
            if (!targets.containsKey(target) || bySlot.put(target, requirement) != null) return null;
        }

        boolean clearGrid = redistributeGrid;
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
        // Reserve the displaced grid in the simulation until allocation has freed storage.
        // Requiring empty storage up front rejects swaps and even pure grid rearrangements.
        List<ItemStack> displaced = new ArrayList<>();
        if (clearGrid) {
            if (!sources.keySet().containsAll(pool.storage())) return null;
            for (Slot slot : recipeSlots) {
                ItemStack stack = targets.put(slot, ItemStack.EMPTY);
                if (!stack.isEmpty()) displaced.add(stack);
            }
        }

        List<ItemStack> available = new ArrayList<>(displaced.size() + sources.size());
        available.addAll(displaced);
        if (redistributeGrid && !displaced.isEmpty()) {
            // The ordinary pass keeps source priority. On retry, free as many return slots as
            // possible by taking the smallest stored stacks before larger ones and work inputs.
            var storage = new HashSet<>(pool.storage());
            sourceSlots.stream().sorted(Comparator.comparingInt(slot ->
                storage.contains(slot) ? sources.get(slot).getCount() : Integer.MAX_VALUE))
                .map(sources::get).forEach(available::add);
        } else {
            available.addAll(sources.values());
        }
        Map<RecipeVariant, Integer> supply = new LinkedHashMap<>();
        for (ItemStack stack : available) {
            if (stack.isEmpty()) continue;
            RecipeVariant key = new RecipeVariant(stack);
            long count = (long) supply.getOrDefault(key, 0) + stack.getCount();
            // Several upgraded stores can exceed one int. Only the planner's availability
            // estimate saturates. Consumption still operates on the exact per-slot copies.
            supply.put(key, (int) Math.min(Integer.MAX_VALUE, count));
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
            if (!consume(available, selected.getKey(), selected.getValue())) return null;
            int count = targets.get(slot).getCount() + selected.getValue();
            ItemStack result = selected.getKey().withCount(count);
            if (count > capacity(slot, result) || !slot.mayPlace(result)) return null;
            targets.put(slot, result);
        }
        for (ItemStack stack : displaced) {
            if (!insert(pool.storage(), sources, stack, pool.returnCapacity())) return null;
        }
        return simulation;
    }

    private static int capacity(Slot slot, ItemStack stack) {
        return Math.min(stack.getMaxStackSize(), slot.getMaxStackSize(stack));
    }

    /** Reserve the exact input and fuel chosen by the same allocator used by the recipe preview. */
    static @Nullable Simulation cook(List<Slot> sources, Slot input, Slot fuel, boolean addInput, boolean needsFuel,
                                     Predicate<ItemStack> ingredient, Predicate<ItemStack> combustible) {
        var placement = new Simulation(sources, List.of(input, fuel));
        if (placement.originals.size() != sources.size() + 2) return null;
        var targets = placement.targetStacks();
        ItemStack current = targets.get(input);
        if (needsFuel && !targets.get(fuel).isEmpty()) return null;
        Predicate<ItemStack> acceptsFuel = stack -> needsFuel && combustible.test(stack)
            && ContextualCookingAvailability.acceptsOne(fuel, stack, 0);
        if (!addInput) {
            if (current.isEmpty()) return null;
            if (!needsFuel) return placement;
            for (ItemStack stack : placement.sourceStacks().values()) {
                if (stack.isEmpty() || !acceptsFuel.test(stack)) continue;
                targets.put(fuel, stack.copyWithCount(1));
                stack.shrink(1);
                return placement;
            }
            return null;
        }

        var available = new ArrayList<>(placement.sourceStacks().values());
        var allocation = ContextualCookingAvailability.allocate(available,
            stack -> ingredient.test(stack) && (current.isEmpty() || RecipeVariant.same(current, stack))
                && ContextualCookingAvailability.acceptsOne(input, stack, current.getCount()),
            acceptsFuel, needsFuel);
        if (!allocation.ready()) return null;
        ItemStack chosen = available.get(allocation.inputIndex());
        targets.put(input, chosen.copyWithCount(current.getCount() + 1));
        chosen.shrink(1);
        if (needsFuel) {
            ItemStack selectedFuel = available.get(allocation.fuelIndex());
            targets.put(fuel, selectedFuel.copyWithCount(1));
            selectedFuel.shrink(1);
        }
        return placement;
    }

    private static boolean consume(List<ItemStack> sourceStacks, RecipeVariant variant, int amount) {
        if (amount <= 0) {
            return amount == 0;
        }
        int remaining = amount;
        for (ItemStack stack : sourceStacks) {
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
        return insert(sourceSlots, sourceStacks, moving, RecipeTransfer::capacity);
    }

    static boolean insert(Iterable<Slot> sourceSlots, Map<Slot, ItemStack> sourceStacks, ItemStack moving,
                          ToIntBiFunction<Slot, ItemStack> capacity) {
        if (moving.isEmpty()) {
            return true;
        }

        if (moving.isStackable()) {
            for (Slot slot : sourceSlots) {
                if (moving.isEmpty()) {
                    return true;
                }
                ItemStack existing = sourceStacks.getOrDefault(slot, ItemStack.EMPTY);
                if (existing.isEmpty() || !RecipeVariant.same(existing, moving)) continue;
                int moved = Math.min(moving.getCount(), Math.max(0, capacity.applyAsInt(slot, existing) - existing.getCount()));
                if (moved <= 0) continue;
                ItemStack merged = existing.copyWithCount(existing.getCount() + moved);
                if (!slot.mayPlace(merged) || merged.getCount() > capacity.applyAsInt(slot, merged)) continue;
                sourceStacks.put(slot, merged);
                moving.shrink(moved);
            }
        }

        for (Slot slot : sourceSlots) {
            if (moving.isEmpty()) {
                return true;
            }
            ItemStack existing = sourceStacks.getOrDefault(slot, ItemStack.EMPTY);
            if (!existing.isEmpty()) continue;
            int moved = Math.min(moving.getCount(), capacity.applyAsInt(slot, moving));
            if (moved <= 0) continue;
            ItemStack inserted = moving.copyWithCount(moved);
            if (!slot.mayPlace(inserted) || inserted.getCount() > capacity.applyAsInt(slot, inserted)) continue;
            sourceStacks.put(slot, inserted);
            moving.shrink(moved);
        }
        return moving.isEmpty();
    }
}
