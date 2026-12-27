package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.compat.nativewindows.OccultSpiritLabels;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"com.klikli_dev.occultism.client.gui.spirit.SpiritGui",
        "com.klikli_dev.occultism.client.gui.spirit.SpiritTransporterGui"}, remap = false)
abstract class OccultSpiritLabelsMixin {
    @Unique private OccultSpiritLabels siu$spiritLabels;

    @Inject(method = {"init", "m_7856_"}, at = @At("RETURN"))
    private void siu$resetSpiritLabels(CallbackInfo callback) {
        siu$spiritLabels = null;
    }

    // The transporter overrides the background pass, but both draw it before the widgets.
    @Inject(method = {"renderBg", "m_7286_"}, at = @At("HEAD"))
    private void siu$spiritContrast(CallbackInfo callback) {
        boolean hosted = DesktopNativeRenderTarget.current().isPresent();
        if (hosted && siu$spiritLabels == null)
            siu$spiritLabels = new OccultSpiritLabels((Screen) (Object) this);
        if (siu$spiritLabels != null) siu$spiritLabels.update(hosted);
    }
}
