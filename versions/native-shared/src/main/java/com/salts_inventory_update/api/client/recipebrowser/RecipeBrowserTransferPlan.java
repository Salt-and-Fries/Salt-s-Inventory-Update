package com.salts_inventory_update.api.client.recipebrowser;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public record RecipeBrowserTransferPlan(RecipeBrowserTransferRect button, List<Integer> recipeSlotIds,
                                        List<RecipeBrowserTransferSlot> requirements,
                                        RecipeBrowserNativeTransfer.@Nullable Action nativeAction) {
    public RecipeBrowserTransferPlan(RecipeBrowserTransferRect button, List<Integer> recipeSlotIds,
                                     List<RecipeBrowserTransferSlot> requirements) {
        this(button, recipeSlotIds, requirements, null);
    }

    public RecipeBrowserTransferPlan {
        recipeSlotIds = List.copyOf(recipeSlotIds);
        requirements = List.copyOf(requirements);
        if (nativeAction != null && (!recipeSlotIds.isEmpty() || !requirements.isEmpty())) {
            throw new IllegalArgumentException("A native transfer owns its inputs and destinations");
        }
    }

    /** Client preview only. The server still checks placement, source permissions and recipe identity. */
    public List<Integer> missingInputIndexes(List<ItemStack> available) {
        var inputs = requirements.stream().map(RecipeBrowserTransferSlot::alternatives).toList();
        return missingInputIndexes(available, inputs)
            .stream().map(index -> requirements.get(index).inputIndex()).toList();
    }

    /** Positions of unsupplied requirements, independent of any open destination menu. */
    public static List<Integer> missingInputIndexes(List<ItemStack> available, List<List<ItemStack>> inputs) {
        return RecipeIngredientMatcher.missing(available, inputs, RecipeBrowserTransferSlot.Variant::new, ItemStack::getCount, true);
    }

    /** Tests a provider's item ingredients without mutating stacks. Non-item inputs must be handled by the provider. */
    public static boolean canSupplyInputs(List<ItemStack> available, List<List<ItemStack>> inputs) {
        return !inputs.isEmpty() && RecipeIngredientMatcher.missing(
            available, inputs, RecipeBrowserTransferSlot.Variant::new, ItemStack::getCount, false
        ).isEmpty();
    }
}
