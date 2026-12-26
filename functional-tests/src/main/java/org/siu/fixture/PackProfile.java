package org.siu.fixture;

import com.sun.management.ThreadMXBean;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordingFile;

/** Full-pack diagnostic runs only. Retain aggregate counts, never raw JVM recordings. */
final class PackProfile {
    private final ThreadMXBean threads = ManagementFactory.getPlatformMXBean(ThreadMXBean.class);
    private final Recording recording = new Recording();
    private final String render = Thread.currentThread().getName();
    private Instant start;
    private long cpu, bytes;

    PackProfile() {
        recording.enable("jdk.ExecutionSample").withPeriod(Duration.ofMillis(10)).withStackTrace();
        recording.enable("jdk.NativeMethodSample").withPeriod(Duration.ofMillis(15)).withStackTrace();
        recording.start();
    }

    void start() {
        cpu = threads.getCurrentThreadCpuTime();
        bytes = threads.getCurrentThreadAllocatedBytes();
        start = Instant.now();
    }

    Map<String, Object> finish() {
        Instant end = Instant.now();
        long renderCpu = threads.getCurrentThreadCpuTime() - cpu;
        long allocated = threads.getCurrentThreadAllocatedBytes() - bytes;
        var summary = new LinkedHashMap<String, Object>();
        summary.put("renderCpuNs", renderCpu);
        summary.put("renderAllocatedBytes", allocated);
        var counts = new HashMap<String, Map<String, Integer>>();
        try (recording) {
            recording.stop();
            var file = Files.createTempFile("siu-frame-sample", ".jfr");
            try {
                recording.dump(file);
                try (var input = new RecordingFile(file)) {
                    while (input.hasMoreEvents()) {
                        var event = input.readEvent();
                        if (event.getStartTime().isBefore(start) || event.getStartTime().isAfter(end)
                                || event.getStackTrace() == null || !event.hasField("sampledThread")) continue;
                        var thread = event.getThread("sampledThread");
                        if (thread == null) continue;
                        String name = thread.getJavaName();
                        if (!render.equals(name) && !"Server thread".equals(name)) continue;
                        String group = (render.equals(name) ? "render" : "server") + "/" + event.getEventType().getName();
                        var bucket = counts.computeIfAbsent(group, key -> new HashMap<>());
                        bucket.merge("samples", 1, Integer::sum);
                        boolean leaf = true;
                        for (var frame : event.getStackTrace().getFrames()) {
                            var method = frame.getMethod();
                            if (method == null) continue;
                            String owner = method.getType().getName();
                            String location = owner + "." + method.getName();
                            if (leaf) bucket.merge("leaf " + location, 1, Integer::sum);
                            leaf = false;
                            if ((owner.startsWith("com.salts_inventory_update.")
                                    && !owner.contains(".functionaltest.")) || method.getName().contains("siu$")
                                    || method.getName().contains("salts_inventory_update$")) {
                                bucket.merge("siu " + location, 1, Integer::sum);
                                break;
                            }
                        }
                    }
                }
            } finally {
                Files.deleteIfExists(file);
            }
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
        summary.put("samples", counts);
        return summary;
    }
}
