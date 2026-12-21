package com.siu_diagnostics;

import java.util.List;

/** No Minecraft/bootstrap dependencies: validate retention and thread safety. */
public final class HistoryBufferTest {
    private static void require(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) throws Exception {
        var count = new HistoryBuffer(2, 100, 1000);
        count.add(1, "one"); count.add(2, "two"); count.add(3, "three");
        require(count.snapshot(3).equals(List.of("two", "three"))); require(count.discarded() == 1);
        var bytes = new HistoryBuffer(10, 5, 1000);
        bytes.add(1, "é"); bytes.add(2, "界");
        require(bytes.snapshot(2).equals(List.of("界")));
        bytes.add(3, "oversized"); require(bytes.snapshot(3).equals(List.of("界")));
        var age = new HistoryBuffer(10, 100, 10);
        age.add(0, "old"); age.add(8, "new"); require(age.snapshot(11).equals(List.of("new")));
        require(age.snapshot(19).isEmpty());
        var immutable = new HistoryBuffer(3, 100, 1000);
        immutable.add(1, "saved"); var saved = immutable.snapshot(1); immutable.add(2, "later");
        require(saved.equals(List.of("saved")));
        var concurrent = new HistoryBuffer(2000, 100000, Long.MAX_VALUE);
        Thread a = new Thread(() -> { for (int i=0;i<1000;i++) concurrent.add(0,"a"+i); });
        Thread b = new Thread(() -> { for (int i=0;i<1000;i++) concurrent.add(0,"b"+i); });
        a.start(); b.start(); a.join(); b.join(); require(concurrent.snapshot(0).size()==2000);
        System.out.println("PASS: event limit, UTF-8 byte limit, oversized event, age eviction, immutable snapshots, concurrent writers");
    }
}
