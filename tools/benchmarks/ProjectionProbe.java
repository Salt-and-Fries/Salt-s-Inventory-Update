package com.salts_inventory_update.compat.toms_storage.client;
import java.util.*;
public class ProjectionProbe {
    record Row(String name, int quantity) {}
    static long labels;
    static String label(Row row) { labels++; return row.name(); }
    static final Object language = new Object();
    static final List<Row> source = new ArrayList<>();
    static final TerminalView<Row> view = new TerminalView<>(ProjectionProbe::label, Row::name, Row::quantity);
    static volatile List<Row> sink;
    static List<Row> baseline(String search) {
        String normalized = search.toLowerCase(Locale.ROOT).trim();
        List<Row> entries = new ArrayList<>();
        for (Row row : source) {
            if (normalized.isEmpty() || label(row).toLowerCase(Locale.ROOT).contains(normalized)) entries.add(row);
        }
        entries.sort(Comparator.comparing(ProjectionProbe::label, String.CASE_INSENSITIVE_ORDER));
        return entries;
    }
    static void run(boolean optimized, int count, boolean report) {
        labels = 0;
        long start = System.nanoTime();
        for (int i = 0; i < count; i++) {
            sink = optimized ? view.visible(source, "ore", 1, language) : baseline("ore");
        }
        long elapsed = System.nanoTime() - start;
        if (report) System.out.printf("optimized=%s lookups=%d labels=%d elapsedMs=%.3f rows=%d%n", optimized, count, labels, elapsed/1e6, sink.size());
    }
    public static void main(String[] args) {
        for (int i=0; i < 2048; i++) source.add(new Row((i % 2 == 0 ? "Ore" : "Cube") + i, i));
        Collections.shuffle(source, new Random(745));
        if (!baseline("ore").equals(view.visible(source, "ore", 1, language))) throw new AssertionError();
        for (boolean optimized : new boolean[]{false,true}) run(optimized, 150, false);
        for (int j=0; j<3; j++) {
            run(false, 1000, true);
            view.visible(source, "cube", 1, language);
            run(true, 1000, true);
        }
    }
}
