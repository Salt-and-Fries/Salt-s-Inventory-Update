package com.salts_inventory_update.compat.refined;

/** Observers can run recursively while a different menu is processing a message. */
final class ClassicScope<T> {
    private final ThreadLocal<T> current = new ThreadLocal<>();

    T current() { return current.get(); }

    void with(T owner, Runnable operation) {
        var previous = current.get();
        current.set(owner);
        try {
            operation.run();
        } finally {
            if (previous == null) current.remove();
            else current.set(previous);
        }
    }
}
