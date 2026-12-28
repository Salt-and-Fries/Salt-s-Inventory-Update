package com.salts_inventory_update.api.client.recipebrowser;

import org.jspecify.annotations.Nullable;

/** A provider-owned tooltip for one recipe slot. All positions are GUI screen coordinates.
 * The desktop owns input capture and drops the pin on key release, navigation or layout change. */
public interface RecipeIngredientOptions<G> {
    boolean held();
    boolean contains(double x, double y);
    @Nullable RecipeBrowserEntry ingredient(double x, double y);
    void draw(G graphics, int mouseX, int mouseY);
    void scroll(double delta);
    boolean startDrag(double x, double y);
    void drag(double y);
    void stopDrag();
}
