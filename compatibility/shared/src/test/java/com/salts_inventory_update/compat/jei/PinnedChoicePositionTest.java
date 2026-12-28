package com.salts_inventory_update.compat.jei;

import org.joml.Vector2i;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PinnedChoicePositionTest {
    @Test
    void panelOnEitherEdgeLeavesTheChoicesVisible() {
        assertEquals(new Vector2i(96, 6),
                new PinnedChoicePosition(10, 5, 80, 45).positionTooltip(320, 180, 34, 10, 70, 42));
        assertEquals(new Vector2i(154, 132),
                new PinnedChoicePosition(230, 130, 80, 45).positionTooltip(320, 180, 254, 161, 70, 42));
    }

    @Test
    void wideGridsUseFreeVerticalSpaceAndClampHorizontally() {
        assertEquals(new Vector2i(6, 86),
                new PinnedChoicePosition(10, 10, 180, 70).positionTooltip(200, 160, 18, 53, 110, 54));
        assertEquals(new Vector2i(84, 20),
                new PinnedChoicePosition(10, 80, 180, 70).positionTooltip(200, 160, 178, 91, 110, 54));
    }

    @Test
    void constrainedScreensKeepBothDescriptionsOnScreenAndTheHoveredCellClear() {
        var grid = new PinnedChoicePosition(10, 15, 140, 70);
        assertEquals(new Vector2i(25, 52), grid.positionTooltip(160, 100, 80, 19, 110, 42));
        assertEquals(new Vector2i(25, 6), grid.positionTooltip(160, 100, 80, 80, 110, 42));
    }
}
