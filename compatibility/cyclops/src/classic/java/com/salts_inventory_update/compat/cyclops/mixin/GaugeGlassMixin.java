package com.salts_inventory_update.compat.cyclops.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Preserve the opacity of the backing plate when glass is rendered into
 * the desktop's transparent framebuffer. Replacing its alpha with that of
 * the overlay causes the subsequent composite to show a white gauge. */
@Pseudo
@Mixin(targets = "org.cyclops.cyclopscore.helper.GuiHelpers", remap = false)
abstract class GaugeGlassMixin {
    @WrapOperation(method = "renderOverlayedFluidTank", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;m_280218_(Lnet/minecraft/resources/ResourceLocation;IIIIII)V")
    }, require = 1, allow = 1)
    private static void siu$drawGauge(GuiGraphics gui, ResourceLocation texture, int x, int y, int u, int v,
                                      int w, int h, Operation<Void> draw) {
        if (!siu$hostedGauge()) {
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

    @Unique
    private static boolean siu$hostedGauge() {
        if (!(Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> screen)) return false;
        var menu = screen.getMenu();
        // Other Cyclops mods can load the shared helper without Integrated Dynamics.
        var type = menu.getClass().getName();
        return (type.equals("org.cyclops.integrateddynamics.inventory.container.ContainerMechanicalDryingBasin")
                || type.equals("org.cyclops.integrateddynamics.inventory.container.ContainerMechanicalSqueezer"))
                && DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu;
    }
}
