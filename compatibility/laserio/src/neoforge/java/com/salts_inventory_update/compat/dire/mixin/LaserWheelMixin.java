package com.salts_inventory_update.compat.dire.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.nativewindows.LaserWindows;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** NeoForge has two wheel axes. The original screens still read the first one. */
@Pseudo
@Mixin(targets = {
        "com.direwolf20.laserio.client.screens.CardItemScreen",
        "com.direwolf20.laserio.client.screens.FilterCountScreen",
        "com.direwolf20.laserio.client.screens.FilterTagScreen",
        "com.direwolf20.laserio.client.screens.FilterNBTScreen",
        "com.direwolf20.laserio.client.screens.LaserNodeSettingsScreen"
}, remap = false)
abstract class LaserWheelMixin {
    @ModifyVariable(method = "mouseScrolled(DDDD)Z", at = @At("HEAD"), argsOnly = true, index = 5)
    private double siu$wheel(double axis, double x, double y, double horizontal, double vertical) {
        if (vertical == 0 || Minecraft.getInstance().screen == (Object) this) return axis;
        if ((Object) this instanceof AbstractContainerScreen<?> screen) {
            var menu = screen.getMenu();
            return DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu
                    ? Math.signum(vertical) : axis;
        }
        if ((Object) this instanceof LaserWindows.Settings settings) {
            var menu = settings.siu$nodeMenu();
            if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu) return vertical;
        }
        return axis;
    }
}
