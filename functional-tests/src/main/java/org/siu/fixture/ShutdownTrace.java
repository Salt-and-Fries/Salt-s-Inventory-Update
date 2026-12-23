package org.siu.fixture;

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

    private static void snapshot() {
        try {
            Thread.sleep(45_000L);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return;
        }
        // FML may have closed its module loader. Use only loaded JDK classes.
        // Do not print thread names, parameters, paths or local variables.
        int count = 0;
        System.err.println("SIU_SHUTDOWN_TRACE 45s after stop request");
        for (var entry : Thread.getAllStackTraces().entrySet()) {
            var thread = entry.getKey();
            if (thread.isDaemon() || !thread.isAlive()) continue;
            var trace = entry.getValue();
            System.err.println("SIU_SHUTDOWN_TRACE worker " + (++count) + " " + thread.getState());
            for (int i = 0; i < Math.min(16, trace.length); i++) {
                var frame = trace[i];
                System.err.println("SIU_SHUTDOWN_TRACE " + frame.getClassName() + "." + frame.getMethodName());
            }
            if (count == 12) break;
        }
    }
}
