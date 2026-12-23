package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.mixin.client.AutomaticRecipeScreenAccessor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;

/** Resolve a screen's own recipe book during init. Modded screens implementing the vanilla listener
 * directly can attach the book as a child without inheriting AbstractRecipeBookScreen. Leave ambiguous
 * cases entirely native so the host never hides a component it cannot present. */
final class AutomaticRecipeBooks {
    private AutomaticRecipeBooks() {}

    static RecipeBookComponent<?> find(AbstractContainerScreen<?> screen) {
        if (screen instanceof AutomaticRecipeScreenAccessor access) return access.salts_inventory_update$recipeBook();
        if (!(screen instanceof RecipeUpdateListener)) return null;
        RecipeBookComponent<?> result = null;
        for (var child : screen.children()) {
            if (child instanceof RecipeBookComponent<?> component) {
                if (result != null) return null;
                result = component;
            }
        }
        return result;
    }
}
