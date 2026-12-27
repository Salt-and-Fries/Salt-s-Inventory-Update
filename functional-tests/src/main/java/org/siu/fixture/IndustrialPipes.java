package org.siu.fixture;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Open the connector at the tank or chest, never the pipe's central body.
 * Preserve the carried sample through the editor's copy and clear actions. */
public abstract class IndustrialPipes {
    private static final String MI = "modern_industrialization:";
    private static final String PIPE = "aztech.modern_industrialization.pipes.impl.PipeBlock";
    private final Minecraft game = Minecraft.getInstance();

    protected abstract void step(String key, Runnable start, BooleanSupplier ready, Runnable finish);
    protected abstract void server(Consumer<ServerPlayer> action);
    protected abstract boolean done();
    protected abstract AbstractContainerMenu active();
    protected abstract AbstractContainerMenu authoritative(ServerPlayer user);
    protected abstract void sample();
    protected abstract void click(int x, int y, boolean shift);
    protected abstract void close();
    protected abstract void capture(String key);

    public void schedule(Supplier<BlockPos> position, Function<String, Item> items, Function<String, Block> blocks) {
        for (boolean fluid : new boolean[]{false, true}) {
            var name = fluid ? "mi-pipe-fluid" : "mi-pipe-item";
            var type = fluid ? "fluid_pipe" : "item_pipe";
            var token = fluid ? Items.WATER_BUCKET : Items.DIAMOND;
            int count = fluid ? 1 : 5;
            step(name + "-place", () -> server(player -> {
                var pos = position.get();
                var level = player.level();
                player.getInventory().clearContent();
                player.getInventory().setItem(9, new ItemStack(token, count));
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(pos.west(), (fluid ? blocks.apply(MI + "bronze_tank") : Blocks.CHEST)
                        .defaultBlockState());
                var pipe = new ItemStack(items.apply(MI + "blue_" + type));
                player.setItemInHand(InteractionHand.MAIN_HAND, pipe);
                var hit = new BlockHitResult(Vec3.atCenterOf(pos.west()).add(0.5, 0, 0), Direction.EAST, pos.west(), false);
                if (!pipe.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit)).consumesAction()
                        || !level.getBlockState(pos).getBlock().getClass().getName().equals(PIPE))
                    throw new IllegalStateException("Failed to attach " + type + " to " + level.getBlockState(pos.west()));
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                player.inventoryMenu.broadcastFullState();
            }), () -> done() && game.player.getMainHandItem().isEmpty()
                    && game.player.getInventory().getItem(9).is(token)
                    && game.level.getBlockState(position.get()).getBlock().getClass().getName().equals(PIPE)
                    && connector(position.get()) != null, () -> {});
            for (boolean reopen : new boolean[]{false, true}) {
                String label = reopen ? name + "-reopen" : name;
                step(label, () -> game.gameMode.useItemOn(game.player, InteractionHand.MAIN_HAND, connector(position.get())),
                        () -> active() != null && (MI + type).equals(BuiltInRegistries.MENU.getKey(active().getType()).toString()),
                        () -> {
                            verify(active(), fluid, reopen, reopen);
                            capture(label);
                        });
                if (!reopen) {
                    step(name + "-bidirectional", () -> click(158, 32, false),
                            () -> state(active(), fluid).connection == 1, () -> {});
                    step(name + "-priority", () -> click(fluid ? 119 : 121, fluid ? 48 : 78, false),
                            () -> state(active(), fluid).priority == 10, () -> {});
                    if (!fluid) step(name + "-deny", () -> click(158, 54, false),
                            () -> !state(active(), false).whitelist, () -> {});
                    step(name + "-take", this::sample, () -> active().getCarried().is(token)
                            && active().getCarried().getCount() == count, () -> {});
                    step(name + "-copy", () -> click(fluid ? 80 : 24, fluid ? 28 : 26, false),
                            () -> state(active(), fluid).configured && active().getCarried().is(token)
                                    && active().getCarried().getCount() == count, () -> {});
                    step(name + "-return", this::sample,
                            () -> active().getCarried().isEmpty() && game.player.getInventory().getItem(9).getCount() == count,
                            () -> capture(name + "-configured"));
                } else {
                    step(name + "-clear", () -> click(fluid ? 80 : 24, fluid ? 28 : 26, true),
                            () -> !state(active(), fluid).configured, () -> capture(name + "-cleared"));
                }
                step(label + "-server", () -> server(player -> {
                    verify(authoritative(player), fluid, true, !reopen);
                    if (player.getInventory().countItem(token) != count || !player.getInventory().getItem(9).is(token))
                        throw new IllegalStateException("Lost or duplicated pipe sample");
                }), this::done, () -> {});
                step(label + "-close", this::close, () -> active() == null && game.player.containerMenu
                        == game.player.inventoryMenu && game.player.inventoryMenu.getCarried().isEmpty(), () -> {});
            }
        }
    }

    private BlockHitResult connector(BlockPos pos) {
        try {
            var block = game.level.getBlockState(pos).getBlock().getClass();
            var hitPart = block.getMethod("getHitPart", Level.class, BlockPos.class, BlockHitResult.class);
            for (double x : new double[]{0.08, 0.14, 0.21, 0.27}) {
                var target = Vec3.atCenterOf(pos).add(x - 0.5, 0, 0);
                var hit = game.level.clip(new ClipContext(game.player.getEyePosition(), target,
                        ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, game.player));
                if (hit.getType() != HitResult.Type.BLOCK || !hit.getBlockPos().equals(pos)) continue;
                var part = hitPart.invoke(null, game.level, pos, hit);
                if (part != null && part.getClass().getField("direction").get(part) == Direction.WEST) return hit;
            }
            return null;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing pipe outline", e);
        }
    }

    private record State(int connection, int priority, boolean whitelist, boolean configured) {}

    private static void verify(AbstractContainerMenu menu, boolean fluid, boolean edited, boolean configured) {
        var actual = state(menu, fluid);
        if (actual.connection != (edited ? 1 : 0) || actual.priority != (edited ? 10 : 0)
                || !fluid && actual.whitelist == edited || actual.configured != configured || !menu.getCarried().isEmpty())
            throw new IllegalStateException("Unexpected pipe settings " + actual);
    }

    private static State state(AbstractContainerMenu menu, boolean fluid) {
        try {
            var field = menu.getClass().getField(fluid ? "iface" : "pipeInterface");
            var api = field.getType();
            var side = field.get(menu);
            int connection = (int) api.getMethod("getConnectionType").invoke(side);
            int priority = (int) api.getMethod("getPriority", int.class).invoke(side, 0);
            if (fluid) {
                var getter = api.getMethod("getNetworkFluid");
                var type = getter.getReturnType();
                var ghost = getter.invoke(side);
                boolean water = type.getMethod("of", Fluid.class).invoke(null, Fluids.WATER).equals(ghost);
                if (!water && !(boolean) type.getMethod("isBlank").invoke(ghost))
                    throw new IllegalStateException("Unexpected network fluid " + ghost);
                return new State(connection, priority, false, water);
            }
            var stack = (ItemStack) api.getMethod("getStack", int.class).invoke(side, 0);
            if (!stack.isEmpty() && (!stack.is(Items.DIAMOND) || stack.getCount() != 1))
                throw new IllegalStateException("Unexpected filter item " + stack);
            return new State(connection, priority, (boolean) api.getMethod("isWhitelist").invoke(side), !stack.isEmpty());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing MI pipe state", e);
        }
    }
}
