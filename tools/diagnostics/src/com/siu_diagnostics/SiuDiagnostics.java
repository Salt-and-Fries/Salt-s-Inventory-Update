package com.siu_diagnostics;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.*;
import java.nio.file.*;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;

/** Temporary, local, read-only evidence collector. No packets, commands or gameplay automation. */
public final class SiuDiagnostics implements ClientModInitializer {
    private static final Logger LOG = LoggerFactory.getLogger("siu_diagnostics");
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().serializeNulls().create();
    private static final Path ROOT = FabricLoader.getInstance().getGameDir().resolve("siu-diagnostics");
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "SIU diagnostic files"); t.setDaemon(true); return t;
    });
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("uuuuMMdd-HHmmss-SSS").withZone(ZoneOffset.UTC);
    private long ticks, cooldownUntil;
    private Capture capture;

    private static final class Capture {
        final Path directory;
        final Object connection;
        final UUID player;
        final long started, secondTick;
        final List<CompletableFuture<Void>> writes = new ArrayList<>();
        final List<String> precedingHistory;
        boolean second;
        Capture(Path directory, Minecraft mc, long tick) {
            this.directory = directory; connection = mc.getConnection();
            player = mc.player == null ? null : mc.player.getUUID();
            started = System.nanoTime(); secondTick = tick + 20;
            precedingHistory = HistoryRecorder.snapshot();
        }
    }

    @Override public void onInitializeClient() {
        try {
            Files.createDirectories(ROOT.resolve("captures"));
            status("idle", null);
            HistoryRecorder.initialize();
            ClientTickEvents.END_CLIENT_TICK.register(this::tick);
            LOG.info("Local diagnostics ready. Create {} to capture; no gameplay input is injected.", ROOT.resolve("capture.request"));
        } catch (Exception e) { LOG.error("Diagnostics disabled: cannot initialize local output", e); }
    }

    private void tick(Minecraft mc) {
        ticks++;
        try {
            HistoryRecorder.tick(mc, ticks);
            if (capture != null) {
                if (!capture.second && ticks >= capture.secondTick) {
                    sample(mc, capture, 2); capture.second = true;
                    HistoryRecorder.record("capture.second-sample", Map.of("directory", capture.directory.getFileName().toString()));
                    var history = new LinkedHashSet<>(capture.precedingHistory);
                    history.addAll(HistoryRecorder.snapshot());
                    Path historyFile = capture.directory.resolve("history.jsonl");
                    var info = HistoryRecorder.info();
                    capture.writes.add(CompletableFuture.runAsync(() -> {
                        try { Files.write(historyFile, history); }
                        catch (Exception e) { write(historyFile.resolveSibling("history-error.json"), Map.of("error", e.toString())); }
                        write(historyFile.resolveSibling("history-info.json"), info);
                    }, IO));
                }
                boolean done = capture.second && capture.writes.stream().allMatch(CompletableFuture::isDone);
                if (done || System.nanoTime() - capture.started > TimeUnit.SECONDS.toNanos(30)) {
                    write(capture.directory.resolve("completion.json"), row("status", done ? "complete" : "partial-timeout",
                        "time", now(), "note", "Client and server samples are scheduled separately; compare their timestamps. Screenshots show the last rendered framebuffer."));
                    status(done ? "complete" : "partial-timeout", capture.directory);
                    LOG.info("Diagnostic capture saved to {}", capture.directory);
                    capture = null;
                }
                return;
            }
            // Capture trigger is checked twice a second. Contents are never evaluated.
            if (ticks % 10 != 0 || ticks < cooldownUntil || !Files.isRegularFile(ROOT.resolve("capture.request"))) return;
            Files.delete(ROOT.resolve("capture.request"));
            Path directory = ROOT.resolve("captures").resolve(STAMP.format(Instant.now()) + "-" + UUID.randomUUID().toString().substring(0, 8));
            Files.createDirectories(directory);
            HistoryRecorder.record("capture.requested", Map.of("directory", directory.getFileName().toString()));
            capture = new Capture(directory, mc, ticks);
            cooldownUntil = ticks + 100;
            status("capturing", directory);
            List<Object> mods = new ArrayList<>();
            FabricLoader.getInstance().getAllMods().stream().sorted(Comparator.comparing(m -> m.getMetadata().getId())).forEach(m ->
                mods.add(row("id", m.getMetadata().getId(), "version", m.getMetadata().getVersion().getFriendlyString())));
            Capture current = capture;
            current.writes.add(CompletableFuture.runAsync(() -> {
                write(current.directory.resolve("environment.json"), row("time", now(), "minecraft", "1.20.1", "helper", "0.2.0", "mods", mods,
                    "scope", "Local read-only capture; no uploads, menu refreshes, world edits or packets. Log excerpt may contain names or server addresses."));
                copyLogTail(current.directory);
            }, IO));
            sample(mc, current, 1);
        } catch (Exception | LinkageError e) {
            LOG.error("Diagnostic capture failed; gameplay remains unchanged", e);
            if (capture != null) write(capture.directory.resolve("error.json"), row("time", now(), "error", e.toString()));
            capture = null; cooldownUntil = ticks + 100;
        }
    }

    private void sample(Minecraft mc, Capture current, int number) {
        String prefix = "sample-" + number;
        Map<String, Object> client;
        try {
            boolean same = mc.getConnection() == current.connection && Objects.equals(current.player, mc.player == null ? null : mc.player.getUUID());
            client = row("time", now(), "sameConnectionAndPlayerAsFirstSample", same, "screen", identity(mc.screen),
                "guiWidth", mc.getWindow().getGuiScaledWidth(), "guiHeight", mc.getWindow().getGuiScaledHeight(),
                "paused", mc.isPaused(), "player", mc.player == null ? null : player(mc.player));
            if (mc.screen instanceof AbstractContainerScreen<?> screen) client.put("screenMenu", menu(screen.getMenu()));
            client.put("siu", siu(mc));
            client.put("smoothSwapping", optionalStatic("dev.shwg.smoothswapping.SmoothSwapping",
                "swaps", "oldStacks", "currentStacks", "oldCursorStack", "currentCursorStack", "clickSwap", "clickSwapStack"));
        } catch (Exception | LinkageError e) { client = row("time", now(), "error", e.toString()); }
        Map<String, Object> snapshot = client;
        current.writes.add(CompletableFuture.runAsync(() -> write(current.directory.resolve(prefix + "-client.json"), snapshot), IO));
        try {
            NativeImage image = Screenshot.takeScreenshot(mc.getMainRenderTarget());
            current.writes.add(CompletableFuture.runAsync(() -> {
                try (image) { image.writeToFile(current.directory.resolve(prefix + "-screen.png").toFile()); }
                catch (Exception e) { write(current.directory.resolve(prefix + "-screen-error.json"), row("error", e.toString())); }
            }, IO));
        } catch (Exception | LinkageError e) {
            write(current.directory.resolve(prefix + "-screen-error.json"), row("error", e.toString()));
        }
        var server = mc.getSingleplayerServer();
        if (server == null || current.player == null) {
            write(current.directory.resolve(prefix + "-server.json"), row("time", now(), "status", server == null ? "unavailable: no integrated server (title screen or multiplayer)" : "unavailable: no player"));
            return;
        }
        CompletableFuture<Void> serverWrite = new CompletableFuture<>();
        current.writes.add(serverWrite);
        server.execute(() -> {
            Map<String, Object> snapshotServer;
            try {
                var player = server.getPlayerList().getPlayer(current.player);
                snapshotServer = row("time", now(), "status", player == null ? "player no longer connected" : "available", "player", player == null ? null : player(player));
                if (player != null) {
                    List<Object> menus = new ArrayList<>();
                    try {
                        Class<?> api = Class.forName("com.salts_inventory_update.api.server.desktop.DesktopSessions");
                        Predicate<AbstractContainerMenu> visit = m -> { if (menus.size() < 128) menus.add(menu(m)); return false; };
                        api.getMethod("hasOpenSessionMatching", Player.class, Predicate.class).invoke(null, player, visit);
                        snapshotServer.put("siuDetachedMenus", menus);
                    } catch (ClassNotFoundException absent) { snapshotServer.put("siuDetachedMenus", "SIU not installed"); }
                    catch (Exception | LinkageError e) { snapshotServer.put("siuDetachedMenusError", e.toString()); }
                }
            } catch (Exception | LinkageError e) { snapshotServer = row("time", now(), "error", e.toString()); }
            Map<String, Object> result = snapshotServer;
            IO.execute(() -> { try { write(current.directory.resolve(prefix + "-server.json"), result); } finally { serverWrite.complete(null); } });
        });
    }

    private static Map<String, Object> player(Player player) {
        List<Object> inventory = new ArrayList<>();
        var inv = player.getInventory();
        for (int i = 0; i < Math.min(inv.getContainerSize(), 512); i++) inventory.add(row("index", i, "item", item(inv.getItem(i))));
        return row("identity", identity(player), "uuid", player.getUUID().toString(), "selectedHotbar", inv.selected,
            "inventory", inventory, "inventoryMenu", menu(player.inventoryMenu), "activeMenu", menu(player.containerMenu));
    }

    private static Map<String, Object> menu(AbstractContainerMenu menu) {
        if (menu == null) return null;
        List<Object> slots = new ArrayList<>();
        for (int i = 0; i < Math.min(menu.slots.size(), 4096); i++) {
            Slot s = menu.slots.get(i);
            try { slots.add(row("menuIndex", i, "slotIndex", s.index, "physicalIndex", s.getContainerSlot(), "x", s.x, "y", s.y,
                "slot", identity(s), "backingContainer", identity(s.container), "item", item(s.getItem()))); }
            catch (Exception e) { slots.add(row("menuIndex", i, "error", e.toString())); }
        }
        return row("identity", identity(menu), "containerId", menu.containerId, "stateId", menu.getStateId(),
            "carried", item(menu.getCarried()), "slotCount", menu.slots.size(), "slots", slots);
    }

    static Map<String, Object> item(ItemStack stack) {
        if (stack == null) return null;
        String nbt;
        try { nbt = stack.isEmpty() ? "{}" : limit(stack.save(new CompoundTag()).toString(), 16384); }
        catch (Exception e) { nbt = "capture error: " + e; }
        return row("id", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(), "count", stack.getCount(), "empty", stack.isEmpty(), "nbt", nbt);
    }

    private static Object siu(Minecraft mc) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            Class<?> type = Class.forName("com.salts_inventory_update.client.InventoryDesktopScreen");
            Object desktop = type.getMethod("current", Minecraft.class).invoke(null, mc);
            result.put("desktop", identity(desktop));
            result.put("desktopFields", fields(desktop, "desktopId", "sharedCarried", "hotbarOnly", "windows", "sessions"));
        } catch (ClassNotFoundException e) { result.put("desktop", "SIU not installed"); }
        catch (Exception | LinkageError e) { result.put("desktopError", e.toString()); }
        result.put("sync", optionalStatic("com.salts_inventory_update.client.DesktopContainerClient",
            "SESSION_STATE_IDS", "SESSION_SOURCE_KEYS", "SOURCE_SESSIONS", "SESSION_SNAPSHOTS", "CLICK_SEQUENCES",
            "nextClickSequence", "inFlightClickSequence", "clickSequenceSentAt", "slotMutationDiscardEpoch", "clickSequencesBlocked", "protocolRejected"));
        result.put("nativeView", optionalStatic("com.salts_inventory_update.client.NativeContainerView", "active", "retiring", "retiringView", "switching"));
        return result;
    }

    private static Object optionalStatic(String name, String... names) {
        try { return fields(Class.forName(name), names); }
        catch (ClassNotFoundException e) { return "not installed"; }
        catch (LinkageError e) { return row("error", e.toString()); }
    }

    private static Object fields(Object owner, String... names) {
        if (owner == null) return null;
        Map<String, Object> result = new LinkedHashMap<>();
        for (String name : names) {
            try { result.put(name, value(field(owner, name), 0)); }
            catch (Exception | LinkageError e) { result.put(name, row("unavailable", e.getClass().getSimpleName())); }
        }
        return result;
    }

    static Object field(Object owner, String name) throws ReflectiveOperationException {
        Class<?> type = owner instanceof Class<?> c ? c : owner.getClass();
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try { Field f = c.getDeclaredField(name); f.setAccessible(true); return f.get(owner instanceof Class<?> ? null : owner); }
            catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(name);
    }

    // Bounded, known data only. Never invoke arbitrary getters or serialize whole mod object graphs.
    private static Object value(Object object, int depth) {
        if (object == null) return null;
        if (object instanceof String s) return limit(s, 4096);
        if (object instanceof Number || object instanceof Boolean) return object;
        if (object instanceof UUID || object instanceof Enum<?>) return object.toString();
        if (object instanceof ItemStack stack) return item(stack);
        if (object instanceof AbstractContainerMenu m) return menu(m);
        if (depth >= 5) return identity(object);
        if (object instanceof AtomicReference<?> reference) return value(reference.get(), depth + 1);
        if (object instanceof Map<?, ?> map) {
            Map<String, Object> result = row("size", map.size()); int count = 0;
            for (var entry : map.entrySet()) {
                if (count++ == 128) { result.put("truncated", true); break; }
                String key = entry.getKey() instanceof Number || entry.getKey() instanceof String ? entry.getKey().toString() : identity(entry.getKey());
                result.put(limit(key, 256), value(entry.getValue(), depth + 1));
            }
            return result;
        }
        if (object instanceof Iterable<?> iterable) {
            List<Object> result = new ArrayList<>(); int count = 0;
            for (Object entry : iterable) { if (count++ == 128) { result.add("truncated at 128"); break; } result.add(value(entry, depth + 1)); }
            return result;
        }
        String type = object.getClass().getName();
        if (type.endsWith("InventoryDesktopScreen$InventoryWindow")) return selected(object, depth,
            "kind", "title", "x", "y", "width", "height", "session", "legacyMenu", "focused", "persistentHidden", "companionHidden",
            "locked", "pinMode", "scrollRow", "apiInstanceId", "apiInputRevision", "apiViewKey", "apiState", "apiModel");
        if (type.endsWith(".DesktopContainerSession")) return selected(object, depth,
            "sessionId", "menu", "title", "sourceKey", "specialKind", "columns", "closed", "minSlotX", "minSlotY", "contentWidth", "contentHeight");
        if (type.endsWith(".NativeContainerView")) return selected(object, depth, "screen", "presentation", "previousMenu", "context");
        if (!(type.startsWith("com.salts_inventory_update.") || type.startsWith("dev.shwg.smoothswapping."))) return identity(object);
        Map<String, Object> result = row("identity", identity(object));
        int count = 0;
        for (Class<?> c = object.getClass(); c != null && c.getName().startsWith(type.startsWith("com.salts") ? "com.salts_inventory_update." : "dev.shwg.smoothswapping."); c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.isSynthetic() || count++ >= 160) continue;
                String name = f.getName();
                if (name.toLowerCase(Locale.ROOT).matches(".*(token|nonce|secret|password).*")) continue;
                try {
                    f.setAccessible(true); Object child = f.get(object);
                    // Do not traverse a native view back into the whole desktop.
                    result.put(name, name.equals("desktop") ? identity(child) : value(child, depth + 1));
                } catch (Exception | LinkageError e) { result.put(name, "unavailable"); }
            }
        }
        return result;
    }

    private static Object selected(Object owner, int depth, String... names) {
        Map<String, Object> result = row("identity", identity(owner));
        for (String name : names) {
            try { result.put(name, value(field(owner, name), depth + 1)); }
            catch (Exception | LinkageError e) { result.put(name, "unavailable"); }
        }
        return result;
    }

    private static String identity(Object value) { return value == null ? null : value.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(value)); }
    private static String now() { return Instant.now().toString(); }
    private static String limit(String s, int length) { return s.length() > length ? s.substring(0, length) + " [truncated]" : s; }
    private static Map<String, Object> row(Object... pairs) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) map.put((String) pairs[i], pairs[i + 1]);
        return map;
    }
    private static void status(String state, Path directory) { write(ROOT.resolve("status.json"), row("state", state, "time", now(), "capture", directory == null ? null : directory.toString())); }
    private static void write(Path path, Object value) {
        try {
            Path temporary = path.resolveSibling(path.getFileName() + ".tmp");
            Files.writeString(temporary, JSON.toJson(value));
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) { LOG.error("Could not save diagnostic file {}", path.getFileName(), e); }
    }
    private static void copyLogTail(Path directory) {
        Path log = FabricLoader.getInstance().getGameDir().resolve("logs/latest.log");
        try (var input = java.nio.channels.FileChannel.open(log, StandardOpenOption.READ)) {
            long length = input.size(); input.position(Math.max(0, length - 131072));
            java.nio.ByteBuffer buffer = java.nio.ByteBuffer.allocate((int) Math.min(length, 131072));
            while (buffer.hasRemaining() && input.read(buffer) > 0) { }
            Files.write(directory.resolve("latest-log-tail.txt"), Arrays.copyOf(buffer.array(), buffer.position()));
        } catch (Exception e) { write(directory.resolve("log-error.json"), row("error", e.toString())); }
    }
}
