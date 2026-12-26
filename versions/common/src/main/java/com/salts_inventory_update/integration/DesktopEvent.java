package com.salts_inventory_update.integration;

import com.salts_inventory_update.api.integration.DesktopDiagnostics;
import com.salts_inventory_update.api.integration.DesktopSubscription;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Registrations are rare. Dispatch uses a stable snapshot on the owning game thread. */
public final class DesktopEvent<T> {
    private final String operation;
    private final CopyOnWriteArrayList<Listener<T>> listeners = new CopyOnWriteArrayList<>();

    public DesktopEvent(String operation) {
        this.operation = operation;
    }

    public DesktopSubscription subscribe(Consumer<T> action) {
        Listener<T> listener = new Listener<>(DesktopRegistrationScope.currentOwner(), Objects.requireNonNull(action));
        listeners.add(listener);
        DesktopSubscription subscription = () -> listeners.remove(listener);
        DesktopRegistrationScope.onRollback(subscription::close);
        return subscription;
    }

    public boolean hasListeners() {
        return !listeners.isEmpty();
    }

    public void fire(T value) {
        for (var listener : listeners) listener.invoke(operation, value, false);
    }

    /** Startup callbacks can register menus and handlers. Each callback commits independently. */
    public void fireStartup(T value) {
        for (var listener : listeners) listener.invoke(operation, value, true);
    }

    private static final class Listener<T> {
        final String owner;
        final Consumer<T> action;
        boolean failed;

        Listener(String owner, Consumer<T> action) {
            this.owner = owner;
            this.action = action;
        }

        void invoke(String operation, T value, boolean startup) {
            try {
                if (startup) DesktopRegistrationScope.run(owner, () -> action.accept(value));
                else action.accept(value);
                failed = false;
            } catch (RuntimeException | LinkageError | AssertionError failure) {
                if (!failed) {
                    failed = true;
                    DesktopDiagnostics.report(DesktopDiagnostics.Level.ERROR, owner, operation,
                        "Integration callback failed", failure);
                }
            }
        }
    }
}
