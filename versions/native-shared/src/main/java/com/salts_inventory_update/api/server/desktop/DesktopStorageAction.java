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

    /**
     * Opt a specific non-storage menu into this action only. Return a predicate over
     * server menu slot IDs, or null to decline. Core still filters inaccessible,
     * duplicate, locked, virtual and player slots before applying the request range.
     * This never enables generic sorting or transfers on the menu.
     */
    default @Nullable IntPredicate machineSlots(AbstractContainerMenu menu) { return null; }

    /** Only DropMatching can be accepted with a survival cursor. All other actions require an empty cursor. */
    default boolean acceptsCarried() { return false; }

    sealed interface Request permits Sort, Transfer, DropMatching, DropFromSlot {
        @Nullable List<Integer> storageRange();
    }

    /**
     * Throw a survival cursor followed by exact matches from the selected storage and player ranges.
     * The predicate receives inventory indices 0 through 35. Core rechecks item components and slot
     * permissions before each native click. Equipment, crafting and inactive slots never participate.
     */
    record DropMatching(@Nullable List<Integer> storageRange, IntPredicate playerSlots) implements Request {
        public DropMatching {
            if (storageRange != null) storageRange = List.copyOf(storageRange);
            Objects.requireNonNull(playerSlots);
        }
    }

    /**
     * Throw from an occupied slot with an empty cursor, then throw exact matches on that
     * side only. For an inventory session, playerSlots selects inventory indices 0 through
     * 35. For other sessions, storageRange selects eligible menu IDs. The anchor must be
     * inside the selected set and pass the same permission checks as every other slot.
     */
    record DropFromSlot(int slotId, @Nullable List<Integer> storageRange, IntPredicate playerSlots) implements Request {
        public DropFromSlot {
            if (storageRange != null) storageRange = List.copyOf(storageRange);
            Objects.requireNonNull(playerSlots);
        }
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
