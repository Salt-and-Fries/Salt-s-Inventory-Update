package com.salts_inventory_update.compat.bumblezone;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FlowerCatalogTest {
    public static final class Screen {
        public static Map<String, Integer> enchantmentsAvailable = new HashMap<>();
        public static List<String> enchantmentsAvailableSortedList = new ArrayList<>();
        public static String searchQuery = "outside";
        public static String sortState = "alphabetical";
        public static boolean resetScroll;
        static int sorts;

        public static void SortAndAssignAvailableEnchants() {
            sorts++;
            enchantmentsAvailableSortedList = enchantmentsAvailable.keySet().stream()
                    .filter(s -> s.contains(searchQuery)).sorted().toList();
            if (enchantmentsAvailable.containsKey("bad")) {
                resetScroll = true;
                throw new IllegalArgumentException("invalid enchantment");
            }
        }
    }

    @Test void noSelectionResetsAnImmutableMultiPageCatalog() throws Exception {
        var host = new FlowerCatalog(Screen.class);
        host.update(Map.of("fire", 1, "ice", 2, "power", 3, "fortune", 2), null);
        try (var rendering = host.enter()) {
            assertEquals(4, Screen.enchantmentsAvailableSortedList.size());
            assertTrue(Screen.resetScroll);
        }
    }

    @Test void failedPacketRollsBackItsWindowAndPropagatesThePublisherFailure() throws Exception {
        var host = new FlowerCatalog(Screen.class);
        var original = Screen.enchantmentsAvailable;
        var valid = Map.of("fire", 1, "ice", 2, "power", 3, "fortune", 2);
        host.update(valid, "power");
        List<?> rows;
        try (var rendering = host.enter()) {
            rows = Screen.enchantmentsAvailableSortedList;
        }
        var failure = assertThrows(java.lang.reflect.InvocationTargetException.class,
                () -> host.update(Map.of("bad", 1), "bad"));
        assertEquals("invalid enchantment", failure.getCause().getMessage());
        assertSame(original, Screen.enchantmentsAvailable);
        try (var rendering = host.enter()) {
            assertSame(valid, Screen.enchantmentsAvailable);
            assertSame(rows, Screen.enchantmentsAvailableSortedList);
            assertFalse(Screen.resetScroll);
        }
    }

    @Test void preservesEachHostAndTheOriginalScreenAcrossNestedCallsAndFailure() throws Exception {
        var original = Screen.enchantmentsAvailable;
        var originalRows = Screen.enchantmentsAvailableSortedList;
        var first = new FlowerCatalog(Screen.class);
        var second = new FlowerCatalog(Screen.class);
        first.update(Map.of("fortune", 1), null);
        second.update(Map.of("power", 2, "punch", 3, "smite", 1, "efficiency", 2), "power");
        try (var outer = first.enter()) {
            assertNull(first.enter());
            assertTrue(Screen.resetScroll);
            Screen.resetScroll = false;
            Screen.searchQuery = "fort";
            Screen.sortState = "level";
            assertThrows(IllegalArgumentException.class, () -> {
                try (var inner = second.enter()) {
                    assertEquals("", Screen.searchQuery);
                    assertEquals("alphabetical", Screen.sortState);
                    assertFalse(Screen.resetScroll);
                    Screen.searchQuery = "p";
                    Screen.SortAndAssignAvailableEnchants();
                    try (var returning = first.enter()) {
                        assertEquals("fort", Screen.searchQuery);
                        assertEquals("level", Screen.sortState);
                        assertFalse(Screen.resetScroll);
                        Screen.searchQuery = "fortune";
                    }
                    assertEquals("p", Screen.searchQuery);
                    throw new IllegalArgumentException("native callback failed");
                }
            });
            assertEquals("fortune", Screen.searchQuery);
            assertEquals(List.of("fortune"), Screen.enchantmentsAvailableSortedList);
        }
        try (var returning = second.enter()) {
            assertEquals(List.of("power", "punch"), Screen.enchantmentsAvailableSortedList);
        }
        assertSame(original, Screen.enchantmentsAvailable);
        assertSame(originalRows, Screen.enchantmentsAvailableSortedList);
        assertEquals("outside", Screen.searchQuery);
        assertEquals("alphabetical", Screen.sortState);
        assertFalse(Screen.resetScroll);
    }

    @Test void sortingOnlyOccursWhenThePublisherAppliesNewDataOrChangesTheFilter() throws Exception {
        var host = new FlowerCatalog(Screen.class);
        int before = Screen.sorts;
        host.update(Map.of("unbreaking", 3), "unbreaking");
        List<?> rows;
        try (var initial = host.enter()) {
            rows = Screen.enchantmentsAvailableSortedList;
            Screen.searchQuery = "un";
        }
        for (int frame = 0; frame < 60; frame++) {
            try (var rendering = host.enter()) {
                assertSame(rows, Screen.enchantmentsAvailableSortedList);
            }
        }
        assertEquals(before + 1, Screen.sorts);
        host.update(Map.of("unbreaking", 3, "mending", 1), "unbreaking");
        try (var rendering = host.enter()) {
            assertEquals(List.of("unbreaking"), Screen.enchantmentsAvailableSortedList);
        }
        assertEquals(before + 2, Screen.sorts);
    }
}
