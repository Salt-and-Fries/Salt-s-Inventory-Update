package com.salts_inventory_update.compat.steves.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import vswe.stevescarts.client.guis.GuiHelper;

/** GuiMinecart emits raw tessellator vertices and computes a bottom-origin
 * scissor. Neither sees the pose that places text and real inventory slots. */
@Pseudo
@Mixin(targets = "vswe.stevescarts.client.guis.GuiMinecart", remap = false)
abstract class CartRenderingMixin {
    @ModifyVariable(method = "drawTexturedModalRect", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int siu$quadX(int x) {
        return x + DesktopNativeRenderTarget.scissorOffset(true);
    }

    @ModifyVariable(method = "drawTexturedModalRect", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int siu$quadY(int y) {
        return y + DesktopNativeRenderTarget.scissorOffset(false);
    }

    @WrapOperation(method = "pushScissor", at = @At(value = "INVOKE",
            target = "Lvswe/stevescarts/client/guis/GuiHelper;pushGuiScissor(Lnet/minecraft/client/Minecraft;DDDDII)V"))
    private void siu$moduleClip(Minecraft mc, double x, double y, double width, double height,
            int screenWidth, int screenHeight, Operation<Void> original) {
        var target = DesktopNativeRenderTarget.current().orElse(null);
        if (target == null) {
            original.call(mc, x, y, width, height, screenWidth, screenHeight);
            return;
        }
        double scale = target.guiScale();
        int left = (int) Math.floor((x + DesktopNativeRenderTarget.scissorOffset(true)) * scale);
        int bottom = target.pixelHeight()
                - (int) Math.ceil((y + DesktopNativeRenderTarget.scissorOffset(false) + height) * scale);
        GuiHelper.pushScissor(mc, left, bottom, (int) Math.ceil(width * scale), (int) Math.ceil(height * scale));
    }
}
