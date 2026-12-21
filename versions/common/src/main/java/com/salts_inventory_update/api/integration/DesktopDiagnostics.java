package com.salts_inventory_update.api.integration;

import com.salts_inventory_update.integration.DesktopRegistrationScope;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Bounded, structured integration diagnostics. Listener callbacks run on the reporting thread.
 * Reports generated during notification are retained in the history without recursive delivery.
 */
public final class DesktopDiagnostics {
    private static final int LIMIT = 256;
    private static final ArrayDeque<Event> EVENTS = new ArrayDeque<>();
    private static final CopyOnWriteArrayList<Consumer<Event>> LISTENERS = new CopyOnWriteArrayList<>();
    private static final ThreadLocal<Boolean> NOTIFYING = new ThreadLocal<>();

    private DesktopDiagnostics() { }

    public enum Level { INFO, WARNING, ERROR }

    public record Event(Level level, String owner, String operation, String message, Throwable cause) { }

    public static void report(Level level, String owner, String operation, String message, Throwable cause) {
        Event event = new Event(Objects.requireNonNull(level), Objects.requireNonNull(owner),
            Objects.requireNonNull(operation), Objects.requireNonNull(message), cause);
        recordEvent(event);
        if (NOTIFYING.get() != null) return;
        NOTIFYING.set(true);
        try {
            for (Consumer<Event> listener : LISTENERS) {
                try {
                    listener.accept(event);
                } catch (RuntimeException | LinkageError | AssertionError failure) {
                    recordEvent(new Event(Level.ERROR, "desktop", "diagnostics-observer",
                        "Observer failed while reporting " + event.operation(), failure));
                }
            }
        } finally {
            NOTIFYING.remove();
        }
    }

    private static void recordEvent(Event event) {
        synchronized (EVENTS) {
            if (EVENTS.size() == LIMIT) EVENTS.removeFirst();
            EVENTS.addLast(event);
        }
    }

    public static List<Event> snapshot() {
        synchronized (EVENTS) {
            return List.copyOf(EVENTS);
        }
    }

    /** Close the subscription to remove the listener, for example when a debug panel closes. */
    public static DesktopSubscription listen(Consumer<Event> listener) {
        Consumer<Event> subscription = Objects.requireNonNull(listener)::accept;
        LISTENERS.add(subscription);
        DesktopSubscription handle = () -> LISTENERS.remove(subscription);
        DesktopRegistrationScope.onRollback(handle::close);
        return handle;
    }
}
