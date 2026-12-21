package com.salts_inventory_update.compat.toms_storage;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ObjLongConsumer;
import net.minecraft.world.item.ItemStack;

/** Tom's 1.x maps stacks to counts. In 2.x the values are counted stacks. */
final class TerminalStacks {
    private TerminalStacks() {}

    private static final Map<String, Constructor<?>> CONSTRUCTORS = new ConcurrentHashMap<>();

    static Object create(String type, ItemStack stack, long quantity) {
        try {
            var constructor = CONSTRUCTORS.computeIfAbsent(type, name -> {
                try {
                    return Class.forName(name).getConstructor(ItemStack.class, long.class);
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Missing Tom's Storage stack constructor " + name, failure);
                }
            });
            return constructor.newInstance(stack.copyWithCount(1), quantity);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Failed to create Tom's Storage stack " + type, failure);
        }
    }

    private record Access(Method stack, Method quantity) {}
    private static final ClassValue<Access> READERS = new ClassValue<>() {
        @Override protected Access computeValue(Class<?> type) {
            try {
                return new Access(type.getMethod("getStack"), type.getMethod("getQuantity"));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unknown Tom's Storage stack " + type, failure);
            }
        }
    };

    static void visit(Map<?, ?> items, ObjLongConsumer<ItemStack> action) {
        try {
            for (var entry : items.entrySet()) {
                Object value = entry.getValue();
                Object stored = value instanceof Number ? entry.getKey() : value;
                Access access = READERS.get(stored.getClass());
                ItemStack stack = (ItemStack) access.stack().invoke(stored);
                long count = value instanceof Number number ? number.longValue()
                    : ((Number) access.quantity().invoke(stored)).longValue();
                if (stack != null && !stack.isEmpty() && count > 0) action.accept(stack, count);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Failed to read Tom's Storage terminal inventory", failure);
        }
    }
}
