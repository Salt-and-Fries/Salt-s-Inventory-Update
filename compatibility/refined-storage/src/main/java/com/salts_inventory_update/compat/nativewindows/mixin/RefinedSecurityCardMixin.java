package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.support.stretching.ScreenSizeListener;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** RS adds the 36 player slots in the server constructor but waits until screen
 * initialization on the client. A desktop validates its opening snapshot first.
 * Build the matching initial slots and let RS reposition them on each resize. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.security.AbstractSecurityCardContainerMenu", remap = false)
abstract class RefinedSecurityCardMixin {
    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void siu$initialCardSlots(CallbackInfo ci) {
        if (((AbstractContainerMenu) (Object) this).slots.isEmpty())
            ((ScreenSizeListener) this).resized(0, 0, 0);
    }
}
