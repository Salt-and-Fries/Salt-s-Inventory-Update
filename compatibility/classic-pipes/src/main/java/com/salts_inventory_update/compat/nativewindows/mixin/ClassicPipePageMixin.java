package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.nativewindows.ClassicPipeWindows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "jagm.classicpipes.inventory.menu.RequestMenu", remap = false)
abstract class ClassicPipePageMixin implements ClassicPipeWindows.RequestPages {
    @Unique private boolean siu$hosted;

    @Override public void siu$setHosted(boolean hosted) { siu$hosted = hosted; }

    // Divide the last matching index by the publisher's page size. Dividing
    // the count leaves an empty page at exact multiples after a live refresh.
    @ModifyExpressionValue(method = "updateSearch", at = @At(value = "INVOKE",
            target = "Ljava/util/List;size()I"), require = 1, allow = 1)
    private int siu$lastMatchingIndex(int count) {
        return siu$hosted && count > 0 ? count - 1 : count;
    }
}
