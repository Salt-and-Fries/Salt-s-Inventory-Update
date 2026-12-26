package org.siu.fixture;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Exercise the installed heating unit through Balm's storage provider, without a burn-time override. */
public final class ElectricOven {
    private static final int CHARGE = 5000;

    private ElectricOven() {}

    public static boolean supported(String version) {
        return version.equals("1.21.1") || version.equals("26.1.2");
    }

    public static void load(AbstractContainerMenu menu, ServerPlayer player) {
        if (!KitchenFixture.ELECTRIC_OVEN.transferred(menu, player) || energy(menu, false) != 0
                || menu.getSlot(0).hasItem()) throw new IllegalStateException("Electric oven needs an empty fuel well");
        menu.getSlot(0).set(new ItemStack(Items.POTATO));
    }

    private static int energy(AbstractContainerMenu menu, boolean fill) {
        try {
            var oven = menu.getClass().getMethod("getOven").invoke(menu);
            var getter = oven.getClass().getMethod("getEnergyStorage");
            var storage = getter.invoke(oven);
            var type = getter.getReturnType();
            if (fill && (int) type.getMethod("fill", int.class, boolean.class).invoke(storage, CHARGE, false) != CHARGE)
                throw new IllegalStateException("The oven did not accept half a charge");
            return (int) type.getMethod("getEnergy").invoke(storage);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the Balm energy provider", failure);
        }
    }

    public static boolean idle(AbstractContainerMenu menu) {
        if (!menu.getSlot(7).getItem().is(Items.POTATO) || menu.getSlot(3).hasItem()
                || menu.getSlot(4).hasItem() || energy(menu, false) != 0) return false;
        try {
            var oven = menu.getClass().getMethod("getOven").invoke(menu);
            return ((Number) oven.getClass().getMethod("getCookProgress", int.class).invoke(oven, 0)).floatValue() == 0;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the idle electric oven", failure);
        }
    }

    public static void charge(AbstractContainerMenu menu) {
        if (!idle(menu) || energy(menu, true) != CHARGE)
            throw new IllegalStateException("Electric oven progressed without power or lost its input");
    }

    public static boolean active(AbstractContainerMenu menu, String version) {
        int stored = energy(menu, false);
        return stored > 0 && stored < CHARGE && !menu.getSlot(3).hasItem() && KitchenFixture.preview(menu, version);
    }

    // The publisher synchronizes progress via the menu but the gauge via a block update.
    // Capture the actual native gauge, including a delayed update, and check live power on the server.
    public static boolean nativePreview(AbstractContainerMenu menu, String version) {
        int stored = energy(menu, false);
        return stored >= 0 && stored <= CHARGE && !menu.getSlot(3).hasItem() && KitchenFixture.preview(menu, version);
    }

    public static int remaining(AbstractContainerMenu menu) {
        return energy(menu, false);
    }

    public static boolean done(AbstractContainerMenu menu) {
        var output = menu.getSlot(4).getItem();
        int stored = remaining(menu);
        return stored > 0 && stored < CHARGE && output.is(Items.BAKED_POTATO) && output.getCount() == 1 && !menu.getSlot(0).hasItem()
                && !menu.getSlot(3).hasItem() && !menu.getSlot(7).hasItem();
    }

    public static boolean delivered(AbstractContainerMenu menu, ServerPlayer player, int displayed) {
        int stored = energy(menu, false);
        return stored == displayed && stored > 0 && stored < CHARGE && KitchenFixture.ELECTRIC_OVEN.transferred(menu, player)
                && !menu.getSlot(4).hasItem() && player.getInventory().countItem(Items.BAKED_POTATO) == 1
                && player.getInventory().countItem(Items.POTATO) == 0 && player.inventoryMenu.getCarried().isEmpty();
    }
}
