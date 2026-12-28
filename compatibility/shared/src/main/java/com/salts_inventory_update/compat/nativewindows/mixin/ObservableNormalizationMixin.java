package com.salts_inventory_update.compat.nativewindows.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;

/** Observable 4.4.1 and 5.4.4 create Normalize as selected even when the live setting is off.
 * Supply its initial value directly. Pressing the checkbox would reload the profiling overlay. */
@Pseudo
@Mixin(targets = "observable.client.ClientSettingsGui", remap = false)
abstract class ObservableNormalizationMixin {
    @ModifyConstant(method = {"init()V", "method_25426()V", "m_7856_()V"},
            slice = @Slice(from = @At(value = "CONSTANT", args = "intValue=90"),
                    to = @At(value = "FIELD", target = "Lobservable/client/ClientSettingsGui$init$4;INSTANCE:Lobservable/client/ClientSettingsGui$init$4;")),
            constant = @Constant(intValue = 1), require = 1, allow = 1)
    private int siu$initialNormalization(int initial) throws ReflectiveOperationException {
        var settings = Class.forName("observable.client.ClientSettings");
        var instance = settings.getField("INSTANCE").get(null);
        return (boolean) settings.getMethod("getNormalized").invoke(instance) ? initial : 0;
    }
}
