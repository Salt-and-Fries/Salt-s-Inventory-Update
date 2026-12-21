package com.siu_diagnostics;

import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.List;

/** Bounded immutable JSON records shared by the client and integrated-server threads. */
final class HistoryBuffer {
    private record Entry(long time, String json, int bytes) { }
    private final ArrayDeque<Entry> entries = new ArrayDeque<>();
    private final int maxEvents, maxBytes;
    private final long maxAge;
    private int bytes;
    private long discarded;
    HistoryBuffer(int maxEvents, int maxBytes, long maxAge) {
        if (maxEvents < 1 || maxBytes < 1 || maxAge < 1) throw new IllegalArgumentException();
        this.maxEvents = maxEvents; this.maxBytes = maxBytes; this.maxAge = maxAge;
    }
    synchronized void add(long now, String json) {
        int size = json.getBytes(StandardCharsets.UTF_8).length + 1;
        trim(now);
        if (size > maxBytes) { discarded++; return; }
        entries.addLast(new Entry(now, json, size)); bytes += size;
        while (entries.size() > maxEvents || bytes > maxBytes) removeFirst();
    }
    synchronized List<String> snapshot(long now) { trim(now); return entries.stream().map(Entry::json).toList(); }
    synchronized long discarded() { return discarded; }
    private void trim(long now) { while (!entries.isEmpty() && now - entries.peekFirst().time() > maxAge) removeFirst(); }
    private void removeFirst() { bytes -= entries.removeFirst().bytes(); discarded++; }
}
