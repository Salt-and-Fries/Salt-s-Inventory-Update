package com.salts_inventory_update.compat.titanium;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class SushiLayoutTest {
    @Test void onlyTheFourOpeningTilesMatch() {
        var root = "com.buuz135.sushigocrafting.tile.machinery.";
        assertEquals(SushiDevice.ROLLER, SushiDevice.find(root + "RollerTile"));
        assertEquals(SushiDevice.COOLER, SushiDevice.find(root + "CoolerBoxTile"));
        assertEquals(SushiDevice.BARREL, SushiDevice.find(root + "FermentationBarrelTile"));
        assertEquals(SushiDevice.COOKER, SushiDevice.find(root + "RiceCookerTile"));
        assertNull(SushiDevice.find(root + "CuttingBoardTile"));
        assertNull(SushiDevice.find("other.mod.RollerTile"));
    }

    @Test void foodStripAndCondimentsRemainInteractivePastTheHeading() {
        for (int index = 0; index < 6; ++index) keep(SushiDevice.ROLLER, -20, 10 + index * 20);
        keep(SushiDevice.ROLLER, 148, 20);
        keep(SushiDevice.ROLLER, 129, 75);
        keep(SushiDevice.ROLLER, 147, 75);
        for (var machine : SushiDevice.values()) {
            assertTrue(SushiLayout.compose(machine).placements(new DesktopWindowBounds(7, 101, 18, 18)).isEmpty());
        }
    }

    @Test void originalWellsAndTanksRemainWhole() {
        for (int i = 0; i < 20; ++i) keep(SushiDevice.COOLER, 43 + i % 5 * 18, 19 + i / 5 * 18);
        keep(SushiDevice.COOKER, 19, 37);
        keep(SushiDevice.COOKER, 68, 27);
        keep(SushiDevice.COOKER, 68, 66);
        keep(SushiDevice.COOKER, 133, 47);
        keep(SushiDevice.BARREL, 29, 47);
        keep(SushiDevice.BARREL, 59, 46);
        keep(SushiDevice.BARREL, 129, 47);
    }

    private static void keep(SushiDevice device, int x, int y) {
        var layout = SushiLayout.compose(device);
        var result = layout.placements(new DesktopWindowBounds(x, y, 18, 18));
        assertEquals(1, result.size());
        var box = result.get(0).bounds();
        var hit = layout.sourceAt(box.x() + 9, box.y() + 9).orElseThrow();
        assertEquals(x + 9, hit.x());
        assertEquals(y + 9, hit.y());
    }
}
