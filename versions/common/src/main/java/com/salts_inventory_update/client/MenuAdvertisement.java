package com.salts_inventory_update.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/** Client-thread snapshot of the menu lists sent in hello and periodic mode packets. */
final class MenuAdvertisement {
    record Snapshot(List<String> forced, List<String> supported) { }

    private final Function<List<String>, List<String>> validate;
    private final Supplier<List<String>> discover;
    private List<String> configured;
    private Snapshot current;

    MenuAdvertisement(Function<List<String>, List<String>> validate, Supplier<List<String>> discover) {
        this.validate = validate;
        this.discover = discover;
    }

    Snapshot sample(List<String> forced, boolean refreshRegistry) {
        // Config lists are mutable. Detect even in-place edits without re-parsing on every tick.
        boolean changed = current == null || !forced.equals(configured);
        if (!changed && !refreshRegistry) return current;
        var validated = changed ? List.copyOf(validate.apply(forced)) : current.forced();
        var supported = current == null || refreshRegistry ? List.copyOf(discover.get()) : current.supported();
        if (changed) configured = new ArrayList<>(forced);
        current = new Snapshot(validated, supported);
        return current;
    }

    void invalidate() {
        configured = null;
        current = null;
    }
}
