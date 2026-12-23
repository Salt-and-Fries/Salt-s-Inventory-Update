package com.salts_inventory_update.compat.pocket.mixin;

import com.salts_inventory_update.compat.pocket.PocketData;
import com.salts_inventory_update.compat.pocket.PocketSessions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = PocketData.ROOT + "inventory.PSUItemHandler", remap = false)
abstract class PocketRevisionMixin implements PocketSessions.Revision {
    @Unique private int siu$revision;

    @Inject(method = "onContentsChanged", at = @At("HEAD"))
    private void siu$changed(CallbackInfo ci) { siu$revision++; }

    @Override public int siu$pocketRevision() { return siu$revision; }
}
