package com.salts_inventory_update.controlify.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class WindowPlacementTest {
    @Test void fractionalSlotCentersMapBackToTheSameNativePointDuringAnimation() {
        var placement = new WindowPlacement(41.25, -8.5, 0.75, 0.8, 0);
        double x = placement.screenX(19.5, -12);
        double y = placement.screenY(72.5, 46);
        assertEquals(64.875, x);
        assertEquals(11.375, y);
        assertEquals(19.5, placement.nativeX(x, -12));
        assertEquals(72.5, placement.nativeY(y, 46));
    }
}
