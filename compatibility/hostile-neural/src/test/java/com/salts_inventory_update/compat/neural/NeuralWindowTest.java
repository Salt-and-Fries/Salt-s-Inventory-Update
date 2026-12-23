package com.salts_inventory_update.compat.neural;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.neural.NeuralWindow.Mode;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class NeuralWindowTest {
    private static void mapped(DesktopNativeLayout plan, String name, int x, int y) {
        var placements = plan.placements(new DesktopWindowBounds(x, y, 18, 18));
        assertEquals(1, placements.size(), name);
        var p = placements.get(0);
        assertEquals(name, p.regionId());
        var at = p.bounds();
        var point = p.exterior() ? plan.exteriorSourceAt(at.x() + 9, at.y() + 9)
                : plan.sourceAt(at.x() + 9, at.y() + 9);
        assertEquals(new DesktopNativeLayout.Point(name, x + 9, y + 9), point.orElseThrow());
    }

    @Test void simChamberSeparatesModelSlotAndOnlyOffersAvailableControls() {
        for (boolean modern : new boolean[]{false, true}) {
            var plan = NeuralWindow.compose("sim_chamber", modern, Mode.EMPTY, 0, 0);
            assertEquals(216, plan.width());
            assertEquals(141, plan.height());
            mapped(plan, "model", -14, 0);
            mapped(plan, "chamber", 175, 6);
            mapped(plan, "chamber", 195, 6);
            mapped(plan, "chamber", 185, 26);
            if (modern) {
                mapped(plan, "redstone", 228, 0);
                mapped(plan, "simulation", 228, 20);
            } else assertEquals(2, plan.regions().size());
        }
    }

    @Test void fabricationControlsTrackPredictionsAndTheLocalizedQueueCaption() {
        var empty = NeuralWindow.compose("loot_fabricator", true, Mode.EMPTY, 0, 0);
        mapped(empty, "redstone", -22, 0);
        assertTrue(empty.placements(new DesktopWindowBounds(180, 0, 18, 18)).isEmpty());
        var fixed = NeuralWindow.compose("loot_fabricator", true, Mode.FIXED, 0, 0);
        mapped(fixed, "mode", 180, 0);
        assertEquals(176, fixed.width());
        var queue = NeuralWindow.compose("loot_fabricator", true, Mode.QUEUE, 0, 107);
        assertEquals(288, queue.width());
        mapped(queue, "mode", 180, 0);
        mapped(queue, "clear", 200, 0);
        mapped(queue, "queue", 216, 66);
        for (var layout : new DesktopNativeLayout[]{empty, fixed, queue}) {
            mapped(layout, "fabricator", 78, 61);
            mapped(layout, "fabricator", 153, 60);
            assertTrue(layout.sourceAt(99, 96).isEmpty());
        }
    }

    @Test void nineDropPagesHaveNoEmptyTailEvenWithTheOptionalBezoar() {
        assertEquals(0, NeuralWindow.lastDrop(0) / 9);
        assertEquals(0, NeuralWindow.lastDrop(9) / 9);
        assertEquals(1, NeuralWindow.lastDrop(10) / 9);
        assertEquals(1, NeuralWindow.lastDrop(17) / 9);
        assertEquals(1, NeuralWindow.lastDrop(18) / 9);
        assertEquals(2, NeuralWindow.lastDrop(19) / 9);
    }

    @Test void learnerArrowAreaExistsOnlyWithMultipleModels() {
        for (int models = 0; models <= 4; models++) {
            var plan = NeuralWindow.compose("deep_learner", true, Mode.EMPTY, models, 0);
            mapped(plan, "models", 255, 98);
            mapped(plan, "models", 273, 116);
            assertEquals(models > 0, !plan.placements(new DesktopWindowBounds(-41, 0, 75, 101)).isEmpty());
            if (models > 1) {
                mapped(plan, "previous", -24, 108);
                mapped(plan, "next", 2, 108);
            } else assertEquals(1 + models, plan.regions().size());
        }
    }

    @Test void dataCenterRetainsMachineGridWithoutRepeatingTitleOrPlayerSlots() {
        var plan = NeuralWindow.compose("data_center", true, Mode.EMPTY, 0, 0);
        assertTrue(plan.sourceAt(10, 8).isEmpty());
        mapped(plan, "redstone", -22, 0);
        for (int x = 0; x < 5; x++)
            for (int y = 0; y < 5; y++) mapped(plan, "center", 8 + x * 18, 20 + y * 20);
        mapped(plan, "center", 131, 19);
        mapped(plan, "center", 185, 101);
        assertTrue(plan.sourceAt(35, 146).isEmpty());
        var warning = NeuralWindow.compose("data_center", true, Mode.INVALID_SHELL, 0, 0);
        assertEquals(172, warning.height());
        assertEquals(128, plan.height());
        assertTrue(warning.sourceAt(35, 146).isEmpty());
        assertTrue(warning.placements(new DesktopWindowBounds(35, 146, 18, 18)).isEmpty());
    }
}
