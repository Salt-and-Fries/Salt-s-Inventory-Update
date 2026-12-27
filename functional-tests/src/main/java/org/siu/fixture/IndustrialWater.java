package org.siu.fixture;

import static org.siu.fixture.IndustrialRoute.field;
import static org.siu.fixture.IndustrialStructure.read;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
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

    static void dimensions(IndustrialRoute route, Supplier<BlockPos> origin, boolean legacy) {
        route.step("mi-tank-expanded", () -> route.click(-14, 27, false),
                () -> expanded(route) && shape(route, legacy) == 0, () -> route.capture("mi-tank-expanded"));
        int current = 0;
        for (boolean up : new boolean[]{true, false}) {
            int weight = 25;
            String action = up ? "larger" : "smaller";
            for (int row = 0; row < 3; row++) {
                int y = 52 + row * 16;
                current += up ? weight : -weight;
                int expected = current;
                weight /= 5;
                route.step("mi-tank-" + action + "-" + row, () -> {
                    int x = up ? -11 : 14 - (int) field(renderer(route), "panelWidth");
                    route.click(x, y, false);
                }, () -> expanded(route) && shape(route, legacy) == expected, () -> {});
            }
            int target = current;
            String label = "mi-tank-" + action;
            route.step(label, () -> route.server(player -> {
                var tank = player.level().getBlockEntity(origin.get());
                if ((int) read(field(tank, "activeShape"), "getActiveShapeIndex") != target)
                    throw new IllegalStateException("Server rejected the MI tank dimensions");
            }), route::done, () -> route.capture(label));
        }
        route.step("mi-tank-folded", () -> route.click(-14, 27, false),
                () -> !expanded(route) && shape(route, legacy) == 0, () -> route.capture("mi-tank-folded"));
    }

    private static Object renderer(IndustrialRoute route) {
        return field(IndustrialRoute.component(route.active(), "ShapeSelectionClient"), "renderer");
    }

    private static boolean expanded(IndustrialRoute route) {
        return (boolean) field(renderer(route), "isPanelOpen");
    }

    // Both releases index the 3 × 5 × 5 templates in width, height, depth order.
    private static int shape(IndustrialRoute route, boolean legacy) {
        var component = IndustrialRoute.component(route.active(), "ShapeSelectionClient");
        var dimensions = field(component, legacy ? "currentData" : "data");
        int shape = 0;
        for (int i = 0; i < 3; i++) {
            int index = legacy ? ((int[]) dimensions)[i] : (int) ((List<?>) dimensions).get(i);
            shape = shape * 5 + index;
        }
        return shape;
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
