package com.salts_inventory_update.compat.toms_storage.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.ToLongFunction;

/** One ordered view shared by rendering, hit testing and controller navigation. */
final class TerminalView<T> {
    private final Function<T, String> name;
    private final Function<T, String> itemId;
    private final ToLongFunction<T> quantity;
    private Object language;
    private List<T> source;
    private String search;
    private int sorting;
    private List<T> visible = List.of();

    TerminalView(Function<T, String> name, Function<T, String> itemId, ToLongFunction<T> quantity) {
        this.name = name;
        this.itemId = itemId;
        this.quantity = quantity;
    }

    /** Source is an immutable snapshot replaced on each update. Language changes on resource reload. */
    List<T> visible(List<T> snapshot, String text, int mode, Object currentLanguage) {
        mode &= 0x1ff;
        if (snapshot == source && text.equals(search) && mode == sorting && currentLanguage == language) {
            return visible;
        }
        String query = text.trim().toLowerCase(Locale.ROOT);
        int sort = mode & 0xff;
        List<Row<T>> rows = new ArrayList<>(snapshot.size());
        for (T entry : snapshot) {
            String label = sort == 1 || !query.isEmpty() ? name.apply(entry) : "";
            if (query.isEmpty() || label.toLowerCase(Locale.ROOT).contains(query)) {
                rows.add(new Row<>(entry, sort == 2 ? itemId.apply(entry) : label));
            }
        }
        Comparator<Row<T>> order = switch (sort) {
            case 1 -> Comparator.comparing(Row<T>::key, String.CASE_INSENSITIVE_ORDER);
            case 2 -> Comparator.comparing(Row<T>::key);
            default -> Comparator.<Row<T>>comparingLong(row -> quantity.applyAsLong(row.entry())).reversed();
        };
        rows.sort((mode & 0x100) == 0 ? order : order.reversed());
        visible = rows.stream().map(Row::entry).toList();
        source = snapshot;
        search = text;
        sorting = mode;
        language = currentLanguage;
        return visible;
    }

    private record Row<T>(T entry, String key) {}
}
