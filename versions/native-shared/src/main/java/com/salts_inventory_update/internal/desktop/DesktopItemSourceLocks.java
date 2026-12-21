package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.desktop.DesktopItemSources.Resolver;
import com.salts_inventory_update.api.desktop.DesktopItemSources.Source;
import com.salts_inventory_update.api.integration.DesktopDiagnostics;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Internal, opt-in protection for an inventory item that is the live backing
 * source of a detached desktop session. With no registered resolver every
 * method is a no-op, which keeps loaders without an integration unchanged.
 */
public final class DesktopItemSourceLocks {
    private static final Map<MenuType<?>, Resolver> RESOLVERS = new IdentityHashMap<>();
    // Entity equality compares numeric IDs, which are shared across client/server and reused on respawn.
    // A lease protects only the inventory instance that was present at acquisition.
    private static final Map<Inventory, Map<SourceKey, ActiveLock>> ACTIVE = new WeakHashMap<>();
    private static final Lease NOOP_LEASE = () -> { };

    private DesktopItemSourceLocks() {
    }

    @FunctionalInterface
    public interface Lease extends AutoCloseable {
        @Override
        void close();
    }

    public static synchronized void register(MenuType<?> menuType, Resolver resolver) {
        if (menuType == null || resolver == null) {
            throw new IllegalArgumentException("Desktop item source registration must be complete");
        }
        Resolver previous = RESOLVERS.put(menuType, resolver);
        com.salts_inventory_update.integration.DesktopRegistrationScope.onRollback(() -> {
            synchronized (DesktopItemSourceLocks.class) {
                if (RESOLVERS.get(menuType) != resolver) return;
                if (previous == null) RESOLVERS.remove(menuType);
                else RESOLVERS.put(menuType, previous);
            }
        });
    }

    public static Lease acquire(Player player, AbstractContainerMenu menu) {
        Resolver resolver;
        synchronized (DesktopItemSourceLocks.class) {
            resolver = RESOLVERS.get(menuType(menu));
        }
        if (resolver == null) {
            return NOOP_LEASE;
        }

        // A null result means this menu has no item backing. A broken resolver must instead
        // reach the existing session-open rollback so an unprotected menu cannot be published.
        Source source = resolver.resolve(player, menu);
        if (source == null) return NOOP_LEASE;
        Inventory inventory = player.getInventory();
        if (source.inventorySlot() >= inventory.getContainerSize()) {
            throw new IllegalArgumentException("Desktop item source outside player inventory");
        }

        SourceKey key = new SourceKey(source.inventorySlot(), source.identity());
        synchronized (DesktopItemSourceLocks.class) {
            Map<SourceKey, ActiveLock> playerLocks = ACTIVE.computeIfAbsent(inventory, ignored -> new HashMap<>());
            ActiveLock active = playerLocks.get(key);
            if (active == null) {
                playerLocks.put(key, new ActiveLock(source.identityMatcher()));
            } else {
                active.references++;
            }
        }
        return new ActiveLease(inventory, key);
    }

    public static synchronized boolean isInventorySlotLocked(Player player, int inventorySlot) {
        if (AutomaticContainerSources.locks(player, inventorySlot)) return true;
        Map<SourceKey, ActiveLock> playerLocks = ACTIVE.get(player.getInventory());
        if (playerLocks == null) {
            return false;
        }
        for (Map.Entry<SourceKey, ActiveLock> entry : playerLocks.entrySet()) {
            if (entry.getKey().inventorySlot == inventorySlot && isCurrentSource(player, entry.getKey(), entry.getValue())) {
                return true;
            }
        }
        return false;
    }

    public static synchronized boolean hasLockedSourceInRange(Player player, int fromInclusive, int toExclusive) {
        Map<SourceKey, ActiveLock> playerLocks = ACTIVE.get(player.getInventory());
        if (playerLocks == null) {
            return false;
        }
        for (Map.Entry<SourceKey, ActiveLock> entry : playerLocks.entrySet()) {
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
            && slot.container == player.getInventory()
            && isInventorySlotLocked(player, slot.getContainerSlot());
    }

    public static synchronized boolean matchesLockedSource(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Map<SourceKey, ActiveLock> playerLocks = ACTIVE.get(player.getInventory());
        if (playerLocks == null) {
            return false;
        }
        for (Map.Entry<SourceKey, ActiveLock> entry : playerLocks.entrySet()) {
            if (isCurrentSource(player, entry.getKey(), entry.getValue())
                && entry.getValue().matches(stack)) {
                return true;
            }
        }
        return false;
    }

    public static synchronized boolean anyLockedSourceMatches(Player player, Predicate<ItemStack> predicate) {
        Map<SourceKey, ActiveLock> playerLocks = ACTIVE.get(player.getInventory());
        if (playerLocks == null) {
            return false;
        }
        for (Map.Entry<SourceKey, ActiveLock> entry : playerLocks.entrySet()) {
            ItemStack current = currentSource(player, entry.getKey());
            if (!current.isEmpty() && entry.getValue().matches(current) && predicate.test(current.copy())) {
                return true;
            }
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
        if (key.inventorySlot < 0 || key.inventorySlot >= player.getInventory().getContainerSize()) {
            return ItemStack.EMPTY;
        }
        return player.getInventory().getItem(key.inventorySlot);
    }

    private static void release(Inventory inventory, SourceKey key) {
        Map<SourceKey, ActiveLock> playerLocks = ACTIVE.get(inventory);
        if (playerLocks == null) {
            return;
        }
        ActiveLock active = playerLocks.get(key);
        if (active == null) {
            return;
        }
        if (--active.references <= 0) {
            playerLocks.remove(key);
        }
        if (playerLocks.isEmpty()) {
            ACTIVE.remove(inventory);
        }
    }

    private record SourceKey(int inventorySlot, String identity) {
    }

    private static final class ActiveLock {
        private final Predicate<ItemStack> identityMatcher;
        private int references = 1;
        private boolean reportedFailure;

        private ActiveLock(Predicate<ItemStack> identityMatcher) {
            this.identityMatcher = identityMatcher;
        }

        private boolean matches(ItemStack stack) {
            try {
                return this.identityMatcher.test(stack);
            } catch (RuntimeException failure) {
                if (!reportedFailure) {
                    reportedFailure = true;
                    DesktopDiagnostics.report(DesktopDiagnostics.Level.ERROR, "desktop", "item-source-match",
                        "Item matcher failed while protecting an open menu", failure);
                }
                return true;
            }
        }
    }

    private static final class ActiveLease implements Lease {
        private final Inventory inventory;
        private final SourceKey key;
        private boolean closed;

        private ActiveLease(Inventory inventory, SourceKey key) {
            this.inventory = inventory;
            this.key = key;
        }

        @Override
        public void close() {
            synchronized (DesktopItemSourceLocks.class) {
                if (this.closed) {
                    return;
                }
                this.closed = true;
                release(this.inventory, this.key);
            }
        }
    }
}
