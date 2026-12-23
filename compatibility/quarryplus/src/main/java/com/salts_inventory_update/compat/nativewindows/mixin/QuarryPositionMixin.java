package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.QuarryMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The publisher's menu provider knows the target before the menu is detached. */
@Pseudo
@Mixin(targets = "com.yogpc.qp.machine.GeneralScreenHandler", remap = false)
abstract class QuarryPositionMixin {
    @Shadow public abstract BlockPos pos();

    @Inject(method = "createMenu", at = @At("RETURN"), require = 1)
    private void siu$bindPosition(int id, Inventory inventory, Player player,
            CallbackInfoReturnable<AbstractContainerMenu> result) {
        if (result.getReturnValue() instanceof QuarryMenus.Owner owner) owner.siu$quarryPosition(pos());
    }
}
