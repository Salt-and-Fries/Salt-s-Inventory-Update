package org.siu.fixture;

import java.io.IOException;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Set;
import jdk.jfr.FlightRecorder;
import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordingFile;

/** A delayed, finite thread snapshot for stalled hosted 26.2 shutdowns.
 * Never hold the process open, terminate it or modify the test outcome. */
public final class ShutdownTrace {
    private ShutdownTrace() {}

    public static void observe(String version) {
        if (!"26.2".equals(version)) return;
        var observer = new Thread(ShutdownTrace::snapshot, "Hosted shutdown diagnostics");
        observer.setDaemon(true);
        observer.start();
    }

    @SuppressWarnings("deprecation") // The shared observer also compiles against Java 17.
    private static void snapshot() {
        try {
            Thread.sleep(45_000L);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return;
        }
        // FML may have closed its module loader. Use only loaded JDK classes.
        // Do not print thread names, parameters, paths or local variables.
        Set<Long> workers = new HashSet<>();
        System.err.println("SIU_SHUTDOWN_TRACE 45s after stop request");
        for (var entry : Thread.getAllStackTraces().entrySet()) {
            var thread = entry.getKey();
            if (thread.isDaemon() || !thread.isAlive()) continue;
            var trace = entry.getValue();
            workers.add(thread.getId());
            System.err.println("SIU_SHUTDOWN_TRACE worker " + thread.getId() + " " + thread.getState());
            for (int i = 0; i < Math.min(16, trace.length); i++) {
                var frame = trace[i];
                System.err.println("SIU_SHUTDOWN_TRACE " + frame.getClassName() + "." + frame.getMethodName());
            }
            if (workers.size() == 12) break;
        }
        if (FlightRecorder.isInitialized()) {
            for (var recording : FlightRecorder.getFlightRecorder().getRecordings()) {
                if (!recording.getName().equals("siuShutdown")) continue;
                try {
                    origins(recording, workers);
                } catch (IOException failure) {
                    System.err.println("SIU_SHUTDOWN_TRACE read failure " + failure.getClass().getSimpleName());
                }
            }
        }
    }

    private static void origins(Recording recording, Set<Long> workers) throws IOException {
        var path = Files.createTempFile("shutdown", ".jfr");
        try {
            recording.dump(path);
            try (var reader = new RecordingFile(path)) {
                while (reader.hasMoreEvents()) {
                    var event = reader.readEvent();
                    if (!event.getEventType().getName().equals("jdk.ThreadStart")) continue;
                    var thread = event.getThread("thread");
                    if (thread == null || !workers.contains(thread.getJavaThreadId())) continue;
                    System.err.println("SIU_SHUTDOWN_TRACE origin " + thread.getJavaThreadId());
                    if (event.getStackTrace() == null) continue;
                    var frames = event.getStackTrace().getFrames();
                    for (int i = 0; i < Math.min(20, frames.size()); i++) {
                        var method = frames.get(i).getMethod();
                        System.err.println("SIU_SHUTDOWN_TRACE " + method.getType().getName() + "." + method.getName());
                    }
                }
            }
        } finally {
            Files.deleteIfExists(path);
        }
    }
}
