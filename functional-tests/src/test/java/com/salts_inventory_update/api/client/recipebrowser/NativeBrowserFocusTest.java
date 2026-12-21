package com.salts_inventory_update.api.client.recipebrowser;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NativeBrowserFocusTest {
    @BeforeAll static void bootstrap() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    @AfterEach void resetProviders() { RecipeBrowserBridge.clear(); }

    private RecipeBrowserAccess provider(String id, int priority, boolean available, Boolean focused) {
        var source = new RecipeBrowserSource(id, id, priority);
        return (RecipeBrowserAccess) Proxy.newProxyInstance(RecipeBrowserAccess.class.getClassLoader(),
            new Class<?>[]{RecipeBrowserAccess.class}, (proxy, method, args) -> switch (method.getName()) {
                case "source" -> source;
                case "isAvailable" -> available;
                case "isNativeTextInputActive" -> focused == null
                    ? InvocationHandler.invokeDefault(proxy, method, args) : focused;
                default -> throw new UnsupportedOperationException(method.getName());
            });
    }

    @Test void legacyProvidersDefaultToNoNativeTextFocus() {
        var legacy = provider("legacy", 10, true, null);
        RecipeBrowserBridge.install(legacy.source(), legacy);
        assertFalse(RecipeBrowserBridge.isNativeTextInputActive());
    }

    @Test void lowerPriorityNativeOverlayCanOwnTypingWhileAnotherProviderIsSelected() {
        var selected = provider("desktop", 30, true, false);
        var nativeOverlay = provider("overlay", 10, true, true);
        RecipeBrowserBridge.install(selected.source(), selected);
        RecipeBrowserBridge.install(nativeOverlay.source(), nativeOverlay);
        assertSame(selected, RecipeBrowserBridge.access());
        assertTrue(RecipeBrowserBridge.isNativeTextInputActive());
        RecipeBrowserBridge.clear(nativeOverlay.source(), nativeOverlay);
        assertFalse(RecipeBrowserBridge.isNativeTextInputActive());
    }

    @Test void unavailableAndRemovedOverlaysDoNotBlockInventoryShortcut() {
        var inactive = provider("inactive", 30, false, true);
        RecipeBrowserBridge.install(inactive.source(), inactive);
        assertFalse(RecipeBrowserBridge.isNativeTextInputActive());
        RecipeBrowserBridge.clear();
        assertFalse(RecipeBrowserBridge.isNativeTextInputActive());
    }
}
