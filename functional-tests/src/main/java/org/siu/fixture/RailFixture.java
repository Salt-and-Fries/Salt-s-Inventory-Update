package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The outfitted rails use the real crowbar action. Machines and detectors
 * are ordinary empty-hand interactions. */
public final class RailFixture {
    private RailFixture() {}

    public static final String CROWBAR = "railcraft:iron_crowbar";

    public static void place(ServerPlayer player, Level level, BlockPos pos, Block block, String id, Item bar) {
        player.setItemInHand(InteractionHand.MAIN_HAND, track(id) ? new ItemStack(bar) : ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, block.defaultBlockState());
    }

    public static boolean ready(Minecraft mc, BlockPos pos, String id, Block block, Item bar) {
        var hand = mc.player.getMainHandItem();
        return mc.level.getBlockState(pos).is(block) && mc.level.getBlockEntity(pos) != null
                && (track(id) ? hand.is(bar) : hand.isEmpty());
    }

    public static BlockHitResult hit(Minecraft mc, BlockPos pos, String id) {
        if (!track(id)) return HostedInput.hit(mc, pos);
        var end = Vec3.atCenterOf(pos).add(0, -0.48, 0);
        return mc.level.clip(new ClipContext(mc.player.getEyePosition(), end,
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
    }

    private static boolean track(String id) {
        return id.endsWith("_track");
    }
}
