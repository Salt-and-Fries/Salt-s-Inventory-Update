package com.salts_inventory_update.compat.refined.mixin;

import com.refinedmods.refinedstorage.container.GridContainerMenu;
import com.refinedmods.refinedstorage.screen.EmptyScreenInfoProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** GridMenuProvider builds the slots on the server before publishing a snapshot.
 * The client normally waits for GridScreen.onPostInit. Mirror the provider until
 * the screen installs its real size and rebuilds the same slots on each resize. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.container.factory.GridContainerFactory", remap = false)
abstract class ClassicGridFactoryMixin {
    @Inject(method = "create(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/network/FriendlyByteBuf;)Lcom/refinedmods/refinedstorage/container/GridContainerMenu;",
            at = @At("RETURN"), remap = false)
    private void siu$initialGridSlots(CallbackInfoReturnable<GridContainerMenu> result) {
        var grid = result.getReturnValue();
        if (grid.slots.isEmpty()) {
            grid.setScreenInfoProvider(new EmptyScreenInfoProvider());
            grid.initSlots();
        }
    }
}
