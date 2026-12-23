package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class QuarryWindowsTest {
    private static void retain(String name, int x, int y, int width, int height) {
        var layout = QuarryWindows.layout(name, 0);
        var placements = layout.placements(new DesktopWindowBounds(x, y, width, height));
        assertEquals(1, placements.size(), name);
        var placement = placements.get(0);
        for (int dx : new int[]{0, width - 1}) for (int dy : new int[]{0, height - 1}) {
            assertEquals(new DesktopNativeLayout.Point(placement.regionId(), x + dx, y + dy),
                    layout.sourceAt(placement.bounds().x() + dx, placement.bounds().y() + dy).orElseThrow());
        }
    }

    @Test void physicalWellsAndReadoutsRemainWhole() {
        retain("mover", 7, 39, 162, 18);
        retain("mover", 62, 66, 52, 17);
        retain("placer_plus", 61, 16, 54, 54);
        retain("placer_plus", 116, 6, 44, 9);
        retain("remote_placer", 25, 16, 54, 54);
        retain("remote_placer", 80, 21, 89, 45);
        retain("solid_fuel_quarry", 43, 26, 18, 18);
        retain("solid_fuel_quarry", 106, 6, 62, 9);
        retain("quarry_module", 43, 26, 90, 18);
        retain("quarry_module", 120, 6, 48, 9);
        for (String name : List.of("solid_fuel_quarry", "quarry_module", "placer_plus", "flexible_marker")) {
            var layout = QuarryWindows.layout(name, 0);
            assertTrue(layout.placements(new DesktopWindowBounds(8, 6, 10, 9)).isEmpty());
        }
    }

    @Test void reachEveryCornerOfNativeControlGroupsAndViewport() {
        retain("quarry", 8, 20, 150, 25);
        retain("adv_pump", 8, 20, 140, 48);
        retain("adv_quarry", 8, 16, 160, 88);
        retain("debug_storage", 6, 17, 205, 76);
        retain("y_setter", 68, 15, 40, 53);
        retain("chunk_marker", 32, 15, 152, 53);
        retain("chunk_marker", 96, 6, 24, 9);
        retain("flexible_marker", 8, 71, 201, 14);
        retain("flexible_marker", 68, 16, 80, 102);
        assertTrue(QuarryWindows.layout("y_setter", 0).sourceAt(5, 3).isEmpty());
    }

    @Test void nativeSnapshotsMustMatchTheReceiverAfterRapidReplacement() {
        var signatures = java.util.Map.of(
                "placer_plus", "lastPlacedIndex mode", "remote_placer", "lastPlacedIndex mode targetPos",
                "chunk_marker", "xDirection zDirection size minY maxY", "flexible_marker", "direction min max",
                "marker", "status", "quarry", "head state digMinY", "adv_quarry", "state digMinY",
                "adv_pump", "placeFrame deleteFluid searchDownward", "debug_storage", "storage", "mover", "enchantments");
        for (var entry : signatures.entrySet()) {
            var tag = new net.minecraft.nbt.CompoundTag();
            for (String key : entry.getValue().split(" ")) tag.putInt(key, 1);
            var original = tag.copy();
            for (var receiving : signatures.keySet())
                assertEquals(receiving.equals(entry.getKey()), QuarryUpdates.matches(receiving, tag),
                        entry.getKey() + " to " + receiving);
            assertEquals(entry.getKey().equals("quarry"), QuarryUpdates.matches("solid_fuel_quarry", tag));
            assertTrue(QuarryUpdates.matches("unknown", tag));
            assertEquals(original, tag);
        }
    }

    @Test void variableFilterRowsExcludeTheInventory() {
        for (int rows = 1; rows <= 6; ++rows) {
            var layout = QuarryWindows.layout("filter_module", rows);
            assertEquals(18 * rows, layout.height());
            for (int y = 0; y < rows; ++y) for (int x = 0; x < 9; ++x)
                assertEquals(1, layout.placements(new DesktopWindowBounds(7 + 18 * x, 17 + 18 * y, 18, 18)).size());
            assertTrue(layout.placements(new DesktopWindowBounds(7, 20 + 18 * rows, 162, 9)).isEmpty());
        }
    }
}
