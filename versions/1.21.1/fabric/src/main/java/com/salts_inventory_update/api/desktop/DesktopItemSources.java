package com.salts_inventory_update.api.desktop;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import com.salts_inventory_update.internal.desktop.DesktopFavorites;
import com.salts_inventory_update.internal.desktop.DesktopItemSourceLocks;

/** Protection for items backing detached inventory sessions, including inferred native hosts.
 * Core acquires and releases reference-counted locks with each session.
 * Resolvers and identity matchers must be pure. Return null from a single resolver
 * or an empty list from a multi-source resolver for menus without an item backing.
 * A resolver failure aborts opening. A failing identity matcher keeps the slot protected.
 */
public final class DesktopItemSources {
    private DesktopItemSources() { }
    @FunctionalInterface public interface Resolver {
        @Nullable Source resolve(Player player, AbstractContainerMenu menu);
    }
    @FunctionalInterface public interface MultiResolver {
        List<Source> resolve(Player player, AbstractContainerMenu menu);
    }
    public record Source(int inventorySlot, String identity, ItemStack fingerprint, Predicate<ItemStack> identityMatcher) {
        public Source(int inventorySlot, String identity, ItemStack fingerprint) {
            this(inventorySlot, identity, fingerprint, matcher(fingerprint));
        }
        public Source {
            if (inventorySlot < 0 || identity == null || identity.isEmpty() || fingerprint.isEmpty() || identityMatcher == null) {
                throw new IllegalArgumentException("Invalid desktop item source");
            }
            fingerprint = fingerprint.copy();
        }
        @Override public ItemStack fingerprint() { return fingerprint.copy(); }
        private static Predicate<ItemStack> matcher(ItemStack fingerprint) {
            ItemStack expected = fingerprint.copy();
            return stack -> ItemStack.isSameItemSameComponents(expected, stack);
        }
    }
    public static void register(MenuType<?> type, Resolver resolver) {
        DesktopItemSourceLocks.register(type, resolver);
    }
    /** Protect all items edited by one menu, such as a pair of held containers.
     * Resolves on both sides. Use distinct physical slots and a stable identity
     * per source. Acquisition and release cover the complete group. Replaces
     * any previously registered single or multiple resolver for this type. */
    public static void registerMultiple(MenuType<?> type, MultiResolver resolver) {
        DesktopItemSourceLocks.registerMultiple(type, resolver);
    }
    public static boolean isInventorySlotLocked(Player player, int slot) { return DesktopItemSourceLocks.isInventorySlotLocked(player, slot); }
    public static boolean isSelectedSlotLocked(Player player) { return isInventorySlotLocked(player, player.getInventory().selected); }
    public static boolean isOffhandSlotLocked(Player player) { return isInventorySlotLocked(player, Inventory.SLOT_OFFHAND); }
    public static boolean isHandLocked(Player player, InteractionHand hand) { return hand == InteractionHand.MAIN_HAND ? isSelectedSlotLocked(player) : isOffhandSlotLocked(player); }
    public static boolean isSlotLocked(Player player, @Nullable Slot slot) { return DesktopItemSourceLocks.isSlotLocked(player, slot); }
    /** Exclude marked stacks from automated transfers and sorting. They can still be picked up by hand. */
    public static boolean isFavorite(ItemStack stack) { return DesktopFavorites.isFavorite(stack); }
    public static boolean hasLockedSourceInRange(Player player, int from, int to) { return DesktopItemSourceLocks.hasLockedSourceInRange(player, from, to); }
    public static boolean matchesLockedSource(Player player, ItemStack stack) { return DesktopItemSourceLocks.matchesLockedSource(player, stack); }
    public static boolean anyLockedSourceMatches(Player player, Predicate<ItemStack> predicate) { return DesktopItemSourceLocks.anyLockedSourceMatches(player, predicate); }
    public static boolean shouldRejectClick(Player player, AbstractContainerMenu menu, int slot, int button, ClickType type, ItemStack carried) {
        Slot clicked = slot == AbstractContainerMenu.SLOT_CLICKED_OUTSIDE ? null : DesktopMenuBindings.slot(menu, slot);
        return isSlotLocked(player, clicked)
            || type == ClickType.SWAP && isInventorySlotLocked(player, button)
            || type == ClickType.PICKUP_ALL && matchesLockedSource(player, carried);
    }
}
