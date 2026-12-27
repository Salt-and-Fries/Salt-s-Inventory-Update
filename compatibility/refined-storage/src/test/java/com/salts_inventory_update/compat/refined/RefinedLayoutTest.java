package com.salts_inventory_update.compat.refined;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class RefinedLayoutTest {
    @Test void gridPointerUsesTheDrawnCellAndSkipsGutters() {
        assertEquals(0, RefinedLayout.gridCell(1, 1));
        assertEquals(0, RefinedLayout.gridCell(17, 17));
        assertEquals(1, RefinedLayout.gridCell(19, 8));
        assertEquals(8, RefinedLayout.gridCell(161, 17));
        assertEquals(9, RefinedLayout.gridCell(1, 19));
        assertEquals(29, RefinedLayout.gridCell(41, 7 + 48));
        for (int x : new int[]{-1, 0, 18, 162, 163}) assertEquals(-1, RefinedLayout.gridCell(x, 9));
        for (int y : new int[]{-1, 0, 18, 36}) assertEquals(-1, RefinedLayout.gridCell(9, y));
    }

    @Test void recipeTransfersAcceptOnlyTheIntendedPublisherAndGrid() {
        String root = "com.refinedmods.refinedstorage.jei.common.";
        String crafting = root + "CraftingGridRecipeTransferHandler";
        assertTrue(RefinedRecipeTarget.accepts(false, crafting));
        assertFalse(RefinedRecipeTarget.accepts(true, crafting));
        for (String mode : List.of("Crafting", "Processing", "SmithingTable", "Stonecutter")) {
            String handler = root + "PatternGrid" + mode + "RecipeTransferHandler";
            assertTrue(RefinedRecipeTarget.accepts(true, handler));
            assertFalse(RefinedRecipeTarget.accepts(false, handler));
        }
        assertFalse(RefinedRecipeTarget.accepts(true, root + "PatternGridUnknownRecipeTransferHandler"));
        assertFalse(RefinedRecipeTarget.accepts(false, "other.CraftingGridRecipeTransferHandler"));
    }

    private static DesktopNativeView.Slot slot(int index, int x, int y, boolean player) {
        return new DesktopNativeView.Slot(index, new DesktopWindowBounds(x, y, 18, 18), player, true);
    }

    private static DesktopNativeView.Widget widget(int x, int y, int width, int height) {
        return new DesktopNativeView.Widget("widget", "button", null,
                new DesktopWindowBounds(x, y, width, height), true, true);
    }

    private static DesktopNativeLayout layout(String screen, int width, int height, List<DesktopNativeView.Slot> slots,
                                              List<DesktopNativeView.Widget> widgets) {
        var image = new DesktopWindowBounds(0, 0, width, height);
        return RefinedLayout.compose(new DesktopNativeView("rs." + screen, image, image, slots, widgets), false, false);
    }

    @Test void tieredMachinesResolveOnlyTheirOwnMenuTypes() {
        var menus = RefinedTiers.menus(List.of("grid"));
        assertEquals(44, menus.size());
        assertEquals(44, menus.stream().distinct().count());
        assertTrue(menus.contains("interdimensionalwirelesstransmitter:interdimensional_wireless_transmitter"));
        for (String tier : List.of("elite", "ultra", "mega", "creative")) {
            assertTrue(menus.contains("cabletiers:" + tier + "_destructor"));
            assertTrue(menus.contains("cabletiers:" + tier + "_disk_interface"));
            assertTrue(menus.contains("cabletiers:" + tier + "_autocrafter"));
        }
        assertTrue(menus.containsAll(List.of("grid", "extrastorage:advanced_exporter", "extrastorage:iron_crafter",
                "extrastorage:block_256k", "extrastorage:block_1048576b_fluid")));
        assertFalse(menus.stream().anyMatch(id -> id.startsWith("extradisks:")));
    }

    @Test void universalTabsKeepNativeHitAreasWithoutTheDiscardedPlayerSlots() {
        for (String screen : List.of("GridScreen", "CraftingGridScreen", "AutocraftingMonitorScreen")) {
            boolean monitor = screen.startsWith("Autocrafting");
            var image = new DesktopWindowBounds(0, 0, monitor ? 176 : 193, monitor ? 183 : 388);
            var player = slot(0, 151, image.height() - 83, true);
            var view = new DesktopNativeView("rs." + screen, image, image,
                    monitor ? List.of() : List.of(player), List.of());
            var plain = RefinedLayout.compose(view, false, false);
            var universal = RefinedLayout.compose(view, true, false);
            assertEquals(plain.height(), universal.height());
            assertEquals(plain.width(), universal.width());
            assertTrue(plain.regions().stream().noneMatch(r -> r.id().equals("universal")));
            assertTrue(monitor || universal.placements(player.bounds()).isEmpty());
            var rail = universal.regions().stream().filter(r -> r.id().equals("universal")).findFirst().orElseThrow();
            assertTrue(rail.exterior());
            for (int i = 0; i < 3; i++) for (int dx : List.of(3, 26)) for (int dy : List.of(2, 23)) {
                var point = universal.exteriorSourceAt(rail.x() + dx, rail.y() + 26 * i + dy);
                assertEquals(new DesktopNativeLayout.Point("universal", 172 + dx,
                        image.height() - 78 + i * 26 + dy), point.orElseThrow());
            }
        }
    }

    @Test void stretchableGridKeepsEveryResourceAndSearchControlButNoInventoryRows() {
        for (int rows : List.of(3, 11, 15, 26)) {
            int end = 19 + 18 * rows;
            var player = slot(0, 7, end + 16, true);
            var search = widget(95, 7, 67, 9);
            var view = layout("GridScreen", 193, end + 99, List.of(player), List.of(widget(79, 5, 12, 12), search));
            assertEquals(1, view.placements(search.bounds()).size());
            assertTrue(view.placements(player.bounds()).isEmpty());
            assertTrue(view.sourceAt(6, 6).isEmpty(), "original title covered");
            for (int row = 0; row < rows; ++row) {
                for (int col = 0; col < 9; ++col) {
                    int x = 7 + 18 * col, y = 19 + 18 * row;
                    assertEquals(1, view.placements(new DesktopWindowBounds(x, y, 18, 18)).size());
                    assertEquals(new DesktopNativeLayout.Point("work", x + 8, y + 8),
                            view.sourceAt(x + 4, y + 4).orElseThrow());
                }
            }
            assertEquals(1, view.placements(new DesktopWindowBounds(174, 20, 12, rows * 18 - 2)).size());
            assertTrue(view.sourceAt(15, end + 4).isEmpty());
        }
    }

    @Test void upgradeCellsRemainWholeAlongsideShallowWorkingPanel() {
        var slots = new ArrayList<DesktopNativeView.Slot>();
        slots.add(slot(0, 7, 54, true));
        slots.add(slot(36, 151, 19, false));
        for (int i = 0; i < 4; i++) slots.add(slot(37 + i, 186, 5 + i * 18, false));
        var buttons = List.of(widget(-20, 6, 18, 18), widget(-20, 26, 18, 18),
                widget(-20, 46, 18, 18), widget(-20, 66, 18, 18));
        var view = layout("AutocrafterScreen", 210, 137, slots, buttons);
        assertTrue(view.placements(slots.getFirst().bounds()).isEmpty());
        for (var slot : slots.subList(1, slots.size())) {
            var target = view.placements(slot.bounds());
            assertEquals(1, target.size());
            assertEquals(slot.menuSlotId() >= 37, target.getFirst().exterior());
        }
        for (var button : buttons) {
            var target = view.placements(button.bounds()).getFirst();
            assertTrue(target.exterior());
            assertTrue(target.bounds().x() < 0);
            var point = view.exteriorSourceAt(target.bounds().x() + 8, target.bounds().y() + 8).orElseThrow();
            assertEquals(button.bounds().y() + 8, point.y());
        }
    }

    @Test void magnetKeepsBothFilterCaptionsAndOmitsTheInventory() {
        var view = layout("MagnetScreen", 176, 213, List.of(slot(0, 7, 129, true)), List.of());
        assertEquals(1, view.placements(new DesktopWindowBounds(8, 6, 70, 10)).size());
        assertEquals(1, view.placements(new DesktopWindowBounds(8, 58, 70, 10)).size());
        assertTrue(view.placements(new DesktopWindowBounds(7, 129, 18, 18)).isEmpty());
    }

    @Test void segmentedNativeBordersEndAtTheLastControl() {
        var card = layout("SecurityManagerScreen", 197, 154, List.of(slot(0, 7, 71, true)), List.of());
        assertEquals(1, card.placements(new DesktopWindowBounds(173, 19, 18, 18)).size());
        assertTrue(card.sourceAt(170, 36).isEmpty());
        for (int extra : List.of(0, 18, 180)) {
            var crafting = layout("CraftingGridScreen", 193, 229 + extra,
                    List.of(slot(0, 7, 145 + extra, true)), List.of());
            assertEquals(1, crafting.placements(new DesktopWindowBounds(173, 19, 14, 54 + extra)).size());
            assertTrue(crafting.sourceAt(170, 88 + extra).isEmpty());
            var pattern = layout("PatternGridScreen", 193, 249 + extra,
                    List.of(slot(0, 7, 166 + extra, true)), List.of());
            assertEquals(1, pattern.placements(new DesktopWindowBounds(172, 133 + extra, 16, 16)).size());
            assertTrue(pattern.sourceAt(170, 148 + extra).isEmpty());
        }
    }

    @Test void autocraftingTasksAreInsideTheFrameWithoutClippingScrollOrCancel() {
        var view = layout("AutocraftingMonitorScreen", 254, 231, List.of(), List.of());
        assertEquals(1, view.placements(new DesktopWindowBounds(-79, 8, 64, 168)).size());
        assertEquals(1, view.placements(new DesktopWindowBounds(-13, 8, 12, 168)).size());
        assertEquals(1, view.placements(new DesktopWindowBounds(7, 204, 48, 20)).size());
        assertEquals(new DesktopNativeLayout.Point("tasks", -13, 8), view.sourceAt(70, 4).orElseThrow());
        assertTrue(view.placements(new DesktopWindowBounds(-87, 0, 1, 1)).isEmpty());
    }

    @Test void portableDiskIsAboveTheSideButtonsAndTheInventoryIsSeparate() {
        var disk = slot(36, -20, 7, false);
        var view = layout("PortableGridScreen", 193, 176, List.of(slot(0, 7, 93, true), disk),
                List.of(widget(-20, 32, 18, 18)));
        assertTrue(view.placements(disk.bounds()).getFirst().exterior());
        assertEquals("disk", view.exteriorSourceAt(-12, 36).orElseThrow().regionId());
        assertEquals("action-0", view.exteriorSourceAt(-12, 55).orElseThrow().regionId());
        assertTrue(view.exteriorSourceAt(-12, 51).isEmpty());
    }

    @Test void portableBatteryAndItsTooltipMoveWithTheActiveMeterOnly() {
        var meter = new DesktopNativeView.Widget("battery", "rs.ProgressWidget", null,
                new DesktopWindowBounds(172, 96, 16, 70), true, true);
        var player = slot(8, 151, 93, true);
        var view = layout("PortableGridScreen", 193, 176, List.of(player), List.of(meter));
        assertTrue(view.placements(player.bounds()).isEmpty());
        var plate = view.placements(meter.bounds()).getFirst();
        assertTrue(plate.exterior());
        var hover = view.exteriorSourceAt(plate.bounds().x() + 8, plate.bounds().y() + 35).orElseThrow();
        assertEquals("battery", hover.regionId());
        assertEquals(180, hover.x());
        assertEquals(131, hover.y());
        var noEnergy = layout("PortableGridScreen", 193, 176, List.of(player), List.of());
        assertTrue(noEnergy.placements(meter.bounds()).isEmpty());
    }

    @Test void wirelessGridKeepsAllConfiguredColumnsWithoutInventingEmptySlots() {
        for (int count : List.of(0, 1, 4, 6, 7, 12, 17)) {
            var cells = new ArrayList<DesktopNativeView.Slot>();
            cells.add(slot(0, 7, 301, true));
            for (int i = 0; i < count; i++) cells.add(slot(36 + i, 203 + 30 * (i / 6), 5 + 18 * (i % 6), false));
            var view = layout("CraftingGridScreen", 193, 380, cells, List.of());
            assertTrue(view.placements(cells.getFirst().bounds()).isEmpty());
            for (var slot : cells.subList(1, cells.size())) {
                var target = view.placements(slot.bounds());
                assertEquals(1, target.size());
                assertTrue(target.getFirst().exterior());
                var bounds = target.getFirst().bounds();
                var point = view.exteriorSourceAt(bounds.x() + 8, bounds.y() + 8).orElseThrow();
                assertEquals(slot.bounds().x() + 8, point.x());
                assertEquals(slot.bounds().y() + 8, point.y());
            }
            assertTrue(view.placements(slot(99, 203 + 30 * (count / 6), 5 + 18 * (count % 6), false).bounds()).isEmpty());
        }
    }

    @Test void flowResourceHeaderIsArtworkOnlyWhileViewingDetails() {
        var image = new DesktopWindowBounds(0, 0, 256, 231);
        var view = new DesktopNativeView("rs.FlowGridScreen", image, image, List.of(), List.of(widget(159, 6, 75, 12)));
        var list = RefinedLayout.compose(view, false, false);
        var graph = RefinedLayout.compose(view, false, true);
        assertTrue(list.sourceAt(15, 6).isEmpty());
        assertTrue(list.sourceAt(166, 6).isPresent());
        assertTrue(graph.sourceAt(15, 6).isPresent());
        assertTrue(graph.sourceAt(55, 6).isPresent());
    }

    @Test void flowGridKeepsScrollAndDoneWithoutAnInnerRightBorder() {
        var view = layout("FlowGridScreen", 256, 231, List.of(), List.of());
        assertEquals(1, view.placements(new DesktopWindowBounds(234, 19, 14, 181)).size());
        assertEquals(1, view.placements(new DesktopWindowBounds(198, 205, 46, 20)).size());
        assertTrue(view.sourceAt(247, 100).isEmpty());
    }

    @Test void wirelessSelectorsKeepEquipmentFiltersHotbarAndCuriosSeparate() {
        var cells = new ArrayList<DesktopNativeView.Slot>();
        for (int row : List.of(80, 98, 116, 138))
            for (int i = 0; i < 9; ++i) cells.add(slot(cells.size(), 22 + i * 18, row, true));
        for (int i = 0; i < 4; ++i) cells.add(slot(cells.size(), 1, 69 + i * 18, true));
        for (int i = 0; i < 4; ++i) cells.add(slot(cells.size(), 201, 5 + i * 18, false));
        var curios = new DesktopNativeView.Widget("wireless-curios", "curios", null,
                new DesktopWindowBounds(-36, 1, 32, 86), true, true);
        var view = layout("UpgradeScreen", 225, 163, cells, List.of(widget(-5, 6, 18, 18),
                widget(4, 57, 10, 10), curios));
        for (var slot : cells) {
            var places = view.placements(slot.bounds());
            assertEquals(1, places.size());
            assertEquals(slot.menuSlotId() >= 36, places.getFirst().exterior());
        }
        assertEquals("curios", view.exteriorSourceAt(-30, 45).orElseThrow().regionId());
        assertEquals("action-0", view.exteriorSourceAt(-9, 30).orElseThrow().regionId());
        assertEquals("equipment", view.exteriorSourceAt(-9, 90).orElseThrow().regionId());
        assertEquals("curios-button", view.exteriorSourceAt(-10, 82).orElseThrow().regionId());
        assertEquals(1, view.placements(new DesktopWindowBounds(183, 76, 6, 6)).size());
        assertEquals(1, view.placements(new DesktopWindowBounds(183, 134, 6, 6)).size());
        assertTrue(view.sourceAt(0, 82).isEmpty());
        assertTrue(view.sourceAt(169, 94).isEmpty());
        assertTrue(view.sourceAt(170, 74).isEmpty());
        assertTrue(view.sourceAt(170, 132).isEmpty());
        assertTrue(view.placements(new DesktopWindowBounds(22, 19, 162, 36)).getFirst().interactive());
    }

    @Test void stepNamesAndAllEightUpgradesSurviveSeparationFromInventory() {
        var slots = new ArrayList<DesktopNativeView.Slot>();
        slots.add(slot(0, 7, 54, true));
        slots.add(slot(36, 151, 19, false));
        for (int i = 0; i < 8; i++) slots.add(slot(37 + i, 186 + i % 2 * 18, 5 + i / 2 * 18, false));
        var edit = widget(87, 4, 26, 14);
        for (String type : List.of("StepCrafterScreen", "StepRequesterScreen")) {
            var view = layout(type, 228, 166, slots, List.of(edit));
            assertTrue(view.sourceAt(6, 6).isPresent(), "editable native name was clipped");
            assertEquals(1, view.placements(edit.bounds()).size());
            assertTrue(view.placements(slots.getFirst().bounds()).isEmpty());
            for (var slot : slots.subList(1, slots.size())) {
                var targets = view.placements(slot.bounds());
                assertEquals(1, targets.size());
                assertEquals(slot.menuSlotId() >= 37, targets.getFirst().exterior());
            }
        }
    }

    @Test void taskManagerKeepsSelectionAndCancelTargetsWithoutAnyPlayerSlots() {
        for (String type : List.of("AutocraftingMonitorScreen", "StepCraftingMonitorScreen")) {
            var view = layout(type, 254, 231, List.of(), List.of(widget(256, 6, 18, 18)));
            assertEquals("tasks", view.sourceAt(14, 44).orElseThrow().regionId());
            assertTrue(view.sourceAt(83 + 180, 4).isEmpty(), "long wireless monitor title fully trimmed");
            assertEquals(1, view.placements(new DesktopWindowBounds(120, 204, 100, 20)).size());
            assertEquals("action-0", view.exteriorSourceAt(view.width() + 20, 27).orElseThrow().regionId());
        }
    }
}
