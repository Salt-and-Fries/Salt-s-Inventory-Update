package com.salts_inventory_update.compat.powah;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.powah.PowahWindows.Kind;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class PowahLayoutTest {
    @ParameterizedTest
    @CsvSource({
        "REACTOR,reactor,190,107",
        "CABLE,cable,174,61",
        "ENDER_CELL,ender_cell,190,105",
        "ENERGY_CELL,energy_cell,190,82",
        "DISCHARGER,discharger,204,107",
        "ENERGY_HOPPER,energy_hopper,190,82",
        "FURNATOR,furnator,190,107",
        "MAGMATOR,magmator,190,107",
        "PLAYER_TRANSMITTER,player_transmitter,203,82",
        "SOLAR,solar,190,82",
        "THERMO,thermo,200,107"
    })
    void approvedFrameRetainsOnlyTheMachineAndItsControls(Kind kind, String menu, int width, int height) {
        assertEquals(menu, kind.path);
        var layout = PowahLayout.compose(kind, 80, atlas -> List.of());
        assertEquals(width, layout.width() + PowahLayout.INSETS.horizontal());
        assertEquals(height, layout.height() + PowahLayout.INSETS.vertical());
        assertFalse(layout.scrollable());
        assertTrue(layout.placements(new DesktopWindowBounds(7, 83, 18, 18)).isEmpty());
        assertTrue(layout.placements(new DesktopWindowBounds(8, 1000, 18, 18)).isEmpty());
        var machine = layout.regions().getFirst();
        assertFalse(machine.exterior());
        assertEquals(new DesktopWindowBounds(0, 0, kind == Kind.CABLE ? 153 : 176, height - 32),
            machine.source());
        if (kind == Kind.CABLE) {
            assertEquals(1, layout.regions().size());
            for (int x : new int[]{14, 139}) {
                var hit = layout.sourceAt(machine.x() + x, 14).orElseThrow();
                assertEquals(x, hit.x());
                assertEquals(14, hit.y());
            }
        } else {
            assertEquals(kind == Kind.REACTOR ? 4 : 3, layout.regions().size());
            assertAttachedControls(layout, width);
        }
    }

    private static void assertAttachedControls(DesktopNativeLayout layout, int width) {
        for (var point : new int[][]{{186,22},{186,10},{186,16},{192,22},{180,16},{192,16},{192,10},{182,38}}) {
            var hit = layout.exteriorSourceAt(width - 1 + point[0] - 176, 25 + point[1]).orElseThrow();
            assertEquals(point[0], hit.x());
            assertEquals(point[1], hit.y());
        }
        assertTrue(layout.exteriorSourceAt(width + 6, 25 + 29).isEmpty());
    }

    @Test void longTitleCentersTheMachineAndKeepsBothSidesAttached() {
        var layout = PowahLayout.compose(Kind.REACTOR, 242, atlas -> List.of());
        assertEquals(276, layout.width());
        assertEquals(50, layout.regions().getFirst().x());
        assertEquals(new DesktopNativeLayout.Point("native-generation-mode", -7, 14),
            layout.exteriorSourceAt(-6, 39).orElseThrow());
        assertAttachedControls(layout, 290);
    }

    @Test void highResolutionCutoutsUseNativeCoordinatesAndExcludeInput() {
        var layout = PowahLayout.compose(Kind.REACTOR, 80, atlas -> {
            if (atlas.x() != 209) return List.of();
            // Two transparent logical pixels in three consecutive rows of the reactor button.
            return atlas.cutouts(512, 512, (x, y) -> x >= 420 && x < 424 && y >= 4 && y < 10 ? 0 : -1);
        });
        var button = layout.regions().getLast();
        assertEquals(List.of(new DesktopWindowBounds(-14, 8, 2, 3)), button.cutouts());
        assertTrue(layout.exteriorSourceAt(-13, 33).isEmpty());
        assertTrue(layout.exteriorSourceAt(-12, 35).isEmpty());
        assertTrue(layout.exteriorSourceAt(-11, 33).isPresent());
        assertTrue(layout.exteriorSourceAt(-13, 36).isPresent());
    }
}
