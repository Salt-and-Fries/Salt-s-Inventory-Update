package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.KitchenTableSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.blay09.mods.cookingforblockheads.block.entity.CookingTableBlockEntity", remap = false)
abstract class KitchenTableProviderMixin {
    @Inject(method = "createMenu", at = @At("RETURN"), require = 1)
    private void siu$bindTableMenu(int id, Inventory inventory, Player player,
                                   CallbackInfoReturnable<AbstractContainerMenu> result) {
        if (player instanceof ServerPlayer && result.getReturnValue() instanceof KitchenTableSource source)
            source.siu$bindTable((BlockEntity) (Object) this);
    }
}
