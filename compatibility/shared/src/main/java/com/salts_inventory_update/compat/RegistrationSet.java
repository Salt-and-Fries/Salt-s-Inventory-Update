package com.salts_inventory_update.compat;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Set;

/** Tracks one-time registrations across loader and world starts, including failed startup retries. */
public final class RegistrationSet<T> {
    private final Set<T> keys;

    public RegistrationSet() {
        this(new HashSet<>());
    }

    private RegistrationSet(Set<T> keys) {
        this.keys = keys;
    }

    public static <T> RegistrationSet<T> identity() {
        return new RegistrationSet<>(Collections.newSetFromMap(new IdentityHashMap<>()));
    }

    public synchronized boolean contains(T key) {
        return keys.contains(key);
    }

    public synchronized boolean add(T key) {
        if (!keys.add(key)) return false;
        // Only the transaction that first claimed a key can release it.
        DesktopEnvironment.onRegistrationRollback(() -> {
            synchronized (RegistrationSet.this) {
                keys.remove(key);
            }
        });
        return true;
    }
}
