package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.adastra.AdAstraScreenAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** 1.20.1 draws the sensor toggle with a separate hardcoded label color. */
@Pseudo
@Mixin(targets = "ad_astra_giselle_addon.client.screen.CustomCheckbox", remap = false)
public abstract class GiselleCheckboxMixin {
    @ModifyConstant(method = {"renderWidget", "method_48579", "m_87963_"},
        constant = @Constant(intValue = 0x303030), remap = false, require = 0)
    private int siu$checkboxColor(int original) {
        return AdAstraScreenAccess.readoutColor(original);
    }
}
