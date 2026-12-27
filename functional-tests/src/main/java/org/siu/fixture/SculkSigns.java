package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Deeper and Darker 1.3.3-plus-b on Fabric 1.21.1. */
public final class SculkSigns {
    private SculkSigns() {}

    public static void factories(BlockPos origin, Function<String, Block> blocks, boolean original) {
        for (String wood : List.of("echo", "bloom", "oak")) {
            String mod = wood.equals("oak") ? "minecraft" : "deeperdarker";
            for (String kind : List.of("sign", "wall_sign", "hanging_sign", "wall_hanging_sign")) {
                String id = mod + ":" + wood + "_" + kind;
                var block = blocks.apply(id);
                boolean broken = original && mod.equals("deeperdarker");
                try {
                    var entity = ((EntityBlock) block).newBlockEntity(origin, block.defaultBlockState());
                    String type = mod + ":" + (kind.contains("hanging") ? "hanging_sign" : "sign");
                    if (broken || !(entity instanceof SignBlockEntity)
                            || !type.equals(String.valueOf(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(entity.getType()))))
                        throw new AssertionError("Unexpected entity for " + id + ": " + entity);
                } catch (IllegalStateException failure) {
                    if (!broken || !failure.getMessage().startsWith("Invalid block entity deeperdarker:")
                            || !failure.getMessage().contains("Block{" + id + "}")) throw failure;
                    System.out.println("ATM_REFERENCE_SIGN_REJECTED " + id + " " + failure.getMessage());
                }
            }
        }
    }

    /** The broken original cannot place these boards. Keep the substitute explicit in the frame's block ID. */
    public static InheritedMenus.Sign control(InheritedMenus.Sign sign) {
        return new InheritedMenus.Sign(sign.label(), sign.hanging() ? "minecraft:oak_hanging_sign" : "minecraft:oak_sign",
                sign.screen(), sign.text(), sign.hanging(), false);
    }

    public static void prepare(ServerPlayer player, ServerLevel level, BlockPos origin, Block block, boolean hanging) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(block.asItem()));
        player.inventoryMenu.broadcastFullState();
        SculkTransmitter.move(player, level, hanging ? origin.north(2).below() : origin.north(2));
        level.setBlockAndUpdate(origin, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(origin.above(), (hanging ? Blocks.STONE : Blocks.AIR).defaultBlockState());
        level.setBlockAndUpdate(origin.below(), (hanging ? Blocks.AIR : Blocks.STONE).defaultBlockState());
    }

    public static void place(Minecraft mc, BlockPos origin, boolean hanging) {
        var support = hanging ? origin.above() : origin.below();
        var face = hanging ? Direction.DOWN : Direction.UP;
        var hit = new BlockHitResult(Vec3.atCenterOf(support).relative(face, 0.5), face, support, false);
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
    }

    public static boolean restored(ServerLevel level, BlockPos origin, InheritedMenus.Sign sign) {
        try {
            var block = level.getBlockEntity(origin);
            var lookup = Class.forName("net.minecraft.core.HolderLookup$Provider");
            var data = BlockEntity.class.getMethod("saveWithFullMetadata", lookup).invoke(block, level.registryAccess());
            var restored = BlockEntity.class.getMethod("loadStatic", BlockPos.class, level.getBlockState(origin).getClass(),
                    data.getClass(), lookup).invoke(null, origin, level.getBlockState(origin), data, level.registryAccess());
            return restored instanceof SignBlockEntity copy && copy.getType() == block.getType()
                    && copy.getClass() == block.getClass() && sign.saved(copy);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Failed to reload " + sign.block(), failure);
        }
    }
}
