package org.siu.fixture;

import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Exercise the publisher's single-ingredient Arcane recipe on both aura sources. */
public final class AeArcaneRail {
    public static final int SLOT = 12;
    private static final String AURA = "com.leclowndu93150.thaumaturge.api.aura.AuraHelper";
    private Item output;
    private BlockPos anchor;
    private float before;
    private float removed;
    private int cost;
    private Ambient ambient;

    public static void prepare(ServerPlayer player) {
        player.getInventory().setItem(SLOT, new ItemStack(Items.ACTIVATOR_RAIL));
    }

    public void schedule(String id, String version, HostedSteps steps, Supplier<AbstractContainerMenu> menu, Supplier<ItemStack> cursor,
            Runnable inventory, Consumer<Slot> slot, Consumer<String> capture, Function<String, Item> lookup,
            Consumer<BiConsumer<ServerPlayer, AbstractContainerMenu>> submit, BooleanSupplier done) {
        String label = id.equals(AeArcaneFixture.TERMINAL) ? "ae2-arcane-vis" : "ae2-wireless-vis";
        steps.add(label + "-seed", () -> {
            // Keep the carried rail and hover highlight outside both versions of the crystal grid.
            HostedInput.moveWindow(Minecraft.getInstance(), version, 36, 48);
            output = lookup.apply("thaumaturge:activator_rail");
            if (output == Items.AIR) throw new IllegalStateException("Missing Arcane Rail");
            submit.accept(this::authorize);
        }, () -> done.getAsBoolean() && Minecraft.getInstance().player.getInventory()
                .getItem(SLOT).is(Items.ACTIVATOR_RAIL), () -> {}, 8);
        steps.add(label + "-pick", inventory, () -> cursor.get().is(Items.ACTIVATOR_RAIL), () -> {}, 6);
        steps.add(label, () -> slot.accept(AeArcaneFixture.grid(menu.get())),
                () -> cursor.get().isEmpty() && preview(menu.get(), true), () -> capture.accept(label), 9);
        steps.add(label + "-low", () -> submit.accept(this::deplete),
                () -> done.getAsBoolean() && preview(menu.get(), false), () -> capture.accept(label + "-low"), 4);
        steps.add(label + "-attempt", () -> slot.accept(AeArcaneFixture.result(menu.get())),
                () -> cursor.get().isEmpty() && preview(menu.get(), false), () -> {}, 8);
        steps.add(label + "-refused", () -> submit.accept(this::refused),
                () -> done.getAsBoolean() && preview(menu.get(), true) && cursor.get().isEmpty(), () -> {}, 4);
        steps.add(label + "-price", () -> submit.accept(this::price), done, () -> {}, 2);
        steps.add(label + "-craft", () -> slot.accept(AeArcaneFixture.result(menu.get())),
                () -> cursor.get().is(output) && cursor.get().getCount() == 1 && !AeArcaneFixture.grid(menu.get()).hasItem(),
                () -> capture.accept(label + "-craft"), 6);
        steps.add(label + "-debit", () -> submit.accept(this::debit), done, () -> {}, 4);
        steps.add(label + "-deposit", inventory, () -> cursor.get().isEmpty(), () -> {}, 6);
        steps.add(label + "-authority", () -> submit.accept(this::paid), done, () -> {}, 5);
    }

    private void authorize(ServerPlayer player, AbstractContainerMenu menu) {
        // Grant only this entry, after the independent catalog scan.
        var server = player.level().getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "thaumaturge research @p grant thaumaturge:first_steps");
        try {
            var host = menu.getClass().getMethod("getArcaneHost").invoke(menu);
            anchor = (BlockPos) Class.forName("com.traverse.appliedthaumaturge.arcane.ArcaneTerminalHost")
                    .getMethod("getAuraPosition").invoke(host);
            if (vis(player) < 32) Class.forName(AURA).getMethod("addVis", Level.class, BlockPos.class, float.class)
                    .invoke(null, player.level(), anchor, 64f);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("No Arcane anchor", e); }
    }

    private float vis(ServerPlayer player) {
        try {
            return (float) Class.forName(AURA).getMethod("getVis", Level.class, BlockPos.class)
                    .invoke(null, player.level(), anchor);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot read Vis", e); }
    }

    private boolean preview(AbstractContainerMenu menu, boolean funded) {
        try {
            var type = menu.getClass();
            return AeArcaneFixture.grid(menu).getItem().is(Items.ACTIVATOR_RAIL)
                    && AeArcaneFixture.result(menu).getItem().is(output)
                    && type.getField("baseVis").getInt(menu) == 10 && type.getField("visCost").getInt(menu) == 10
                    && type.getField("paymentAvailable").getBoolean(menu) == funded
                    && (type.getField("availableVis").getInt(menu) >= 10) == funded;
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing Vis quote", e); }
    }

    private void deplete(ServerPlayer player, AbstractContainerMenu menu) {
        if (!preview(menu, true)) throw new IllegalStateException("Missing funded quote");
        try {
            removed = (float) Class.forName(AURA).getMethod("drainVis", Level.class, BlockPos.class, float.class, boolean.class)
                    .invoke(null, player.level(), anchor, vis(player), false);
            if (removed < 10 || vis(player) != 0) throw new IllegalStateException("Could not drain aura");
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot drain Vis", e); }
    }

    private void refused(ServerPlayer player, AbstractContainerMenu menu) {
        if (!preview(menu, false) || AeArcaneFixture.grid(menu).getItem().getCount() != 1 || vis(player) >= 10
                || player.getInventory().countItem(output) != 0 || player.getInventory().countItem(Items.ACTIVATOR_RAIL) != 0
                || !menu.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty())
            throw new IllegalStateException("Unfunded craft changed the grid, cursor or resources");
        try {
            System.out.println("ARCANE_REFUSED cost=10 balance=" + vis(player) + " ingredient=1 crafted=0");
            Class.forName(AURA).getMethod("addVis", Level.class, BlockPos.class, float.class)
                    .invoke(null, player.level(), anchor, removed);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot restore Vis", e); }
    }

    private void price(ServerPlayer player, AbstractContainerMenu menu) {
        if (!preview(menu, true) || !menu.getCarried().isEmpty())
            throw new IllegalStateException("Missing Arcane preview on server");
        before = vis(player);
        try {
            cost = menu.getClass().getField("visCost").getInt(menu);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing Vis payment", e); }
        System.out.println("ARCANE_QUOTE anchor=" + anchor + " base=10 cost=" + cost + " balance=" + before);
        ambient = new Ambient(player);
    }

    private void debit(ServerPlayer player, AbstractContainerMenu menu) {
        float after = vis(player);
        boolean paid = ambient.finish(after);
        System.out.println("ARCANE_DEBIT cost=" + cost + " before=" + before + " ambient=" + ambient.change
                + " after=" + after + " withdrawals=" + ambient.withdrawals + " phases=" + ambient.phases);
        if (!paid || before + ambient.change - after != cost || AeArcaneFixture.grid(menu).hasItem()
                || AeArcaneFixture.result(menu).hasItem())
            throw new IllegalStateException("Arcane payment differs from the quoted cost " + cost);
    }

    /** Bracket the publisher's actual AuraTickHandler. Ambient changes belong only to that phase.
     * Between phases the result click must account for the sole withdrawal, in full. */
    private final class Ambient {
        private final ServerPlayer player;
        private final Object bus;
        private final java.lang.reflect.Method level, remove;
        private final Consumer<Object> enter = event -> sample(event, true);
        private final Consumer<Object> exit = event -> sample(event, false);
        private double change;
        private float previous = before;
        private int phases, withdrawals;
        private boolean inside, closed, invalid;

        Ambient(ServerPlayer player) {
            this.player = player;
            try {
                var handler = Class.forName("com.leclowndu93150.thaumaturge.content.aura.AuraTickHandler");
                var method = java.util.Arrays.stream(handler.getDeclaredMethods())
                        .filter(m -> m.getName().equals("onLevelTick") || m.getName().equals("onServerTick"))
                        .findFirst().orElseThrow();
                var event = method.getParameterTypes()[0];
                level = method.getName().equals("onLevelTick") ? event.getMethod("getLevel") : null;
                bus = Class.forName("net.neoforged.neoforge.common.NeoForge").getField("EVENT_BUS").get(null);
                var api = Class.forName("net.neoforged.bus.api.IEventBus");
                var priority = Class.forName("net.neoforged.bus.api.EventPriority");
                remove = api.getMethod("unregister", Object.class);
                var add = api.getMethod("addListener", priority, Class.class, Consumer.class);
                add.invoke(bus, priority.getField("HIGHEST").get(null), event, enter);
                try {
                    add.invoke(bus, priority.getField("LOWEST").get(null), event, exit);
                } catch (ReflectiveOperationException error) {
                    remove.invoke(bus, enter);
                    throw error;
                }
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot observe aura settlement", error);
            }
        }

        private void sample(Object event, boolean entering) {
            try {
                if (level != null && level.invoke(event) != player.level()) return;
            } catch (ReflectiveOperationException error) {
                close();
                throw new IllegalStateException("Cannot identify the aura level", error);
            }
            if (closed || player.isRemoved() || phases > 300 || entering == inside) {
                close();
                return;
            }
            float now = vis(player);
            if (entering) {
                observeWithdrawal(now);
            } else {
                ++phases;
                if (now != previous)
                    System.out.println("ARCANE_AMBIENT phase=" + phases + " before=" + previous + " after=" + now);
                change += (double) now - previous;
            }
            previous = now;
            inside = entering;
        }

        private void observeWithdrawal(float now) {
            if (now == previous) return;
            if ((double) previous - now != cost) invalid = true;
            ++withdrawals;
        }

        boolean finish(float after) {
            if (closed) return false;
            close();
            observeWithdrawal(after);
            return !inside && !invalid && phases > 0 && withdrawals == 1;
        }

        private void close() {
            if (closed) return;
            closed = true;
            try {
                remove.invoke(bus, enter);
                remove.invoke(bus, exit);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot remove aura observers", error);
            }
        }
    }

    private void paid(ServerPlayer player, AbstractContainerMenu menu) {
        var inventory = player.getInventory();
        if (!inventory.getItem(SLOT).is(output) || inventory.countItem(output) != 1
                || inventory.countItem(Items.ACTIVATOR_RAIL) != 0 || AeArcaneFixture.grid(menu).hasItem()
                || AeArcaneFixture.result(menu).hasItem() || !menu.getCarried().isEmpty()
                || !player.inventoryMenu.getCarried().isEmpty())
            throw new IllegalStateException("Unbalanced Arcane Rail craft");
    }
}
