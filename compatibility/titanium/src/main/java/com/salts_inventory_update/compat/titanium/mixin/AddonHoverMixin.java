package com.salts_inventory_update.compat.titanium.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Titanium 4.0.19 offsets absolute pointer coordinates against the active container. */
@Pseudo
@Mixin(targets = {
    "com.hrznstudio.titanium.client.screen.addon.BasicScreenAddon"
}, remap = false)
abstract class AddonHoverMixin {
    @ModifyExpressionValue(method = {"isMouseOver"}, remap = false, require = 1, at = {
        @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;screen:Lnet/minecraft/client/gui/screens/Screen;")
    })
    private Screen siu$addonOwner(Screen current) {
        var parent = DesktopNativeWidgetInput.hostedScreenFor((GuiEventListener) (Object) this);
        return parent != null ? parent : current;
    }
}
