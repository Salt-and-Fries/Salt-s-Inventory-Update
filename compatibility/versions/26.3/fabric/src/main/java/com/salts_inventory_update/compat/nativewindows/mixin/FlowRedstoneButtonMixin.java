package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Modern Dynamics 26.3.1's tab listener still compares against GLFW left (0).
 * Only translate its comparison. Keep SDL events intact for the other buttons,
 * focus dispatch, dragging and release.
 */
@Pseudo
@Mixin(targets = "dev.technici4n.moderndynamics.client.screen.AttachedIoScreen$RedstoneTabOpenCloseHandler",
        remap = false)
abstract class FlowRedstoneButtonMixin {
    @ModifyExpressionValue(method = "mouseClicked", require = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/input/MouseButtonEvent;button()I", remap = false))
    private int siu$tabButton(int button) {
        return button == InputConstants.MOUSE_BUTTON_LEFT ? 0 : -1;
    }
}
