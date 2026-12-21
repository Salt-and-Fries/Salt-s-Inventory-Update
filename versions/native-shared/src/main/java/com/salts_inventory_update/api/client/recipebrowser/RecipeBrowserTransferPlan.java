package com.salts_inventory_update.api.client.recipebrowser;

import java.util.List;
import net.minecraft.world.item.ItemStack;

public record RecipeBrowserTransferPlan(RecipeBrowserTransferRect button, List<Integer> recipeSlotIds, List<RecipeBrowserTransferSlot> requirements) {
    public RecipeBrowserTransferPlan {
        recipeSlotIds = List.copyOf(recipeSlotIds);
        requirements = List.copyOf(requirements);
    }

    /** Client preview only. The server still checks placement, source permissions and recipe identity. */
    public List<Integer> missingInputIndexes(List<ItemStack> available) {
        var inputs = requirements.stream().map(RecipeBrowserTransferSlot::alternatives).toList();
        return RecipeIngredientMatcher.missing(available, inputs, RecipeBrowserTransferSlot.Variant::new, ItemStack::getCount, true)
            .stream().map(index -> requirements.get(index).inputIndex()).toList();
    }

    /** Tests a provider's item ingredients without mutating stacks. Non-item inputs must be handled by the provider. */
    public static boolean canSupplyInputs(List<ItemStack> available, List<List<ItemStack>> inputs) {
        return !inputs.isEmpty() && RecipeIngredientMatcher.missing(
            available, inputs, RecipeBrowserTransferSlot.Variant::new, ItemStack::getCount, false
        ).isEmpty();
    }
}
