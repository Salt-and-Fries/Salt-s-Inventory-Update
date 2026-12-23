package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The transporter reuses SpiritGui's lifetime resolver, but its layout omits
 * frame.main.age_bar. Supply the same node as the standard spirit panel.
 * The original resolver decides whether it should be instantiated. */
@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.client.gui.spirit.SpiritLayouts", remap = false)
abstract class OccultAgeBarMixin {
    @Inject(method = "lambda$transporter$1", at = @At("RETURN"), remap = false)
    private static void siu$timedTransporter(@Coerce Object group, CallbackInfo ci) {
        var node = ForeignMenuAccess.invoke(group, "node", new Class<?>[] {String.class}, "age_bar");
        Class<?>[] pair = {int.class, int.class};
        ForeignMenuAccess.invoke(node, "at", pair, 0, 59);
        ForeignMenuAccess.invoke(node, "size", pair, 182, 16);
    }
}
