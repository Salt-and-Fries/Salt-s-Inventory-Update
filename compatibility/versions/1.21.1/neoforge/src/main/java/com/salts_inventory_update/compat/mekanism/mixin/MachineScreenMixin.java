package com.salts_inventory_update.compat.mekanism.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.mekanism.MachineGeometry;
import com.salts_inventory_update.compat.mekanism.MachinePanels;
import com.salts_inventory_update.compat.mekanism.MekanismMachines;
import java.util.List;
import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.element.window.GuiWindow;
import mekanism.common.inventory.container.ModuleTweakerContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "mekanism.client.gui.GuiMekanism", remap = false)
abstract class MachineScreenMixin implements MachineGeometry {
    @Shadow protected abstract @Nullable Slot findSlot(double mouseX, double mouseY);
    @Unique private @Nullable MachinePanels siu$panels;

    @Override public List<DesktopNativeView.Widget> prepareDesktopPanels() {
        if (siu$panels == null) siu$panels = new MachinePanels();
        siu$panels.prepare((GuiMekanism<?>) (Object) this);
        return List.of();
    }

    @Override public List<DesktopNativeRegion> desktopPopupRegions(DesktopWindowContext<?, ?> context, DesktopNativeLayout parent) {
        return siu$panels == null ? List.of() : siu$panels.regions((GuiMekanism<?>) (Object) this, context, parent);
    }

    @Inject(method = "removeWindow", at = @At("HEAD"))
    private void siu$restorePosition(GuiWindow panel, CallbackInfo info) {
        if (siu$panels != null) siu$panels.removing(panel);
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void siu$dragPanel(double x, double y, int button, double dx, double dy, CallbackInfoReturnable<Boolean> info) {
        var screen = (GuiMekanism<?>) (Object) this;
        if (siu$panels != null && button == 0 && screen.isDragging()
                && screen.getFocused() instanceof GuiWindow window && siu$panels.drag(window, dx, dy)) {
            info.setReturnValue(true);
        }
    }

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
