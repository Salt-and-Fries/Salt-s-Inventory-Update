package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "wile.redstonepen.blocks.ControlBox$ControlBoxUiContainer", remap = false)
abstract class ControlBoxPollingMixin {
    @Inject(method = "onGuiAction(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    private void siu$poll(String action, CallbackInfo ci) {
        var menu = (AbstractContainerMenu) (Object) this;
        if ((action.equals("servervalues") || action.equals("serverdata"))
                && DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu) ci.cancel();
    }
}
