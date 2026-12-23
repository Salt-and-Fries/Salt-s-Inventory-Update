package com.salts_inventory_update.compat.dire.mixin;

import com.direwolf20.laserio.client.screens.LaserGuiGraphicsChemical;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The chemical graphics variant only ships in the ATM10 release. */
@Pseudo
@Mixin(targets = "com.direwolf20.laserio.client.screens.CardItemScreen", remap = false)
abstract class LaserChemicalPoseMixin {
    @ModifyExpressionValue(method = "render", at = @At(value = "NEW",
            target = "com/direwolf20/laserio/client/screens/LaserGuiGraphicsChemical"), remap = false)
    private LaserGuiGraphicsChemical siu$chemical(LaserGuiGraphicsChemical wrapper, GuiGraphics source) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu)
            wrapper.pose().last().pose().set(source.pose().last().pose());
        return wrapper;
    }
}
