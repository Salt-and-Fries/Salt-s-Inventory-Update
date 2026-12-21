package com.salts_inventory_update.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

/** Immutable placement of visible creative tabs. Native tab identities survive item refreshes. */
final class CreativeTabLayout<T> {
    static final int COLUMNS = 7;
    private static final int SLOTS = COLUMNS * 2;

    record Spec(boolean vanilla, boolean pinned, boolean topRow, int column) {}
    record Placement<T>(T tab, boolean topRow, int column) {}

    private final List<T> tabs;
    private final List<List<Placement<T>>> pages = new ArrayList<>();
    private final Map<T, Integer> pageNumbers = new IdentityHashMap<>();
    private final int pinnedCount;

    CreativeTabLayout(List<T> visible, Function<T, Spec> describe) {
        tabs = List.copyOf(visible);
        List<Placement<T>> pinned = new ArrayList<>();
        List<Placement<T>> pageable = new ArrayList<>();
        List<Placement<T>> modded = new ArrayList<>();
        boolean[] occupied = new boolean[SLOTS];
        // Reserve native positions first. A conflicting or out-of-range extension
        // stays reachable as a regular tab, even if every position was requested.
        List<Spec> specs = tabs.stream().map(describe).toList();
        int pinLimit = tabs.size() > SLOTS ? SLOTS - 1 : SLOTS;
        for (boolean nativePass : new boolean[] {true, false}) {
            for (int i = 0; i < tabs.size(); i++) {
                Spec spec = specs.get(i);
                if (spec.vanilla() != nativePass) continue;
                Placement<T> candidate = new Placement<>(tabs.get(i), spec.topRow(), spec.column());
                int slot = (spec.topRow() ? 0 : COLUMNS) + spec.column();
                if (spec.pinned() && spec.column() >= 0 && spec.column() < COLUMNS
                    && !occupied[slot] && pinned.size() < pinLimit) {
                    occupied[slot] = true;
                    pinned.add(candidate);
                } else {
                    (spec.vanilla() ? pageable : modded).add(candidate);
                }
            }
        }
        Comparator<Placement<T>> order = Comparator.comparing((Placement<T> p) -> !p.topRow())
            .thenComparingInt(Placement::column);
        pinned.sort(order);
        pinnedCount = pinned.size();
        pageable.sort(order);
        pageable.addAll(modded); // Keep extension tabs in registration order.

        List<Placement<T>> page = new ArrayList<>(pinned);
        int slot = 0;
        for (Placement<T> entry : pageable) {
            if (page.size() == SLOTS) {
                pages.add(List.copyOf(page));
                page = new ArrayList<>(pinned);
                slot = 0;
            }
            while (occupied[slot]) slot++;
            page.add(new Placement<>(entry.tab(), slot < COLUMNS, slot % COLUMNS));
            pageNumbers.put(entry.tab(), pages.size());
            slot++;
        }
        pages.add(List.copyOf(page));
    }

    List<T> tabs() { return tabs; }

    /** Check reloads and category visibility without allocating a filtered list per query. */
    boolean matches(Iterable<T> registry, Predicate<T> visible) {
        int index = 0;
        for (T tab : registry) {
            if (!visible.test(tab)) continue;
            if (index >= tabs.size() || tabs.get(index++) != tab) return false;
        }
        return index == tabs.size();
    }

    int maxPage() { return pages.size() - 1; }

    int clamp(int page) { return Math.max(0, Math.min(page, maxPage())); }

    List<Placement<T>> page(int index) { return pages.get(clamp(index)); }

    int pageFor(T tab, int current) {
        Integer page = pageNumbers.get(tab);
        return page == null ? clamp(current) : page;
    }

    boolean pageable(T tab) { return pageNumbers.containsKey(tab); }

    T firstPageable(int page) { return page(page).get(pinnedCount).tab(); }
}
