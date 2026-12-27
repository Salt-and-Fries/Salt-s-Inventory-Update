package com.salts_inventory_update.compat.titanium.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Transfer Labels 0.2.0 still uses RGB white for both the amount and the scrolling tag. */
@Pseudo
@Mixin(targets = {"com.buuz135.transfer_labels.gui.filter.ItemFilterScreenAddon",
        "com.buuz135.transfer_labels.gui.filter.FluidFilterScreenAddon"}, remap = false)
abstract class LabelTextMixin {
    @ModifyConstant(method = "drawBackgroundLayer", constant = @Constant(intValue = 0x00FFFFFF), require = 2, allow = 2)
    private int siu$visibleLabel(int white) {
        return DesktopNativeRenderTarget.current().isPresent() ? 0xFFFFFFFF : white;
    }
}
