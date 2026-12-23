package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Check registered blocks with incomplete publisher opening routes using genuine right-clicks. */
public final class ProductiveFixture {
    private ProductiveFixture() {}

    public static void structure(ServerLevel level, BlockPos pos, String block, Function<String, Block> lookup) {
        boolean foundry = block.equals("productivemetalworks:black_foundry_controller");
        if (!foundry && !block.equals("productivefarming:farm_controller")) return;
        var wall = foundry ? lookup.apply("productivemetalworks:black_fire_bricks") : Blocks.BRICKS;
        var base = foundry ? lookup.apply("productivemetalworks:liquid_heating_coil") : Blocks.DIRT;
        var tank = foundry ? lookup.apply("productivemetalworks:black_foundry_tank") : wall;
        // The hosted player stands west of the work site. Build away from the player
        // and let each controller validate a three-by-three interior on normal use.
        level.setBlockAndUpdate(pos, level.getBlockState(pos).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        for (int x = 0; x <= 4; x++) for (int z = -2; z <= 2; z++) {
            if (x == 0 && z == 0) continue;
            var cell = pos.offset(x, 0, z);
            if (x == 0 || x == 4 || Math.abs(z) == 2) {
                level.setBlockAndUpdate(cell, (x == 4 && z == 0 ? tank : wall).defaultBlockState());
            } else {
                level.setBlockAndUpdate(cell.below(), base.defaultBlockState());
                level.setBlockAndUpdate(cell, Blocks.AIR.defaultBlockState());
            }
        }
    }

    public static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos).add(-0.5, 0, 0), Direction.WEST, pos, false);
    }

    public static boolean inactive(String label, String version) {
        return label.equals("pt-wood_worker") || label.equals("pb-cryo_stasis") && !version.equals("1.20.1");
    }

    public static boolean noMenu(ServerPlayer p, ServerLevel level, BlockPos pos, String label) {
        var block = level.getBlockEntity(pos);
        String owner = label.equals("pt-wood_worker")
                ? "cy.jdkdigital.productivetrees.common.block.entity.WoodWorkerBlockEntity"
                : "cy.jdkdigital.productivebees.common.block.entity.CryoStasisBlockEntity";
        return p.containerMenu == p.inventoryMenu && block != null && block.getClass().getName().equals(owner);
    }
}
