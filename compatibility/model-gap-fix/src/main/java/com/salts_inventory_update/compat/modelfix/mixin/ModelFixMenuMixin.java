package com.salts_inventory_update.compat.modelfix.mixin;

import com.salts_inventory_update.compat.modelfix.ModelFixEditor;
import net.mehvahdjukaar.modelfix.ModelFix;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ModelFix.class, remap = false)
abstract class ModelFixMenuMixin {
    // The 1.15 Mod Menu entry returns null when its legacy YACL 2 API is absent.
    @Inject(method = "makeScreen", at = @At("RETURN"), cancellable = true)
    private static void siu$settings(Screen parent, CallbackInfoReturnable<Screen> result) {
        if (result.getReturnValue() == null) result.setReturnValue(ModelFixEditor.open(parent));
    }
}
