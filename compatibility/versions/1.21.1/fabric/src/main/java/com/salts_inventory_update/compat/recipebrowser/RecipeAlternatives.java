package com.salts_inventory_update.compat.recipebrowser;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Local preview inputs for one recipe card. The wire carries only the recipe ID, so the
 * server's limit on stocked choices must never truncate the provider's tag in registry order. */
public final class RecipeAlternatives {
    private @Nullable Object generation;
    private @Nullable Map<Integer, List<ItemStack>> inputs;

    public List<ItemStack> get(Object generation, int index, Consumer<Choices> populate) {
        if (this.generation != generation || inputs == null) {
            this.generation = generation;
            inputs = new HashMap<>();
        }
        var cached = inputs.get(index);
        if (cached != null) return cached;
        var choices = new Choices();
        populate.accept(choices);
        var result = choices.entries.stream().map(choice -> choice.stack.copyWithCount(choice.count)).toList();
        inputs.put(index, result);
        return result;
    }

    public static final class Choices {
        private final LinkedHashSet<Choice> entries = new LinkedHashSet<>();

        public void add(ItemStack stack, long count) {
            if (!stack.isEmpty()) entries.add(new Choice(stack, Math.clamp(count, 1, Integer.MAX_VALUE)));
        }
    }

    private record Choice(ItemStack stack, int count) {
        @Override public boolean equals(Object other) {
            return other instanceof Choice choice && count == choice.count
                    && ItemStack.isSameItemSameComponents(stack, choice.stack);
        }

        @Override public int hashCode() {
            return 31 * ItemStack.hashItemAndComponents(stack) + count;
        }
    }
}
