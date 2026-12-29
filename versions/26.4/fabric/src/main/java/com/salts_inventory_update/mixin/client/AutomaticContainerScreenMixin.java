package com.salts_inventory_update.mixin.client;

import com.salts_inventory_update.client.automatic.AutomaticNativeScope;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AbstractContainerScreen.class, priority = 2000)
public abstract class AutomaticContainerScreenMixin {
    @Inject(method = "removed", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$retainNativeMenu(CallbackInfo ci) {
        // A presentation switch must not run menu.removed(), which clears crafting inputs.
        if (com.salts_inventory_update.client.NativeContainerView.owns(this)) ci.cancel();
    }

    @Inject(method = "onClose", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$returnFromNative(CallbackInfo ci) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (com.salts_inventory_update.client.NativeContainerView.isActive(mc)) {
            com.salts_inventory_update.client.NativeContainerView.restore(mc); ci.cancel();
        }
    }
    @Inject(method = {"extractLabels", "extractCarriedItem", "slotClicked"}, at = @At("HEAD"), cancellable = true)
    private void salts$workspaceOwnsPresentation(CallbackInfo ci) {
        if (AutomaticNativeScope.owns(this)) ci.cancel();
    }
}
