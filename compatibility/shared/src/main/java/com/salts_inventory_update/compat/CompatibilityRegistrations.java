package com.salts_inventory_update.compat;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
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
                invokeRegistration(Class.forName(implementation, false, CompatibilityRegistrations.class.getClassLoader()), method);
            } catch (RuntimeException | Error failure) {
                throw failure;
            } catch (Throwable checked) {
                throw new IllegalStateException("Integration initialization failed: " + implementation + "." + method, checked);
            }
        });
    }

    // Class.getMethod may resolve every method signature, including client-only types that
    // do not exist on a dedicated server. Resolve only the expected static ()void entry point.
    static void invokeRegistration(Class<?> provider, String method) throws Throwable {
        MethodHandles.lookup().findStatic(provider, method, MethodType.methodType(void.class)).invokeExact();
    }
}
