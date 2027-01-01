package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.api.desktop.DesktopItemSources.MultiResolver;
import com.salts_inventory_update.api.desktop.DesktopItemSources.Resolver;
import com.salts_inventory_update.api.desktop.DesktopItemSources.Source;
import com.salts_inventory_update.api.integration.DesktopDiagnostics;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Protects the inventory items backing detached desktop sessions, including
 * inferred native menus and explicit integration leases.
 */
public final class DesktopItemSourceLocks {
    private static final Map<MenuType<?>, MultiResolver> RESOLVERS = new IdentityHashMap<>();
    private static final Map<MenuType<?>, DesktopExternalItemSources.Resolver> EXTERNAL = new IdentityHashMap<>();
    // Entity equality compares numeric IDs, which are shared across client/server and reused on respawn.
    // A lease protects only the inventory instance that was present at acquisition.
    private static final Map<Inventory, Map<SourceKey, ActiveLock>> ACTIVE = new WeakHashMap<>();
    private static final Lease NOOP_LEASE = () -> { };

    private DesktopItemSourceLocks() {
    }

    @FunctionalInterface
    public interface Lease extends DesktopExternalItemSources.Lease {
        @Override default boolean isValid() { return true; }
        default boolean ownsInventorySlot(Player player, int slot) { return false; }
    }

    public static synchronized void register(MenuType<?> menuType, Resolver resolver) {
        if (resolver == null) throw new IllegalArgumentException("Missing desktop item source resolver");
        registerMultiple(menuType, (player, menu) -> {
            var source = resolver.resolve(player, menu);
            return source == null ? List.of() : List.of(source);
        });
    }

    public static synchronized void registerMultiple(MenuType<?> menuType, MultiResolver resolver) {
        register(RESOLVERS, menuType, resolver);
    }

    public static synchronized void registerExternal(MenuType<?> menuType, DesktopExternalItemSources.Resolver resolver) {
        register(EXTERNAL, menuType, resolver);
    }

    private static <T> void register(Map<MenuType<?>, T> registry, MenuType<?> menuType, T resolver) {
        if (menuType == null || resolver == null) {
            throw new IllegalArgumentException("Desktop item source registration must be complete");
        }
        T previous = registry.put(menuType, resolver);
        com.salts_inventory_update.integration.DesktopRegistrationScope.onRollback(() -> {
            synchronized (DesktopItemSourceLocks.class) {
                if (registry.get(menuType) != resolver) return;
                if (previous == null) registry.remove(menuType);
                else registry.put(menuType, previous);
            }
        });
    }

    public static Lease acquire(Player player, AbstractContainerMenu menu) {
        MultiResolver resolver;
        DesktopExternalItemSources.Resolver external;
        MenuType<?> type = menuType(menu);
        synchronized (DesktopItemSourceLocks.class) {
            resolver = RESOLVERS.get(type);
            external = EXTERNAL.get(type);
        }
        if (resolver == null && external == null) return NOOP_LEASE;

        // An invalid group must abort opening before any lock becomes visible.
        List<Source> sources = resolver == null ? List.of() : List.copyOf(resolver.resolve(player, menu));
        if (sources.isEmpty()) {
            var lease = external == null ? null : external.acquire(player, menu);
            if (lease == null) return NOOP_LEASE;
            return new Lease() {
                private boolean closed;
                private boolean invalid;
                @Override public boolean isValid() {
                    if (closed || invalid) return false;
                    try {
                        invalid = !lease.isValid();
                    } catch (RuntimeException failure) {
                        invalid = true;
                        DesktopDiagnostics.report(DesktopDiagnostics.Level.ERROR, "desktop", "external-item-source",
                            "External item validation failed. Closing the menu.", failure);
                    }
                    return !invalid;
                }
                @Override public void close() {
                    if (closed) return;
                    closed = true;
                    lease.close();
                }
            };
        }
        return acquireSources(PhysicalPlayerInventory.get(player), sources);
    }

    static Lease acquireSources(Inventory inventory, List<Source> sources) {
        int size = inventory.getContainerSize();
        if (sources.size() > size) throw new IllegalArgumentException("Too many desktop item sources");
        var keys = new SourceKey[sources.size()];
        for (int i = 0; i < keys.length; i++) {
            var source = sources.get(i);
            int slot = source.inventorySlot();
            if (slot >= size) throw new IllegalArgumentException("Desktop item source outside player inventory");
            for (int j = 0; j < i; j++)
                if (keys[j].inventorySlot == slot) throw new IllegalArgumentException("Duplicate desktop item source slot");
            keys[i] = new SourceKey(slot, source.identity());
        }
        synchronized (DesktopItemSourceLocks.class) {
            var playerLocks = ACTIVE.getOrDefault(inventory, Map.of());
            Map<SourceKey, ActiveLock> updated = null;
            for (int i = 0; i < keys.length; i++) {
                ActiveLock active = playerLocks.get(keys[i]);
                if (active == null) {
                    if (updated == null) updated = new HashMap<>(playerLocks);
                    updated.put(keys[i], new ActiveLock(sources.get(i).identityMatcher()));
                } else {
                    active.references++;
                }
            }
            if (updated != null) ACTIVE.put(inventory, Map.copyOf(updated));
        }
        return new ActiveLease(inventory, keys);
    }

    public static boolean isInventorySlotLocked(Player player, int inventorySlot) {
        return hasLockedSourceInRange(player, inventorySlot, inventorySlot + 1);
    }

    // Publish a new map only when a distinct identity opens or its last lease closes.
    // Frequent queries can invoke extension matchers without a monitor or a per-slot copy.
    private static Map<SourceKey, ActiveLock> activeLocks(Player player) {
        Inventory inventory = PhysicalPlayerInventory.get(player);
        synchronized (DesktopItemSourceLocks.class) {
            return ACTIVE.getOrDefault(inventory, Map.of());
        }
    }

    public static boolean hasLockedSourceInRange(Player player, int fromInclusive, int toExclusive) {
        if (AutomaticContainerSources.locksInRange(player, fromInclusive, toExclusive)) return true;
        var playerLocks = activeLocks(player);
        if (playerLocks.isEmpty()) return false;
        for (var entry : playerLocks.entrySet()) {
            int inventorySlot = entry.getKey().inventorySlot;
            if (inventorySlot >= fromInclusive
                && inventorySlot < toExclusive
                && isCurrentSource(player, entry.getKey(), entry.getValue())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSlotLocked(Player player, @Nullable Slot slot) {
        return slot != null
            && slot.container == PhysicalPlayerInventory.get(player)
            && isInventorySlotLocked(player, slot.getContainerSlot());
    }

    public static boolean matchesLockedSource(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (AutomaticContainerSources.anyLockedSourceMatches(player, candidate -> {
            candidate.setCount(stack.getCount());
            return ItemStack.matches(candidate, stack);
        })) return true;
        for (var entry : activeLocks(player).entrySet()) {
            if (isCurrentSource(player, entry.getKey(), entry.getValue())
                && entry.getValue().matches(stack)) {
                return true;
            }
        }
        return false;
    }

    public static boolean anyLockedSourceMatches(Player player, Predicate<ItemStack> predicate) {
        if (AutomaticContainerSources.anyLockedSourceMatches(player, predicate)) return true;
        for (var entry : activeLocks(player).entrySet()) {
            ItemStack current = currentSource(player, entry.getKey());
            if (!current.isEmpty() && entry.getValue().matches(current) && predicate.test(current.copy())) return true;
        }
        return false;
    }

    private static @Nullable MenuType<?> menuType(AbstractContainerMenu menu) {
        try {
            return menu.getType();
        } catch (UnsupportedOperationException ignored) {
            return null;
        }
    }

    private static boolean isCurrentSource(Player player, SourceKey key, ActiveLock active) {
        ItemStack current = currentSource(player, key);
        return !current.isEmpty() && active.matches(current);
    }

    private static ItemStack currentSource(Player player, SourceKey key) {
        if (key.inventorySlot < 0 || key.inventorySlot >= PhysicalPlayerInventory.get(player).getContainerSize()) {
            return ItemStack.EMPTY;
        }
        return PhysicalPlayerInventory.get(player).getItem(key.inventorySlot);
    }

    private static void release(Inventory inventory, SourceKey[] keys) {
        Map<SourceKey, ActiveLock> playerLocks = ACTIVE.get(inventory);
        if (playerLocks == null) return;
        Map<SourceKey, ActiveLock> updated = null;
        for (var key : keys) {
            ActiveLock active = playerLocks.get(key);
            if (active != null && --active.references == 0) {
                if (updated == null) updated = new HashMap<>(playerLocks);
                updated.remove(key);
            }
        }
        if (updated != null) {
            if (updated.isEmpty()) ACTIVE.remove(inventory);
            else ACTIVE.put(inventory, Map.copyOf(updated));
        }
    }

    private record SourceKey(int inventorySlot, String identity) {
    }

    private static final class ActiveLock {
        private final Predicate<ItemStack> identityMatcher;
        private int references = 1;
        private final AtomicBoolean reportedFailure = new AtomicBoolean();

        private ActiveLock(Predicate<ItemStack> identityMatcher) {
            this.identityMatcher = identityMatcher;
        }

        private boolean matches(ItemStack stack) {
            try {
                return this.identityMatcher.test(stack);
            } catch (RuntimeException failure) {
                if (reportedFailure.compareAndSet(false, true)) {
                    DesktopDiagnostics.report(DesktopDiagnostics.Level.ERROR, "desktop", "item-source-match",
                        "Item matcher failed while protecting an open menu", failure);
                }
                return true;
            }
        }
    }

    private static final class ActiveLease implements Lease {
        private final Inventory inventory;
        private final SourceKey[] keys;
        private volatile boolean closed;

        private ActiveLease(Inventory inventory, SourceKey[] keys) {
            this.inventory = inventory;
            this.keys = keys;
        }

        @Override public boolean ownsInventorySlot(Player player, int slot) {
            if (closed || inventory != PhysicalPlayerInventory.get(player)) return false;
            for (var key : keys) {
                if (key.inventorySlot != slot) continue;
                var lock = activeLocks(player).get(key);
                return lock != null && isCurrentSource(player, key, lock);
            }
            return false;
        }

        @Override public boolean isValid() {
            // Single-source validity stays with the menu. A dual editor can
            // keep its original hand even if its second source has disappeared.
            if (closed || keys.length == 1) return !closed;
            Map<SourceKey, ActiveLock> locks;
            synchronized (DesktopItemSourceLocks.class) {
                locks = ACTIVE.getOrDefault(inventory, Map.of());
            }
            for (var key : keys) {
                var active = locks.get(key);
                if (active == null || key.inventorySlot >= inventory.getContainerSize()) return false;
                var current = inventory.getItem(key.inventorySlot);
                if (current.isEmpty() || !active.matches(current)) return false;
            }
            return true;
        }

        @Override
        public void close() {
            synchronized (DesktopItemSourceLocks.class) {
                if (this.closed) {
                    return;
                }
                this.closed = true;
                release(inventory, keys);
            }
        }
    }
}
