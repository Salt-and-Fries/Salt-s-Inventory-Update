package com.salts_inventory_update.controlify.qa.mixin;

import com.salts_inventory_update.controlify.SaltsControlifyClient;
import com.salts_inventory_update.controlify.model.WorkspaceLayout;
import com.salts_inventory_update.controlify.qa.QaNativeGuideProbe;
import java.util.UUID;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Read the native result once, without advancing the production animator. */
@Mixin(value = SaltsControlifyClient.class, remap = false)
public abstract class FeatureLayoutViewportProbeMixin {
    @Inject(method = "animatedLayout(II)Lcom/salts_inventory_update/controlify/model/WorkspaceLayout;", at = @At("RETURN"), remap = false)
    private void observeLayout(int width, int height, CallbackInfoReturnable<WorkspaceLayout<UUID>> callback) {
        QaNativeGuideProbe.animationFrame((SaltsControlifyClient) (Object) this, width, height, callback.getReturnValue());
    }
}
