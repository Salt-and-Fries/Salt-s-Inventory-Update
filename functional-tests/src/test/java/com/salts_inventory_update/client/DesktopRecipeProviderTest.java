package com.salts_inventory_update.client;

import com.salts_inventory_update.api.client.recipebrowser.*;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class DesktopRecipeProviderTest {
    @org.junit.jupiter.api.BeforeAll static void bootstrap() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }

    private final java.util.List<RecipeBrowserAccess> installed = new java.util.ArrayList<>();
    private void install(RecipeBrowserAccess access) {
        RecipeBrowserBridge.install(access);
        installed.add(access);
    }
    @AfterEach void resetProviders() {
        installed.forEach(RecipeBrowserBridge::uninstall);
        installed.clear();
    }
    private RecipeBrowserAccess provider(RecipeBrowserSource source, boolean available) {
        return (RecipeBrowserAccess) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{RecipeBrowserAccess.class}, (proxy, method, args) -> {
            return switch (method.getName()) {
                case "source" -> source;
                case "isAvailable" -> available;
                default -> throw new UnsupportedOperationException(method.getName());
            };
        });
    }

    @Test void standaloneCoreHasANoopBrowserWithoutAnyThirdPartyMod() {
        resetProviders();
        assertFalse(RecipeBrowserBridge.access().isAvailable());
        assertTrue(RecipeBrowserBridge.access().tabs().isEmpty());
    }

    @Test void externalProvidersUsePriorityAndRemovalRestoresTheNextAvailableBrowser() {
        var low = new RecipeBrowserSource("external:low", "Low", 5);
        var high = new RecipeBrowserSource("external:high", "High", 50);
        var disabled = new RecipeBrowserSource("external:disabled", "Disabled", 100);
        var first = provider(low, true);
        var second = provider(high, true);
        install(first);
        install(second);
        install(provider(disabled, false));
        assertSame(second, RecipeBrowserBridge.access());
        RecipeBrowserBridge.uninstall(provider(high, true));
        assertSame(second, RecipeBrowserBridge.access(), "A stale provider cannot unregister its replacement");
        RecipeBrowserBridge.uninstall(second);
        assertSame(first, RecipeBrowserBridge.access());
    }

    @Test void failedIntegrationRollsBackItsBrowserAndPreservesAnotherProvider() {
        var existing = new RecipeBrowserSource("external:stable", "Stable", 10);
        var replacement = new RecipeBrowserSource("external:failed", "Failed", 20);
        var stable = provider(existing, true);
        install(stable);
        assertThrows(IllegalStateException.class, () -> DesktopEnvironment.registerIntegration("external:failed", () -> {
            install(provider(replacement, true));
            throw new IllegalStateException("registration failed");
        }));
        assertSame(stable, RecipeBrowserBridge.access());
    }

    @Test void failingAvailabilityCannotHideAHealthyProvider() {
        var healthySource = new RecipeBrowserSource("external:healthy", "Healthy", 5);
        var brokenSource = new RecipeBrowserSource("external:broken", "Broken", 100);
        var healthy = provider(healthySource, true);
        var broken = (RecipeBrowserAccess) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{RecipeBrowserAccess.class}, (proxy, method, args) -> {
            if (method.getName().equals("source")) return brokenSource;
            throw new LinkageError("optional dependency changed");
        });
        install(healthy);
        assertDoesNotThrow(() -> install(broken));
        assertSame(healthy, RecipeBrowserBridge.access());
    }

    @Test void uninstallRollbackPreservesInstallationOrderForEqualPriorities() {
        var first = provider(new RecipeBrowserSource("test:first", "first", 1), true);
        install(first);
        install(provider(new RecipeBrowserSource("test:second", "second", 1), true));
        assertThrows(IllegalStateException.class, () -> DesktopEnvironment.registerIntegration("test", () -> {
            RecipeBrowserBridge.uninstall(first);
            throw new IllegalStateException();
        }));
        assertSame(first, RecipeBrowserBridge.access());
    }

    @Test void sameIdWithNewMetadataReplacesAndRollsBackAtomically() {
        var old = provider(new RecipeBrowserSource("test:one", "original", 100), true);
        var next = provider(new RecipeBrowserSource("test:one", "reloaded", 5), true);
        install(old);
        assertThrows(IllegalStateException.class, () -> DesktopEnvironment.registerIntegration("test", () -> {
            install(next);
            assertSame(next, RecipeBrowserBridge.access());
            throw new IllegalStateException();
        }));
        assertSame(old, RecipeBrowserBridge.access());
        install(next);
        RecipeBrowserBridge.uninstall(old);
        assertSame(next, RecipeBrowserBridge.access());
    }

    @Test void reentrantUninstallAndAvailabilityChangesUseStableSnapshots() {
        var fallback = provider(new RecipeBrowserSource("test:other", "other", 1), true);
        var source = new RecipeBrowserSource("test:removing", "removing", 10);
        var current = (RecipeBrowserAccess) Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[]{RecipeBrowserAccess.class}, (proxy, method, args) -> switch (method.getName()) {
                case "source" -> source;
                case "isAvailable" -> {
                    RecipeBrowserBridge.uninstall((RecipeBrowserAccess) proxy);
                    yield false;
                }
                default -> throw new UnsupportedOperationException();
            });
        install(current);
        install(fallback);
        assertSame(fallback, RecipeBrowserBridge.access());
        assertSame(fallback, RecipeBrowserBridge.access());
    }
}
