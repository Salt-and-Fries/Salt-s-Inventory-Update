package com.salts_inventory_update.api.client.desktop;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

/** Optional client-screen handoffs into an existing desktop owner. Called before screen lifecycle changes. */
public final class DesktopScreenInterceptors {
    private static final Map<String, BiPredicate<Minecraft, Screen>> HANDLERS = new LinkedHashMap<>();
    private static final Map<String, BiPredicate<Screen, Screen>> NATIVE_NAVIGATION = new LinkedHashMap<>();
    private DesktopScreenInterceptors() { }

    public static synchronized void register(String owner, BiPredicate<Minecraft, Screen> handler) {
        java.util.Objects.requireNonNull(owner); java.util.Objects.requireNonNull(handler);
        if (HANDLERS.putIfAbsent(owner, handler) != null)
            throw com.salts_inventory_update.integration.DesktopRegistrationScope.conflict("Screen interceptor already registered: " + owner);
        com.salts_inventory_update.integration.DesktopRegistrationScope.onRollback(() -> {
            synchronized (DesktopScreenInterceptors.class) { HANDLERS.remove(owner, handler); }
        });
    }

    /** Keep explicitly related native pages in a maximized view's return lifetime.
     * The first argument is the original maximized screen, not the last page.
     * Registration alone never opens or converts a screen into a desktop window. */
    public static synchronized void registerNativeNavigation(String owner, BiPredicate<Screen, Screen> related) {
        java.util.Objects.requireNonNull(owner); java.util.Objects.requireNonNull(related);
        if (NATIVE_NAVIGATION.putIfAbsent(owner, related) != null)
            throw com.salts_inventory_update.integration.DesktopRegistrationScope.conflict("Native navigation already registered: " + owner);
        com.salts_inventory_update.integration.DesktopRegistrationScope.onRollback(() -> {
            synchronized (DesktopScreenInterceptors.class) { NATIVE_NAVIGATION.remove(owner, related); }
        });
    }

    public static boolean continuesNativeView(Screen root, Screen incoming) {
        java.util.List<Map.Entry<String,BiPredicate<Screen, Screen>>> handlers;
        synchronized (DesktopScreenInterceptors.class) { handlers = java.util.List.copyOf(NATIVE_NAVIGATION.entrySet()); }
        for (var entry : handlers) try {
            if (entry.getValue().test(root, incoming)) return true;
        } catch (RuntimeException | LinkageError failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                entry.getKey(), "native-navigation", "Native navigation rule failed; retaining ordinary screen navigation", failure);
        }
        return false;
    }

    public static boolean dispatch(Minecraft minecraft, @Nullable Screen incoming) {
        java.util.List<Map.Entry<String,BiPredicate<Minecraft, Screen>>> handlers;
        synchronized (DesktopScreenInterceptors.class) { handlers = java.util.List.copyOf(HANDLERS.entrySet()); }
        for (var entry : handlers) try {
            if (entry.getValue().test(minecraft, incoming)) return true;
        } catch (RuntimeException | LinkageError failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                entry.getKey(), "screen-handoff", "Screen handoff failed; retaining native navigation", failure);
        }
        return false;
    }
}
