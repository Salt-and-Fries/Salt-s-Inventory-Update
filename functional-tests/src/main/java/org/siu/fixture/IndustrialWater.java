package org.siu.fixture;

import static org.siu.fixture.IndustrialRoute.field;
import static org.siu.fixture.IndustrialStructure.read;

import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Exercise all three MI machine fluid renderers with real storage changes. */
final class IndustrialWater {
    private IndustrialWater() {}

    static void hatch(IndustrialRoute route, boolean legacy) {
        var game = Minecraft.getInstance();
        route.playerInventory("mi-bronze");
        route.step("mi-bronze-seed", () -> route.server(player -> {
            player.getInventory().setItem(9, new ItemStack(Items.WATER_BUCKET));
            route.authoritative(player).broadcastFullState();
            player.inventoryMenu.broadcastFullState();
        }), () -> route.done() && game.player.getInventory().getItem(9).is(Items.WATER_BUCKET), () -> {});
        bucket(route, "mi-bronze-fill", Items.WATER_BUCKET, Items.BUCKET, legacy ? 81_000 : 1000);
        bucket(route, "mi-bronze-drain", Items.BUCKET, Items.WATER_BUCKET, 0);
    }

    private static void bucket(IndustrialRoute route, String key, Item before, Item after, long expected) {
        route.step(key + "-take", route::sample, () -> route.active().getCarried().is(before), () -> {});
        route.step(key + "-use", () -> route.press(well(route.active()), false),
                () -> route.active().getCarried().is(after) && amount(route.active()) == expected, () -> {});
        route.step(key + "-return", route::sample, () -> route.active().getCarried().isEmpty()
                && Minecraft.getInstance().player.getInventory().getItem(9).is(after), () -> route.capture(key));
        route.step(key + "-server", () -> route.server(player -> {
            var menu = route.authoritative(player);
            var stack = player.getInventory().getItem(9);
            if (!stack.is(after) || stack.getCount() != 1 || !menu.getCarried().isEmpty() || amount(menu) != expected)
                throw new IllegalStateException("Incorrect hatch contents after " + key);
        }), route::done, () -> {});
    }

    private static Slot well(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(slot -> slot.getClass().getSimpleName().equals("ConfigurableFluidSlot"))
                .findFirst().orElseThrow();
    }

    private static long amount(AbstractContainerMenu menu) {
        return (long) read(read(well(menu), "getConfStack"), "getAmount");
    }

    static long tank(AbstractContainerMenu menu, boolean legacy, String property) {
        var client = IndustrialRoute.component(menu, "LargeTankFluidDisplayClient");
        return (long) field(field(client, legacy ? "fluidData" : "data"), property);
    }

    // MI 2.5 bundles a relocated transfer API. Each call is an actual committed transaction.
    static void insert(Object storage, long volume, boolean legacy) {
        String root = legacy ? "net.fabricmc.fabric.api.transfer.v1."
                : "aztech.modern_industrialization.thirdparty.fabrictransfer.api.";
        try {
            var transaction = Class.forName(root + "transaction.Transaction");
            var insert = Class.forName(root + "storage.Storage").getMethod("insert", Object.class, long.class,
                    Class.forName(root + "transaction.TransactionContext"));
            var water = Class.forName(root + "fluid.FluidVariant").getMethod("of", Fluid.class).invoke(null, Fluids.WATER);
            try (var tx = (AutoCloseable) transaction.getMethod(legacy ? "openOuter" : "openRoot").invoke(null)) {
                long accepted = (long) insert.invoke(storage, water, volume, tx);
                if (accepted != volume || accepted <= 0) throw new IllegalStateException("Accepted " + accepted + " of " + volume);
                transaction.getMethod("commit").invoke(tx);
            }
        } catch (Exception e) {
            throw new IllegalStateException("MI fluid transfer failed", e);
        }
    }
}
