package com.salts_inventory_update.api.desktop;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.jspecify.annotations.Nullable;

import com.salts_inventory_update.api.integration.DesktopSubscription;
import com.salts_inventory_update.internal.desktop.DesktopPassiveMetadata;
import com.salts_inventory_update.internal.desktop.DesktopResultSlots;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import com.salts_inventory_update.internal.desktop.AutomaticContainerSources;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Shared slot/source/gesture bindings. Register once from a common integration provider. */
public final class DesktopMenuBindings {
    /**
     * Bind an exact replacement crafting output class that reads the vanilla result
     * container and intentionally ignores slot writes. Registers client result
     * snapshots and authorizes verified server quick-move commits and rollback
     * only for the first physical result cell of vanilla inventory and crafting
     * menus. The original result slot still owns consumption via onTake.
     */
    public static DesktopSubscription registerCraftingResultSlot(Class<? extends ResultSlot> type) {
        return DesktopResultSlots.crafting(type);
    }

    /**
     * Recognize an exact, passive bookkeeping tick on a registered player item.
     * The server may honor an ordinary pickup of another slot if the old and live
     * inventory differ only in such metadata or locked sources. The predicate
     * receives copies (published, current) with identical item and count. It must
     * check the complete change, including any nested inventory, and reject any
     * other edit. Never used for the clicked stack, cursor or quick transfers.
     */
    public static DesktopSubscription registerPassiveMetadata(Item item,
            java.util.function.BiPredicate<ItemStack, ItemStack> passiveTick) {
        return DesktopPassiveMetadata.register(item, passiveTick);
    }

    /**
     * Bind the next synchronous desktop menu to the exact physical item being used.
     * Return {@code locked} without invoking the opener if the source slot is already in use.
     * If the opener returns an ItemStack, the caller must install that stack into the same slot.
     * Client calls and items outside the player's inventory retain the original open behavior.
     */
    public static <T> T openFromItem(Player player, ItemStack stack, T locked, java.util.function.Supplier<T> open) {
        return AutomaticContainerSources.openFromItem(player, stack, locked, open);
    }

    /** Physical source slot during the session, including menu removal, or -1 for unbound menus. */
    public static int itemSourceSlot(AbstractContainerMenu menu) {
        return AutomaticContainerSources.itemSlot(menu);
    }

    /**
     * Restrict a native inventory search to the exact opening item. A lost or replaced source
     * matches nothing, including during removal. Menus without an item binding keep their filter.
     */
    public static java.util.function.Predicate<ItemStack> itemSourceFilter(
            AbstractContainerMenu menu, java.util.function.Predicate<ItemStack> filter) {
        return AutomaticContainerSources.itemFilter(menu, filter);
    }

    /** Bounded menu capacity accepted by the desktop protocol. */
    public static int maxMenuSlots() { return com.salts_inventory_update.protocol.DesktopProtocol.MAX_OPEN_SESSION_ITEMS; }

    // Integrated client and server threads share registrations. Never hold a registry
    // lock across getType() or an adapter call, including during slot traversal.
    private static final Map<MenuType<?>, Access> ACCESS = new ConcurrentHashMap<>();

    private static final java.util.Set<String> NATIVE_PROVIDERS = ConcurrentHashMap.newKeySet();

    /**
     * Leave this exact MenuProvider implementation to Minecraft. Use its binary class name so an
     * optional provider need not be loaded during registration. Unlike rejecting a constructed
     * menu, this never calls createMenu or removed on a disposable copy. Register on the server.
     */
    public static void excludeProvider(String binaryName) {
        if (binaryName.isBlank()) throw new IllegalArgumentException("Missing menu provider class");
        if (NATIVE_PROVIDERS.add(binaryName))
            com.salts_inventory_update.integration.DesktopRegistrationScope.onRollback(() -> NATIVE_PROVIDERS.remove(binaryName));
    }

    /** Whether the provider must be opened directly, before any desktop probe. */
    public static boolean isExcludedProvider(net.minecraft.world.MenuProvider provider) {
        return !NATIVE_PROVIDERS.isEmpty() && NATIVE_PROVIDERS.contains(provider.getClass().getName());
    }

    /** Declares slots eligible for storage sorting on both client and server. */
    public static void registerStorage(MenuType<?> type, java.util.function.BiPredicate<AbstractContainerMenu, Slot> slots) {
        com.salts_inventory_update.internal.desktop.DesktopSortSlots.registerStorage(type, slots);
    }

    /**
     * Reserve a dedicated menu type for player-directed interactions on both sides. Excludes
     * sorting, bulk storage actions, ingredient extraction and automatic recipe returns.
     */
    public static void registerManualStorage(MenuType<?> type) {
        com.salts_inventory_update.internal.desktop.DesktopSortSlots.registerManualStorage(type);
    }

    /**
     * Exclude a placed block that supplies its own block entity as the backing container of a
     * vanilla ChestMenu from storage sorting and automatic deposits. Manual clicks and directed
     * transfers keep the publisher's rules. Register on the server. For a dedicated MenuType use
     * {@link #registerManualStorage} instead.
     */
    public static void excludeChestStorage(Block block) {
        com.salts_inventory_update.internal.desktop.DesktopSortSlots.excludeChestStorage(block);
    }

    /**
     * Exclude a transient chest opened by a matching provider, such as a disposal command.
     * The server evaluates the predicate once at creation and sends only the resulting role.
     * Rules are additive. A provider need not expose its class to the client.
     */
    public static void excludeChestStorage(MenuType<?> type, java.util.function.Predicate<net.minecraft.world.MenuProvider> owner) {
        com.salts_inventory_update.internal.desktop.DesktopSortSlots.excludeChestStorage(type, owner);
    }

    private DesktopMenuBindings() {
    }

    public static void register(MenuType<?> menuType, SlotAccess slotAccess, boolean requiresOpeningData) {
        register(menuType, slotAccess, requiresOpeningData, null, null, null);
    }

    public static void register(
        MenuType<?> menuType,
        SlotAccess slotAccess,
        boolean requiresOpeningData,
        @Nullable SourceKeyResolver sourceKeyResolver
    ) {
        register(menuType, slotAccess, requiresOpeningData, sourceKeyResolver, null, null);
    }

    public static void register(
        MenuType<?> menuType,
        SlotAccess slotAccess,
        boolean requiresOpeningData,
        @Nullable SourceKeyResolver sourceKeyResolver,
        @Nullable SnapshotPreparer snapshotPreparer
    ) {
        register(menuType, slotAccess, requiresOpeningData, sourceKeyResolver, snapshotPreparer, null);
    }

    public static void register(
        MenuType<?> menuType,
        SlotAccess slotAccess,
        boolean requiresOpeningData,
        @Nullable SourceKeyResolver sourceKeyResolver,
        @Nullable SnapshotPreparer snapshotPreparer,
        @Nullable GesturePolicy gesturePolicy
    ) {
        Objects.requireNonNull(menuType, "menuType");
        Access registration = new Access(Objects.requireNonNull(slotAccess, "slotAccess"), requiresOpeningData,
            sourceKeyResolver, snapshotPreparer, gesturePolicy);
        if (ACCESS.putIfAbsent(menuType, registration) != null) {
            throw com.salts_inventory_update.integration.DesktopRegistrationScope.conflict("Menu bindings already registered for " + menuType);
        }
        com.salts_inventory_update.integration.DesktopRegistrationScope.onRollback(() -> ACCESS.remove(menuType, registration));
    }

    /** Gives optional-menu adapters a chance to materialize dynamic slots before snapshot validation. */
    public static void prepareSnapshot(AbstractContainerMenu menu, List<ItemStack> items) {
        Access access = access(menu);
        if (access != null && access.snapshotPreparer != null) {
            access.snapshotPreparer.prepare(menu, items);
        }
    }

    /** Read the current client value before a reversible input preview. */
    public static int clientDataValue(AbstractContainerMenu menu, int index, DataSlot slot) {
        Access access = access(menu);
        return access == null ? slot.get() : access.slots.clientDataValue(menu, index, slot);
    }

    public static int size(AbstractContainerMenu menu) {
        Access access = access(menu);
        return access == null ? menu.slots.size() : access.slots.size(menu);
    }

    public static @Nullable Slot slot(AbstractContainerMenu menu, int slotId) {
        if (slotId < 0) {
            return null;
        }
        Access access = access(menu);
        if (access == null) {
            return slotId < menu.slots.size() ? menu.slots.get(slotId) : null;
        }
        return slotId < access.slots.size(menu) ? access.slots.slot(menu, slotId) : null;
    }

    public static int indexOf(AbstractContainerMenu menu, Slot slot) {
        if (slot == null) return -1;
        Access access = access(menu);
        if (access == null) {
            // A mod may have moved a slot or left its vanilla index stale.
            if (slot.index >= 0 && slot.index < menu.slots.size() && menu.slots.get(slot.index) == slot) return slot.index;
            for (int index = 0; index < menu.slots.size(); index++) {
                if (menu.slots.get(index) == slot) return index;
            }
            return -1;
        }
        int size = access.slots.size(menu);
        for (int index = 0; index < size; index++) {
            if (access.slots.slot(menu, index) == slot) return index;
        }
        return -1;
    }

    public static List<Slot> all(AbstractContainerMenu menu) {
        Access access = access(menu);
        if (access == null) return List.copyOf(menu.slots);
        int size = access.slots.size(menu);
        List<Slot> slots = new ArrayList<>(size);
        for (int index = 0; index < size; index++) {
            Slot slot = access.slots.slot(menu, index);
            if (slot != null) {
                slots.add(slot);
            }
        }
        return List.copyOf(slots);
    }

    /** Registered phantom entries remain interactive UI, without ingredient or item ownership. */
    public static boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
        Access access = access(menu);
        return access != null && access.slots.isVirtualSlot(menu, slot);
    }

    /** Whether a client's advertised native template can describe this particular menu instance. */
    public static boolean allowsNativeGeometry(AbstractContainerMenu menu) {
        Access access = access(menu);
        return access == null || access.slots.allowsNativeGeometry(menu);
    }

    /** Explicit inventory ownership for custom slot wrappers and nonstandard inventory layouts. */
    public static boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot,
                                               net.minecraft.world.entity.player.Inventory inventory) {
        Access access = access(menu);
        return access == null ? slot.container == inventory : access.slots.isPlayerInventorySlot(menu, slot, inventory);
    }

    public static boolean requiresOpeningData(AbstractContainerMenu menu) {
        Access access = access(menu);
        return access != null && access.requiresOpeningData;
    }

    public static @Nullable String sourceKey(ServerPlayer player, AbstractContainerMenu menu, byte[] openingData) {
        Access access = access(menu);
        return access == null || access.sourceKeyResolver == null
            ? null
            : access.sourceKeyResolver.resolve(player, menu, openingData.clone());
    }

    public static boolean canQuickCraft(AbstractContainerMenu menu, Slot slot, ItemStack carried) {
        Access access = access(menu);
        return access == null || access.gesturePolicy == null
            ? AbstractContainerMenu.canItemQuickReplace(slot, carried, true)
            : access.gesturePolicy.canQuickCraft(menu, slot, carried);
    }

    public static int quickCraftPlaceCount(
        AbstractContainerMenu menu,
        Slot slot,
        int targetCount,
        int quickCraftType,
        ItemStack carried
    ) {
        Access access = access(menu);
        return access == null || access.gesturePolicy == null
            ? vanillaQuickCraftPlaceCount(targetCount, quickCraftType, carried)
            : access.gesturePolicy.quickCraftPlaceCount(menu, slot, targetCount, quickCraftType, carried);
    }

    public static int quickCraftMaxStackSize(AbstractContainerMenu menu, Slot slot, ItemStack carried) {
        Access access = access(menu);
        return access == null || access.gesturePolicy == null
            ? Math.min(carried.getMaxStackSize(), slot.getMaxStackSize(carried))
            : access.gesturePolicy.quickCraftMaxStackSize(menu, slot, carried);
    }

    // Older games accept a Set of slots, while 26.x accepts a count. Use the
    // vanilla distribution rule directly so logical slots never need a fake Set.
    private static int vanillaQuickCraftPlaceCount(int targetCount, int quickCraftType, ItemStack carried) {
        if (targetCount <= 0) {
            return 0;
        }
        return switch (quickCraftType) {
            // Vanilla calls even (left-button) distribution charitable and one-per-slot greedy.
            case AbstractContainerMenu.QUICKCRAFT_TYPE_CHARITABLE -> Math.floorDiv(carried.getCount(), targetCount);
            case AbstractContainerMenu.QUICKCRAFT_TYPE_GREEDY -> 1;
            case AbstractContainerMenu.QUICKCRAFT_TYPE_CLONE -> carried.getMaxStackSize();
            default -> carried.getCount();
        };
    }

    public static boolean allowsPickupAll(AbstractContainerMenu menu, ItemStack carried, Slot slot) {
        Access access = access(menu);
        return menu.canTakeItemForPickAll(carried, slot)
            && (access == null || access.gesturePolicy == null
                || access.gesturePolicy.allowsPickupAll(menu, carried, slot));
    }

    /**
     * Whether a displayed slot may initiate a desktop-wide pickup-all gesture. This is separate
     * from source eligibility because vanilla permits an empty or non-pickup slot as the anchor.
     */
    public static boolean allowsPickupAllAnchor(AbstractContainerMenu menu, ItemStack carried, Slot slot) {
        Access access = access(menu);
        return access == null || access.gesturePolicy == null
            || access.gesturePolicy.allowsPickupAllAnchor(menu, carried, slot);
    }

    public static int repeatedQuickMoveLimit(AbstractContainerMenu menu, Slot slot, ItemStack stack) {
        Access access = access(menu);
        return access == null || access.gesturePolicy == null
            ? Integer.MAX_VALUE
            : Math.max(0, access.gesturePolicy.repeatedQuickMoveLimit(menu, slot, stack));
    }

    public static boolean useNativeQuickMove(AbstractContainerMenu menu) {
        Access access = access(menu);
        return access != null && access.gesturePolicy != null && access.gesturePolicy.useNativeQuickMove(menu);
    }

    /**
     * Whether Salt may bypass this source slot's menu-specific quick-move implementation when a
     * different desktop window is focused. Upgrade and result slots often have bookkeeping that a
     * generic cross-menu insertion cannot reproduce safely.
     */
    public static boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot) {
        Access access = access(menu);
        return access == null || access.gesturePolicy == null
            || access.gesturePolicy.allowsTargetedQuickMoveSource(menu, slot);
    }

    /**
     * Returns the identity-bearing owner of a slot's actual backing storage.  This must not be
     * inferred from {@link Slot#container}: transfer-backed slots commonly share a dummy vanilla
     * container even though every logical slot points at different storage.
     */
    public static Object physicalOwner(AbstractContainerMenu menu, Slot slot) {
        Access access = access(menu);
        Object owner = access == null || access.gesturePolicy == null
            ? slot.container
            : access.gesturePolicy.physicalOwner(menu, slot);
        return owner == null ? slot.container : owner;
    }

    /** Returns the index within {@link #physicalOwner(AbstractContainerMenu, Slot)}. */
    public static int physicalIndex(AbstractContainerMenu menu, Slot slot) {
        Access access = access(menu);
        return access == null || access.gesturePolicy == null
            ? slot.getContainerSlot()
            : access.gesturePolicy.physicalIndex(menu, slot);
    }

    /** Uses identity, rather than {@code equals}, because inventory handlers are mutable owners. */
    public static boolean isSamePhysicalInventory(
        AbstractContainerMenu firstMenu,
        Slot first,
        AbstractContainerMenu secondMenu,
        Slot second
    ) {
        return physicalOwner(firstMenu, first) == physicalOwner(secondMenu, second);
    }

    public static boolean isSamePhysicalSlot(
        AbstractContainerMenu firstMenu,
        Slot first,
        AbstractContainerMenu secondMenu,
        Slot second
    ) {
        return isSamePhysicalInventory(firstMenu, first, secondMenu, second)
            && physicalIndex(firstMenu, first) == physicalIndex(secondMenu, second);
    }

    private static @Nullable Access access(AbstractContainerMenu menu) {
        // The vanilla player menu has no MenuType. Custom subclasses may supply one.
        if (menu.getClass() == net.minecraft.world.inventory.InventoryMenu.class) return null;
        MenuType<?> menuType;
        try {
            menuType = menu.getType();
        } catch (UnsupportedOperationException exception) {
            return null;
        }
        return menuType == null ? null : ACCESS.get(menuType);
    }

    @FunctionalInterface
    public interface SlotAccess {
        /** The logical size and slot mapping must stay stable during one traversal. */
        int size(AbstractContainerMenu menu);

        /**
         * Return the value to restore through this slot's setter. Override for
         * menus whose getter requires a server block entity and whose setter
         * stores a separate synchronized field on the client.
         */
        default int clientDataValue(AbstractContainerMenu menu, int index, DataSlot slot) {
            return slot.get();
        }

        /**
         * Narrow the template capability of a shared menu type to specific providers.
         * Returning false keeps ordinary structural detection, including the requirement
         * for machine slots entirely above the player inventory. Called before capture.
         */
        default boolean allowsNativeGeometry(AbstractContainerMenu menu) { return true; }

        /** A configuration/filter entry may receive native clicks without supplying real items. */
        default boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) { return false; }

        default boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot,
                                              net.minecraft.world.entity.player.Inventory inventory) {
            return slot.container == inventory;
        }

        default Slot slot(AbstractContainerMenu menu, int slotId) {
            return menu.getSlot(slotId);
        }
    }

    @FunctionalInterface
    public interface SourceKeyResolver {
        @Nullable String resolve(ServerPlayer player, AbstractContainerMenu menu, byte[] openingData);
    }

    @FunctionalInterface
    public interface SnapshotPreparer {
        void prepare(AbstractContainerMenu menu, List<ItemStack> items);
    }

    /** Menu-specific rules needed when one mouse gesture spans several detached menus. */
    public interface GesturePolicy {
        default boolean canQuickCraft(AbstractContainerMenu menu, Slot slot, ItemStack carried) {
            return AbstractContainerMenu.canItemQuickReplace(slot, carried, true);
        }

        default int quickCraftPlaceCount(
            AbstractContainerMenu menu,
            Slot slot,
            int targetCount,
            int quickCraftType,
            ItemStack carried
        ) {
            return vanillaQuickCraftPlaceCount(targetCount, quickCraftType, carried);
        }

        default int quickCraftMaxStackSize(AbstractContainerMenu menu, Slot slot, ItemStack carried) {
            return Math.min(carried.getMaxStackSize(), slot.getMaxStackSize(carried));
        }

        default boolean allowsPickupAll(AbstractContainerMenu menu, ItemStack carried, Slot slot) {
            return true;
        }

        default boolean allowsPickupAllAnchor(AbstractContainerMenu menu, ItemStack carried, Slot slot) {
            return true;
        }

        default int repeatedQuickMoveLimit(AbstractContainerMenu menu, Slot slot, ItemStack stack) {
            return Integer.MAX_VALUE;
        }

        default boolean useNativeQuickMove(AbstractContainerMenu menu) {
            return false;
        }

        default boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot) {
            return true;
        }

        default Object physicalOwner(AbstractContainerMenu menu, Slot slot) {
            return slot.container;
        }

        default int physicalIndex(AbstractContainerMenu menu, Slot slot) {
            return slot.getContainerSlot();
        }
    }

    private record Access(
        SlotAccess slots,
        boolean requiresOpeningData,
        @Nullable SourceKeyResolver sourceKeyResolver,
        @Nullable SnapshotPreparer snapshotPreparer,
        @Nullable GesturePolicy gesturePolicy
    ) {
    }
}
