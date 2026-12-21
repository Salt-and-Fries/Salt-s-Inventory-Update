package com.salts_inventory_update.api.client.recipebrowser;

import com.salts_inventory_update.api.integration.DesktopDiagnostics;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Client-thread provider callbacks. Registry changes take effect on the next query. */
public final class RecipeBrowserBridge {
    private static final RecipeBrowserAccess NOOP = new NoopRecipeBrowserAccess();
    private static final Map<String, Provider> PROVIDERS = new HashMap<>();
    private static long nextOrder;
    private static volatile Provider[] ordered = new Provider[0];

    private RecipeBrowserBridge() { }

    /** Availability can change on reload. Equal priorities retain installation order. */
    public static RecipeBrowserAccess access() {
        for (Provider provider : ordered) {
            if (provider.available()) return provider.access;
        }
        return NOOP;
    }

    /** A lower-priority overlay can own keyboard focus independently of the desktop selection. */
    public static boolean isNativeTextInputActive() {
        for (Provider provider : ordered) {
            if (provider.available() && provider.focused()) return true;
        }
        return false;
    }

    /** Read stable identity once, before taking the registry lock. Reinstalling an ID replaces it. */
    public static void install(RecipeBrowserAccess access) {
        RecipeBrowserSource source = Objects.requireNonNull(access.source(), "source");
        synchronized (RecipeBrowserBridge.class) {
            Provider previous = PROVIDERS.get(source.id());
            Provider next = new Provider(source, access, previous == null ? nextOrder++ : previous.order);
            PROVIDERS.put(source.id(), next);
            publish();
            DesktopRegistrationScope.onRollback(() -> restore(source.id(), next, previous));
        }
    }

    /** A stale runtime cannot remove its replacement. No calls into a shutting-down mod are needed. */
    public static synchronized void uninstall(RecipeBrowserAccess access) {
        for (Provider provider : ordered) {
            if (provider.access == access) {
                String id = provider.source.id();
                PROVIDERS.remove(id);
                publish();
                DesktopRegistrationScope.onRollback(() -> restore(id, null, provider));
                return;
            }
        }
    }

    private static synchronized void restore(String id, Provider expected, Provider previous) {
        if (PROVIDERS.get(id) != expected) return;
        if (previous == null) PROVIDERS.remove(id);
        else PROVIDERS.put(id, previous);
        publish();
    }

    private static void publish() {
        ordered = PROVIDERS.values().stream()
            .sorted(Comparator.comparingInt((Provider p) -> p.source.priority()).reversed().thenComparingLong(p -> p.order))
            .toArray(Provider[]::new);
    }

    private static final class Provider {
        final RecipeBrowserSource source;
        final RecipeBrowserAccess access;
        final long order;
        boolean availabilityFailed;
        boolean focusFailed;

        Provider(RecipeBrowserSource source, RecipeBrowserAccess access, long order) {
            this.order = order;
            this.source = source;
            this.access = access;
        }

        boolean available() {
            try {
                boolean available = access.isAvailable();
                availabilityFailed = false;
                return available;
            } catch (RuntimeException | LinkageError failure) {
                if (!availabilityFailed) {
                    availabilityFailed = true;
                    DesktopDiagnostics.report(DesktopDiagnostics.Level.WARNING, source.id(), "availability",
                        "Provider unavailable, trying another provider", failure);
                }
                return false;
            }
        }

        boolean focused() {
            try {
                boolean focused = access.isNativeTextInputActive();
                focusFailed = false;
                return focused;
            } catch (RuntimeException | LinkageError failure) {
                if (!focusFailed) {
                    focusFailed = true;
                    DesktopDiagnostics.report(DesktopDiagnostics.Level.WARNING, source.id(), "native-text-focus",
                        "Could not query native overlay focus", failure);
                }
                return false;
            }
        }
    }
}
