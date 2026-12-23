package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Build real hollow structures before using their controllers. */
public final class EvilFixture {
    public static final String BOOK = "evilcraft:origins_of_darkness";
    private EvilFixture() {}

    public static void place(ServerPlayer player, ServerLevel level, BlockPos pos, String id,
            Function<String, Block> block) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        var casing = switch (id) {
            case "evilcraft:spirit_furnace" -> block.apply("evilcraft:dark_blood_brick");
            case "evilcraft:colossal_blood_chest" -> block.apply("evilcraft:reinforced_undead_planks");
            default -> null;
        };
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        if (casing != null) {
            for (int x = 0; x < 3; x++) for (int y = 0; y < 3; y++) for (int z = -1; z <= 1; z++) {
                var target = pos.offset(x, y, z);
                if (target.equals(pos)) continue;
                var material = x == 1 && y == 1 && z == 0 ? Blocks.AIR : casing;
                level.setBlockAndUpdate(target, material.defaultBlockState());
            }
        }
        var controller = block.apply(id);
        level.setBlockAndUpdate(pos, controller.defaultBlockState());
        controller.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(controller.asItem()));
        player.inventoryMenu.broadcastFullState();
    }
}
