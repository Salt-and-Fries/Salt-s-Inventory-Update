package com.salts_inventory_update.client;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NativeContentPlacementTest {
    @Test void focusKeepsTheOriginalPositionAcrossIntermediateLayoutChanges() {
        var placement = new NativeContentPlacement();
        assertNull(placement.resized(267, 8, 184, 178, 24, 5, 616, 445));
        assertNull(placement.resized(24, 5, 616, 445, 24, 5, 616, 431));
        assertEquals(new DesktopWindowBounds(267, 8, 184, 178),
                placement.resized(24, 5, 616, 431, 79, 5, 184, 178));
        assertNull(placement.resized(267, 8, 184, 178, 267, 8, 180, 170));
    }

    @Test void manualMoveOrResizeCancelsTheReturn() {
        var placement = new NativeContentPlacement();
        assertNull(placement.resized(310, 212, 180, 140, 236, 210, 404, 240));
        placement.clear();
        assertNull(placement.resized(28, 14, 404, 240, 28, 14, 180, 140));
    }

    @Test void growthThatFitsAndMovementOnShrinkDoNotSetAReturnPoint() {
        var placement = new NativeContentPlacement();
        assertNull(placement.resized(92, 62, 180, 140, 92, 62, 404, 240));
        assertNull(placement.resized(92, 62, 404, 240, 102, 62, 180, 140));
        assertNull(placement.resized(102, 62, 180, 140, 102, 62, 170, 140));
    }
}
