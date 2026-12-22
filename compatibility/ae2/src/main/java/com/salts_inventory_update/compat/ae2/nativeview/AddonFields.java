package com.salts_inventory_update.compat.ae2.nativeview;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Lookup metadata belongs to the loaded add-on class, never to an open screen or session. */
final class AddonFields {
    private AddonFields() {}

    private static final ClassValue<ConcurrentHashMap<String, Optional<Field>>> CACHE = new ClassValue<>() {
        @Override protected ConcurrentHashMap<String, Optional<Field>> computeValue(Class<?> type) {
            return new ConcurrentHashMap<>();
        }
    };

    private static Field find(Class<?> type, String name) {
        var fields = CACHE.get(type);
        var known = fields.get(name);
        if (known != null) return known.orElse(null);
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                var field = current.getDeclaredField(name);
                field.setAccessible(true);
                fields.put(name, Optional.of(field));
                return field;
            } catch (NoSuchFieldException inherited) {
                // Native widgets often declare their state on a parent screen.
            }
        }
        fields.put(name, Optional.empty());
        return null;
    }

    static Object optionalField(Object owner, String name) {
        var field = find(owner.getClass(), name);
        try {
            return field == null ? null : field.get(owner);
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Cannot read " + field, failure);
        }
    }

    static Object field(Object owner, String name) {
        var value = optionalField(owner, name);
        if (value == null) throw new IllegalStateException("Missing value " + owner.getClass().getName() + "." + name);
        return value;
    }

    static void setField(Object owner, String name, Object value) {
        var field = find(owner.getClass(), name);
        if (field == null) throw new IllegalStateException("Missing field " + owner.getClass().getName() + "." + name);
        try {
            field.set(owner, value);
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Cannot write " + field, failure);
        }
    }
}
