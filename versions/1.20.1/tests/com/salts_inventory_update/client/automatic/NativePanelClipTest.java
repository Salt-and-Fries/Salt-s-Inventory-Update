package com.salts_inventory_update.client.automatic;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NativePanelClipTest {
    @Test void translatedPanelUsesCaptureHeightAndIncludesExteriorContent() {
        // A 176x166 plate with a left attachment extending the buffer by 23.
        var panel = new ScreenRectangle(7 + 23, 7, 162, 72);
        assertEquals(new NativePanelClip(60, 174, 324, 144), NativePanelClip.resolve(panel, 332, 2));
        assertEquals(new NativePanelClip(90, 261, 486, 216), NativePanelClip.resolve(panel, 498, 3));
    }

    @Test void fractionalCaptureKeepsNegativeEdgesAndRoundsSizeOutwards() {
        var panel = new ScreenRectangle(-1, 4, 5, 7);
        assertEquals(new NativePanelClip(-2, 83, 8, 11), NativePanelClip.resolve(panel, 100, 1.5));
    }

    @Test void ordinaryRendersHaveNoOffset() {
        assertFalse(AutomaticNativeScope.capturingFrame());
        assertEquals(0, AutomaticNativeScope.captureOffset(true));
        assertEquals(0, AutomaticNativeScope.captureOffset(false));
    }
}
