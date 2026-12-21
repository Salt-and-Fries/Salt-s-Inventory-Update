package com.salts_inventory_update.client;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class CreativeTabLayoutTest {
    @Test
    void preservesNativeRowsAndExtensionOrderAndKeepsPinnedTabsAcrossPages() {
        List<String> tabs = new ArrayList<>(List.of("inventory", "bottom", "search", "top"));
        for (int i = 0; i < 11; i++) tabs.add("extra" + i);
        var layout = new CreativeTabLayout<>(tabs, tab -> switch (tab) {
            case "search" -> new CreativeTabLayout.Spec(true, true, true, 6);
            case "inventory" -> new CreativeTabLayout.Spec(true, true, false, 6);
            case "bottom" -> new CreativeTabLayout.Spec(true, false, false, 0);
            case "top" -> new CreativeTabLayout.Spec(true, false, true, 5);
            default -> new CreativeTabLayout.Spec(false, false, true, 0);
        });
        assertEquals(1, layout.maxPage());
        assertEquals(14, layout.page(0).size());
        assertEquals("top", layout.firstPageable(0));
        assertEquals(new CreativeTabLayout.Placement<>("bottom", true, 1), layout.page(0).get(3));
        assertEquals(new CreativeTabLayout.Placement<>("extra4", false, 0), layout.page(0).get(8));
        assertEquals(List.of(new CreativeTabLayout.Placement<>("search", true, 6),
            new CreativeTabLayout.Placement<>("inventory", false, 6),
            new CreativeTabLayout.Placement<>("extra10", true, 0)), layout.page(1));
        assertEquals(1, layout.pageFor("search", 1));
        assertEquals(1, layout.pageFor(tabs.get(14), 0));
        assertThrows(UnsupportedOperationException.class, () -> layout.page(0).clear());
    }

    @Test
    void extensionConflictsCannotHideInventoryOrOverlapOtherButtons() {
        var layout = new CreativeTabLayout<>(List.of("conflict", "invalid", "inventory"), tab ->
            new CreativeTabLayout.Spec(tab.equals("inventory"), true, false, tab.equals("invalid") ? -1 : 6));
        assertFalse(layout.pageable("inventory"));
        assertTrue(layout.pageable("conflict"));
        assertEquals(List.of(new CreativeTabLayout.Placement<>("inventory", false, 6),
            new CreativeTabLayout.Placement<>("conflict", true, 0),
            new CreativeTabLayout.Placement<>("invalid", true, 1)), layout.page(0));
    }

    @Test
    void fullRowsOfPinnedRequestsStillLeaveSpaceToVisitEveryTab() {
        var tabs = IntStream.range(0, 20).boxed().toList();
        var layout = new CreativeTabLayout<>(tabs, index ->
            new CreativeTabLayout.Spec(false, true, index < 7, index % 7));
        var visited = new HashSet<Integer>();
        for (int index = 0; index <= layout.maxPage(); index++) {
            var locations = new HashSet<Integer>();
            for (var placement : layout.page(index)) {
                assertTrue(locations.add((placement.topRow() ? 0 : 7) + placement.column()));
                assertEquals(index, layout.pageFor(placement.tab(), index));
                visited.add(placement.tab());
            }
        }
        assertEquals(new HashSet<>(tabs), visited);
    }

    @Test
    void aReloadCanMoveSelectionEvenWhenPageCountStaysTheSame() {
        var tabs = new ArrayList<>(IntStream.range(0, 16).boxed().toList());
        var old = new CreativeTabLayout<>(tabs, i -> new CreativeTabLayout.Spec(false, false, false, 0));
        Integer selected = tabs.get(14);
        assertTrue(old.matches(List.copyOf(tabs), i -> true));
        assertEquals(1, old.pageFor(selected, 0));
        tabs.remove(0);
        assertFalse(old.matches(tabs, tab -> true));
        var updated = new CreativeTabLayout<>(tabs, i -> new CreativeTabLayout.Spec(false, false, false, 0));
        assertEquals(old.maxPage(), updated.maxPage());
        assertEquals(0, updated.pageFor(selected, 1));
        java.util.Collections.swap(tabs, 0, 1);
        assertFalse(updated.matches(tabs, tab -> true));
    }

    @Test
    void emptyAndReplacedTabsDoNotReuseOldPlacements() {
        var empty = new CreativeTabLayout<>(List.of(), ignored -> fail("empty registry"));
        assertEquals(0, empty.maxPage());
        assertTrue(empty.page(-1).isEmpty());
        var single = new CreativeTabLayout<>(List.of("entry"), tab -> new CreativeTabLayout.Spec(true, true, true, 0));
        assertFalse(single.matches(List.of(new String("entry")), tab -> true));
        assertTrue(single.matches(List.of("hidden", "entry"), tab -> !tab.equals("hidden")));
        assertFalse(single.matches(List.of("hidden", "entry"), tab -> true));
        assertEquals(0, single.pageFor("entry", 12));
    }
}
