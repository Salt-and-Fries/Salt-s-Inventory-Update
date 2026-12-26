package com.salts_inventory_update.compat.cyclops.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Older widgets draw selection quads directly with the tessellator, bypassing
 * the translated GUI pose. Never mutate the text area's cached line rectangles. */
@Pseudo
@Mixin(targets = "org.cyclops.integratedscripting.client.gui.component.input.WidgetTextArea", remap = false)
abstract class ScriptHighlightMixin {
    @ModifyExpressionValue(method = "renderHighlight", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Rect2i;getX()I"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Rect2i;m_110085_()I")
    }, require = 1, remap = false)
    private int siu$selectionX(int x) {
        return x + DesktopNativeRenderTarget.scissorOffset(true);
    }

    @ModifyExpressionValue(method = "renderHighlight", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Rect2i;getY()I"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Rect2i;m_110086_()I")
    }, require = 1, remap = false)
    private int siu$selectionY(int y) {
        return y + DesktopNativeRenderTarget.scissorOffset(false);
    }
}
