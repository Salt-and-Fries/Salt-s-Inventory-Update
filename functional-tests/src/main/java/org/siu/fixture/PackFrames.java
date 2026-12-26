package org.siu.fixture;

import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

/** Identical sampling in full-pack originals and desktop clients on the two NeoForge targets. */
public final class PackFrames {
    private static final boolean PROFILE = "1".equals(System.getenv("SIU_PACK_PROFILE"));
    private static final long WARMUP_NS = PROFILE ? 12_000_000_000L : 3_000_000_000L;
    private static final long SAMPLE_NS = PROFILE ? 20_000_000_000L : 10_000_000_000L;
    private PackProfile profile;
    private final Map<String, Object> phases = new LinkedHashMap<>();
    private final long[] intervals = new long[32768];
    private final Consumer<Object> frame = event -> recordFrame();
    private int count;
    private long warmupEnd, start, previous, heapStart, gcStart;
    private boolean done;
    private Object bus;

    /** JEI can spend a minute indexing on the render thread after the world first appears.
     * Both locked pack versions expose this optional runtime once the client has started. */
    public static boolean recipesReady() {
        try {
            return ((java.util.Optional<?>) Class.forName("mezz.jei.common.Internal")
                    .getMethod("getOptionalJeiRuntime").invoke(null)).isPresent();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot observe JEI startup", failure);
        }
    }

    public void begin() {
        count = 0;
        start = 0;
        done = false;
        // Shared fixtures also compile on Forge and Fabric. Resolve NeoForge only for the packs.
        try {
            var event = Class.forName("net.neoforged.neoforge.client.event.RenderFrameEvent$Post");
            bus = Class.forName("net.neoforged.neoforge.common.NeoForge").getField("EVENT_BUS").get(null);
            Class.forName("net.neoforged.bus.api.IEventBus").getMethod("addListener", Class.class, Consumer.class)
                    .invoke(bus, event, frame);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot observe NeoForge rendered frames", failure);
        }
        if (PROFILE) profile = new PackProfile();
        warmupEnd = System.nanoTime() + WARMUP_NS;
    }

    private static long heap() {
        var vm = Runtime.getRuntime();
        return vm.totalMemory() - vm.freeMemory();
    }

    private static long collectionTime() {
        return ManagementFactory.getGarbageCollectorMXBeans().stream()
                .mapToLong(bean -> Math.max(0, bean.getCollectionTime())).sum();
    }

    private void recordFrame() {
        if (done) return;
        long now = System.nanoTime();
        if (now < warmupEnd) return;
        if (start == 0) {
            gcStart = collectionTime();
            heapStart = heap();
            if (PROFILE) profile.start();
            previous = start = System.nanoTime();
            return;
        }
        if (count == intervals.length) throw new IllegalStateException("Frame sample overflow");
        intervals[count++] = now - previous;
        previous = now;
        done = now - start >= SAMPLE_NS;
    }

    public boolean done() { return done; }

    public void finish(Path output, String phase, Minecraft mc) {
        long heapEnd = heap(), gcEnd = collectionTime();
        try {
            Class.forName("net.neoforged.bus.api.IEventBus").getMethod("unregister", Object.class).invoke(bus, frame);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot remove frame observer", failure);
        } finally {
            bus = null;
        }
        if (!done || count == 0) throw new IllegalStateException("Missing rendered frames");
        var window = mc.getWindow();
        var sample = new LinkedHashMap<String, Object>();
        sample.put("width", window.getWidth());
        sample.put("height", window.getHeight());
        sample.put("guiScale", window.getGuiScale());
        sample.put("elapsedNs", previous - start);
        sample.put("heapStartBytes", heapStart);
        sample.put("heapEndBytes", heapEnd);
        sample.put("heapLimitBytes", Runtime.getRuntime().maxMemory());
        sample.put("gcMs", gcEnd - gcStart);
        sample.put("frameIntervalsNs", Arrays.copyOf(intervals, count));
        if (PROFILE) sample.put("profile", profile.finish());
        phases.put(phase, sample);
        try {
            Files.writeString(output.resolve("pack-frames.json"), new GsonBuilder().create().toJson(phases));
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }
}
