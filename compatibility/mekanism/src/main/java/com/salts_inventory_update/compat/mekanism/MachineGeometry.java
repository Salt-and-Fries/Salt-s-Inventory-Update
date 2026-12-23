package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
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
import mekanism.common.inventory.container.slot.IVirtualSlot;
import org.jspecify.annotations.Nullable;

/** Project the publisher's window stack and virtual cells, including dragged and pinned panels. */
public interface MachineGeometry extends DesktopNativeSlotGeometry {
    private static DesktopWindowBounds siu$bounds(GuiWindow panel) {
        return new DesktopWindowBounds(panel.getRelativeX(), panel.getRelativeY(), panel.getWidth(), panel.getHeight());
    }

    @Override default List<DesktopNativeView.Widget> prepareDesktopPanels() {
        var screen = (GuiMekanism<?>) this;
        // Panels can be wider than their parent. Capture tabs just beyond
        // their shadow so each rail has complete pixels and a matching hit
        // target even when a panel is pinned, dragged or closed.
        int width = screen.getXSize();
        int left = 0, right = width;
        for (var panel : screen.getWindows()) {
            if (!panel.visible) continue;
            left = Math.min(left, panel.getRelativeX() - 4);
            right = Math.max(right, panel.getRelativeX() + panel.getWidth() + 4);
        }
        for (var widget : screen.children()) {
            if (!(widget instanceof GuiElement tab) || !(tab instanceof GuiInsetElement<?>
                    || tab instanceof GuiEnergyTab || tab instanceof GuiHeatTab || tab instanceof GuiWarningTab)) continue;
            int shift;
            if ((tab.getRelativeX() + tab.getWidth()) <= 0) shift = left - (tab.getRelativeX() + tab.getWidth());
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

    @Override default @Nullable DesktopWindowBounds desktopSlotBounds(int id, DesktopWindowBounds original) {
        var screen = (GuiMekanism<?>) this;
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

}
