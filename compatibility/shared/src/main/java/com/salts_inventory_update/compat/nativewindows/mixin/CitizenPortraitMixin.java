package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.nativewindows.CitizenWindow;
import java.util.Optional;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(targets = "com.minecolonies.core.client.gui.containers.WindowCitizenInventory", remap = false)
abstract class CitizenPortraitMixin {
    @WrapOperation(method = {"renderBg", "m_7286_"}, at = @At(value = "INVOKE", target =
            "Lcom/minecolonies/core/client/gui/containers/WindowCitizenInventory;renderEntityInInventoryFollowsMouse"
            + "(Lnet/minecraft/client/gui/GuiGraphics;IIIFFLjava/util/Optional;)V"), remap = false)
    private void siu$drawCitizen(@Coerce Object graphics, int x, int y, int scale, float dx, float dy,
            Optional<? extends Entity> citizen, Operation<Void> render) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (citizen.isEmpty() || DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) {
            render.call(graphics, x, y, scale, dx, dy, citizen);
            return;
        }
        CitizenWindow.drawPortrait(citizen.get(), () -> render.call(graphics, x, y, scale, dx, dy, citizen));
    }
}
