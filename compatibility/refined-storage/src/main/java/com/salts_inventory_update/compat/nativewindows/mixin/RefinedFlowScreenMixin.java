package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.refined.RefinedFlowSession;
import com.ultramega.refinedflowanalytics.screen.FlowGridScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The publisher normally finds its active graph through Minecraft.screen.
 * Bind the specific graph that requested the data, including after resize. */
@Pseudo
@Mixin(targets = "com.ultramega.refinedflowanalytics.screen.FlowGridScreen", remap = false)
abstract class RefinedFlowScreenMixin {
    @Inject(method = "requestCurrentGenerationStats", at = @At("HEAD"), remap = false)
    private void siu$bindGraph(CallbackInfo ci) {
        var screen = (FlowGridScreen) (Object) this;
        ((RefinedFlowSession) (Object) screen.getMenu()).siu$attachFlow(packet ->
                screen.updateMenuState(packet.requestId(), packet.state()));
    }
}
