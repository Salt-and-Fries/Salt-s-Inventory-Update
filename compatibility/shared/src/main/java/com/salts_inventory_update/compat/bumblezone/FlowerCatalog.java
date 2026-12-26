package com.salts_inventory_update.compat.bumblezone;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate.NativeScope;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The publisher's screen stores these five fields globally. Bind them only for the
 * duration of a client-thread native call. Search and sort still run on the real screen. */
final class FlowerCatalog {
    private static FlowerCatalog active;
    private final Field available, sorted, query, order, reset;
    private final Method sort;
    private final State hosted = new State();
    private final State outside = new State();

    static FlowerCatalog create() {
        try {
            return new FlowerCatalog(Class.forName(
                "com.telepathicgrunt.the_bumblezone.client.screens.CrystallineFlowerScreen"));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Bumblezone enchantment screen", failure);
        }
    }

    FlowerCatalog(Class<?> screen) throws ReflectiveOperationException {
        available = screen.getField("enchantmentsAvailable");
        sorted = screen.getField("enchantmentsAvailableSortedList");
        query = screen.getField("searchQuery");
        order = screen.getField("sortState");
        reset = screen.getField("resetScroll");
        sort = screen.getMethod("SortAndAssignAvailableEnchants");
        hosted.entries = new HashMap<>();
        hosted.rows = new ArrayList<>();
        hosted.filter = "";
        hosted.ordering = order.get(null);
    }

    private final class State {
        Map<?, ?> entries;
        List<?> rows;
        String filter;
        Object ordering;
        boolean resetScroll;

        void capture() {
            try {
                entries = (Map<?, ?>) available.get(null);
                rows = (List<?>) sorted.get(null);
                filter = (String) query.get(null);
                ordering = order.get(null);
                resetScroll = reset.getBoolean(null);
            } catch (IllegalAccessException failure) {
                throw new IllegalStateException("Reading Bumblezone enchantment state", failure);
            }
        }

        void install() {
            try {
                available.set(null, entries);
                sorted.set(null, rows);
                query.set(null, filter);
                order.set(null, ordering);
                reset.setBoolean(null, resetScroll);
            } catch (IllegalAccessException failure) {
                throw new IllegalStateException("Restoring Bumblezone enchantment state", failure);
            }
        }
    }

    NativeScope enter() {
        FlowerCatalog previous = active;
        if (previous == this) return null;
        // Save into the suspended host itself so A -> B -> A sees A's latest changes.
        State restore = previous == null ? outside : previous.hosted;
        restore.capture();
        try {
            hosted.install();
            active = this;
        } catch (RuntimeException failure) {
            restore.install();
            throw failure;
        }
        return () -> {
            try {
                hosted.capture();
            } finally {
                active = previous;
                restore.install();
            }
        };
    }

    void update(Map<?, ?> entries, Object selected) throws ReflectiveOperationException {
        try (var binding = enter()) {
            // Restoring the outer screen alone would leave this host with the new
            // map and old rows if the publisher rejected an entry during sorting.
            var before = new State();
            before.capture();
            boolean committed = false;
            try {
                available.set(null, entries);
                sort.invoke(null);
                // Match the native handler's reset for a missing selection or one page.
                var rows = (List<?>) sorted.get(null);
                if (rows.size() <= 3 || selected == null || !entries.containsKey(selected)) reset.setBoolean(null, true);
                committed = true;
            } finally {
                if (!committed) before.install();
            }
        }
    }
}
