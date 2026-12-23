package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Check registered blocks with incomplete publisher opening routes using genuine right-clicks. */
public final class ProductiveFixture {
    private ProductiveFixture() {}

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
