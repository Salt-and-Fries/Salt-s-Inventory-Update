package com.salts_inventory_update.controlify.qa;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Render-thread barriers for input targeting and assertions that depend on native frames. */
public final class QaNativeFrames {
    // Visual assertions must declare their render dependency at the step that
    // consumes it. Stage labels are report identifiers and may be renamed.
    enum Requirement {
        NONE(0), PRESENTED(1), TAB_OBSERVATION(1),
        // After a teleport the current frame may still use its cached camera ray.
        FRESH_CAMERA_RAY(2);

        private final int frames;
        Requirement(int frames) { this.frames = frames; }
    }

    private static final List<Map<String, Object>> observations = new ArrayList<>();
    private static final List<Map<String, Object>> useSamples = new ArrayList<>();
    private static long completed;
    private static long startFrame;
    private static Requirement requirement = Requirement.NONE;
    private static int waitTicks;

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

    static void ready(Requirement frames) {
        requirement = frames;
        startFrame = completed;
        waitTicks = 0;
    }

    static boolean observing() {
        return requirement != Requirement.NONE;
    }

    static boolean waiting() {
        if (completed - startFrame >= requirement.frames) return false;
        waitTicks++;
        return true;
    }

    static boolean observe(String stage, long tabFrames, long elapsedMs) {
        // The archived controller evidence format contains precisely the two tab observations.
        if (requirement == Requirement.TAB_OBSERVATION) {
            observations.add(Map.of("stage", stage, "startCompletedFrame", startFrame,
                "observedCompletedFrame", completed, "waitTicks", waitTicks, "tabFrames", tabFrames, "elapsedMs", elapsedMs));
        }
        return completed - startFrame >= requirement.frames && elapsedMs >= 0 && elapsedMs <= 45_000;
    }

    static List<Map<String, Object>> observations() {
        return List.copyOf(observations);
    }
}
