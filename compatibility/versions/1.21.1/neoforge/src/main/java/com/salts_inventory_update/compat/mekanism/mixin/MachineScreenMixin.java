package com.salts_inventory_update.compat.mekanism.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.compat.mekanism.MekanismMachines;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.ArrayList;
import java.util.List;
import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.GuiInsetElement;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.client.gui.element.tab.GuiHeatTab;
import mekanism.client.gui.element.tab.GuiWarningTab;
import mekanism.client.gui.element.window.GuiWindow;
import mekanism.common.inventory.container.IGUIWindow;
import mekanism.common.inventory.container.ModuleTweakerContainer;
import mekanism.common.inventory.container.slot.IVirtualSlot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "mekanism.client.gui.GuiMekanism", remap = false)
abstract class MachineScreenMixin implements DesktopNativeSlotGeometry {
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

    private static DesktopWindowBounds siu$bounds(GuiWindow panel) {
        return new DesktopWindowBounds(panel.getRelativeX(), panel.getRelativeY(), panel.getWidth(), panel.getHeight());
    }

    @Override public List<DesktopNativeView.Widget> prepareDesktopPanels() {
        var screen = (GuiMekanism<?>) (Object) this;
        // Panels can be wider than their parent. Capture tabs just beyond
        // their shadow so each rail has complete pixels and a matching hit
        // target even when a panel is pinned, dragged or closed.
        int width = screen.getXSize();
        int left = 0, right = width;
        for (var panel : screen.getWindows()) {
            if (!panel.visible) continue;
            left = Math.min(left, panel.getRelativeX() - 4);
            right = Math.max(right, panel.getRelativeRight() + 4);
        }
        for (var widget : screen.children()) {
            if (!(widget instanceof GuiElement tab) || !(tab instanceof GuiInsetElement<?>
                    || tab instanceof GuiEnergyTab || tab instanceof GuiHeatTab || tab instanceof GuiWarningTab)) continue;
            int shift;
            if (tab.getRelativeRight() <= 0) shift = left - tab.getRelativeRight();
            else if (tab.getRelativeX() >= width) shift = right - tab.getRelativeX();
            else continue;
            if (shift != 0) tab.move(shift, 0);
        }
        if (screen.getWindows().isEmpty()) return List.of();
        var panels = new ArrayList<DesktopNativeView.Widget>();
        for (var it = screen.getWindowsDescendingIterator(); it.hasNext();) {
            var panel = it.next();
            panels.add(new DesktopNativeView.Widget("mek-window-" + panels.size(), panel.getClass().getName(),
                    panel.getMessage().copy(), siu$bounds(panel), panel.visible, panel.active));
        }
        return panels;
    }

    @Override public @Nullable DesktopWindowBounds desktopSlotBounds(int id, DesktopWindowBounds original) {
        var screen = (GuiMekanism<?>) (Object) this;
        IGUIWindow owner = null;
        var cell = original;
        if (screen.getMenu().getSlot(id) instanceof IVirtualSlot slot) {
            owner = slot.getLinkedWindow();
            if (owner == null && slot.getActualX() == 0 && slot.getActualY() == 0) return null;
            cell = new DesktopWindowBounds(slot.getActualX() - 1, slot.getActualY() - 1, 18, 18);
        }
        // The native window stack is front first. Never project a covered
        // stack on top of a panel, or revive stale suppliers after close.
        for (var window : screen.getWindows()) {
            if (owner == window) return cell;
            if (window.visible && DesktopNativeRegion.intersects(siu$bounds(window), cell)) return null;
        }
        return owner == null ? cell : null;
    }

    @Override public int desktopSlotAt(double x, double y) {
        var screen = (GuiMekanism<?>) (Object) this;
        // These cells select a module editor. The native GuiSlot owns presses over the item.
        if (screen.getMenu() instanceof ModuleTweakerContainer) return -1;
        var slot = findSlot(x + screen.getGuiLeft(), y + screen.getGuiTop());
        return slot == null ? -1 : slot.index;
    }
}
