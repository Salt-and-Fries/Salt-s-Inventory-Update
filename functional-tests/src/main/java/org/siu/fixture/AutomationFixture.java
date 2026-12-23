package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Compare an installed program disk with the empty tunnelled manager. */
public final class AutomationFixture {
    public static final String GLASSES = "advancedperipherals:smart_glasses";

    private AutomationFixture() {}

    public static void place(ServerPlayer player, ServerLevel level, BlockPos pos, String label,
                             Block block, Function<String, Item> items) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        level.removeBlock(pos, false);
        level.setBlockAndUpdate(pos, block.defaultBlockState());
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block.asItem()));
        var storage = level.getBlockEntity(pos);
        if (label.equals("sfm-manager")) {
            var disk = items.apply("sfm:disk");
            var manager = (Container) storage;
            manager.setItem(0, new ItemStack(disk));
            if (!manager.getItem(0).is(disk)) throw new IllegalStateException("Manager rejected program disk");
        }
        player.inventoryMenu.broadcastFullState();
    }
}
