package com.salts_inventory_update.compat.dire.mixin;

import com.direwolf20.buildinggadgets2.util.datatypes.StatePos;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.compat.dire.TemplateProjection;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Translate both the preview and the final viewport restore into the current capture. */
@Pseudo
@Mixin(targets = "com.direwolf20.buildinggadgets2.client.screen.TemplateManagerGUI", remap = false)
abstract class GadgetViewportMixin {
    @Shadow private float panX;
    @Shadow private float panY;
    @Shadow private float zoom;

    @WrapOperation(method = "renderPanel", require = 2, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;viewport(IIII)V"))
    private void siu$captureViewport(int x, int y, int w, int h, Operation<Void> viewport) {
        var target = DesktopNativeRenderTarget.current().orElse(null);
        if (target == null) {
            viewport.call(x, y, w, h);
            return;
        }
        var screen = Minecraft.getInstance().getWindow();
        if (x == 0 && y == 0 && w == screen.getWidth() && h == screen.getHeight()) {
            viewport.call(0, 0, target.pixelWidth(), target.pixelHeight());
            return;
        }
        var area = TemplateProjection.panel(target, screen.getHeight(), screen.getGuiScale(),
                DesktopNativeRenderTarget.scissorOffset(true), DesktopNativeRenderTarget.scissorOffset(false),
                x, y, w, h);
        viewport.call(area.x(), area.y(), area.width(), area.height());
    }

    @Inject(method = "drawRenderScreen", at = @At("HEAD"))
    private void siu$frameFlatDesign(PoseStack pose, Player player, ArrayList<StatePos> blocks, CallbackInfo ci) {
        if (blocks.isEmpty() || DesktopNativeRenderTarget.current().isEmpty()) return;
        TemplateProjection.frame(pose.last().pose(), blocks.get(0).pos, blocks.get(blocks.size() - 1).pos,
                panX, panY, zoom);
    }
}
