package com.salts_inventory_update.client;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserRecipe;
import com.salts_inventory_update.api.client.recipebrowser.RecipeIngredientOptions;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecipeOptionPinTest {
    private static final RecipeBrowserEntry FIRST = new RecipeBrowserEntry("test", "item", "oak");
    private static final RecipeBrowserEntry SECOND = new RecipeBrowserEntry("test", "item", "spruce");
    private final Grid grid = new Grid();
    private final RecipeBrowserRecipe recipe = new RecipeBrowserRecipe("id", "type", null, 116, 54, "table", "layout");
    private final JeiRecipeLayoutPlacement row = new JeiRecipeLayoutPlacement(recipe, 200, 50, 0);
    private final RecipeOptionPin<Object> pin = new RecipeOptionPin<>();

    @Test void selectionRequiresTheSameChoiceOnRelease() {
        pin.open(row, grid);
        assertFalse(pin.press(0, 80, 10));
        assertTrue(pin.press(0, 10, 10));
        assertTrue(pin.captured(0));
        assertFalse(pin.captured(1));
        assertNull(pin.release(30, 10));
        assertTrue(pin.press(0, 10, 10));
        assertNull(pin.release(200, 55));
        assertTrue(pin.press(1, 30, 10));
        assertSame(SECOND, pin.release(33, 8));
        assertFalse(pin.captured(1));
        assertTrue(pin.press(0, 10, 10));
        assertSame(FIRST, pin.release(12, 8));
    }

    @Test void losingTheModifierConsumesThePendingReleaseWithoutSelection() {
        pin.open(row, grid);
        pin.press(0, 10, 10);
        grid.held = false;
        assertFalse(pin.active());
        assertTrue(pin.captured(0));
        grid.held = true;
        pin.open(row, grid);
        assertNull(pin.release(10, 10));
    }

    @Test void aMovedOrMissingRecipeCannotLeaveAFloatingGrid() {
        pin.open(row, grid);
        pin.beginFrame();
        pin.retain(List.of(new JeiRecipeLayoutPlacement(recipe, 200, 50, 0)));
        assertTrue(pin.draw(this, 10, 10));
        pin.beginFrame();
        pin.retain(List.of(new JeiRecipeLayoutPlacement(recipe, 210, 50, 0)));
        assertFalse(pin.draw(this, 10, 10));
        pin.open(row, grid);
        pin.beginFrame();
        assertFalse(pin.draw(this, 10, 10));
        assertFalse(pin.contains(10, 10));
    }

    @Test void scrollAndDragBelongToTheGridEvenWhenItOverlapsAnotherWindow() {
        pin.open(row, grid);
        assertTrue(pin.scroll(20, 10, -1));
        assertFalse(pin.scroll(90, 10, 1));
        assertEquals(-1, grid.scrolled);
        assertTrue(pin.press(0, 45, 5));
        assertTrue(pin.drag(0, 95));
        assertEquals(95, grid.dragged);
        assertNull(pin.release(10, 10));
        assertEquals(1, grid.stops);
        pin.press(0, 45, 5);
        pin.clear();
        assertNull(pin.release(45, 5));
        assertEquals(2, grid.stops);
    }

    private static final class Grid implements RecipeIngredientOptions<Object> {
        boolean held = true;
        double scrolled, dragged;
        int stops;
        public boolean held() { return held; }
        public boolean contains(double x, double y) { return x >= 0 && y >= 0 && x < 50 && y < 20; }
        public RecipeBrowserEntry ingredient(double x, double y) { return x < 20 ? FIRST : x < 40 ? SECOND : null; }
        public void draw(Object graphics, int x, int y) {}
        public void scroll(double delta) { scrolled += delta; }
        public boolean startDrag(double x, double y) { return x >= 40; }
        public void drag(double y) { dragged = y; }
        public void stopDrag() { stops++; }
    }
}
