package com.salts_inventory_update.api.client.recipebrowser;

import com.salts_inventory_update.protocol.BoundedTransferPlanner;
import com.salts_inventory_update.protocol.DesktopProtocol;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/** Read-only supply check shared by transfer previews and recipe sorting. */
final class RecipeIngredientMatcher {
    private RecipeIngredientMatcher() {}

    private static final class Supply {
        int count;
        int remaining;
        final int id;
        // Populated only for contested, incomplete unit recipes.
        private List<Integer> assigned;
        private int visited = -1;

        Supply(int id) {
            this.id = id;
        }
    }

    static <T, K> List<Integer> missing(
        List<T> available, List<List<T>> inputs, Function<T, K> variant, ToIntFunction<T> quantity, boolean transfer
    ) {
        Map<K, Supply> stock = new HashMap<>();
        for (T stack : available) {
            int count = quantity.applyAsInt(stack);
            if (count <= 0) continue;
            Supply supply = stock.computeIfAbsent(variant.apply(stack), ignored -> new Supply(stock.size()));
            supply.count = (int) Math.min(Integer.MAX_VALUE, (long) supply.count + count);
            supply.remaining = supply.count;
        }

        // Consume counts once in display order. This also gives useful missing-slot
        // indicators if the full assignment fails. A failed option consumes nothing.
        List<Integer> missing = new ArrayList<>();
        boolean ambiguous = false;
        boolean units = true;
        boolean retry = inputs.size() <= DesktopProtocol.MAX_TRANSFER_REQUIREMENTS;
        for (int i = 0; i < inputs.size(); i++) {
            List<T> options = inputs.get(i);
            Supply selected = null;
            int demand = 0;
            boolean availableOption = false;
            boolean uniform = true;
            for (T option : options) {
                int amount = quantity.applyAsInt(option);
                if (amount <= 0) continue;
                units &= amount == 1;
                if (demand != 0 && demand != amount) uniform = false;
                if (selected == null) demand = amount;
                Supply supply = stock.get(variant.apply(option));
                if (supply == null || supply.count < amount) continue;
                if (availableOption) ambiguous = true;
                availableOption = true;
                if (selected == null && supply.remaining >= amount) selected = supply;
            }
            // The server expects one positive count per slot. Display-only
            // ingredients can still offer alternatives with different counts.
            if (selected == null || (transfer && !uniform)) missing.add(i);
            else selected.remaining -= demand;
            retry &= uniform && availableOption;
        }
        if (missing.isEmpty() || !ambiguous || inputs.size() > DesktopProtocol.MAX_TRANSFER_REQUIREMENTS) return missing;
        if (units) {
            // A third, unavailable ingredient must not make a broad tag consume the only
            // plank that a narrower input accepts. Match as many cells as possible even
            // when the entire recipe is impossible. Ties keep the earlier displayed cells.
            List<List<Supply>> choices = new ArrayList<>(inputs.size());
            int edges = 0;
            for (List<T> options : inputs) {
                var row = new ArrayList<Supply>();
                for (T option : options) {
                    if (quantity.applyAsInt(option) <= 0) continue;
                    Supply supply = stock.get(variant.apply(option));
                    if (supply == null || row.contains(supply)) continue;
                    if (++edges > DesktopProtocol.MAX_TRANSFER_ALTERNATIVES) return missing;
                    row.add(supply);
                }
                choices.add(row);
            }
            missing.clear();
            for (int i = 0; i < choices.size(); i++) {
                if (!assign(choices, i, i)) missing.add(i);
            }
            return missing;
        }
        if (!retry) return missing;

        // A broad ingredient may have used the only variant for a later slot.
        // Reuse the server's work-bounded planner instead of copying a whole
        // inventory at each branch of an unbounded recursive search.
        var requirements = new ArrayList<BoundedTransferPlanner.Requirement<Integer>>(inputs.size());
        Map<Integer, Integer> counts = new HashMap<>();
        int total = 0;
        for (int i = 0; i < inputs.size(); i++) {
            var alternatives = new ArrayList<Integer>();
            int amount = 0;
            for (T option : inputs.get(i)) {
                int count = quantity.applyAsInt(option);
                if (count <= 0) continue;
                Supply supply = stock.get(variant.apply(option));
                if (supply == null || supply.count < count || alternatives.contains(supply.id)) continue;
                if (alternatives.size() == DesktopProtocol.MAX_ALTERNATIVES_PER_REQUIREMENT
                        || ++total > DesktopProtocol.MAX_TRANSFER_ALTERNATIVES) return missing;
                amount = count;
                alternatives.add(supply.id);
                counts.put(supply.id, supply.count);
            }
            requirements.add(new BoundedTransferPlanner.Requirement<>(i, amount, alternatives));
        }
        var planner = new BoundedTransferPlanner<Integer>(Comparator.naturalOrder());
        return planner.planExact(counts, requirements, 1).isPresent() ? List.of() : missing;
    }

    /** Find one additional match, visiting each stock bucket at most once per request. */
    private static boolean assign(List<List<Supply>> choices, int input, int request) {
        for (Supply supply : choices.get(input)) {
            if (supply.visited == request) continue;
            supply.visited = request;
            if (supply.assigned == null) supply.assigned = new ArrayList<>();
            if (supply.assigned.size() < supply.count) {
                supply.assigned.add(input);
                return true;
            }
            for (int i = 0; i < supply.assigned.size(); i++) {
                if (assign(choices, supply.assigned.get(i), request)) {
                    supply.assigned.set(i, input);
                    return true;
                }
            }
        }
        return false;
    }
}
