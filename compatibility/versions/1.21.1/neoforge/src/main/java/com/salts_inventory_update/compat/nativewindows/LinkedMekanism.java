package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.prefab.TileEntityMultiblock;
import mekanism.common.tile.prefab.TileEntityStructuralMultiblock;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** BlockTile's native openGui checks security, sneaking, tools and personal chest clearance. */
public final class LinkedMekanism {
    private LinkedMekanism() {}

    public static void initialize() {
        DesktopServerApi.registerLinkedMenus("mekanism", LinkedMekanism::open);
        if (DesktopEnvironment.isModLoaded("mekanismgenerators"))
            CompatibilityRegistrations.register("mekanismgenerators", () ->
                    DesktopServerApi.registerLinkedMenus("mekanismgenerators", LinkedMekanism::open));
    }

    private static boolean open(ServerPlayer player, BlockPos pos, ResourceLocation id) {
        if (!(player.serverLevel().getBlockEntity(pos) instanceof TileEntityMekanism tile)) return false;
        // Structural glass can address several controllers. It has no unambiguous local GUI.
        if (tile instanceof TileEntityStructuralMultiblock) return false;
        if (tile.isRemoved() || !tile.hasGui()) return true;
        if (tile instanceof TileEntityMultiblock<?> machine && !machine.getMultiblock().isFormed()) return true;
        tile.openGui(player);
        return true;
    }
}
