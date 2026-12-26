package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Team Chisel 26.3.0.3 tests for GLFW left (0) before sending its template packet.
 * Translate only that comparison. The search field and other widgets need SDL events. */
@Pseudo
@Mixin(targets = "io.github.chiselteam.chisel.client.gui.AutoChiselScreen", remap = false)
abstract class AutoChiselButtonMixin {
    @ModifyExpressionValue(method = "mouseClicked", require = 1, allow = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/input/MouseButtonEvent;button()I", remap = false))
    private int siu$templateButton(int button) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return button;
        return button == InputConstants.MOUSE_BUTTON_LEFT ? 0 : -1;
    }
}
