package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The world and item views use separate upstream stat providers and modifiers. */
public final class SpawnerStatsProbe {
    private final Minecraft mc = Minecraft.getInstance();
    private BlockPos pos;
    private String hint;
    private ItemStack saved;

    public void schedule(String version, HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Runnable open, BooleanSupplier inventory, Runnable hover, Runnable close, BooleanSupplier idle,
                         Consumer<String> capture) {
        steps.add("cage-place", () -> server.accept(p -> {
            pos = p.blockPosition().above().south(2);
            if (!p.level().getBlockState(pos).isAir() || !p.getMainHandItem().isEmpty()
                    || p.inventoryMenu.getSlot(10).hasItem()) throw new IllegalStateException("Spawner fixture occupied");
            p.level().setBlockAndUpdate(pos, Blocks.SPAWNER.defaultBlockState());
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CAMPFIRE));
            p.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.getMainHandItem().is(Items.CAMPFIRE)
                && mc.level.getBlockState(pos).is(Blocks.SPAWNER), () -> {}, 9);
        steps.add("cage-plain", () -> HostedInput.aim(mc, Vec3.atCenterOf(pos)),
                this::aimed, () -> capture.accept("cage-plain"), 24);
        steps.add("cage-burn", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                (BlockHitResult) mc.hitResult), () -> aimed() && mc.player.getMainHandItem().isEmpty(), () -> {}, 16);
        steps.add("cage-stats", () -> control(true), this::aimed, () -> capture.accept("cage-stats"), 22);
        steps.add("cage-copy", () -> {
            control(false);
            server.accept(p -> {
                if (!p.getMainHandItem().isEmpty()) throw new IllegalStateException("Campfire not spent");
                saved = pick(p, version);
                p.inventoryMenu.getSlot(10).set(saved.copy());
                p.inventoryMenu.broadcastFullState();
            });
        }, () -> done.getAsBoolean() && stack().is(Items.SPAWNER) && stack().has(DataComponents.BLOCK_ENTITY_DATA),
                () -> {}, 8);
        steps.add("cage-open", open, inventory, () -> {}, 8);
        steps.add("cage-hint", hover, inventory, () -> {
            hint = tip();
            if (!hint.contains("Hold Shift for Stats")) throw new IllegalStateException("Missing prompt " + hint);
            capture.accept("cage-hint");
        }, 8);
        steps.add("cage-shift", () -> HostedInput.shift(true), inventory, () -> {
            String text = tip();
            if (text.contains("Hold Shift for Stats") || !text.contains("Burning"))
                throw new IllegalStateException("Missing modified spawner stats " + text);
            capture.accept("cage-shift");
        }, 10);
        steps.add("cage-release", () -> HostedInput.shift(false), () -> inventory.getAsBoolean() && hint.equals(tip()),
                () -> capture.accept("cage-release"), 8);
        steps.add("cage-closed", close, idle, () -> {}, 6);
        steps.add("cage-server", () -> server.accept(p -> {
            if (p.containerMenu != p.inventoryMenu || !p.inventoryMenu.getCarried().isEmpty()
                    || !ItemStack.matches(saved, p.inventoryMenu.getSlot(10).getItem()))
                throw new IllegalStateException("Inspecting the spawner changed the server inventory");
            p.inventoryMenu.getSlot(10).set(ItemStack.EMPTY);
            p.inventoryMenu.broadcastFullState();
            p.level().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }), () -> done.getAsBoolean() && stack().isEmpty() && mc.level.getBlockState(pos).isAir(), () -> {}, 6);
    }

    private ItemStack pick(ServerPlayer player, String version) {
        var level = player.level();
        var state = level.getBlockState(pos);
        var block = state.getBlock();
        try {
            if (version.equals("1.21.1")) {
                var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
                return (ItemStack) block.getClass().getMethod("getCloneItemStack", BlockState.class,
                        HitResult.class, LevelReader.class, BlockPos.class, Player.class)
                        .invoke(block, state, hit, level, pos, player);
            }
            var pick = block.getClass().getDeclaredMethod("getCloneItemStack", LevelReader.class, BlockPos.class,
                    BlockState.class, boolean.class);
            pick.setAccessible(true);
            return (ItemStack) pick.invoke(block, level, pos, state, true);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot obtain the mod's data-bearing pick stack", failure);
        }
    }

    private boolean aimed() {
        return mc.hitResult instanceof BlockHitResult hit && pos.equals(hit.getBlockPos()) && JadeOverlay.shown();
    }
    private ItemStack stack() { return mc.player.inventoryMenu.getSlot(10).getItem(); }
    private String tip() {
        return String.join(" ", Screen.getTooltipFromItem(mc, stack()).stream().map(Component::getString).toList());
    }
    private void control(boolean down) {
        try { HostedInput.hold(InputConstants.KEY_LCONTROL, down); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot hold Control", e); }
    }
}
