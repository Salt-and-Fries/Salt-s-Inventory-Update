package com.salts_inventory_update.compat.nativewindows;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class OccultCapacityTest {
    @Test void grayPanelsKeepReadableCapacityLabels() {
        assertEquals(0x404040, OccultCapacity.ink(0xffc6c6c6));
        assertEquals(0x000000, OccultCapacity.ink(0xff838383));
        assertEquals(0xffffff, OccultCapacity.ink(0xff302d2a));
    }

    @Test void nativeImageSamplesAreAbgr() {
        assertEquals(0xffffff, OccultCapacity.ink(0xffff0000));
        assertEquals(0x000000, OccultCapacity.ink(0xff0000ff));
        assertEquals(0x404040, OccultCapacity.ink(0xff00ff00));
    }

    @Test void spiritNamesRespectThePanelAndKeepGoldWhenItIsLegible() {
        assertEquals(new OccultSpiritLabels.Palette(0x404040, 0x603400), OccultSpiritLabels.palette(0xffc6c6c6));
        assertEquals(new OccultSpiritLabels.Palette(0x000000, 0x000000), OccultSpiritLabels.palette(0xff838383));
        assertEquals(new OccultSpiritLabels.Palette(0xffffff, 0xffffff), OccultSpiritLabels.palette(0xff656565));
        assertEquals(new OccultSpiritLabels.Palette(0xffffff, 0xffaa00), OccultSpiritLabels.palette(0xff302d2a));
    }
}
