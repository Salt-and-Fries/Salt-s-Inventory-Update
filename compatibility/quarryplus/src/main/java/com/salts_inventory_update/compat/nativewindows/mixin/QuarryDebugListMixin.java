package com.salts_inventory_update.compat.nativewindows.mixin;

import com.yogpc.qp.machine.MachineStorage;
import com.yogpc.qp.machine.storage.DebugStorageEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Upstream refreshes just Minecraft.screen. A desktop can contain multiple storage lists. */
@Pseudo
@Mixin(targets = "com.yogpc.qp.machine.storage.ItemCountList", remap = false)
abstract class QuarryDebugListMixin {
    @Shadow @Final DebugStorageEntity storageEntity;
    @Shadow abstract void refreshEntries();
    @Unique private MachineStorage siu$displayed;

    @Inject(method = "refreshEntries", at = @At("RETURN"), require = 1)
    private void siu$rememberSnapshot(CallbackInfo ci) {
        siu$displayed = ((QuarryDebugStorage) (Object) storageEntity).siu$storage();
    }

    @Inject(method = {"extractListBackground", "renderListBackground", "method_57715"}, at = @At("HEAD"), require = 1)
    private void siu$refreshWhenReplaced(CallbackInfo ci) {
        if (siu$displayed != ((QuarryDebugStorage) (Object) storageEntity).siu$storage()) refreshEntries();
    }
}
