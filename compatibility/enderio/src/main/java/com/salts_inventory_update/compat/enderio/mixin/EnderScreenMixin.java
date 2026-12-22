package com.salts_inventory_update.compat.enderio.mixin;

import com.enderio.enderio.client.foundation.widgets.ioconfig.IOConfigOverlay;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.enderio.MachineLayer;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.enderio.core.client.gui.screen.EnderContainerScreen", remap = false)
abstract class EnderScreenMixin {
    @Shadow protected boolean shouldRenderLabels;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void siu$trackLabels(CallbackInfo info) {
        if (((AbstractContainerScreen<?>) (Object) this).getMenu() instanceof MachineLayer host)
            host.siu$trackLabels(() -> shouldRenderLabels);
    }

    @Inject(method = "addOverlayRenderable", at = @At("RETURN"))
    private void siu$trackPanel(int layer, Renderable widget, CallbackInfoReturnable<Renderable> result) {
        var screen = (AbstractContainerScreen<?>) (Object) this;
        if (widget instanceof IOConfigOverlay io && screen.getMenu() instanceof MachineLayer host) {
            var panel = new DesktopWindowBounds(io.getX() - screen.getGuiLeft(), io.getY() - screen.getGuiTop(),
                    io.getWidth(), io.getHeight());
            host.siu$setPanel(() -> io.visible ? panel : null);
        }
    }
}
