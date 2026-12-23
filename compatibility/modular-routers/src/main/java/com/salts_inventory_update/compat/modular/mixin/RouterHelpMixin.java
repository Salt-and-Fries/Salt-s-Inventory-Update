package com.salts_inventory_update.compat.modular.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.modular.RouterHelp;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.desht.modularrouters.client.gui.MouseOverHelp", remap = false)
abstract class RouterHelpMixin {
    @Shadow @Final private AbstractContainerScreen<?> screen;

    @Inject(method = "onMouseOver", at = @At("HEAD"))
    private void siu$reset(@Coerce Object graphics, int x, int y, CallbackInfo ci) {
        if (screen.getMenu() instanceof RouterHelp host) host.siu$popup().begin(x, y);
    }

    @Inject(method = "showPopupBox", at = @At("HEAD"), cancellable = true)
    private static void siu$defer(@Coerce Object graphics, AbstractContainerScreen<?> owner, Font font,
                                  Rect2i region, int border, int background, int foreground, List<?> lines, CallbackInfo ci) {
        // The publisher passes null for the highlight, then repeats with wrapped text.
        if (lines == null || lines.isEmpty()) return;
        var menu = owner.getMenu();
        if (!(menu instanceof RouterHelp host)
                || DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return;
        host.siu$popup().show(region, border, background, foreground, lines);
        ci.cancel();
    }
}
