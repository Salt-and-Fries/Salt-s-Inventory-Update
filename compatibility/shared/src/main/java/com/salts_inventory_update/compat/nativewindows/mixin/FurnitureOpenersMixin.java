package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.WorkshopActions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** Keep the original checks for furniture and appliances. The workbench only tests the menu
 * type, so check the exact source as well when several benches share one desktop. */
@Pseudo
@Mixin(targets = "com.mrcrayfish.furniture.refurbished.blockentity.BasicContainerCounter", remap = false)
abstract class FurnitureOpenersMixin {
    @WrapOperation(method = {"isOwnContainer", "method_31679", "m_142718_"}, at = @At(value = "INVOKE",
        target = "Lcom/mrcrayfish/furniture/refurbished/blockentity/BasicLootBlockEntity;isMatchingContainerMenu",
        remap = false), remap = false)
    private boolean salts$owns(@Coerce Object block, AbstractContainerMenu menu, Operation<Boolean> original, Player player) {
        return original.call(block, menu) || DesktopSessions.hasOpenSessionMatching(player,
            candidate -> candidate != menu && original.call(block, candidate)
                && (!block.getClass().getName().equals("com.mrcrayfish.furniture.refurbished.blockentity.WorkbenchBlockEntity")
                    || WorkshopActions.owns(candidate, block)));
    }
}
