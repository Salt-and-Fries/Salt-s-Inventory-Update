package com.salts_inventory_update.compat.titanium.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The NeoForge donation button uses the active container origin for hit testing. */
@Pseudo
@Mixin(targets = {
    "com.buuz135.industrial.gui.component.DonationGuiAddon"
}, remap = false)
abstract class DonationInputMixin {
    @ModifyExpressionValue(method = {"mouseClicked"}, remap = false, require = 1, at = {
        @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;screen:Lnet/minecraft/client/gui/screens/Screen;")
    })
    private Screen siu$addonOwner(Screen current) {
        var parent = DesktopNativeWidgetInput.hostedScreenFor((GuiEventListener) (Object) this);
        return parent != null ? parent : current;
    }
}
