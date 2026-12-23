package com.salts_inventory_update.compat.mekanism.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Mekanism measures overflow labels from the pose, already in framebuffer coordinates. */
@Pseudo
@Mixin(targets = "mekanism.client.render.IFancyFontRenderer", remap = false)
interface MachineTextMixin {
    @Redirect(method = "prepScrollingString", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;enableScissor(IIII)V"))
    private static void siu$clipText(GuiGraphics graphics, int left, int top, int right, int bottom) {
        int dx = DesktopNativeRenderTarget.scissorOffset(true);
        int dy = DesktopNativeRenderTarget.scissorOffset(false);
        graphics.enableScissor(left - dx, top - dy, right - dx, bottom - dy);
    }
}
