package com.salts_inventory_update.compat.nativewindows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.salts_inventory_update.api.client.desktop.DesktopHudLayout;
import org.junit.jupiter.api.Test;

final class AuraCachePlacementTest {
    private static final DesktopHudLayout STANDARD = DesktopHudLayout.standard(640, 450, 11);

    @Test void emptyCellGetsTheSameClearanceAsAnEquippedOffhand() {
        assertEquals(new AuraCachePlacement(118, 442), AuraCachePlacement.resolve(STANDARD, 640, 147, 442));
        assertNull(AuraCachePlacement.resolve(STANDARD, 640, 118, 442));
    }

    @Test void rightSideRaisedAndHiddenOffhandsLeaveNativeCoordinatesAlone() {
        assertNull(AuraCachePlacement.resolve(STANDARD, 640, 413, 442));
        assertNull(AuraCachePlacement.resolve(STANDARD.translated(0, -48), 640, 147, 442));
        assertNull(AuraCachePlacement.resolve(STANDARD.mapSlots(s -> s.withVisibility(false)), 640, 147, 442));
    }

    @Test void narrowViewportsKeepTheLabelAndBarOnScreen() {
        assertEquals(new AuraCachePlacement(0, 176),
                AuraCachePlacement.resolve(DesktopHudLayout.standard(320, 240, 11), 320, -13, 232));
    }
}
