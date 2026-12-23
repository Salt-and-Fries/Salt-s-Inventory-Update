package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.common.autocrafting.monitor.AbstractAutocraftingMonitorContainerMenu;
import com.refinedmods.refinedstorage.common.autocrafting.monitor.WirelessAutocraftingMonitorContainerMenu;
import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.compat.curios.CurioItemSources;
import java.util.function.Supplier;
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
    }

    public interface Owner {
        DesktopExternalItemSources.Lease siu$equipment(Player player);
    }

    public static DesktopExternalItemSources.Lease acquire(Player player, Equipped location, Supplier<ItemStack> source) {
        var original = source.get();
        if (original.isEmpty()) throw new IllegalStateException("Missing Refined Storage Curio");
        return CurioItemSources.acquire(player, location.identifier(), location.index(), () -> {
            var current = source.get();
            return !current.isEmpty() && (player instanceof ServerPlayer ? current == original : current.is(original.getItem()));
        });
    }

    /** These three upstream fields have package-private owner types and no
     * public accessor. Resolve them only for the server's wireless monitor
     * at acquisition. Subsequent validity checks use the slot API directly. */
    public static Object monitorSlot(Object menu, Player player, String field) {
        if (!(menu instanceof WirelessAutocraftingMonitorContainerMenu) || !(player instanceof ServerPlayer)) return null;
        try {
            var monitorField = AbstractAutocraftingMonitorContainerMenu.class.getDeclaredField("autocraftingMonitor");
            monitorField.setAccessible(true);
            var monitor = monitorField.get(menu);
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
