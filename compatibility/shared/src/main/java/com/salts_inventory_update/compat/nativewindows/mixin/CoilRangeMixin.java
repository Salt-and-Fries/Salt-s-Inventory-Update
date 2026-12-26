package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.nativewindows.CoilRange;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = {
        "com.supermartijn642.simplemagnets.gui.DemagnetizationCoilContainerScreen",
        "com.supermartijn642.simplemagnets.gui.FilteredDemagnetizationCoilContainerScreen"
}, remap = false)
abstract class CoilRangeMixin {
    // The first builder supplies the title, the second the localized range.
    @ModifyExpressionValue(method = "renderForeground", remap = false, require = 1, at = {
            @At(value = "INVOKE", ordinal = 1,
                    target = "Lcom/supermartijn642/core/TextComponents$TextComponentBuilder;get()Lnet/minecraft/network/chat/MutableComponent;"),
            @At(value = "INVOKE", ordinal = 1,
                    target = "Lcom/supermartijn642/core/TextComponents$TextComponentBuilder;get()Lnet/minecraft/class_5250;")
    })
    private MutableComponent siu$dimensions(MutableComponent original) {
        return CoilRange.label(this, original);
    }
}
