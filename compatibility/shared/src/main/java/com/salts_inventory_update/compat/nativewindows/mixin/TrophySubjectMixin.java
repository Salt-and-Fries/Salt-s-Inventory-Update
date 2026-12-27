package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.TrophyPreview;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
        "cy.jdkdigital.trophymanager.common.tileentity.TrophyBlockEntity",
        "cy.jdkdigital.trophymanager.common.blockentity.TrophyBlockEntity"
}, remap = false)
abstract class TrophySubjectMixin implements TrophyPreview {
    @Shadow public float scale;
    @Shadow public double offsetY;
    @Unique private Runnable siu$restore;

    @Override public void siu$beginTrophyPreview() {
        float size = scale;
        double height = offsetY;
        Runnable rotation = this instanceof TrophyPreview.Rotation pose ? pose.siu$undoTrophyRotation() : null;
        siu$restore = () -> {
            scale = size;
            offsetY = height;
            if (rotation != null) rotation.run();
        };
    }

    @Inject(method = "loadData", at = @At("RETURN"))
    private void siu$refreshTrophy(CallbackInfo callback) {
        // An update received during editing becomes the new Cancel destination.
        if (siu$restore != null) siu$beginTrophyPreview();
    }

    @Override public void siu$finishTrophyPreview(boolean accept) {
        Runnable restore = siu$restore;
        siu$restore = null;
        if (!accept && restore != null) restore.run();
    }
}
