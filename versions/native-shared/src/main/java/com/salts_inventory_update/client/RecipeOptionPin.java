package com.salts_inventory_update.client;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import com.salts_inventory_update.api.client.recipebrowser.RecipeIngredientOptions;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** One pin per workspace. A visible grid can extend well outside the recipe window. */
final class RecipeOptionPin<G> {
    private @Nullable JeiRecipeLayoutPlacement source;
    private @Nullable RecipeIngredientOptions<G> options;
    private boolean visible;
    private int pressed = -1;
    private @Nullable RecipeBrowserEntry pressedChoice;
    private boolean scrolling;

    void beginFrame() { visible = false; }

    void retain(List<JeiRecipeLayoutPlacement> rows) {
        if (source == null) return;
        for (var row : rows) {
            if (row.recipe() == source.recipe() && row.x() == source.x() && row.y() == source.y()) {
                visible = true;
                return;
            }
        }
        clear();
    }

    void open(JeiRecipeLayoutPlacement row, @Nullable RecipeIngredientOptions<G> grid) {
        if (grid == null) return;
        source = row;
        options = grid;
        visible = true;
    }

    void clear() {
        if (options != null && scrolling) options.stopDrag();
        scrolling = false;
        options = null;
        pressedChoice = null;
        source = null;
        // Still consume a matching release when the modifier was released first.
    }

    void reset() {
        clear();
        pressed = -1;
    }

    boolean active() {
        if (options != null && !options.held()) clear();
        return options != null;
    }

    boolean contains(double x, double y) {
        return active() && options.contains(x, y);
    }

    @Nullable RecipeBrowserEntry ingredient(double x, double y) {
        return options == null ? null : options.ingredient(x, y);
    }

    boolean draw(G graphics, int x, int y) {
        if (!visible) clear();
        if (!active()) return false;
        options.draw(graphics, x, y);
        return true;
    }

    boolean press(int button, double x, double y) {
        if (!contains(x, y)) return false;
        if (pressed >= 0 || (button != 0 && button != 1)) return true;
        pressed = button;
        scrolling = button == 0 && options.startDrag(x, y);
        pressedChoice = scrolling ? null : ingredient(x, y);
        return true;
    }

    boolean drag(int button, double y) {
        if (pressed != button) return false;
        if (active() && scrolling) options.drag(y);
        return true;
    }

    boolean captured(int button) { return pressed == button; }

    @Nullable RecipeBrowserEntry release(double x, double y) {
        RecipeBrowserEntry target = pressedChoice;
        pressedChoice = null;
        if (options != null && scrolling) options.stopDrag();
        scrolling = false;
        pressed = -1;
        return target != null && contains(x, y) && target.equals(ingredient(x, y)) ? target : null;
    }

    boolean scroll(double x, double y, double delta) {
        if (!contains(x, y)) return false;
        options.scroll(delta);
        return true;
    }
}
