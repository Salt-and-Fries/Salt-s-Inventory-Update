package org.siu.fixture;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;

/** Drive the real binder and check the resulting signal independently on both ends. */
public final class EntangledFixture {
    private final Minecraft mc = Minecraft.getInstance();
    private BlockPos target, relay, lamp;
    private CompletableFuture<Void> pending;

    public void schedule(HostedSteps steps, Consumer<String> world, Consumer<String> inventory) {
        steps.add("binder-prepare", () -> {
            relay = mc.player.blockPosition().east(2);
            target = relay.north(2);
            lamp = relay.south();
            mc.player.setYRot(-90);
            mc.player.setXRot(24);
            server(this::prepare);
        }, () -> done() && binder(mc.player.getMainHandItem()) && output(mc.level, false)
                && mc.level.getBlockEntity(relay) != null && mc.level.getBlockState(target).is(Blocks.REDSTONE_BLOCK),
                () -> tooltip(false), 10);
        steps.add("binder-empty", () -> use(relay), () -> output(mc.level, false),
                () -> world.accept("binder-empty"), 10);
        steps.add("binder-selected", () -> use(target), () -> linked(mc.player.getMainHandItem()),
                () -> world.accept("binder-selected"), 10);
        steps.add("binder-synced", () -> server(p -> verify(p, true, false)), this::done, () -> tooltip(true), 4);
        inventory.accept("binder-target");
        steps.add("binder-connected", () -> use(relay), () -> output(mc.level, true),
                () -> world.accept("binder-connected"), 10);
        steps.add("binder-output", () -> server(p -> verify(p, true, true)), this::done, () -> {}, 4);
        steps.add("binder-crouch", () -> mc.options.keyShift.setDown(true), () -> mc.player.isCrouching(), () -> {}, 6);
        steps.add("binder-cleared", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> !linked(mc.player.getMainHandItem()) && output(mc.level, true), () -> {
                    world.accept("binder-cleared");
                    mc.options.keyShift.setDown(false);
                }, 10);
        steps.add("binder-retained", () -> server(p -> verify(p, false, true)),
                () -> done() && !mc.player.isCrouching(), () -> tooltip(false), 6);
        inventory.accept("binder-tooltip-reset");
        steps.add("binder-empty-hand", () -> server(p -> {
            var inv = p.getInventory();
            inv.setItem(9, inv.removeItemNoUpdate(0));
            p.inventoryMenu.broadcastFullState();
        }), () -> done() && mc.player.getMainHandItem().isEmpty() && binder(mc.player.getInventory().getItem(9)),
                () -> mc.options.keyShift.setDown(true), 5);
        steps.add("binder-sneak", () -> {}, () -> mc.player.isCrouching(), () -> {}, 6);
        steps.add("binder-disconnected", () -> use(relay), () -> output(mc.level, false), () -> {
            world.accept("binder-disconnected");
            mc.options.keyShift.setDown(false);
        }, 10);
        steps.add("binder-off", () -> server(p -> {
            if (!output(p.level(), false) || !binder(p.getInventory().getItem(9))
                    || !p.level().getBlockState(target).is(Blocks.REDSTONE_BLOCK))
                throw new IllegalStateException("Unlinking changed the source, binder or left an active lamp");
        }), this::done, () -> {}, 5);
        steps.add("binder-finish", () -> {}, () -> !mc.player.isCrouching()
                && mc.player.inventoryMenu == mc.player.containerMenu && output(mc.level, false), () -> {}, 5);
    }

    private void prepare(ServerPlayer player) {
        var block = BuiltInRegistries.BLOCK.stream().filter(b ->
                BuiltInRegistries.BLOCK.getKey(b).toString().equals("entangled:block")).findFirst().orElseThrow();
        var item = BuiltInRegistries.ITEM.stream().filter(i ->
                BuiltInRegistries.ITEM.getKey(i).toString().equals("entangled:item")).findFirst().orElseThrow();
        player.level().setBlock(target, Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        player.level().setBlock(relay, block.defaultBlockState(), 3);
        player.level().setBlock(lamp, Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        player.getInventory().clearContent();
        player.getInventory().setItem(0, new ItemStack(item));
        player.inventoryMenu.broadcastFullState();
    }

    private void use(BlockPos pos) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, pos));
    }

    private void server(Consumer<ServerPlayer> action) {
        var server = mc.getSingleplayerServer();
        pending = CompletableFuture.runAsync(() -> action.accept(server.getPlayerList().getPlayers().get(0)), server);
    }

    private boolean done() {
        if (!pending.isDone()) return false;
        pending.join();
        return true;
    }

    private boolean output(Level level, boolean lit) {
        var state = level.getBlockState(lamp);
        return state.is(Blocks.REDSTONE_LAMP) && state.getValue(RedstoneLampBlock.LIT) == lit;
    }

    private boolean binder(ItemStack stack) {
        return stack.getCount() == 1 && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("entangled:item");
    }

    private boolean linked(ItemStack stack) {
        if (!binder(stack)) throw new IllegalStateException("Missing binder " + stack);
        try {
            var type = stack.getItem().getClass();
            if (!((boolean) type.getMethod("isBound", ItemStack.class).invoke(null, stack))) return false;
            var pos = type.getMethod("getBoundPosition", ItemStack.class).invoke(null, stack);
            if (!target.equals(pos)) throw new IllegalStateException("Wrong target " + pos);
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the selected block", failure);
        }
    }

    private void verify(ServerPlayer player, boolean selected, boolean lit) {
        if (linked(player.getMainHandItem()) != selected || !output(player.level(), lit)
                || player.inventoryMenu != player.containerMenu)
            throw new IllegalStateException("Server disagrees with binder or lamp state");
    }

    public void tooltip(boolean selected) {
        var stack = mc.player.getMainHandItem();
        var lines = Screen.getTooltipFromItem(mc, stack).stream().map(line -> line.getString()).toList();
        var coords = "(" + target.getX() + ", " + target.getY() + ", " + target.getZ() + ")";
        if (linked(stack) != selected || lines.stream().noneMatch(s -> s.contains("Entangled Binder"))
                || lines.stream().noneMatch(s -> s.contains("Can bind entangled blocks"))
                || lines.stream().filter(s -> s.contains("Linked to")).count() != (selected ? 1 : 0)
                || selected && lines.stream().noneMatch(s -> s.contains("Block of Redstone") && s.contains(coords)))
            throw new IllegalStateException("Unexpected binder tooltip for " + coords + ": " + lines);
    }
}
