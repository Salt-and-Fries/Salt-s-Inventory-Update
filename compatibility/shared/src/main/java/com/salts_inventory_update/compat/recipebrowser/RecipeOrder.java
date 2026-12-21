package com.salts_inventory_update.compat.recipebrowser;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserRecipe;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserSortStage;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferPlan;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/** Stable desktop priority order shared by providers with item-based sorting. */
public final class RecipeOrder {
    private RecipeOrder() {}

    public static void sort(List<RecipeBrowserRecipe> recipes, RecipeBrowserAccess provider,
            Function<RecipeBrowserRecipe, List<List<ItemStack>>> inputs) {
        if (recipes.size() < 2) return;
        boolean bookmarked = provider.isRecipeSortStageEnabled(RecipeBrowserSortStage.BOOKMARKED);
        boolean craftable = provider.isRecipeSortStageEnabled(RecipeBrowserSortStage.CRAFTABLE);
        if (!bookmarked && !craftable) return;
        var available = new ArrayList<ItemStack>();
        var player = Minecraft.getInstance().player;
        if (craftable && player != null) {
            var inventory = player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty()) available.add(stack);
            }
        }
        prioritize(recipes, recipe -> bookmarked && provider.isRecipeBookmarked(recipe),
            recipe -> !available.isEmpty() && RecipeBrowserTransferPlan.canSupplyInputs(available, inputs.apply(recipe)));
    }

    /** Compute each expensive provider answer just once, preserving encounter order within each tier. */
    static <T> void prioritize(List<T> recipes, Predicate<T> bookmarked, Predicate<T> craftable) {
        List<List<T>> tiers = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        for (T recipe : recipes) {
            int rank = (bookmarked.test(recipe) ? 0 : 2) + (craftable.test(recipe) ? 0 : 1);
            tiers.get(rank).add(recipe);
        }
        int output = 0;
        for (List<T> tier : tiers) {
            for (T recipe : tier) recipes.set(output++, recipe);
        }
    }
}
