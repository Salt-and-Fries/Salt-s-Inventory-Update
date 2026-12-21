package com.salts_inventory_update.compat;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.lang.reflect.InvocationTargetException;
import java.util.function.Predicate;

/** Isolate each optional dependency, including callbacks installed during startup. */
public final class CompatibilityRegistrations {
    private CompatibilityRegistrations() { }

    public static void register(String owner, Runnable action) {
        try {
            DesktopEnvironment.registerIntegration(owner, action);
        } catch (RuntimeException | LinkageError | AssertionError failure) {
            CompatibilityLog.LOGGER.error("Unable to initialize optional integration {}", owner, failure);
        }
    }

    static void initialize(String modId, String implementation, String method, Predicate<String> loadedMods) {
        if (!loadedMods.test(modId)) return;
        register(modId, () -> {
            try {
                Class.forName(implementation).getMethod(method).invoke(null);
            } catch (ReflectiveOperationException failure) {
                Throwable cause = failure instanceof InvocationTargetException invocation ? invocation.getCause() : failure;
                throw new IllegalStateException("Integration initialization failed: " + implementation, cause);
            }
        });
    }
}
