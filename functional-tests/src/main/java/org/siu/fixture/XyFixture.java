package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;

/** The publisher registers menus even when the world feature set forbids their blocks. */
public final class XyFixture {
    private XyFixture() {}

    public static boolean experimental(String version, String label) {
        return label.equals("xy-engineering_table") || label.equals("xy-proto")
                || label.equals("xy-charger") && version.equals("26.1.2");
    }

    public static boolean disabled(Minecraft mc, Block block) {
        return block != null && !block.defaultBlockState().isAir() && !block.isEnabled(mc.player.connection.enabledFeatures());
    }

    public static void use(Minecraft mc, BlockHitResult hit, boolean experimental) {
        var state = mc.level.getBlockState(hit.getBlockPos());
        if (disabled(mc, state.getBlock()) != experimental)
            throw new IllegalStateException("Unexpected feature set for " + state);
        var action = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        if (action.consumesAction() == experimental)
            throw new IllegalStateException("Unexpected click on " + state + " returned " + action);
    }
}
