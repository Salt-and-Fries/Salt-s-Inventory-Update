package com.salts_inventory_update.api.client.desktop;

import com.salts_inventory_update.integration.DesktopRegistrationScope;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.world.inventory.MenuType;
import org.jspecify.annotations.Nullable;

/** A direct definition shadows every matcher, both at lookup and when advertising native geometry. */
final class DesktopWindowRegistry {
    private record Entry(int priority, DesktopWindowMatcher matcher, DesktopWindowDefinitionFactory factory,
                         boolean nativeTemplate) { }

    private static final Map<MenuType<?>, DesktopWindowDefinition<?, ?>> DIRECT = new HashMap<>();
    private static final Map<MenuType<?>, List<Entry>> MATCHERS = new HashMap<>();
    private static final Set<String> MATCHER_IDS = new HashSet<>();

    private DesktopWindowRegistry() { }

    static synchronized void register(MenuType<?> type, DesktopWindowDefinition<?, ?> definition, boolean replace) {
        Objects.requireNonNull(type, "menuType");
        Objects.requireNonNull(definition, "definition");
        if (!replace && DIRECT.containsKey(type)) {
            throw DesktopRegistrationScope.conflict("Desktop window definition already registered for " + type);
        }
        var previous = DIRECT.put(type, definition);
        DesktopRegistrationScope.onRollback(() -> {
            synchronized (DesktopWindowRegistry.class) {
                if (DIRECT.get(type) != definition) return;
                if (previous == null) DIRECT.remove(type);
                else DIRECT.put(type, previous);
            }
        });
    }

    static synchronized void registerMatcher(String id, int priority, Set<MenuType<?>> menuTypes,
            DesktopWindowMatcher matcher, DesktopWindowDefinitionFactory factory, boolean nativeTemplate) {
        Set<MenuType<?>> types = Set.copyOf(menuTypes);
        if (types.isEmpty()) throw new IllegalArgumentException("A matcher must declare its supported menu types");
        Objects.requireNonNull(matcher, "matcher");
        Objects.requireNonNull(factory, "factory");
        if (!MATCHER_IDS.add(id)) throw DesktopRegistrationScope.conflict("Desktop matcher already registered for " + id);

        Entry entry = new Entry(priority, matcher, factory, nativeTemplate);
        for (MenuType<?> type : types) {
            var entries = new ArrayList<>(MATCHERS.getOrDefault(type, List.of()));
            // Insert after equal priorities to preserve registration order.
            int index = 0;
            while (index < entries.size() && entries.get(index).priority >= priority) index++;
            entries.add(index, entry);
            MATCHERS.put(type, List.copyOf(entries));
        }
        DesktopRegistrationScope.onRollback(() -> remove(id, types, entry));
    }

    private static synchronized void remove(String id, Set<MenuType<?>> types, Entry entry) {
        MATCHER_IDS.remove(id);
        for (MenuType<?> type : types) {
            var remaining = MATCHERS.get(type).stream().filter(other -> other != entry).toList();
            if (remaining.isEmpty()) MATCHERS.remove(type);
            else MATCHERS.put(type, remaining);
        }
    }

    static @Nullable DesktopWindowDefinition<?, ?> find(DesktopWindowLookupContext context) {
        List<Entry> snapshot;
        synchronized (DesktopWindowRegistry.class) {
            var direct = DIRECT.get(context.menuType());
            if (direct != null) return direct;
            snapshot = MATCHERS.getOrDefault(context.menuType(), List.of());
        }
        // Registration during a callback affects the next lookup only.
        for (Entry entry : snapshot) {
            if (entry.matcher.matches(context)) return entry.factory.create(context);
        }
        return null;
    }

    static synchronized Set<MenuType<?>> supportedTypes() {
        var types = new HashSet<>(DIRECT.keySet());
        types.addAll(MATCHERS.keySet());
        return types;
    }

    static synchronized Set<MenuType<?>> nativeTypes() {
        var types = new HashSet<MenuType<?>>();
        DIRECT.forEach((type, definition) -> {
            if (definition instanceof DesktopNativeTemplate<?, ?>) types.add(type);
        });
        MATCHERS.forEach((type, entries) -> {
            if (!DIRECT.containsKey(type) && entries.stream().anyMatch(Entry::nativeTemplate)) types.add(type);
        });
        return types;
    }
}
