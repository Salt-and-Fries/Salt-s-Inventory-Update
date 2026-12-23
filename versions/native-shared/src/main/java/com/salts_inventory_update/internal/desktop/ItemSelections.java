package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.desktop.DesktopItemSelection;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.integration.DesktopRegistrationScope;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Publish an immutable snapshot on rare registrations. Reads run during pointer movement. */
public final class ItemSelections {
    private static volatile Map<Item, DesktopItemSelection> adapters = Map.of();

    private ItemSelections() {}

    public static boolean active() {
        return !adapters.isEmpty();
    }

    /** Vanilla wheel behavior for releases that do not yet provide ScrollWheelHandler. */
    public static final class Wheel {
        private double x;
        private double y;

        public int next(double dx, double dy, int previous, int count) {
            x = dx + (Math.signum(dx) == Math.signum(x) ? x : 0.0);
            y = dy + (Math.signum(dy) == Math.signum(y) ? y : 0.0);
            int horizontal = (int) x;
            int vertical = (int) y;
            x -= horizontal;
            y -= vertical;
            int direction = vertical != 0 ? vertical : -horizontal;
            if (direction == 0 || count <= 0) return previous;
            return Math.floorMod(Math.max(-1, previous - Integer.signum(direction)), count);
        }
    }

    public static synchronized void register(Item item, DesktopItemSelection selection) {
        Objects.requireNonNull(item);
        Objects.requireNonNull(selection);
        var next = new IdentityHashMap<>(adapters);
        if (next.put(item, selection) != null)
            throw DesktopRegistrationScope.conflict("Item selection already registered for " + item);
        adapters = next;
        DesktopRegistrationScope.onRollback(() -> unregister(item, selection));
    }

    private static synchronized void unregister(Item item, DesktopItemSelection selection) {
        var next = new IdentityHashMap<>(adapters);
        if (next.remove(item, selection)) adapters = next;
    }

    public static @Nullable DesktopItemSelection find(ItemStack stack) {
        return stack.isEmpty() ? null : adapters.get(stack.getItem());
    }

    public static boolean realSlot(Player player, AbstractContainerMenu menu, int id, Slot slot) {
        return id >= 0 && id < menu.slots.size() && id < DesktopMenuBindings.size(menu)
            && slot.index == id && menu.getSlot(id) == slot && DesktopMenuBindings.slot(menu, id) == slot
            && !(slot instanceof ResultSlot) && !DesktopMenuBindings.isVirtualSlot(menu, slot)
            && slot.isActive() && slot.mayPickup(player);
    }

    /** Call only after the normal session, state, actor and protocol-specific slot checks. */
    public static @Nullable DesktopItemSelection authorize(Player player, AbstractContainerMenu menu,
            int id, Slot slot, int index) {
        if (!realSlot(player, menu, id, slot) || DesktopItemSourceLocks.isSlotLocked(player, slot)) return null;
        var stack = slot.getItem();
        var adapter = find(stack);
        if (adapter == null || index < -1 || index >= adapter.visibleCount(stack)
                || index == adapter.selectedIndex(player, stack)) return null;
        return adapter;
    }
}
