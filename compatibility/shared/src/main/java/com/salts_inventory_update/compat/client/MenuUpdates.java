package com.salts_inventory_update.compat.client;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/**
 * Client-thread delivery for native updates that can arrive before the desktop opens a menu.
 * Menu numbers are local to one player lifetime. Changing player (including respawn) invalidates
 * both the receivers and any pending publisher callbacks.
 */
public final class MenuUpdates<V, P> {
    public enum Mode { ORDERED, LATEST }
    private record Update<P>(P packet, long created) { }
    private static final long TIMEOUT_NANOS = 5_000_000_000L;
    private static final int MAX_MENUS = 16;
    private static final int MAX_UPDATES = 128;

    private final Map<Integer, WeakReference<V>> views = new HashMap<>();
    private final Map<Integer, ArrayDeque<Update<P>>> pending = new LinkedHashMap<>();
    private final Mode mode;
    private final BiConsumer<V, P> deliver;
    private WeakReference<Object> owner = new WeakReference<>(null);

    public MenuUpdates(Mode mode, BiConsumer<V, P> deliver) {
        this.mode = mode;
        this.deliver = deliver;
    }

    public void open(Object player, int id, V view, long now) {
        if (!select(player)) return;
        var previous = views.get(id);
        if (previous != null && previous.refersTo(view)) return;
        var receiver = new WeakReference<>(view);
        views.put(id, receiver);
        var queue = pending.remove(id);
        if (queue == null) return;
        for (var update : queue) {
            // A publisher callback can synchronously close or replace the menu.
            if (views.get(id) != receiver) return;
            if (now - update.created() < TIMEOUT_NANOS) deliver.accept(view, update.packet());
        }
    }

    public void close(int id, Predicate<V> owns) {
        var ref = views.get(id);
        if (ref == null) return;
        V view = ref.get();
        if (view == null || owns.test(view)) views.remove(id);
    }

    /** Cancel upstream handling only when a detached view consumed the packet immediately. */
    public boolean receive(Object player, int id, P packet, long now) {
        if (!select(player)) return false;
        var ref = views.get(id);
        V view = ref == null ? null : ref.get();
        if (view != null) {
            deliver.accept(view, packet);
            return true;
        }
        expire(now);
        var queue = pending.get(id);
        if (queue == null) {
            if (pending.size() >= MAX_MENUS) pending.remove(pending.keySet().iterator().next());
            queue = new ArrayDeque<>();
            pending.put(id, queue);
        }
        if (mode == Mode.LATEST) queue.clear();
        if (queue.size() < MAX_UPDATES) queue.addLast(new Update<>(packet, now));
        return false;
    }

    /** Expire abandoned opening contexts even if the publisher never sends another update. */
    public void tick(Object player, long now) {
        if (pending.isEmpty() && views.isEmpty()) return;
        if (select(player)) expire(now);
    }

    private boolean select(Object player) {
        if (player == null || !owner.refersTo(player)) {
            pending.clear();
            views.clear();
            owner = new WeakReference<>(player);
        }
        return player != null;
    }

    private void expire(long now) {
        if (!pending.isEmpty()) pending.values().removeIf(queue -> {
            while (!queue.isEmpty() && now - queue.getFirst().created() >= TIMEOUT_NANOS) queue.removeFirst();
            return queue.isEmpty();
        });
    }
}
