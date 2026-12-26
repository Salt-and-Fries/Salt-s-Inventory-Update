package com.salts_inventory_update.compat.cyclops.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.cyclops.GaugeGlass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "org.cyclops.cyclopscore.helper.GuiHelpers", remap = false)
abstract class GaugeGlassMixin {
    @WrapOperation(method = "renderOverlayedFluidTank", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;m_280218_(Lnet/minecraft/resources/ResourceLocation;IIIIII)V")
    }, require = 1, allow = 1)
    private static void siu$drawGauge(GuiGraphics gui, ResourceLocation texture, int x, int y, int u, int v,
                                      int w, int h, Operation<Void> draw) {
        GaugeGlass.draw(siu$hostedGauge(), gui, texture, x, y, u, v, w, h, draw);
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
