package com.salts_inventory_update.compat.modular.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import me.desht.modularrouters.client.gui.IMouseOverHelpProvider;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Embedded screens never reach the top-level ScreenEvent.Render.Foreground.
 * Use the same translated pose at the end of the module's labels pass. */
@Pseudo
@Mixin(targets = "me.desht.modularrouters.client.gui.module.ModuleScreen", remap = false)
abstract class HostedHelpMixin {
    @Inject(method = "extractLabels", at = @At("TAIL"))
    private void siu$hostedHelp(GuiGraphicsExtractor gui, int mouseX, int mouseY, CallbackInfo ci) {
        var screen = (AbstractContainerScreen<?>) (Object) this;
        var menu = screen.getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return;
        var provider = (IMouseOverHelpProvider) this;
        ((RouterHelpAccess) provider.getMouseOverHelp()).siu$drawHelp(gui, mouseX, mouseY);
    }
}
