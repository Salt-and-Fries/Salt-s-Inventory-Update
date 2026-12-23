package com.salts_inventory_update.compat.neural.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.compat.neural.NeuralText;
import net.minecraft.util.FormattedCharSequence;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.shadowsoffire.placebo.screen.TickableTextList", remap = false)
abstract class NeuralTextMixin {
    @Inject(method = "wrap", at = @At("RETURN"), cancellable = true)
    private void siu$replayText(FormattedCharSequence text, float rate, MutableFloat budget,
                                CallbackInfoReturnable<FormattedCharSequence> result) {
        if (DesktopNativeRenderTarget.current().isPresent()) {
            result.setReturnValue(NeuralText.replay(result.getReturnValue(), budget));
        }
    }
}
