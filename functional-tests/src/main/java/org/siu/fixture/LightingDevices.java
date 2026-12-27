package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Use the publisher's normal world actions and keep the resulting stacks for both tooltip views. */
public final class LightingDevices {
    private LightingDevices() {}

    public static final String SWITCH = LightsFixture.TAB + ":basic_switch";
    public static final String LINKER = LightsFixture.TAB + ":power_linker";
    public static final String REMOTE = LightsFixture.TAB + ":remote_transmitter";

    public static void prepare(ServerPlayer player, ServerLevel level, BlockPos pos, Block device, Item linker) {
        level.setBlockAndUpdate(pos.east(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, device.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.WEST));
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(linker));
        player.inventoryMenu.broadcastFullState();
    }

    public static void aim(Minecraft client, BlockPos pos) {
        // The crouch moves the eye by more than the switch's half-height.
        var bounds = client.level.getBlockState(pos).getShape(client.level, pos).bounds();
        HostedInput.aim(client, Vec3.atLowerCornerOf(pos).add(bounds.getCenter()));
    }

    public static boolean crouching(Minecraft client) {
        return client.player.isShiftKeyDown() && client.player.getPose() == net.minecraft.world.entity.Pose.CROUCHING;
    }

    public static boolean aimed(Minecraft client, BlockPos pos) {
        return crouching(client) && client.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK && pos.equals(hit.getBlockPos());
    }

    public static void toggleLink(Minecraft client, BlockPos pos) {
        if (!aimed(client, pos)) throw new IllegalStateException("Missed the mounted switch");
        client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, (BlockHitResult) client.hitResult);
    }

    private static boolean matches(ItemStack stack, String id) {
        return stack.getCount() == 1 && id.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }

    public static boolean mode(ItemStack linker, boolean cycled) {
        if (!matches(linker, LINKER)) return false;
        try {
            var getter = linker.getItem().getClass().getMethod("getMode", ItemStack.class);
            var mode = (Enum<?>) getter.invoke(null, linker);
            return mode.name().equals(cycled ? "REDSTONE_STATE" : "LINKING");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect linker mode", failure);
        }
    }

    public static boolean linked(ItemStack remote, int count) {
        if (!matches(remote, REMOTE)) return false;
        try {
            var getter = remote.getItem().getClass().getDeclaredMethod("linkCount", ItemStack.class);
            getter.setAccessible(true);
            return (int) getter.invoke(null, remote) == count;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect remote links", failure);
        }
    }

    public static void equipRemote(ServerPlayer player, Item remote) {
        var linker = player.getMainHandItem();
        if (!mode(linker, true)) throw new IllegalStateException("Power Linker missed the wheel action on the server");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(remote));
        player.getInventory().setItem(10, linker);
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean switched(Level level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return SWITCH.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString())
                && state.getProperties().stream().anyMatch(property ->
                        property.getName().equals("powered") && Boolean.TRUE.equals(state.getValue(property)));
    }

    public static void store(ServerPlayer player, ServerLevel level, BlockPos pos) {
        var remote = player.getMainHandItem();
        if (!switched(level, pos) || !linked(remote, 1)) throw new IllegalStateException("Failed to activate linked switch");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.getInventory().setItem(9, remote);
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean stored(Player player) {
        return linked(player.getInventory().getItem(9), 1) && mode(player.getInventory().getItem(10), true)
                && player.getMainHandItem().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }

    public enum Tooltip {
        MODE("lights-mode", 10), COUNT("lights-count", 9), POSITION("lights-position", 9);

        public final String label;
        public final int slot;

        Tooltip(String label, int slot) {
            this.label = label;
            this.slot = slot;
        }

        public void shift(Minecraft client, String version, boolean down) {
            if (this != POSITION) return;
            try {
                if (version.equals("26.3")) HostedInput.shift(down);
                else HostedInput.hold(client.options.keyShift, down);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot hold Shift for linked-device details", failure);
            }
        }

        public boolean shown(Minecraft client, BlockPos pos) {
            var stack = client.player.getInventory().getItem(slot);
            var lines = Screen.getTooltipFromItem(client, stack).stream().map(Component::getString).toList();
            if (this == MODE) return lines.stream().anyMatch(text -> text.contains("Redstone State"));
            if (lines.stream().noneMatch(text -> text.contains("1 / 16"))) return false;
            if (this == COUNT) return lines.stream().anyMatch(text -> text.contains("Shift"));
            return lines.stream().anyMatch(text -> text.contains("Switch") && text.contains("Overworld")
                    && text.contains(String.valueOf(pos.getX())) && text.contains(String.valueOf(pos.getY()))
                    && text.contains(String.valueOf(pos.getZ())));
        }
    }
}
