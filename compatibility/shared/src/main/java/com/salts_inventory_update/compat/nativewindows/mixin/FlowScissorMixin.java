package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** The legacy tab and all three mode buttons share one raw OpenGL scissor. */
@Pseudo
@Mixin(targets = "dev.technici4n.moderndynamics.client.screen.AttachedIoScreen", remap = false)
abstract class FlowScissorMixin {
    @Shadow private Rect2i redstoneTabRect;

    @ModifyReturnValue(method = "getRedstoneTabScissorRect", at = @At("RETURN"))
    private Rect2i siu$clipFlyout(Rect2i original) {
        var target = DesktopNativeRenderTarget.current().orElse(null);
        if (target == null) return original;
        // Preserve the native four-pixel bezel and animation, using the
        // captured panel's origin and bottom edge instead of the game window.
        var tab = redstoneTabRect;
        int left = tab.getX() + DesktopNativeRenderTarget.scissorOffset(true) + 4;
        int bottom = tab.getY() + DesktopNativeRenderTarget.scissorOffset(false) + tab.getHeight() - 4;
        double scale = target.guiScale();
        return new Rect2i((int) Math.floor(left * scale), (int) Math.floor(target.pixelHeight() - bottom * scale),
                (int) Math.ceil((tab.getWidth() - 8) * scale), (int) Math.ceil((tab.getHeight() - 8) * scale));
    }
}
