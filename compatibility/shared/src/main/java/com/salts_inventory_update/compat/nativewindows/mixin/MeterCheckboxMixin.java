package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The active Invert border and mark otherwise render black on the meter's near-black pane. */
@Pseudo
@Mixin(targets = "com.almostreliable.energymeter.client.screen.widget.Checkbox", remap = false)
abstract class MeterCheckboxMixin {
    @ModifyConstant(method = {"renderWidget", "extractContents"}, constant = @Constant(intValue = 0xff000000), require = 0)
    private int siu$meterInk(int color) {
        return DesktopNativeRenderTarget.current().isPresent() ? 0xffffffff : color;
    }
}
