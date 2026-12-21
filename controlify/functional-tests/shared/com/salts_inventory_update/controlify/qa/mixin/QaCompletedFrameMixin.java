package com.salts_inventory_update.controlify.qa.mixin;

import com.salts_inventory_update.controlify.qa.QaNativeFrames;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observe native frame completion independently of any SIU renderer. */
@Mixin(Minecraft.class)
public abstract class QaCompletedFrameMixin {
    @Inject(method = "runTick", at = @At("TAIL"))
    private void completedFrame(boolean tick, CallbackInfo callback) {
        QaNativeFrames.completed();
    }
}
