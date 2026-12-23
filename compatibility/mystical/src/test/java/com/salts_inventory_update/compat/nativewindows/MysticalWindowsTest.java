package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class MysticalWindowsTest {
    private static void retained(DesktopNativeLayout layout, int x, int y, int width, int height) {
        var placements = layout.placements(new DesktopWindowBounds(x, y, width, height));
        assertEquals(1, placements.size());
        var visible = placements.get(0);
        assertEquals(width, visible.bounds().width());
        assertEquals(height, visible.bounds().height());
        for (int dx : new int[]{0, width - 1}) for (int dy : new int[]{0, height - 1})
            assertEquals(new DesktopNativeLayout.Point(visible.regionId(), x + dx, y + dy),
                    layout.sourceAt(visible.bounds().x() + dx, visible.bounds().y() + dy).orElseThrow());
    }

    @Test void energyGaugesAndUpgradesSurviveTheTitleCrop() {
        for (var name : List.of("furnace", "ore_infuser", "harvester", "reprocessor", "soul_extractor",
                "soulium_spawner", "infuser", "crafter", "enchanternator", "farmer", "fertilizer",
                "infusion_altarnator", "awakening_altarnator")) {
            var layout = MysticalWindows.layout(name);
            int upgrade = switch (name) {
                case "infuser" -> 191;
                case "enchanternator" -> 181;
                case "infusion_altarnator", "awakening_altarnator" -> 171;
                default -> 151;
            };
            retained(layout, upgrade, 8, 18, 18);
            retained(layout, 7, 17, 16, 78);
            assertTrue(layout.placements(new DesktopWindowBounds(7, 8, upgrade - 7, 8)).isEmpty());
            assertTrue(layout.placements(new DesktopWindowBounds(8, layout.height() + 8, 162, 88)).isEmpty());
        }
    }

    @Test void tinkerAndEnchanterKeepConditionalSlotsAndWideResult() {
        var table = MysticalWindows.layout("tinkering_table");
        for (int i = 0; i < 4; i++) retained(table, 19, 17 + i * 21, 18, 18);
        for (int y : new int[]{35, 61}) retained(table, 139, y, 18, 18);
        retained(table, 79, 48, 18, 18);
        var enchanter = MysticalWindows.layout("enchanter");
        for (int x : new int[]{16, 38, 78}) retained(enchanter, x, 40, 18, 18);
        retained(enchanter, 134, 36, 26, 26);
    }

    @Test void recipeTargetsAndSelectorsStayWithinTheNativeSurface() {
        for (String name : List.of("crafter", "infusion_altarnator", "awakening_altarnator")) {
            assertTrue(MysticalMenus.hasRecipe(name));
            retained(MysticalWindows.layout(name), name.equals("crafter") ? 7 : 17, 100, 162, 18);
        }
        assertTrue(MysticalMenus.hasRecipe("enchanternator"));
        assertFalse(MysticalMenus.hasRecipe("infuser"));
        for (int i = 1; i <= 5; i++) {
            assertTrue(MysticalMenus.selectable(i));
            retained(MysticalWindows.layout("enchanternator"), 150 + (i - 1) * 10, 75, 9, 9);
            retained(MysticalWindows.layout("infuser"), 107 + i * 18, 57, 6, 7);
        }
        assertFalse(MysticalMenus.selectable(-1));
        assertFalse(MysticalMenus.selectable(0));
        assertFalse(MysticalMenus.selectable(6));
    }
}
