package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class KitchenWindowsTest {
    private static DesktopWindowBounds cell(int x, int y) {
        return new DesktopWindowBounds(x - 1, y - 1, 18, 18);
    }

    private static DesktopNativeLayout layout(KitchenAppliances type, List<DesktopNativeView.Slot> slots) {
        var bounds = new DesktopWindowBounds(0, 0, 198, 256);
        return KitchenWindows.compose(type, new DesktopNativeView(type.menu, bounds, bounds, slots, List.of()));
    }

    private static void mapped(DesktopNativeLayout layout, DesktopWindowBounds well, String key) {
        var placements = layout.placements(well);
        assertEquals(1, placements.size());
        var p = placements.get(0);
        assertEquals(key, p.regionId());
        assertEquals(key.equals("utensils"), p.exterior());
        for (int offset : new int[] {0, 9, 17}) {
            double x = p.bounds().x() + offset, y = p.bounds().y() + offset;
            var source = p.exterior() ? layout.exteriorSourceAt(x, y) : layout.sourceAt(x, y);
            assertEquals(new DesktopNativeLayout.Point(key, well.x() + offset, well.y() + offset), source.orElseThrow());
        }
    }

    @Test void recipeBookCropsAtThePaperAndRetainsEachSortButton() {
        var image = new DesktopWindowBounds(0, 0, 176, 174);
        var buttons = new ArrayList<DesktopNativeView.Widget>();
        for (int i = 0; i < 5; i++) buttons.add(new DesktopNativeView.Widget(
                "sort" + i, "SortButton", null, new DesktopWindowBounds(175, 7 + 20 * i, 20, 20), true, true));
        var layout = KitchenWindows.recipes(new DesktopNativeView("KitchenScreen", image, image, List.of(), buttons));
        for (int i = 0; i < 12; i++) mapped(layout, cell(102 + 18 * (i % 3), 11 + 18 * (i / 3)), "recipes");
        for (int i = 0; i < 9; i++) mapped(layout, cell(24 + 18 * (i % 3), 20 + 18 * (i / 3)), "recipes");
        assertEquals(1, layout.placements(new DesktopWindowBounds(98, -5, 70, 10)).size());
        assertTrue(layout.sourceAt(70, 4).isEmpty());
        for (var button : buttons) {
            var hit = layout.placements(button.bounds()).get(0);
            assertTrue(hit.exterior());
            assertEquals("sorting", hit.regionId());
            assertEquals(button.bounds().y(), layout.exteriorSourceAt(hit.bounds().x(), hit.bounds().y()).orElseThrow().y());
        }
        assertTrue(layout.placements(cell(8, 92)).isEmpty());
    }

    @Test void cuttingBoardKeepsTheBookButtonAndAllTenWells() {
        var image = new DesktopWindowBounds(0, 0, 176, 166);
        var layout = KitchenWindows.board(new DesktopNativeView("CuttingBoardScreen", image, image, List.of(), List.of()));
        for (int i = 0; i < 9; i++) mapped(layout, cell(30 + 18 * (i % 3), 17 + 18 * (i / 3)), "board");
        mapped(layout, cell(124, 35), "board");
        assertEquals(1, layout.placements(new DesktopWindowBounds(5, 34, 20, 18)).size());
        assertTrue(layout.placements(cell(8, 84)).isEmpty());
    }

    @Test void ovenFitsBothHeatersAndOnlyTheToolRackIsExterior() {
        var layout = layout(KitchenAppliances.OVEN, List.of());
        for (int shift : new int[]{0, -5}) {
            for (int x = 0; x < 3; x++) {
                mapped(layout, cell(84 + 18 * x + shift, 19), "oven");
                for (int y = 0; y < 3; y++) mapped(layout, cell(84 + 18 * x + shift, 41 + 18 * y), "oven");
            }
            mapped(layout, cell(61 + shift, 59), "oven");
            for (int y = 0; y < 3; y++) mapped(layout, cell(142 + shift, 41 + 18 * y), "oven");
        }
        for (int i = 0; i < 4; i++) mapped(layout, cell(8, 19 + 18 * i), "utensils");
        assertEquals(1, layout.placements(new DesktopWindowBounds(173, 22, 18, 72)).size());
        assertTrue(layout.placements(cell(30, 111)).isEmpty());
    }

    @Test void storageUsesEveryRealGridCellAndOmitsPlayerInventory() {
        for (int rows : new int[]{1, 3, 6}) {
            var slots = new ArrayList<DesktopNativeView.Slot>();
            for (int i = 0; i < rows * 9; i++)
                slots.add(new DesktopNativeView.Slot(i, cell(8 + i % 9 * 18, 18 + i / 9 * 18), false, true));
            var player = cell(8, 31 + rows * 18);
            slots.add(new DesktopNativeView.Slot(slots.size(), player, true, true));
            var layout = layout(rows == 1 ? KitchenAppliances.SPICE_RACK : KitchenAppliances.FRIDGE, slots);
            assertEquals(162, layout.width());
            assertEquals(rows * 18, layout.height());
            for (var slot : slots) if (!slot.player()) mapped(layout, slot.bounds(), "storage");
            assertTrue(layout.placements(player).isEmpty());
        }
    }

    @Test void smallAppliancesCenterTheirOriginalSlotSpacing() {
        for (var type : List.of(KitchenAppliances.CHICKEN_SINK, KitchenAppliances.COOKIE_JAR)) {
            var slots = new ArrayList<DesktopNativeView.Slot>();
            if (type == KitchenAppliances.CHICKEN_SINK) slots.add(new DesktopNativeView.Slot(0, cell(26, 20), false, true));
            for (int i = 0; i < 5; i++) {
                int id = slots.size();
                slots.add(new DesktopNativeView.Slot(id, cell(44 + id * 18, 20), false, true));
            }
            var layout = layout(type, slots);
            for (var slot : slots) mapped(layout, slot.bounds(), "storage");
            var first = layout.placements(slots.get(0).bounds()).get(0).bounds();
            var last = layout.placements(slots.get(slots.size() - 1).bounds()).get(0).bounds();
            assertEquals(first.x(), layout.width() - last.x() - last.width());
            assertTrue(layout.placements(cell(8, 51)).isEmpty());
        }
    }
}
