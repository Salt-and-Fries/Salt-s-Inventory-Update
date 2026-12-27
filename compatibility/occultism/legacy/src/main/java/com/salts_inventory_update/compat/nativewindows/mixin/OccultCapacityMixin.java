package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.compat.nativewindows.OccultCapacity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.client.gui.storage.StorageControllerGuiBase", remap = false)
abstract class OccultCapacityMixin {
    @Unique private boolean siu$desktopLabels;
    @Unique private int siu$labelColor;

    // A stock refresh replaces both widgets, including after a row-count change.
    @Inject(method = {"init", "m_7856_"}, at = @At("RETURN"))
    private void siu$freshLabels(CallbackInfo ci) {
        siu$desktopLabels = false;
    }

    @Inject(method = {"render", "m_88315_"}, at = @At("HEAD"))
    private void siu$capacityContrast(CallbackInfo ci) {
        boolean desktop = DesktopNativeRenderTarget.current().isPresent();
        int color = desktop ? OccultCapacity.color() : 0xffffff;
        if (desktop != siu$desktopLabels || desktop && color != siu$labelColor) {
            OccultCapacity.apply(this, color, Boolean.compare(desktop, siu$desktopLabels));
            siu$desktopLabels = desktop;
            siu$labelColor = color;
        }
    }
}
