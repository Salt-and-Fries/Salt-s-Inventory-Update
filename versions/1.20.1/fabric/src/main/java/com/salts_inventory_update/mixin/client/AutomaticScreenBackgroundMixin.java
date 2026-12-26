package com.salts_inventory_update.mixin.client;

import com.salts_inventory_update.client.automatic.AutomaticNativeScope;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class AutomaticScreenBackgroundMixin implements com.salts_inventory_update.integration.DesktopClientEvents.WidgetAccess {
    @org.spongepowered.asm.mixin.Shadow
    protected abstract void removeWidget(net.minecraft.client.gui.components.events.GuiEventListener widget);

    @Override public void salts_inventory_update$removeDetachedWidget(net.minecraft.client.gui.components.events.GuiEventListener widget) {
        removeWidget(widget);
    }

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$noWholeScreenDim(GuiGraphics graphics, CallbackInfo ci) {
        if (AutomaticNativeScope.owns(this)) ci.cancel();
    }
}
