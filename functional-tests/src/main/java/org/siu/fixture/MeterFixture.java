package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The first right click forms the display. Only a second use can open its menu. */
public final class MeterFixture {
    private MeterFixture() {}

    public static void form(Minecraft client, BlockPos pos) {
        client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false));
    }

    public static boolean formed(Minecraft client, BlockPos pos) {
        return client.level.getBlockState(pos).getValues().entrySet().stream()
                .anyMatch(e -> e.getKey().getName().equals("controller") && Boolean.TRUE.equals(e.getValue()));
    }
}
