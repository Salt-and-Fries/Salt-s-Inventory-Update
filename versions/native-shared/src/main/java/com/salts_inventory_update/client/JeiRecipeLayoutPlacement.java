package com.salts_inventory_update.client;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess.RecipeButton;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserRecipe;
import org.jspecify.annotations.Nullable;

/** The two bottom positions belong to transfer and bookmark. Provider buttons stack above them. */
record JeiRecipeLayoutPlacement(RecipeBrowserRecipe recipe, int x, int y, int index) {
    private static final int SIZE = 13;
    private static final int GAP = 1;
    private static final int INSET = 4;
    static final int SIDE_WIDTH = SIZE + GAP;

    static int rowHeight(RecipeBrowserRecipe recipe) {
        int height = Math.max(1, recipe.height());
        if (recipe.buttons().isEmpty()) return height;
        return Math.max(height, INSET + (recipe.buttons().size() + 2) * SIDE_WIDTH - GAP);
    }

    JeiRecipeButtonRect sideButton(int fromBottom) {
        int left = x + Math.max(1, recipe.width()) + GAP;
        int bottom = y + (Math.max(1, recipe.height()) + rowHeight(recipe) + 1) / 2;
        return new JeiRecipeButtonRect(left, bottom - INSET - SIZE - fromBottom * SIDE_WIDTH, SIZE, SIZE);
    }

    boolean containsSide(double mouseX, double mouseY) {
        var bottom = sideButton(0);
        return mouseX >= bottom.x() && mouseX < bottom.x() + SIZE
                && mouseY >= bottom.y() - (1 + recipe.buttons().size()) * SIDE_WIDTH && mouseY < bottom.y() + SIZE;
    }

    @Nullable RecipeButton buttonAt(double mouseX, double mouseY) {
        var buttons = recipe.buttons();
        for (int i = 0; i < buttons.size(); i++) {
            var button = buttons.get(i);
            if (button.active() && sideButton(i + 2).contains(mouseX, mouseY)) return button;
        }
        return null;
    }
}
