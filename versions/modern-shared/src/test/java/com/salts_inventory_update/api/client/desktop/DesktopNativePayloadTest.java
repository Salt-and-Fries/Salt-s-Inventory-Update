package com.salts_inventory_update.api.client.desktop;

import java.lang.reflect.Proxy;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;

import static com.salts_inventory_update.api.client.desktop.DesktopNativePayload.*;
import static org.junit.jupiter.api.Assertions.*;

class DesktopNativePayloadTest {
    private static DesktopInputContext<?, ?> context(Object model, int session, boolean visible, boolean inventory, boolean open) {
        var loader = DesktopInputContext.class.getClassLoader();
        var window = Proxy.newProxyInstance(loader, new Class<?>[]{DesktopWindowHandle.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("isOpen")) return open;
                    throw new AssertionError(method);
                });
        return (DesktopInputContext<?, ?>) Proxy.newProxyInstance(loader, new Class<?>[]{DesktopInputContext.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "model" -> model;
                    case "sessionId" -> session;
                    case "visible" -> visible;
                    case "inventoryAvailable" -> inventory;
                    case "windowHandle" -> window;
                    default -> throw new AssertionError(method);
                });
    }

    @Test void routesOnlyTheExactOwnerAndReportsRefusalWithoutNativeReplay() {
        var menu = new String("owner");
        var other = new String("owner");
        var source = context(menu, 7, true, true, true);
        assertEquals(QUEUED, dispatch(menu, 7, menu, source, input -> input == source));
        assertEquals(REFUSED, dispatch(menu, 7, menu, source, input -> false));
        Predicate<DesktopInputContext<?, ?>> fail = input -> { throw new AssertionError("Wrong session"); };
        assertEquals(REFUSED, dispatch(menu, 7, other, source, fail));
        assertEquals(REFUSED, dispatch(menu, 7, null, source, fail));
        assertEquals(REFUSED, dispatch(other, 7, other, source, fail));
        assertEquals(REFUSED, dispatch(menu, 8, menu, source, fail));
        assertEquals(REFUSED, dispatch(menu, 7, menu, null, fail));
        assertEquals(REFUSED, dispatch(menu, 7, menu, context(menu, 7, false, true, true), fail));
        assertEquals(REFUSED, dispatch(menu, 7, menu, context(menu, 7, true, false, true), fail));
        assertEquals(REFUSED, dispatch(menu, 7, menu, context(menu, 7, true, true, false), fail));
        assertEquals(REFUSED, dispatch(menu, 0, menu, context(menu, 0, true, true, true), fail));
    }
}
