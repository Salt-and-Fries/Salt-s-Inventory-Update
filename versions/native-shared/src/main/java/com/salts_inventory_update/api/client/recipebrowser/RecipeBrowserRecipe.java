package com.salts_inventory_update.api.client.recipebrowser;

import java.util.List;
import org.jspecify.annotations.Nullable;

public record RecipeBrowserRecipe(String uid, String categoryUid, @Nullable String recipeId, int width, int height,
                                  Object recipe, Object layout, List<RecipeBrowserAccess.RecipeButton> buttons) {
    public RecipeBrowserRecipe {
        buttons = List.copyOf(buttons);
    }

    public RecipeBrowserRecipe(String uid, String categoryUid, @Nullable String recipeId, int width, int height,
                               Object recipe, Object layout) {
        this(uid, categoryUid, recipeId, width, height, recipe, layout, List.of());
    }
}
