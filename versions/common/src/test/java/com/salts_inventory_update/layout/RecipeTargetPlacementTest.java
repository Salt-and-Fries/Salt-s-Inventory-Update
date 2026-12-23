package com.salts_inventory_update.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class RecipeTargetPlacementTest {
    private static final DesktopWindowBounds TERMINAL = new DesktopWindowBounds(196, 8, 232, 197);
    private static final DesktopWindowBounds BROWSER = new DesktopWindowBounds(396, 8, 236, 219);

    @Test void shiftsOnlyByTheMissingRightEdgeClearance() {
        int offset = RecipeTargetPlacement.offset(TERMINAL, BROWSER, 8, 8, Stream.empty());
        assertEquals(-40, offset);
        var placed = new DesktopWindowBounds(TERMINAL.x() + offset, 8, 232, 197);
        assertEquals(0, RecipeTargetPlacement.offset(placed, BROWSER, 8, 8, Stream.empty()));
    }

    @Test void keepsOriginalGeometryOnSmallDisplaysOrWhenAnotherWindowWouldBeCovered() {
        var narrow = new DesktopWindowBounds(132, 8, 236, 219);
        assertEquals(0, RecipeTargetPlacement.offset(TERMINAL, narrow, 8, 8, Stream.empty()));
        var neighbor = new DesktopWindowBounds(8, 8, 176, 87);
        assertEquals(0, RecipeTargetPlacement.offset(TERMINAL, BROWSER, 8, 8, Stream.of(neighbor)));
    }

    @Test void preservesUnobstructedTargetsAndUsesScaledGuiPixels() {
        var large = new DesktopWindowBounds(720, 8, 236, 219);
        assertEquals(0, RecipeTargetPlacement.offset(TERMINAL, large, 8, 8, Stream.empty()));
        var lower = new DesktopWindowBounds(396, 205, 236, 208);
        assertEquals(0, RecipeTargetPlacement.offset(TERMINAL, lower, 8, 8, Stream.empty()));
        var exact = new DesktopWindowBounds(248, 8, 236, 219);
        assertEquals(-188, RecipeTargetPlacement.offset(TERMINAL, exact, 8, 8, Stream.empty()));
    }

    @Test void mayUncoverExistingInventoryButNeverHideMorePixelsOrSlideTitleControlsUnderIt() {
        var inventory = new DesktopWindowBounds(232, 90, 178, 88);
        assertEquals(-40, RecipeTargetPlacement.offset(TERMINAL, BROWSER, 8, 8, Stream.of(inventory)));
        var partlyVisibleLeft = new DesktopWindowBounds(195, 90, 178, 88);
        assertEquals(0, RecipeTargetPlacement.offset(TERMINAL, BROWSER, 8, 8, Stream.of(partlyVisibleLeft)));
        var overTitle = new DesktopWindowBounds(232, 31, 178, 88);
        assertEquals(0, RecipeTargetPlacement.offset(TERMINAL, BROWSER, 8, 8, Stream.of(overTitle)));
    }
}
