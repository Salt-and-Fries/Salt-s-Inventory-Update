package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.SolderingWindow;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"commoble.morered.client.SolderingScreen$RecipeButton",
        "net.commoble.morered.client.SolderingScreen$RecipeButton"}, remap = false)
abstract class SolderingButtonMixin {
    // This is the callback that still owns the original screen. The static
    // packet sender receives only the menu and predicts a local craft.
    @Inject(method = "lambda$new$0", at = @At("HEAD"), cancellable = true, require = 1)
    private static void siu$select(@Coerce AbstractContainerScreen<?> owner, @Coerce Object recipe,
                                   Button button, CallbackInfo callback) {
        if (SolderingWindow.select(owner, recipe)) callback.cancel();
    }
}
