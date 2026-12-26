package com.salts_inventory_update.compat.cyclops;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Preserve the opacity of the backing plate when glass is rendered into
 * the desktop's transparent framebuffer. Replacing its alpha with that of
 * the overlay causes the subsequent composite to show a white gauge. */
public final class GaugeGlass {
    private GaugeGlass() {}

    public static void draw(boolean hosted, GuiGraphics gui, ResourceLocation texture, int x, int y, int u, int v,
                            int w, int h, Operation<Void> draw) {
        if (!hosted) {
            draw.call(gui, texture, x, y, u, v, w, h);
            return;
        }
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        try {
            draw.call(gui, texture, x, y, u, v, w, h);
        } finally {
            RenderSystem.defaultBlendFunc();
        }
    }
}
