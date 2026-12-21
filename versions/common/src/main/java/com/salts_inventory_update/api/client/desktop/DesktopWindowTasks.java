package com.salts_inventory_update.api.client.desktop;

import com.salts_inventory_update.api.integration.DesktopSubscription;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;

/** Per-window async scope. Only the owner queue may deliver a live result. */
public final class DesktopWindowTasks implements AutoCloseable {
    private static final DesktopSubscription INACTIVE = () -> { };
    private final DesktopWindowHandle owner;
    private final Set<Observation<?>> pending = new HashSet<>();
    private final AtomicBoolean closed = new AtomicBoolean();

    public DesktopWindowTasks(DesktopWindowHandle owner) { this.owner = Objects.requireNonNull(owner); }

    /** Closing an observation releases the window and callbacks without cancelling the shared stage. */
    public <T> DesktopSubscription watch(CompletionStage<T> source, Consumer<T> success, Consumer<Throwable> failure) {
        Objects.requireNonNull(source);
        return observe(source, success, failure, null);
    }

    /** Owned background work receives a cooperative cancellation predicate. */
    public <T> DesktopSubscription submit(Executor executor, Function<BooleanSupplier, T> work,
                                          Consumer<T> success, Consumer<Throwable> failure) {
        Objects.requireNonNull(executor);
        Objects.requireNonNull(work);
        var future = new CompletableFuture<T>();
        DesktopSubscription observation = observe(future, success, failure, future);
        if (observation == INACTIVE) return observation;
        try {
            // Keep the cancellation token independent of this window, even on a stalled executor.
            AtomicBoolean disposed = closed;
            future.completeAsync(() -> work.apply(() -> disposed.get() || future.isCancelled()), executor);
            return observation;
        } catch (RuntimeException | Error rejected) {
            observation.close();
            throw rejected;
        }
    }

    private <T> DesktopSubscription observe(CompletionStage<T> source, Consumer<T> success,
                                             Consumer<Throwable> failure, CompletableFuture<T> owned) {
        Objects.requireNonNull(success);
        Objects.requireNonNull(failure);
        Observation<T> observation;
        synchronized (pending) {
            if (closed.get()) return INACTIVE;
            observation = new Observation<>(new Delivery<>(this, success, failure, owned));
            pending.add(observation);
        }
        try {
            source.whenComplete(observation::completed);
            return observation;
        } catch (RuntimeException | Error rejected) {
            observation.close();
            throw rejected;
        }
    }

    public boolean isClosed() { return closed.get(); }

    @Override public void close() {
        Observation<?>[] outstanding;
        synchronized (pending) {
            if (!closed.compareAndSet(false, true)) return;
            outstanding = pending.toArray(Observation<?>[]::new);
            pending.clear();
        }
        for (var observation : outstanding) observation.close();
    }

    private record Delivery<T>(DesktopWindowTasks scope, Consumer<T> success, Consumer<Throwable> failure,
                               CompletableFuture<T> owned) { }

    // A never-completing shared stage can keep its callback forever. Leave it only this empty token.
    private static final class Observation<T> implements DesktopSubscription {
        private volatile Delivery<T> delivery;

        Observation(Delivery<T> delivery) { this.delivery = delivery; }

        void completed(T value, Throwable error) {
            Delivery<T> current = delivery;
            if (current == null) return;
            boolean scheduled = false;
            try {
                if (!current.scope.isClosed()) {
                    scheduled = current.scope.owner.schedule(() -> deliver(value, error));
                }
            } finally {
                if (!scheduled) close();
            }
        }

        private void deliver(T value, Throwable error) {
            Delivery<T> current = detach();
            if (current == null || current.scope.isClosed()) return;
            if (error == null) current.success.accept(value);
            else current.failure.accept(error instanceof CompletionException && error.getCause() != null
                ? error.getCause() : error);
        }

        private synchronized Delivery<T> detach() {
            Delivery<T> current = delivery;
            delivery = null;
            if (current != null) {
                synchronized (current.scope.pending) { current.scope.pending.remove(this); }
            }
            return current;
        }

        @Override public void close() {
            Delivery<T> current = detach();
            if (current != null && current.owned != null) current.owned.cancel(false);
        }
    }
}
