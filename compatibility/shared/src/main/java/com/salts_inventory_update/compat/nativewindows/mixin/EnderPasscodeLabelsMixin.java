package com.salts_inventory_update.compat.nativewindows.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Enderthing supplies RGB gray for its four captions on ARGB versions.
 * Match only the old transparent literal, leaving corrected releases alone. */
@Pseudo
@Mixin(targets = "dev.gigaherz.enderthing.gui.PasscodeScreen", remap = false)
abstract class EnderPasscodeLabelsMixin {
    @ModifyConstant(method = {"renderLabels", "extractLabels"}, constant = @Constant(intValue = 0xd8d8d8), require = 0)
    private int siu$visiblePasscodeLabel(int rgb) {
        return rgb | 0xff000000;
    }
}
