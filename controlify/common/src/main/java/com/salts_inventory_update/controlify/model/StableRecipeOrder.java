package com.salts_inventory_update.controlify.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

/** Pin the initial selection, refresh ingredient state and discard recipes removed by the server. */
public final class StableRecipeOrder<K, T> {
    private Map<K, T> entries;

    public List<T> update(List<T> available, Predicate<T> initiallyVisible, Function<T, K> key) {
        if (entries == null) {
            entries = new LinkedHashMap<>();
            for (T value : available) {
                if (initiallyVisible.test(value)) entries.putIfAbsent(key.apply(value), value);
            }
        } else {
            // An uncraftable recipe stays pinned. A missing ID must never retain an old result.
            entries.replaceAll((id, value) -> null);
            for (T value : available) entries.replace(key.apply(value), value);
            entries.values().removeIf(Objects::isNull);
        }
        return List.copyOf(entries.values());
    }

    public void reset() { entries = null; }
}
