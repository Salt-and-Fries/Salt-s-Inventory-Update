package com.salts_inventory_update.api.server.desktop;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.IntPredicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Resolve a request on the server thread after Core has authorized the storage session.
 * Return null to decline. Inspect the supplied menu and server configuration without changing them.
 * Never trust client item contents or derive permissions from the payload.
 *
 * A null storage range selects all eligible storage slots. Otherwise use menu slot IDs in the
 * desired traversal order. Core filters out unavailable, duplicate, non-storage and locked slots.
 */
@FunctionalInterface
public interface DesktopStorageAction {
    @Nullable Request resolve(ServerPlayer player, AbstractContainerMenu menu, byte[] data);

    /**
     * Opt into actions sent directly to the authenticated player menu. In that case the storage
     * side is the player's main inventory and the transfer predicate selects hotbar slots only.
     */
    default boolean acceptsPlayerInventory() { return false; }

    sealed interface Request permits Sort, Transfer {
        @Nullable List<Integer> storageRange();
    }

    record Sort(@Nullable List<Integer> storageRange, Comparator<ItemStack> order) implements Request {
        public Sort {
            if (storageRange != null) storageRange = List.copyOf(storageRange);
            Objects.requireNonNull(order);
        }
    }

    /**
     * The predicate receives the player's inventory index, from 0 through 35.
     * One-per-source limits the total moved out of each source, even across several targets.
     */
    record Transfer(@Nullable List<Integer> storageRange, IntPredicate playerSlots, boolean toStorage,
                    boolean matchingOnly, boolean onePerSource) implements Request {
        public Transfer {
            if (storageRange != null) storageRange = List.copyOf(storageRange);
            Objects.requireNonNull(playerSlots);
        }
    }
}
