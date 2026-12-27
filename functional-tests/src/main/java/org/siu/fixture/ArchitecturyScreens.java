package org.siu.fixture;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.function.Supplier;

/** Observe the real public event while a synchronous screen transition runs. No UI is added by the observer. */
public final class ArchitecturyScreens {
    private ArchitecturyScreens() {}

    public static void observe(Supplier<Object> active, Runnable transition, boolean replacesScreen) {
        var before = active.get();
        var seen = new ArrayList<Object>();
        try {
            Class<?> event = Class.forName("dev.architectury.event.Event");
            Class<?> gui = Class.forName("dev.architectury.event.events.client.ClientGuiEvent");
            Class<?> callback = Class.forName(gui.getName() + "$ScreenInitPost");
            var init = gui.getField("INIT_POST").get(null);
            var owner = Class.forName("dev.architectury.hooks.client.screen.ScreenAccess").getMethod("getScreen");
            var listener = Proxy.newProxyInstance(callback.getClassLoader(), new Class<?>[] {callback},
                    (proxy, method, args) -> switch (method.getName()) {
                        case "init" -> {
                            if (owner.invoke(args[1]) != args[0])
                                throw new IllegalStateException("Architectury supplied a different ScreenAccess owner");
                            seen.add(args[0]);
                            yield null;
                        }
                        case "toString" -> "Hosted screen observer";
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == args[0];
                        default -> throw new UnsupportedOperationException(method.getName());
                    });
            var registered = event.getMethod("isRegistered", Object.class);
            event.getMethod("register", Object.class).invoke(init, listener);
            try {
                if (!Boolean.TRUE.equals(registered.invoke(init, listener))) throw new IllegalStateException("Listener detached");
                transition.run();
            } finally {
                event.getMethod("unregister", Object.class).invoke(init, listener);
            }
            if (Boolean.TRUE.equals(registered.invoke(init, listener))) throw new IllegalStateException("Listener retained");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot observe Architectury screen initialization", e);
        }
        Object after = active.get();
        if (after == null || (replacesScreen ? before == after || seen.size() != 1 || seen.get(0) != after
                : before != after || !seen.isEmpty()))
            throw new IllegalStateException("Expected " + (replacesScreen ? "one new screen" : "unchanged desktop")
                    + " but got " + after + " with " + seen.size() + " INIT_POST events");
    }
}
