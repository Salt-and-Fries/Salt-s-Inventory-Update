package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** TemPad commits its lock packet only from onClose. A desktop window can
 * disappear without that callback, e.g. by closing the whole workspace. */
@Pseudo
@Mixin(targets = "earth.terrarium.tempad.client.screen.MetronomeScreen", remap = false)
abstract class MetronomeScreenMixin {
    @Unique private boolean salts$committingLock;

    @Unique private static boolean salts$hosted(AbstractContainerScreen<?> view) {
        var menu = view.getMenu();
        return DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu;
    }

    @Inject(method = "renderLabels", at = @At("HEAD"), cancellable = true)
    private void salts$desktopTitles(GuiGraphics graphics, int x, int y, CallbackInfo callback) {
        if (salts$hosted((AbstractContainerScreen<?>) (Object) this)) callback.cancel();
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void salts$oneCloseButton(CallbackInfo callback) {
        var view = (AbstractContainerScreen<?>) (Object) this;
        if (!salts$hosted(view)) return;
        for (var child : view.children()) {
            if (child instanceof AbstractWidget widget && widget.getX() == (view.width - 211) / 2 + 174
                    && widget.getWidth() == 11) widget.visible = false;
        }
    }

    @Inject(method = "init$lambda$2$lambda$1", at = @At("TAIL"))
    private static void salts$persistLock(@Coerce Object owner, CallbackInfo callback) {
        var view = (AbstractContainerScreen<?>) owner;
        if (!salts$hosted(view)) return;
        var self = (MetronomeScreenMixin) owner;
        self.salts$committingLock = true;
        try {
            view.onClose();
        } finally {
            self.salts$committingLock = false;
        }
    }

    // Keep the original packet, its position and the publisher's ownership
    // check. Only omit the parent screen teardown during this one callback.
    @WrapWithCondition(method = "onClose", at = @At(value = "INVOKE",
            target = "Lcom/teamresourceful/resourcefullib/client/screens/AbstractContainerCursorScreen;onClose()V"))
    private boolean salts$closeScreen(@Coerce Object screen) {
        return !salts$committingLock;
    }
}
