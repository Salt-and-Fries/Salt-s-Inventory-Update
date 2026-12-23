package com.salts_inventory_update.compat.draconic.mixin;

import com.brandon3055.brandonscore.lib.datamanager.IManagedData;
import com.salts_inventory_update.compat.draconic.DraconicWindow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.brandon3055.brandonscore.lib.datamanager.TileDataManager", remap = false)
abstract class DraconicControlMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true)
    private void siu$relayControl(IManagedData field, CallbackInfo callback) {
        if (DraconicWindow.control(this, field)) callback.cancel();
    }
}
