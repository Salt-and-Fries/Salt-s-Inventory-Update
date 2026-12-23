package com.salts_inventory_update.compat.mekanism.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.mekanism.MachineGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.compat.mekanism.MekanismMachines;
import mekanism.client.gui.GuiMekanism;
import mekanism.common.inventory.container.ModuleTweakerContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "mekanism.client.gui.GuiMekanism", remap = false)
abstract class MachineScreenMixin implements MachineGeometry {
    @Shadow protected abstract @Nullable Slot findSlot(double mouseX, double mouseY);

    // Some captions share a row with real gauges, owner text, mode or sort
    // controls. Omit only the two captions already drawn by the desktop.
    @ModifyExpressionValue(method = {"renderTitleText", "renderTitleTextWithOffset*"}, require = 3,
            at = @At(value = "FIELD", target = "Lmekanism/client/gui/GuiMekanism;title:Lnet/minecraft/network/chat/Component;"))
    private Component siu$title(Component label) {
        return siu$desktopCaption(label);
    }

    @ModifyExpressionValue(method = {"renderInventoryText*", "renderInventoryTextAndOther*"}, require = 2,
            at = @At(value = "FIELD", target = "Lmekanism/client/gui/GuiMekanism;playerInventoryTitle:Lnet/minecraft/network/chat/Component;"))
    private Component siu$inventory(Component label) {
        return siu$desktopCaption(label);
    }

    private Component siu$desktopCaption(Component label) {
        var screen = (GuiMekanism<?>) (Object) this;
        return DesktopNativeRenderTarget.current().isPresent() && MekanismMachines.isRegisteredMachine(screen.getMenu())
                ? Component.empty() : label;
    }

    @Override public int desktopSlotAt(double x, double y) {
        var screen = (GuiMekanism<?>) (Object) this;
        // These cells select a module editor. The native GuiSlot owns presses over the item.
        if (screen.getMenu() instanceof ModuleTweakerContainer) return -1;
        var slot = findSlot(x + screen.getGuiLeft(), y + screen.getGuiTop());
        return slot == null ? -1 : slot.index;
    }
}
