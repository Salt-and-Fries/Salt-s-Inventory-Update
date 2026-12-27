package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import com.salts_inventory_update.compat.nativewindows.NativeScissor;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** Target only the legacy raw OpenGL draws in the attachment screen. */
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
        return NativeScissor.pixels(target, tab.getX() + 4, tab.getY() + 4, tab.getWidth() - 8, tab.getHeight() - 8);
    }

    // Both legacy versions draw the still sprite directly over an opaque well.
    // Preserve the well's alpha so the final composite does not add the background again.
    @WrapOperation(method = {"renderSlot", "method_2385"}, require = 1, allow = 1,
            at = @At(value = "INVOKE", target =
                    "Ldev/technici4n/moderndynamics/client/screen/FluidAttachedIoScreen;drawFluidInGui"))
    private void siu$fluid(@Coerce Object graphics, @Coerce Object fluid, int x, int y, Operation<Void> draw) {
        LegacyFluidLayer.cutout(draw, graphics, fluid, x, y);
    }
}
