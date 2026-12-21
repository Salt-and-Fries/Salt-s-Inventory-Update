package com.siu_diagnostics;

import com.google.gson.Gson;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.protocol.game.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

/** Observation only: never sends packets, changes screens, refreshes menus, or consumes input. */
public final class HistoryRecorder {
    static final int MAX_EVENTS = 12000, MAX_BYTES = 8 * 1024 * 1024;
    private static final Gson JSON = new Gson();
    private static final HistoryBuffer HISTORY = new HistoryBuffer(MAX_EVENTS, MAX_BYTES, TimeUnit.MINUTES.toNanos(10));
    private static final AtomicBoolean SERVER_PENDING = new AtomicBoolean();
    private static final Map<String, Integer> PACKET_HOOKS = new LinkedHashMap<>();
    private static final Items CLIENT_ITEMS = new Items(), SERVER_ITEMS = new Items();
    private static final long STARTED = System.nanoTime();
    private static long sequence;
    private static String lastClient = "", lastServer = "";
    private static boolean failed;

    static void initialize() {
        record("history.started", row("version", "0.2.0", "maxMinutes", 10, "maxEvents", MAX_EVENTS, "maxBytes", MAX_BYTES));
        ScreenEvents.AFTER_INIT.register((mc, screen, width, height) -> guarded(() -> {
            var initialized = context(mc); initialized.put("receiver", identity(screen)); record("screen.initialized", initialized);
            ScreenMouseEvents.beforeMouseClick(screen).register((s, x, y, button) -> mouse("mouse.press.before", s, x, y, button));
            ScreenMouseEvents.afterMouseClick(screen).register((s, x, y, button) -> mouse("mouse.press.after", s, x, y, button));
            ScreenMouseEvents.afterMouseRelease(screen).register((s, x, y, button) -> mouse("mouse.release", s, x, y, button));
            ScreenMouseEvents.beforeMouseScroll(screen).register((s, x, y, horizontal, vertical) -> guarded(() -> {
                var data = context(mc); data.putAll(row("receiver", identity(s), "x", x, "y", y, "horizontal", horizontal, "vertical", vertical)); record("mouse.scroll", data);
            }));
            ScreenKeyboardEvents.beforeKeyPress(screen).register((s, key, scan, modifiers) -> key("control.press", s, key, scan, modifiers));
            ScreenKeyboardEvents.afterKeyRelease(screen).register((s, key, scan, modifiers) -> key("control.release", s, key, scan, modifiers));
        }));
    }
    private static void mouse(String type, Screen screen, double x, double y, int button) {
        guarded(() -> {
            var data = context(Minecraft.getInstance());
            data.putAll(row("receiver", identity(screen), "x", x, "y", y, "button", button, "shift", Screen.hasShiftDown(), "control", Screen.hasControlDown(), "alt", Screen.hasAltDown()));
            if (screen instanceof AbstractContainerScreen<?> container) {
                int left = numberField(screen, "leftPos", "field_2776"), top = numberField(screen, "topPos", "field_2800");
                data.put("nativeOrigin", row("x", left, "y", top));
                for (var slot : container.getMenu().slots) if (x >= left + slot.x - 1 && x < left + slot.x + 17 && y >= top + slot.y - 1 && y < top + slot.y + 17) {
                    data.put("nativeSlot", row("menuIndex", slot.index, "physicalIndex", slot.getContainerSlot(), "backing", identity(slot.container), "item", item(slot.getItem()))); break;
                }
            }
            record(type, data);
        });
    }
    private static void key(String type, Screen screen, int key, int scan, int modifiers) {
        var mc = Minecraft.getInstance();
        // Navigation/modifiers only. No typed characters, chat, or search strings.
        if (!(key == 256 || key == 258 || key >= 340 && key <= 347 || mc.options.keyInventory.matches(key, scan))) return;
        guarded(() -> { var data = context(mc); data.putAll(row("receiver", identity(screen), "key", key, "modifiers", modifiers)); record(type, data); });
    }
    static void tick(Minecraft mc, long tick) {
        guarded(() -> {
            var state = context(mc); String fingerprint = JSON.toJson(state);
            if (!fingerprint.equals(lastClient)) { record("client.context", state); lastClient = fingerprint; }
            if (mc.player != null) CLIENT_ITEMS.observe("client", mc.player); else CLIENT_ITEMS.reset();
            var server = mc.getSingleplayerServer();
            if (server == null || mc.player == null) SERVER_PENDING.set(false);
            if (tick % 10 == 0 && server != null && mc.player != null && SERVER_PENDING.compareAndSet(false, true)) {
                UUID playerId = mc.player.getUUID();
                server.execute(() -> {
                    try {
                        var player = server.getPlayerList().getPlayer(playerId);
                        if (player == null) { SERVER_ITEMS.reset(); return; }
                        var data = row("server", identity(server), "player", identity(player), "activeMenu", menu(player.containerMenu), "inventoryMenu", menu(player.inventoryMenu));
                        var sessions = new ArrayList<Object>();
                        try {
                            Predicate<AbstractContainerMenu> visit = m -> { if (sessions.size() < 128) sessions.add(menu(m)); return false; };
                            Class.forName("com.salts_inventory_update.api.server.desktop.DesktopSessions").getMethod("hasOpenSessionMatching", Player.class, Predicate.class).invoke(null, player, visit);
                            data.put("detachedMenus", sessions);
                        } catch (ClassNotFoundException ignored) { }
                        catch (ReflectiveOperationException | LinkageError e) { data.put("detachedMenusUnavailable", e.getClass().getSimpleName()); }
                        String current = JSON.toJson(data);
                        if (!current.equals(lastServer)) { record("server.context", data); lastServer = current; }
                        SERVER_ITEMS.observe("server", player);
                    } catch (Exception | LinkageError e) { failure(e); }
                    finally { SERVER_PENDING.set(false); }
                });
            }
        });
    }
    /** Tail of vanilla's normal client-thread handler: this only records what was received/applied. */
    public static void slotPacket(ClientboundContainerSetSlotPacket packet) {
        guarded(() -> {
            var mc = Minecraft.getInstance(); var player = mc.player; if (player == null) return;
            int id = packet.getContainerId(), slot = packet.getSlot();
            AbstractContainerMenu target = id == 0 ? player.inventoryMenu : player.containerMenu;
            Object after = id == -1 ? item(player.containerMenu.getCarried())
                : id == -2 ? slot >= 0 && slot < player.getInventory().getContainerSize() ? item(player.getInventory().getItem(slot)) : null
                : slot >= 0 && slot < target.slots.size() ? item(target.slots.get(slot).getItem()) : null;
            boolean stalePlayerRoute = id == 0 && !InventoryMenu.isHotbarSlot(slot) && player.containerMenu != player.inventoryMenu;
            packetSeen("slot");
            record("packet.slot.after", row("containerId", id, "slot", slot, "revision", packet.getStateId(), "received", item(packet.getItem()), "observedSlotOrCursor", after,
                "targetMatchesPacket", id <= 0 || id == player.containerMenu.containerId,
                "vanillaPlayerStorageGateClosed", stalePlayerRoute, "context", context(mc)));
        });
    }
    public static void contentPacket(ClientboundContainerSetContentPacket packet) {
        guarded(() -> { packetSeen("content"); record("packet.content.after", row("containerId", packet.getContainerId(), "revision", packet.getStateId(), "slotCount", packet.getItems().size(), "carried", item(packet.getCarriedItem()), "context", context(Minecraft.getInstance()))); });
    }
    public static void openPacket(ClientboundOpenScreenPacket packet) {
        guarded(() -> { packetSeen("open"); record("packet.open.after", row("containerId", packet.getContainerId(), "title", packet.getTitle().getString(), "context", context(Minecraft.getInstance()))); });
    }
    public static void closePacket(ClientboundContainerClosePacket packet) {
        guarded(() -> { packetSeen("close"); record("packet.close.after", row("containerId", packet.getContainerId(), "context", context(Minecraft.getInstance()))); });
    }
    private static final class Items {
        private Object owner;
        private final List<ItemStack> previous = new ArrayList<>();
        synchronized void reset() { owner = null; previous.clear(); }
        synchronized void observe(String side, Player player) {
            boolean baseline = owner != player;
            if (baseline) { reset(); owner = player; }
            var inventory = player.getInventory(); int size = Math.min(inventory.getContainerSize(), 512);
            var changes = new ArrayList<Object>();
            for (int i = 0; i < size; i++) {
                ItemStack current = inventory.getItem(i);
                if (i >= previous.size()) { previous.add(current.copy()); changes.add(row("slot", i, "before", null, "after", item(current))); }
                else if (!ItemStack.matches(previous.get(i), current)) { changes.add(row("slot", i, "before", item(previous.get(i)), "after", item(current))); previous.set(i, current.copy()); }
            }
            if (previous.size() > size) { previous.subList(size, previous.size()).clear(); changes.add(row("sizeReducedTo", size)); }
            if (!changes.isEmpty()) record(side + (baseline ? ".inventory.baseline" : ".inventory.delta"), row("player", identity(player), "changes", changes));
        }
    }
    private static Map<String, Object> context(Minecraft mc) {
        var player = mc.player;
        var data = row("screen", identity(mc.screen), "connection", identity(mc.getConnection()), "paused", mc.isPaused(), "activeMenu", player == null ? null : menu(player.containerMenu), "inventoryMenu", player == null ? null : menu(player.inventoryMenu));
        if (mc.screen instanceof AbstractContainerScreen<?> container) data.put("screenMenu", menu(container.getMenu()));
        try {
            Object desktop = Class.forName("com.salts_inventory_update.client.InventoryDesktopScreen").getMethod("current", Minecraft.class).invoke(null, mc);
            var windows = new ArrayList<Object>();
            if (desktop != null && read(desktop, "windows") instanceof List<?> list) for (Object window : list.subList(0, Math.min(list.size(), 128))) {
                var w = row("identity", identity(window));
                for (String name : List.of("apiInstanceId", "kind", "x", "y", "width", "height", "focused", "persistentHidden", "companionHidden", "locked", "pinMode")) {
                    Object value = read(window, name); w.put(name, value instanceof Enum<?> || value instanceof UUID ? value.toString() : value);
                }
                if (read(window, "title") instanceof net.minecraft.network.chat.Component component) w.put("title", component.getString());
                Object session = read(window, "session");
                if (session != null) { w.put("sessionId", read(session, "sessionId")); w.put("menu", menu((AbstractContainerMenu)read(session, "menu"))); }
                if (read(window, "legacyMenu") instanceof AbstractContainerMenu legacy) w.put("legacyMenu", menu(legacy));
                windows.add(w);
            }
            data.put("desktop", identity(desktop)); data.put("windows", windows);
            Object active = read(Class.forName("com.salts_inventory_update.client.NativeContainerView"), "active");
            data.put("nativeView", active == null ? null : row("identity", identity(active), "screen", identity(read(active, "screen")), "presentation", identity(read(active, "presentation")), "previousMenu", menu((AbstractContainerMenu)read(active, "previousMenu"))));
        } catch (ClassNotFoundException ignored) { }
        catch (Exception | LinkageError e) { data.put("siuUnavailable", e.getClass().getSimpleName()); }
        return data;
    }
    private static Object read(Object object, String name) { try { return SiuDiagnostics.field(object, name); } catch (ReflectiveOperationException | RuntimeException e) { return null; } }
    private static int numberField(Object object, String named, String intermediary) {
        Object value = read(object, named); if (!(value instanceof Number)) value = read(object, intermediary);
        return value instanceof Number number ? number.intValue() : 0;
    }
    private static Object item(ItemStack stack) {
        var value = SiuDiagnostics.item(stack);
        if (value != null && value.get("nbt") instanceof String tag && tag.length() > 1024) value.put("nbt", tag.substring(0, 1024) + " [truncated; full snapshot available on capture]");
        return value;
    }
    private static Object menu(AbstractContainerMenu menu) { return menu == null ? null : row("identity", identity(menu), "id", menu.containerId, "revision", menu.getStateId(), "slots", menu.slots.size(), "carried", item(menu.getCarried())); }
    private static String identity(Object value) { return value == null ? null : value.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(value)); }
    private static Map<String, Object> row(Object... pairs) { var map = new LinkedHashMap<String, Object>(); for (int i = 0; i < pairs.length; i += 2) map.put((String)pairs[i], pairs[i + 1]); return map; }
    private static void guarded(Runnable action) { try { action.run(); } catch (Exception | LinkageError e) { failure(e); } }
    private static synchronized void failure(Throwable error) { if (!failed) { failed = true; record("history.observer-error", row("error", error.toString())); } }
    private static synchronized void packetSeen(String name) { PACKET_HOOKS.merge(name, 1, Integer::sum); }
    static synchronized void record(String type, Map<String, Object> data) {
        long now = System.nanoTime(); HISTORY.add(now, JSON.toJson(row("sequence", ++sequence, "time", Instant.now().toString(), "elapsedNanos", now - STARTED, "thread", Thread.currentThread().getName(), "type", type, "data", data)));
    }
    static synchronized List<String> snapshot() { return HISTORY.snapshot(System.nanoTime()); }
    static synchronized Object info() { return row("format", "JSON Lines; ordered by sequence", "maxMinutes", 10, "maxEvents", MAX_EVENTS, "maxBytes", MAX_BYTES, "discardedEvents", HISTORY.discarded(), "packetHooksSeen", new LinkedHashMap<>(PACKET_HOOKS), "observerErrorSeen", failed, "serverSampling", "Integrated server sampled every 10 client ticks; not every server mutation is observed.", "inputPrivacy", "No typed characters, chat messages, or search text are recorded. Screenshots/log excerpts may still contain visible text."); }
}
