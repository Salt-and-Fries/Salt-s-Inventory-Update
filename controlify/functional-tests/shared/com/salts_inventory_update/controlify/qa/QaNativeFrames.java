package com.salts_inventory_update.controlify.qa;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Render-thread barriers for input targeting and assertions that depend on native frames. */
public final class QaNativeFrames {
    private static final List<Map<String, Object>> observations = new ArrayList<>();
    private static final List<Map<String, Object>> useSamples = new ArrayList<>();
    private static long completed;
    private static long startFrame;
    private static int requiredFrames;
    private static int waitTicks;
    private static String stage;

    private QaNativeFrames() {}

    public static void completed() {
        completed++;
    }

    /** Distinguish repeated vanilla USE calls within one render from a lost opening trigger. */
    public static void usedItem(String scenario) {
        useSamples.add(Map.of("scenario", scenario, "afterFrame", completed));
    }

    static List<Map<String, Object>> useSamples() {
        return List.copyOf(useSamples);
    }

    static void ready(String name) {
        requiredFrames = switch (name) {
            // Camera targeting follows a server teleport. During a slow initial render the
            // entire tick delay can run against one cached ray. Wait for a complete frame
            // after that render before holding vanilla USE, which repeats every four ticks.
            case "first-workspace-native-USE-camera", "first-reopen-camera-ready", "settle-real-camera-ray" -> 2;
            case "first-ever-LT-opens-workspace", "first-native-LT-reopens-after-close",
                 "persistent-tucked-tabs-after-animation", "persistent-tabs-with-disabled-animations",
                 "native-enlarged-radial-focus-and-selection", "native-return-side-after-enlarged-radial" -> 1;
            default -> 0;
        };
        stage = requiredFrames == 0 ? null : name;
        startFrame = completed;
        waitTicks = 0;
    }

    static boolean observing() {
        return stage != null;
    }

    static boolean waiting() {
        if (!observing() || completed - startFrame >= requiredFrames) return false;
        waitTicks++;
        return true;
    }

    static boolean observe(long tabFrames, long elapsedMs) {
        // The archived controller evidence format contains precisely the two tab observations.
        if (stage.startsWith("persistent-")) {
            observations.add(Map.of("stage", stage, "startCompletedFrame", startFrame,
                "observedCompletedFrame", completed, "waitTicks", waitTicks, "tabFrames", tabFrames, "elapsedMs", elapsedMs));
        }
        return completed - startFrame >= requiredFrames && elapsedMs >= 0 && elapsedMs <= 45_000;
    }

    static List<Map<String, Object>> observations() {
        return List.copyOf(observations);
    }
}
