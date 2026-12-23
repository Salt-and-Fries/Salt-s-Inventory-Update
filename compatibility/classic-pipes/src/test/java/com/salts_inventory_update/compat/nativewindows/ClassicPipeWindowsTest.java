package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class ClassicPipeWindowsTest {
    private static void mapped(DesktopNativeLayout layout, int x, int y, int w, int h) {
        var positions = layout.placements(new DesktopWindowBounds(x, y, w, h));
        assertEquals(1, positions.size());
        var target = positions.get(0);
        for (int dx : new int[]{0, w - 1}) for (int dy : new int[]{0, h - 1})
            assertEquals(new DesktopNativeLayout.Point("pipe", x + dx, y + dy),
                    layout.sourceAt(target.bounds().x() + dx, target.bounds().y() + dy).orElseThrow());
    }

    @Test void eachDirectionStaysWithItsEntireFilterRow() {
        for (String pipe : List.of("diamond_pipe", "diamond_fluid_pipe")) {
            var layout = ClassicPipeWindows.layout(pipe);
            for (int row = 0; row < 6; row++) {
                mapped(layout, 7, 17 + row * 18, 162, 18);
                assertEquals(new DesktopNativeLayout.Point("directions", -20, 26 + row * 18),
                        layout.exteriorSourceAt(-25, DesktopInsets.SALT.top() + 10 + row * 18).orElseThrow());
            }
            assertTrue(layout.placements(new DesktopWindowBounds(7, 153, 162, 18)).isEmpty());
        }
    }

    @Test void compactEditorsRetainAllActiveCheckboxesWithoutInventoryCaptions() {
        for (String pipe : List.of("provider_pipe", "stocking_pipe", "routing_pipe", "advanced_copper_pipe",
                "advanced_copper_fluid_pipe", "storage_pipe", "matching_pipe")) {
            var layout = ClassicPipeWindows.layout(pipe);
            if (ClassicPipeMenus.filter(pipe)) mapped(layout, 7, 17, 162, 18);
            if (pipe.equals("storage_pipe")) mapped(layout, 8, 20, 12, 48);
            else if (pipe.equals("matching_pipe")) mapped(layout, 8, 20, 12, 12);
            else if (pipe.equals("advanced_copper_pipe")) mapped(layout, 8, 38, 12, 12);
            else if (!pipe.endsWith("_fluid_pipe")) mapped(layout, 8, 38, 12, 28);
            assertTrue(layout.placements(new DesktopWindowBounds(7, pipe.equals("matching_pipe") ? 54 : 72, 40, 8)).isEmpty());
        }
    }

    @Test void recipeDirectionAndRequestControlsAreHitTestable() {
        var recipe = ClassicPipeWindows.layout("recipe_pipe");
        mapped(recipe, 9, 25, 36, 36);
        mapped(recipe, 52, 16, 54, 54);
        mapped(recipe, 124, 34, 18, 18);
        mapped(recipe, 149, 37, 12, 12);
        mapped(recipe, 8, 74, 12, 12);
        var request = ClassicPipeWindows.layout("request");
        mapped(request, 21, 22, 146, 12);
        mapped(request, 7, 35, 162, 144);
        mapped(request, 32, 180, 112, 12);
        mapped(request, 63, 198, 102, 16);
        assertTrue(request.placements(new DesktopWindowBounds(164, 5, 7, 7)).isEmpty());
    }

    @Test void recipeSamplesCannotAddressPlayerInventoryOrOverwriteAnotherSample() {
        assertTrue(ClassicPipeActions.recipeSlots(List.of(0, 2, 9), 3));
        assertFalse(ClassicPipeActions.recipeSlots(List.of(), 0));
        assertFalse(ClassicPipeActions.recipeSlots(List.of(0, 2), 3));
        assertFalse(ClassicPipeActions.recipeSlots(List.of(2, 0, 2), 3));
        assertFalse(ClassicPipeActions.recipeSlots(List.of(-1), 1));
        assertFalse(ClassicPipeActions.recipeSlots(List.of(10), 1));
    }
}
