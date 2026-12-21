package com.salts_inventory_update.compat.toms_storage;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import com.salts_inventory_update.compat.CompatibilityLog;

public final class TomsStorageReflect {
    private static @Nullable Method numberFormatMethod;
    private static boolean numberFormatLookupDone;

    private TomsStorageReflect() {
    }

    public static @Nullable Object field(Object target, String name) {
        if (target == null) {
            return null;
        }

        try {
            Field field = findField(target.getClass(), name);
            return field.get(target);
        } catch (ReflectiveOperationException exception) {
            CompatibilityLog.warn("Tom's Storage compat failed field target={} field={} reason={}", target.getClass().getName(), name, exception.toString());
            return null;
        }
    }

    public static boolean setField(Object target, String name, Object value) {
        if (target == null) {
            return false;
        }

        try {
            Field field = findField(target.getClass(), name);
            field.set(target, value);
            return true;
        } catch (ReflectiveOperationException exception) {
            CompatibilityLog.warn("Tom's Storage compat failed set field target={} field={} reason={}", target.getClass().getName(), name, exception.toString());
            return false;
        }
    }

    public static String formatNumber(long number) {
        Method method = numberFormatMethod();
        if (method != null) {
            try {
                Object value = method.invoke(null, number);
                if (value instanceof String string) {
                    return string;
                }
            } catch (ReflectiveOperationException exception) {
                CompatibilityLog.warn("Tom's Storage compat failed number format reason={}", exception.toString());
            }
        }
        return Long.toString(number);
    }

    public static int intField(Object target, String name, int fallback) {
        Object value = field(target, name);
        return value instanceof Number number ? number.intValue() : fallback;
    }

    public static int enumOrdinalField(Object target, String name, int fallback) {
        Object value = field(target, name);
        if (value instanceof Enum<?> enumValue) {
            return enumValue.ordinal();
        }
        return value instanceof Number number ? number.intValue() : fallback;
    }

    public static String enumNameField(Object target, String name, String fallback) {
        Object value = field(target, name);
        return value instanceof Enum<?> enumValue ? enumValue.name() : fallback;
    }

    public static boolean booleanField(Object target, String name, boolean fallback) {
        Object value = field(target, name);
        return value instanceof Boolean bool ? bool.booleanValue() : fallback;
    }

    private static final String STORED_CLASS = TomsStorageCompat.LEGACY
        ? "com.tom.storagemod.util.StoredItemStack" : "com.tom.storagemod.inventory.StoredItemStack";
    private static final String ACTION_CLASS = TomsStorageCompat.LEGACY
        ? "com.tom.storagemod.gui.StorageTerminalMenu$SlotAction" : "com.tom.storagemod.util.TerminalSyncManager$SlotAction";

    public static void forEachStoredStack(AbstractContainerMenu menu, java.util.function.ObjLongConsumer<ItemStack> action) {
        Object items = field(field(menu, "sync"), "items");
        if (items instanceof Map<?, ?> map) {
            TerminalStacks.visit(map, action);
        }
    }

    public static void syncTerminalClientItems(AbstractContainerMenu menu, List<TomsStoragePayloads.TerminalEntry> entries) {
        List<Object> storedStacks = new ArrayList<>(entries.size());
        for (TomsStoragePayloads.TerminalEntry entry : entries) {
            storedStacks.add(TerminalStacks.create(TomsStorageCompat.TERMINAL_CLASS, entry.stack(), entry.quantity()));
        }

        setField(menu, "itemList", storedStacks);
        setField(menu, "itemListClient", new ArrayList<>(storedStacks));
        setField(menu, "itemListClientSorted", new ArrayList<>(storedStacks));
        if (!TomsStorageCompat.LEGACY) setField(menu, "itemsLoaded", true);
        CompatibilityLog.trace(
            "Tom's Storage compat synced client terminal items menu={} entries={} storedStacks={}",
            menu.getClass().getName(),
            entries.size(),
            storedStacks.size()
        );
    }

    public static boolean invokeTerminalAction(AbstractContainerMenu menu, String action, boolean modifier, ItemStack stack, long quantity) {
        Object storedStack = stack.isEmpty() ? null : TerminalStacks.create(STORED_CLASS, stack, quantity);
        try {
            Class<?> storedClass = Class.forName(STORED_CLASS);
            Class<?> actionClass = Class.forName(ACTION_CLASS);
            Field option = actionClass.getField(action);
            if (!option.isEnumConstant()) return false;
            Object actionValue = option.get(null);
            Method method = menu.getClass().getMethod("onInteract", storedClass, actionClass, boolean.class);
            method.invoke(menu, storedStack, actionValue, modifier);
            return true;
        } catch (ReflectiveOperationException | IllegalArgumentException exception) {
            CompatibilityLog.warn("Tom's Storage compat failed terminal action menu={} action={} reason={}", menu.getClass().getName(), action, exception.toString());
            return false;
        }
    }

    public static boolean receiveNbt(ServerPlayer player, AbstractContainerMenu menu, CompoundTag tag) {
        try {
            Class<?> receiver = Class.forName("com.tom.storagemod.util.IDataReceiver");
            if (!receiver.isInstance(menu)) {
                return false;
            }

            TomsStorageCompat.receive(receiver, menu, player, tag);
            return true;
        } catch (ReflectiveOperationException exception) {
            CompatibilityLog.warn("Tom's Storage compat failed receive menu={} reason={}", menu.getClass().getName(), exception.toString());
            return false;
        }
    }

    public static @Nullable UUID inventoryLinkSelected(AbstractContainerMenu menu) {
        Object te = field(menu, "te");
        Object selected = invoke(te, "getChannel");
        return selected instanceof UUID uuid ? uuid : null;
    }

    public static List<TomsStoragePayloads.LinkChannel> inventoryLinkChannels(ServerPlayer player) {
        try {
            Class<?> type = Class.forName(TomsStorageCompat.LEGACY
                ? "com.tom.storagemod.util.RemoteConnections" : "com.tom.storagemod.inventory.RemoteConnections");
            Object connections = type.getMethod("get", net.minecraft.world.level.Level.class).invoke(null, player.level());
            return TomsStorageCompat.readChannels(type, connections, player);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Tom's Storage inventory link channel snapshot failed", exception);
        }
    }

    static List<TomsStoragePayloads.LinkChannel> streamChannels(Stream<?> stream) {
        try (stream) {
            return stream
                .map(entry -> {
                    if (!(entry instanceof Map.Entry<?, ?> mapEntry) || !(mapEntry.getKey() instanceof UUID uuid)) {
                        return null;
                    }
                    Object channel = mapEntry.getValue();
                    String name = stringField(channel, "displayName", "Channel");
                    String ownerName = stringField(channel, "ownerName", null);
                    boolean publicChannel = booleanField(channel, "publicChannel", false);
                    return new TomsStoragePayloads.LinkChannel(uuid, name, publicChannel, ownerName);
                })
                .filter(TomsStoragePayloads.LinkChannel.class::isInstance)
                .map(TomsStoragePayloads.LinkChannel.class::cast)
                .toList();
        }
    }

    public static List<String> tagFilterTags(AbstractContainerMenu menu) {
        Object filter = field(menu, "filter");
        Object tags = invoke(filter, "getTags");
        if (tags instanceof Collection<?> collection) {
            return collection.stream().map(TomsStorageReflect::tagLocationString).toList();
        }
        return List.of();
    }

    private static String tagLocationString(Object tag) {
        if(tag instanceof net.minecraft.tags.TagKey<?> key)return key.location().toString();
        Object location = invoke(tag, "location");
        return location != null ? location.toString() : tag.toString();
    }

    private static @Nullable Object invoke(@Nullable Object target, String name) {
        if (target == null) {
            return null;
        }

        try {
            Method method = target.getClass().getMethod(name);
            method.setAccessible(true);
            return method.invoke(target);
        } catch (ReflectiveOperationException exception) {
            return null;
        }
    }

    private static @Nullable String stringField(Object target, String name, @Nullable String fallback) {
        Object value = field(target, name);
        return value instanceof String string ? string : fallback;
    }

    private static @Nullable Method numberFormatMethod() {
        if (numberFormatLookupDone) {
            return numberFormatMethod;
        }

        numberFormatLookupDone = true;
        try {
            Class<?> clazz = Class.forName("com.tom.storagemod.util.NumberFormatUtil");
            numberFormatMethod = clazz.getMethod("formatNumber", long.class);
        } catch (ReflectiveOperationException exception) {
            CompatibilityLog.warn("Tom's Storage compat failed number formatter lookup reason={}", exception.toString());
            numberFormatMethod = null;
        }
        return numberFormatMethod;
    }

    // The field names are constants from the adapters. ClassValue lets classes
    // unload, and the shared cache is safe in an integrated server.
    private static final ClassValue<Map<String, Field>> FIELDS = new ClassValue<>() {
        @Override protected Map<String, Field> computeValue(Class<?> type) {
            return new java.util.concurrent.ConcurrentHashMap<>();
        }
    };

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        var fields = FIELDS.get(clazz);
        Field existing = fields.get(name);
        if (existing != null) return existing;
        for (Class<?> current = clazz; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                fields.put(name, field);
                return field;
            } catch (NoSuchFieldException ignored) {
                // A publisher subclass can inherit a field from its terminal or menu base.
            }
        }
        throw new NoSuchFieldException(name);
    }
}
