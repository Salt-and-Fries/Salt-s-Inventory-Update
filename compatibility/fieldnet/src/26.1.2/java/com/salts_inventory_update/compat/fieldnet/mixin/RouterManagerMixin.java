package com.salts_inventory_update.compat.fieldnet.mixin;

import com.benbenlaw.routers.screen.RouterManagerScreen;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.benbenlaw.routers.screen.RouterManagerScreen", remap = false)
abstract class RouterManagerMixin {
    @Inject(method = "requestSnapshot", at = @At("HEAD"), cancellable = true)
    private void siu$sessionChart(CallbackInfo ci) {
        var menu = ((RouterManagerScreen) (Object) this).getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu) ci.cancel();
    }
}
