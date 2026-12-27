package org.siu.fixture;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The 1.20.1 edition selects mining shapes in the world, outside the sidebar. */
public final class UltimineHud {
    private final BlockState[] replaced = new BlockState[3];
    private BlockPos target;
    private ItemStack previous;
    private int initialShape;
    private int selection;

    public void prepare(ServerPlayer player) {
        previous = player.getMainHandItem();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
        target = player.blockPosition().above().south(2);
        for (int i = 0; i < replaced.length; ++i) {
            var pos = target.east(i - 1);
            replaced[i] = player.level().getBlockState(pos);
            player.level().setBlockAndUpdate(pos, Blocks.GOLD_BLOCK.defaultBlockState());
        }
        player.inventoryMenu.broadcastChanges();
    }

    public boolean ready(Minecraft mc) {
        return mc.player.getMainHandItem().is(Items.DIAMOND_PICKAXE)
                && mc.level.getBlockState(target).is(Blocks.GOLD_BLOCK);
    }

    private static Object publisher() throws ReflectiveOperationException {
        return Class.forName("dev.ftb.mods.ftbultimine.FTBUltimine").getField("instance").get(null);
    }

    private static Object clientField(String name) {
        try {
            var publisher = publisher();
            var client = publisher.getClass().getField("proxy").get(publisher);
            var field = client.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(client);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read FTB Ultimine HUD " + name, failure);
        }
    }

    public void hold(Minecraft mc, boolean down) {
        if (down) {
            HostedInput.aim(mc, Vec3.atCenterOf(target));
            initialShape = (int) clientField("shapeIdx");
        }
        try {
            HostedInput.hold((KeyMapping) clientField("keyBinding"), down);
            if (!down) HostedInput.hold(mc.options.keyShift, false);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot operate FTB Ultimine", failure);
        }
    }

    public void cycle(Minecraft mc) {
        try {
            HostedInput.hold(mc.options.keyShift, true);
            HostedInput.wheel(mc, "1.20.1");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot hold Shift for the shape wheel", failure);
        }
    }

    public boolean active(Minecraft mc, boolean changed) {
        if (!ready(mc) || !(boolean) clientField("pressed") || !(boolean) clientField("canUltimine")) return false;
        selection = (int) clientField("shapeIdx");
        int count = (int) clientField("actualBlocks");
        return changed ? (boolean) clientField("hasScrolled") && selection != initialShape && count > 0
                : selection == initialShape && count == replaced.length;
    }

    public boolean released() {
        return !(boolean) clientField("pressed") && (int) clientField("actualBlocks") == 0;
    }

    public void finish(ServerPlayer player) {
        try {
            var publisher = publisher();
            var data = publisher.getClass().getMethod("getOrCreatePlayerData", Player.class).invoke(publisher, player);
            if ((boolean) data.getClass().getMethod("isPressed").invoke(data)
                    || selection != (int) data.getClass().getMethod("getCurrentShapeIndex").invoke(data)
                    || !player.getMainHandItem().is(Items.DIAMOND_PICKAXE))
                throw new IllegalStateException("Ultimine release, shape or hotbar mismatch");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the server's Ultimine selection", failure);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, previous);
        for (int i = 0; i < replaced.length; ++i)
            player.level().setBlockAndUpdate(target.east(i - 1), replaced[i]);
        player.inventoryMenu.broadcastChanges();
    }
}
