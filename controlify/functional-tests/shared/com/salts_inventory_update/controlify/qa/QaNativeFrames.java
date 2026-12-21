package com.salts_inventory_update.controlify.qa;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Render-thread barriers for assertions that read cached frame data after a model transition. */
public final class QaNativeFrames {
    private static final List<Map<String, Object>> observations = new ArrayList<>();
    private static long completed;
    private static long startFrame;
    private static int waitTicks;
    private static String stage;

    private QaNativeFrames() {}

    public static void completed() {
        completed++;
    }

    static void ready(String name) {
        stage = switch (name) {
            case "persistent-tucked-tabs-after-animation", "persistent-tabs-with-disabled-animations",
                 "native-enlarged-radial-focus-and-selection", "native-return-side-after-enlarged-radial" -> name;
            default -> null;
        };
        startFrame = completed;
        waitTicks = 0;
    }

    static boolean observing() {
        return stage != null;
    }

    static boolean waiting() {
        if (!observing() || completed > startFrame) return false;
        waitTicks++;
        return true;
    }

    static boolean observe(long tabFrames, long elapsedMs) {
        // The archived controller evidence format contains precisely the two tab observations.
        if (stage.startsWith("persistent-")) {
            observations.add(Map.of("stage", stage, "startCompletedFrame", startFrame,
                "observedCompletedFrame", completed, "waitTicks", waitTicks, "tabFrames", tabFrames, "elapsedMs", elapsedMs));
        }
        return completed > startFrame && elapsedMs >= 0 && elapsedMs <= 45_000;
    }

    static List<Map<String, Object>> observations() {
        return List.copyOf(observations);
    }
}
