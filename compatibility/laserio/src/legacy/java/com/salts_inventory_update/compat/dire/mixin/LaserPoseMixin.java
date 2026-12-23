package com.salts_inventory_update.compat.dire.mixin;

import com.direwolf20.laserio.client.screens.LaserGuiGraphics;
import com.direwolf20.laserio.client.screens.LaserGuiGraphicsFluid;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** New 1.x graphics wrappers share vertex buffers but start with an identity
 * pose. Preserve the native capture's translation as well as custom item art. */
@Pseudo
@Mixin(targets = {
        "com.direwolf20.laserio.client.screens.CardItemScreen",
        "com.direwolf20.laserio.client.screens.FilterCountScreen",
        "com.direwolf20.laserio.client.screens.FilterTagScreen"
}, remap = false)
abstract class LaserPoseMixin {
    @ModifyExpressionValue(method = {"render", "m_88315_"}, at = @At(value = "NEW",
            target = "com/direwolf20/laserio/client/screens/LaserGuiGraphics"), remap = false)
    private LaserGuiGraphics siu$items(LaserGuiGraphics wrapper, GuiGraphics source) {
        siu$inherit(wrapper, source);
        return wrapper;
    }

    // Only CardItemScreen has the alternate fluid renderer.
    @ModifyExpressionValue(method = {"render", "m_88315_"}, at = @At(value = "NEW",
            target = "com/direwolf20/laserio/client/screens/LaserGuiGraphicsFluid"), remap = false, require = 0)
    private LaserGuiGraphicsFluid siu$fluids(LaserGuiGraphicsFluid wrapper, GuiGraphics source) {
        siu$inherit(wrapper, source);
        return wrapper;
    }

    @Unique private void siu$inherit(GuiGraphics wrapper, GuiGraphics source) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu)
            wrapper.pose().last().pose().set(source.pose().last().pose());
    }
}
