package com.salts_inventory_update.compat.nativewindows;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CoilRangeTest {
    private static final Object[] AXES = {3, 1, 5};

    @Test void replacesOnlyTheRepeatedDimensions() {
        assertEquals("Alcance (3x1x5 Blocos)", CoilRange.dimensions("Alcance (%1$sx%1$sx%1$s Blocos)", AXES));
        assertEquals("范围（3x1x5 方块）", CoilRange.dimensions("范围（%1$sx%1$sx%1$s 方块）", AXES));
    }

    @Test void respectsCustomLabelsAndCorrectedTranslations() {
        assertNull(CoilRange.dimensions("Radius %1$s", AXES));
        assertNull(CoilRange.dimensions("%1$sx%2$sx%3$s", AXES));
        assertNull(CoilRange.dimensions("X=%1$s, Y=%2$s, Z=%3$s", AXES));
        assertNull(CoilRange.dimensions("%1$sx%1$sx%1$s / %2$s", AXES));
    }
}
