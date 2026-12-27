package com.salts_inventory_update.compat.nativewindows.mixin;

import mezz.jei.api.gui.inputs.IJeiUserInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** XMod 21.11.0 opens the link both when JEI tests its hit and when the click is committed. */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftbxmodcompat.ftbquests.jei.QuestCategory$ClickHandler", remap = false)
abstract class FtbQuestClickMixin {
    @Inject(method = "handleInput", at = @At(value = "INVOKE",
            target = "Ldev/ftb/mods/ftbxmodcompat/ftbquests/recipemod_common/WrappedQuest;openQuestGui()V"),
            cancellable = true, require = 0)
    private void salts$claimHitOnly(double x, double y, IJeiUserInput input, CallbackInfoReturnable<Boolean> result) {
        if (input.isSimulate()) result.setReturnValue(true);
    }
}
