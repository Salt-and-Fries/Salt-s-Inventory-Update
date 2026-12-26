package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Supplementaries sends yaw, pitch and power in onClose. A desktop X or Close All
 * removes only this presentation, with the session still live for its final updates. */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.supplementaries.client.screens.CannonScreen", remap = false)
abstract class CannonSettingsMixin {
    @Unique private boolean siu$submitted;
    @Unique private boolean siu$savingCannon;

    @Inject(method = {"onClose", "method_25419", "m_7379_"}, at = @At("HEAD"), require = 1)
    private void siu$nativeCannonClose(CallbackInfo ci) {
        // The maneuver button can invoke the publisher's close before desktop teardown.
        siu$submitted = true;
    }

    @Inject(method = {"removed", "method_25432", "m_7861_"}, at = @At("HEAD"), require = 1)
    private void siu$saveCannon(CallbackInfo ci) {
        if (siu$submitted) return;
        var view = (AbstractContainerScreen<?>) (Object) this;
        var menu = view.getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return;
        siu$savingCannon = true;
        try {
            view.onClose();
        } finally {
            siu$savingCannon = false;
        }
    }

    // On a desktop flush the vanilla parent would close the entire workspace.
    @WrapWithCondition(method = {"onClose", "method_25419", "m_7379_"}, at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;onClose()V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;m_7379_()V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/class_465;method_25419()V")}, require = 1)
    private boolean siu$closeNormally(@Coerce Object screen) {
        return !siu$savingCannon;
    }
}
