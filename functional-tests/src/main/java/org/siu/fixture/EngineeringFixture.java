package org.siu.fixture;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Observe both publishers' live getters. Neither button writes the client field directly. */
public final class EngineeringFixture {
    public static final String BATCHER = "ie-item_batcher";
    public static final int MODE = 101, COLOR = 81, X = 16, COUNT = 11;
    private int mode, color;

    public static void supply(ServerPlayer player) {
        player.getInventory().setItem(9, new ItemStack(Items.COPPER_INGOT, COUNT));
        player.inventoryMenu.broadcastFullState();
    }

    private static int read(AbstractContainerMenu menu, boolean dye) {
        try {
            Object field = menu.getClass().getField(dye ? "colors" : "batchMode").get(menu);
            var getter = (Supplier<?>) (dye ? ((List<?>) field).get(0) : field);
            return (Integer) getter.get();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the Item Batcher settings", failure);
        }
    }

    public void remember(AbstractContainerMenu menu) {
        mode = read(menu, false);
        color = read(menu, true);
    }

    public boolean changed(AbstractContainerMenu menu, boolean dye) {
        return read(menu, false) == 1 - mode && (!dye || read(menu, true) != color);
    }

    public static boolean sample(AbstractContainerMenu menu) {
        return menu.getSlot(0).getItem().is(Items.COPPER_INGOT) && menu.getSlot(9).getItem().isEmpty();
    }

    public boolean saved(ServerPlayer player, AbstractContainerMenu menu) {
        var source = player.getInventory().getItem(9);
        return changed(menu, true) && sample(menu) && source.is(Items.COPPER_INGOT)
                && source.getCount() == COUNT && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }
}
