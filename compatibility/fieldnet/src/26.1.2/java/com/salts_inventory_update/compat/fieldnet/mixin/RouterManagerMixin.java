package com.salts_inventory_update.compat.fieldnet.mixin;

import com.benbenlaw.routers.screen.RouterManagerScreen;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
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

    // Move only the duplicate chart heading into the window chrome. Preserve the
    // remaining strings, including the router count, pan hint, legend and nodes.
    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"))
    private boolean siu$chartHeading(GuiGraphicsExtractor graphics, Font font, Component label,
                                     int x, int y, int color, boolean shadow) {
        var menu = ((RouterManagerScreen) (Object) this).getMenu();
        return DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu;
    }
}
