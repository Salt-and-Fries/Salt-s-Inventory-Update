package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.DimPanel;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The original button is drawn directly and the controls only become
 * visible at the end of the animation. Retain the intermediate geometry. */
@Pseudo
@Mixin(targets = "edivad.dimstorage.client.screen.pattern.PanelScreen", remap = false)
abstract class DimPanelScreenMixin {
    @Shadow @Final private boolean allowConfig;
    @Shadow private int animationState;

    @Inject(method = {"<init>", "render", "m_88315_", "extractRenderState"}, at = @At("RETURN"))
    private void siu$syncDrawer(CallbackInfo callback) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (menu instanceof DimPanel panel) panel.siu$settingsWidth(allowConfig ? animationState : -1);
    }
}
