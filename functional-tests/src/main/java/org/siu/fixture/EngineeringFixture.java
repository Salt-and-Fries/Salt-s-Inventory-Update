package org.siu.fixture;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Observe both publishers' live getters. Neither button writes the client field directly. */
public final class EngineeringFixture {
    public static final String BATCHER = "ie-item_batcher";
    public static final String CIRCUIT = "ie-circuit_table";
    public static final int MODE = 101, COLOR = 81, X = 16, COUNT = 11;
    private int mode, color;

    public static void rename(Screen input) {
        try {
            CreativeInput.key(input, 269, true); // End
            CreativeInput.type(input, " 42", true);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot use the crate editor", failure);
        }
    }

    public static boolean renamed(AbstractContainerMenu menu) {
        try {
            var crate = menu.getSlot(0).container;
            var name = (Component) crate.getClass().getMethod("getDisplayName").invoke(crate);
            return name.getString().endsWith(" 42");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the crate name", failure);
        }
    }

    /** Set half a tank on the server only. An ordinary listener cannot address a detached menu. */
    public static boolean charge(ServerPlayer player, AbstractContainerMenu menu, boolean hosted) {
        try {
            var field = menu.getClass().getSuperclass().getDeclaredField("usingPlayers");
            field.setAccessible(true);
            var players = (List<?>) field.get(menu);
            var storage = menu.getClass().getField("energyStorage").get(menu);
            storage.getClass().getMethod("setStoredEnergy", int.class).invoke(storage, 16000);
            return hosted ? players.isEmpty() : players.equals(List.of(player));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect circuit table synchronization", failure);
        }
    }

    public static boolean charged(AbstractContainerMenu menu) {
        try {
            var storage = menu.getClass().getField("energyStorage").get(menu);
            return Integer.valueOf(16000).equals(storage.getClass().getMethod("getEnergyStored").invoke(storage));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect circuit table energy", failure);
        }
    }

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
