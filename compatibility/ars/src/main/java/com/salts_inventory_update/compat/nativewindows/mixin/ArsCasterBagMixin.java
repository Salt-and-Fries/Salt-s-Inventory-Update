package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.ArsBagSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** CasterHolder calls the shared storage constructor directly, bypassing CurioHolder's item constructor. */
@Pseudo
@Mixin(targets = "alexthw.ars_elemental.common.CasterHolderContainer", remap = false)
abstract class ArsCasterBagMixin {
    @Inject(method = "<init>", at = @At("RETURN"), require = 1)
    private void siu$retainCasterSource(int id, Inventory inventory, ItemStack source, CallbackInfo callback) {
        ((ArsBagSource) (Object) this).siu$bindBag(source);
    }
}
