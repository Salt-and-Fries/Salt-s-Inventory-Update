package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** This generation's DrawableFrame already transformed the clip through
 * the GUI pose. Preserve local nesting and let SIU apply its offset once. */
@Pseudo
@Mixin(targets = "tv.soaryn.xycraft.core.ui.widgets.drawable.DrawableFrame", remap = false)
abstract class XyFrameScissor {
    @Redirect(method = "drawPre", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;enableScissor(IIII)V"))
    private void siu$clipFrame(GuiGraphics graphics, int left, int top, int right, int bottom) {
        int dx = DesktopNativeRenderTarget.scissorOffset(true);
        int dy = DesktopNativeRenderTarget.scissorOffset(false);
        graphics.enableScissor(left - dx, top - dy, right - dx, bottom - dy);
    }
}
