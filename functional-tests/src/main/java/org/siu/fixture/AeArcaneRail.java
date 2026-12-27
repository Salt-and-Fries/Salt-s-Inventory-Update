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
    private int cost;

    public static void prepare(ServerPlayer player) {
        player.getInventory().setItem(SLOT, new ItemStack(Items.ACTIVATOR_RAIL));
    }

    public void schedule(String id, HostedSteps steps, Supplier<AbstractContainerMenu> menu, Supplier<ItemStack> cursor,
            Runnable inventory, Consumer<Slot> slot, Consumer<String> capture, Function<String, Item> lookup,
            Consumer<BiConsumer<ServerPlayer, AbstractContainerMenu>> submit, BooleanSupplier done) {
        String label = id.equals(AeArcaneFixture.TERMINAL) ? "ae2-arcane-vis" : "ae2-wireless-vis";
        steps.add(label + "-seed", () -> {
            output = lookup.apply("thaumaturge:activator_rail");
            if (output == Items.AIR) throw new IllegalStateException("Missing Arcane Rail");
            submit.accept(this::authorize);
        }, () -> done.getAsBoolean() && Minecraft.getInstance().player.getInventory()
                .getItem(SLOT).is(Items.ACTIVATOR_RAIL), () -> {}, 8);
        steps.add(label + "-pick", inventory, () -> cursor.get().is(Items.ACTIVATOR_RAIL), () -> {}, 6);
        steps.add(label, () -> slot.accept(AeArcaneFixture.grid(menu.get())),
                () -> cursor.get().isEmpty() && preview(menu.get()), () -> capture.accept(label), 9);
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

    private boolean preview(AbstractContainerMenu menu) {
        try {
            var type = menu.getClass();
            return AeArcaneFixture.grid(menu).getItem().is(Items.ACTIVATOR_RAIL)
                    && AeArcaneFixture.result(menu).getItem().is(output)
                    && type.getField("baseVis").getInt(menu) == 10 && type.getField("visCost").getInt(menu) > 0
                    && type.getField("paymentAvailable").getBoolean(menu);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing Vis quote", e); }
    }

    private void price(ServerPlayer player, AbstractContainerMenu menu) {
        if (!preview(menu) || !menu.getCarried().isEmpty())
            throw new IllegalStateException("Missing Arcane preview on server");
        before = vis(player);
        try {
            cost = menu.getClass().getField("visCost").getInt(menu);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing Vis payment", e); }
        System.out.println("ARCANE_QUOTE anchor=" + anchor + " base=10 cost=" + cost + " balance=" + before);
    }

    private void debit(ServerPlayer player, AbstractContainerMenu menu) {
        float after = vis(player);
        System.out.println("ARCANE_DEBIT cost=" + cost + " before=" + before + " after=" + after);
        if (Math.abs(before - after - cost) > .001f || AeArcaneFixture.grid(menu).hasItem()
                || AeArcaneFixture.result(menu).hasItem())
            throw new IllegalStateException("Arcane payment differs from the quoted cost " + cost);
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
