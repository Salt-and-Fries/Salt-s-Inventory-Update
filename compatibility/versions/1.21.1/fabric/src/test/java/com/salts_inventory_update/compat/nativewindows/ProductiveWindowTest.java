package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductiveWindowTest {
    private static DesktopNativeView view(DesktopNativeView.Slot... slots) {
        var image = new DesktopWindowBounds(0, 0, 202, 166);
        return new DesktopNativeView("test", image, image, List.of(slots), List.of());
    }

    private static DesktopNativeView.Slot slot(int id, int x, int y, boolean player) {
        return new DesktopNativeView.Slot(id, new DesktopWindowBounds(x, y, 18, 18), player, true);
    }

    @Test void stackedSlabPreservesTheLongTitleAndCentersTheSixCells() {
        var last = slot(5, 97, 43, false);
        var frame = new ProductiveWindow("feeder").layout(view(slot(0, 61, 25, false), last), 110);
        assertEquals(146, frame.width());
        assertEquals(new DesktopWindowBounds(82, 18, 18, 18), frame.placements(last.bounds()).get(0).bounds());
        assertEquals(105, frame.sourceAt(90, 26).orElseThrow().x());
    }

    @Test void expansionAddsOnlyTheUpgradeStripAndKeepsItsHitMapping() {
        var bottle = slot(0, 85, 16, false);
        var player = slot(11, 7, 83, true);
        var base = new ProductiveWindow("advanced_beehive").layout(view(bottle, player), 0);
        assertEquals(1, base.regions().size());
        assertTrue(base.placements(player.bounds()).isEmpty());
        assertEquals(1, base.placements(bottle.bounds()).size());

        var first = slot(11, 177, 7, false);
        var last = slot(14, 177, 61, false);
        var expanded = new ProductiveWindow("advanced_beehive").layout(view(bottle, first, last, player), 0);
        assertEquals(2, expanded.regions().size());
        assertEquals(new DesktopWindowBounds(170, 54, 18, 18), expanded.placements(last.bounds()).get(0).bounds());
        assertTrue(expanded.placements(first.bounds()).get(0).interactive());
        assertTrue(expanded.placements(player.bounds()).isEmpty());
    }

    @Test void centeredForgeArtworkKeepsTheNegativeGaugeOffsetAndAllUpgrades() {
        var last = slot(14, 164, 61, false);
        var machine = new ProductiveWindow("centrifuge").layout(view(slot(11, 164, 7, false), last), 0);
        assertEquals(new DesktopWindowBounds(-6, 16, 162, 55), machine.regions().get(0).source());
        assertEquals(new DesktopWindowBounds(170, 54, 18, 18), machine.placements(last.bounds()).get(0).bounds());
    }

    @Test void farmIncludesAllThreeRowsAndTheDetachedUpgradeRail() {
        var last = slot(26, 151, 54, false);
        var first = slot(0, 7, 18, false);
        var rail = slot(27, 177, 7, false);
        var player = slot(31, 7, 83, true);
        var plan = new ProductiveWindow("farm_controller").layout(view(first, last, rail, player), 0);
        assertEquals(new DesktopWindowBounds(0, 9, 18, 18), plan.placements(first.bounds()).get(0).bounds());
        assertEquals(new DesktopWindowBounds(144, 45, 18, 18), plan.placements(last.bounds()).get(0).bounds());
        assertEquals(1, plan.placements(rail.bounds()).size());
        assertTrue(plan.placements(player.bounds()).isEmpty());
    }

    @Test void gaugesRemainAvailableWithoutIngredients() {
        var plan = new ProductiveWindow("foundry_controller").layout(view(slot(0, 177, 7, false)), 0);
        assertEquals(1, plan.placements(new DesktopWindowBounds(7, 16, 44, 54)).size());
        assertEquals(1, plan.placements(new DesktopWindowBounds(155, 16, 14, 54)).size());
    }

    @Test void cryoCatalogueKeepsSearchAndOmitsInventoryBesideIt() {
        var plan = new ProductiveWindow("cryo_stasis").layout(view(), 0);
        var search = plan.placements(new DesktopWindowBounds(10, 147, 85, 16));
        assertEquals(1, search.size());
        assertTrue(search.get(0).interactive());
        assertEquals(new DesktopWindowBounds(6, 130, 85, 16), search.get(0).bounds());
        assertTrue(plan.sourceAt(90, 145).isPresent());
        assertTrue(plan.sourceAt(90, 146).isEmpty());
        assertEquals(1, plan.placements(new DesktopWindowBounds(107, 53, 18, 18)).size());
        assertTrue(plan.placements(new DesktopWindowBounds(107, 83, 18, 18)).isEmpty());
        assertTrue(plan.placements(new DesktopWindowBounds(107, 141, 18, 18)).isEmpty());
    }

    @Test void feederLeavesRoomForItsTitleWithoutSquashingTheSlotGrid() {
        var feeder = new ProductiveWindow("feeder").layout(view(slot(0, 61, 34, false), slot(2, 97, 34, false)), 0);
        assertEquals(104, feeder.minimumWidth());
        assertEquals(25, feeder.regions().get(0).x());
        assertEquals(54, feeder.regions().get(0).source().width());
        var last = slot(5, 97, 43, false);
        var player = slot(6, 7, 83, true);
        var stacked = new ProductiveWindow("feeder").layout(view(slot(0, 61, 25, false), last, player), 0);
        assertEquals(new DesktopWindowBounds(61, 25, 54, 36), stacked.regions().get(0).source());
        assertEquals(new DesktopWindowBounds(61, 18, 18, 18), stacked.placements(last.bounds()).get(0).bounds());
        assertTrue(stacked.placements(player.bounds()).isEmpty());
    }

    @Test void indexerIncludesItsThirteenthColumnAndEighthRow() {
        var first = slot(0, 11, 15, false);
        var last = slot(103, 227, 141, false);
        var menu = new ProductiveWindow("gene_indexer").layout(view(first, last, slot(104, 47, 173, true)), 0);
        assertEquals(new DesktopWindowBounds(11, 15, 234, 144), menu.regions().get(0).source());
        assertTrue(menu.placements(last.bounds()).get(0).interactive());
    }
}
