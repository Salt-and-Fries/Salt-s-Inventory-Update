package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.adastra.AdAstraScreenAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Native signal and energy readouts otherwise use dark gray on a dark metal panel. */
@Pseudo
@Mixin(targets = "ad_astra_giselle_addon.client.screen.AddonMachineScreen", remap = false)
public abstract class GiselleReadoutMixin {
    @ModifyConstant(method = "getTextColour", constant = @Constant(intValue = 0x303030), remap = false, require = 0)
    private int siu$readoutColor(int original) {
        return AdAstraScreenAccess.readoutColor(original);
    }
}
