package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.desktop.DesktopItemVariants;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import java.nio.ByteBuffer;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/** One identity lookup per wheel gesture. A packet never specifies an item or a quantity. */
public final class ItemVariants {
    public static final String CHANNEL = "item_variant";
    private record Neighbors(Item previous, Item next, DesktopItemVariants policy) {}
    private static volatile Map<Item, Neighbors> items = Map.of();

    private ItemVariants() {}

    public static synchronized Set<Item> register(Collection<? extends List<Item>> families,
                                                   DesktopItemVariants policy) {
        Objects.requireNonNull(policy);
        var added = new IdentityHashMap<Item, Neighbors>();
        for (var group : families) {
            var ordered = List.copyOf(group);
            int n = ordered.size();
            if (n < 2) throw new IllegalArgumentException("Expected at least two item variants");
            for (int i = 0; i < n; i++) {
                Item item = ordered.get(i);
                if (item == Items.AIR || items.containsKey(item) || added.containsKey(item))
                    throw DesktopRegistrationScope.conflict("Invalid or duplicate item variant " + item);
                added.put(item, new Neighbors(ordered.get((i + n - 1) % n), ordered.get((i + 1) % n), policy));
            }
        }
        var next = new IdentityHashMap<>(items);
        next.putAll(added);
        items = next;
        DesktopRegistrationScope.onRollback(() -> remove(added));
        return Set.copyOf(added.keySet());
    }

    private static synchronized void remove(Map<Item, Neighbors> added) {
        var next = new IdentityHashMap<>(items);
        added.forEach(next::remove);
        items = next;
    }

    public static boolean active() { return !items.isEmpty(); }

    public static boolean scrolling(ItemStack stack, double delta) {
        if (stack.isEmpty() || !Double.isFinite(delta) || Math.abs(delta) < 0.01) return false;
        var family = items.get(stack.getItem());
        return family != null && family.policy.modifierHeld();
    }

    public static byte[] request(int id, boolean forward) {
        return ByteBuffer.allocate(5).putInt(id).put((byte) (forward ? 1 : -1)).array();
    }

    private static @Nullable Neighbors eligible(Player player, AbstractContainerMenu menu, Slot slot, int id) {
        if (!player.inventoryMenu.getCarried().isEmpty() || !menu.getCarried().isEmpty()
                || !ItemSelections.realSlot(player, menu, id, slot) || !slot.hasItem()
                || DesktopItemSourceLocks.isSlotLocked(player, slot) || DesktopSortSlots.manualOnly(menu)) return null;
        var inventory = PhysicalPlayerInventory.get(player);
        if (DesktopMenuBindings.isPlayerInventorySlot(menu, slot, inventory)
                && DesktopItemSourceLocks.isInventorySlotLocked(player, DesktopMenuBindings.physicalIndex(menu, slot)))
            return null;
        var family = items.get(slot.getItem().getItem());
        return family != null && slot.mayPlace(slot.getItem()) && family.policy.allows(slot) ? family : null;
    }

    public static boolean canRequest(Player player, AbstractContainerMenu menu, Slot slot, int id) {
        return eligible(player, menu, slot, id) != null;
    }

    /** Invoked inside an already authorized and rate-limited menu context. */
    public static boolean apply(Player player, AbstractContainerMenu menu, byte[] data, Predicate<Slot> physical,
                                BiFunction<ItemStack, Item, ItemStack> replace) {
        if (data.length != 5) return false;
        int id = ByteBuffer.wrap(data).getInt();
        if (id < 0 || id >= menu.slots.size() || (data[4] != 1 && data[4] != -1)) return false;
        var slot = menu.getSlot(id);
        if (!physical.test(slot)) return false;
        var family = eligible(player, menu, slot, id);
        if (family == null) return false;
        var current = slot.getItem();
        var next = replace.apply(current, data[4] == 1 ? family.next : family.previous);
        if (next.isEmpty() || next.getCount() != current.getCount() || !slot.mayPlace(next)
                || next.getCount() > Math.min(next.getMaxStackSize(), slot.getMaxStackSize(next))) return false;
        slot.setByPlayer(next);
        return true;
    }
}
