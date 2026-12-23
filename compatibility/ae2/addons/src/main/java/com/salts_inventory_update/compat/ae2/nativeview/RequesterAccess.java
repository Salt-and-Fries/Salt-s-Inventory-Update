package com.salts_inventory_update.compat.ae2.nativeview;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Cache ME Requester's optional method shapes without retaining the screen, menu, or world. */
final class RequesterAccess {
    private RequesterAccess() {}

    private record Signature(String name, int arguments) {}

    private static final ClassValue<ConcurrentHashMap<Signature, Optional<Method>>> METHODS = new ClassValue<>() {
        @Override protected ConcurrentHashMap<Signature, Optional<Method>> computeValue(Class<?> type) {
            return new ConcurrentHashMap<>();
        }
    };

    private static Optional<Method> find(Class<?> type, String name, int arguments) {
        var methods = METHODS.get(type);
        var signature = new Signature(name, arguments);
        var known = methods.get(signature);
        if (known != null) return known;
        for (var current = type; current != null; current = current.getSuperclass()) {
            for (var method : current.getDeclaredMethods()) {
                if (method.isBridge() || !method.getName().equals(name) || method.getParameterCount() != arguments) continue;
                method.setAccessible(true);
                var result = Optional.of(method);
                methods.put(signature, result);
                return result;
            }
        }
        methods.put(signature, Optional.empty());
        return Optional.empty();
    }

    static Object invoke(Object owner, String name, Object... arguments) {
        var method = find(owner.getClass(), name, arguments.length);
        if (method.isEmpty()) {
            throw new IllegalStateException("Missing " + owner.getClass().getName() + "." + name + "/" + arguments.length);
        }
        try {
            return method.get().invoke(owner, arguments);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot invoke " + method.get(), failure);
        }
    }

    static Object reference(Object screen, long id, String name, long sortBy, int count) {
        // Newer releases allow the server to configure a different row count for each requester.
        return find(screen.getClass(), "getById", 4).isPresent()
                ? invoke(screen, "getById", id, name, sortBy, count)
                : invoke(screen, "getById", id, name, sortBy);
    }
}
