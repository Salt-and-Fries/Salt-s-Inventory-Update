package com.salts_inventory_update.compat.toms_storage.client;

import java.lang.ref.WeakReference;
import java.util.LinkedHashMap;

/** Client-thread search history, confined to one connection and its most recent terminals. */
final class TerminalSearchHistory {
    private static final int LIMIT = 128;
    private final LinkedHashMap<String, String> searches = new LinkedHashMap<>(16, 0.75f, true);
    private WeakReference<Object> connection = new WeakReference<>(null);

    String recall(Object current, String key) {
        select(current);
        return searches.get(key);
    }

    void remember(Object current, String key, String value) {
        select(current);
        if (value == null || value.isEmpty() || current == null) searches.remove(key);
        else {
            searches.put(key, value);
            if (searches.size() > LIMIT) searches.remove(searches.keySet().iterator().next());
        }
    }

    private void select(Object current) {
        if (current == null || connection.get() != current) {
            searches.clear();
            connection = new WeakReference<>(current);
        }
    }
}
