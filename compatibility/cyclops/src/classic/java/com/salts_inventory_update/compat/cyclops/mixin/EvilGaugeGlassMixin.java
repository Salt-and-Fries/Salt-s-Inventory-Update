package com.salts_inventory_update.compat.cyclops.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.cyclops.GaugeGlass;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** EvilCraft draws its glass directly instead of using the Cyclops Core helper. */
@Pseudo
@Mixin(targets = "org.cyclops.evilcraft.core.client.gui.container.ContainerScreenContainerTankInventory", remap = false)
abstract class EvilGaugeGlassMixin {
    @WrapOperation(method = "drawTank", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;m_280218_(Lnet/minecraft/resources/ResourceLocation;IIIIII)V")
    }, require = 1, allow = 1)
    private void siu$drawGauge(GuiGraphics gui, ResourceLocation texture, int x, int y, int u, int v,
                               int w, int h, Operation<Void> draw) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        boolean hosted = DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu;
        GaugeGlass.draw(hosted, gui, texture, x, y, u, v, w, h, draw);
    }
}
