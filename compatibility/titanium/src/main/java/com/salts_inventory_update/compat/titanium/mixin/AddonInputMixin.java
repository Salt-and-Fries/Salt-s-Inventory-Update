package com.salts_inventory_update.compat.titanium.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Resolve container-local clicks and tooltips without changing the player's current screen. */
@Pseudo
@Mixin(targets = {
    "com.hrznstudio.titanium.client.screen.addon.BasicButtonAddon",
    "com.hrznstudio.titanium.client.screen.addon.FacingHandlerScreenAddon",
    "com.hrznstudio.titanium.client.screen.addon.FacingHandlerScreenAddon$1",
    "com.hrznstudio.titanium.client.screen.addon.TankScreenAddon",
    "com.hrznstudio.titanium.client.screen.addon.ItemstackFilterScreenAddon",
    "com.buuz135.sushigocrafting.client.gui.FoodTypeSelectionButtonAddon",
    "com.buuz135.sushigocrafting.client.gui.RollerCraftButtonAddon",
    "com.buuz135.sushigocrafting.client.gui.RollerWeightSelectorButtonComponent",
    "com.buuz135.industrial.gui.component.BigItemGuiAddon",
    "com.buuz135.industrial.gui.component.ItemGuiAddon",
    "com.buuz135.industrial.gui.component.SlotDefinitionGuiAddon",
    "com.buuz135.transfer_labels.gui.filter.ItemFilterScreenAddon",
    "com.buuz135.transfer_labels.gui.filter.FluidFilterScreenAddon",
    "com.buuz135.transfer_labels.gui.ScrollableScreenAddon"
}, remap = false)
abstract class AddonInputMixin {
    @ModifyExpressionValue(method = {"mouseClicked", "m_6375_", "getTooltipLines", "mouseScrolled"}, remap = false, require = 1, at = {
        @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;screen:Lnet/minecraft/client/gui/screens/Screen;"),
        @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;f_91080_:Lnet/minecraft/client/gui/screens/Screen;")
    })
    private Screen siu$addonOwner(Screen current) {
        var parent = DesktopNativeWidgetInput.hostedScreenFor((GuiEventListener) (Object) this);
        return parent != null ? parent : current;
    }
}
