package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.common.autocrafting.monitor.AbstractAutocraftingMonitorContainerMenu;
import com.refinedmods.refinedstorage.common.autocrafting.monitor.WirelessAutocraftingMonitorContainerMenu;
import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.compat.curios.CurioItemSources;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Keep detached grids and their upgrade pages on the exact publisher slot.
 * Ordinary grids supply this on both sides. RS sends only the task list to
 * the monitor client, so the server alone can authenticate its equipment. */
public final class RefinedSources {
    private RefinedSources() {}

    public interface Equipped {
        String identifier();
        int index();
        Host siu$host();
        void siu$track(Host host);
    }

    /** A lease keeps its host alive. Only the publisher's energy writer may
     * advance the exact stack identity associated with this slot reference. */
    public static final class Host {
        private ItemStack stack;

        private Host(ItemStack stack) { this.stack = stack; }

        public boolean owns(ItemStack candidate) { return candidate == stack; }

        public void confirmDebit(ItemStack previous, ItemStack next, DataComponentType<Long> energy, long remaining) {
            if (owns(previous) && matchesDebit(previous, next, energy, remaining)) stack = next;
        }
    }

    public static boolean matchesDebit(ItemStack previous, ItemStack next, DataComponentType<Long> energy, long remaining) {
        if (next.isEmpty() || remaining < 0 || remaining >= previous.getOrDefault(energy, 0L)) return false;
        var expected = previous.copy();
        expected.set(energy, remaining);
        return ItemStack.matches(expected, next);
    }

    public interface Owner {
        DesktopExternalItemSources.Lease siu$equipment(Player player);
    }

    public static DesktopExternalItemSources.Lease acquire(Player player, Equipped location, Supplier<ItemStack> source) {
        var original = source.get();
        if (original.isEmpty()) throw new IllegalStateException("Missing Refined Storage Curio");
        if (!(player instanceof ServerPlayer)) {
            var item = original.getItem();
            return CurioItemSources.acquire(player, location.identifier(), location.index(), () -> source.get().is(item));
        }
        var existing = location.siu$host();
        var host = existing != null && existing.owns(original) ? existing : new Host(original);
        location.siu$track(host);
        return CurioItemSources.acquire(player, location.identifier(), location.index(),
                () -> !host.stack.isEmpty() && host.owns(source.get()));
    }

    /** These three upstream fields have package-private owner types and no
     * public accessor. Resolve them only for the server's wireless monitor
     * at acquisition. Subsequent validity checks use the slot API directly. */
    public static Object monitorSlot(Object menu, Player player, String field) {
        if (!(menu instanceof WirelessAutocraftingMonitorContainerMenu) || !(player instanceof ServerPlayer)) return null;
        return monitorSlot(menu, AbstractAutocraftingMonitorContainerMenu.class, field);
    }

    /** The server provider holds the same monitor before it creates a menu or charges energy. */
    public static Object monitorSlot(Object owner, Class<?> declaringType, String field) {
        try {
            var monitorField = declaringType.getDeclaredField("autocraftingMonitor");
            monitorField.setAccessible(true);
            var monitor = monitorField.get(owner);
            var contextField = monitor.getClass().getDeclaredField("context");
            contextField.setAccessible(true);
            var context = contextField.get(monitor);
            var reference = context.getClass().getDeclaredField(field);
            reference.setAccessible(true);
            return reference.get(context);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to resolve Refined Storage monitor item", e);
        }
    }
}
