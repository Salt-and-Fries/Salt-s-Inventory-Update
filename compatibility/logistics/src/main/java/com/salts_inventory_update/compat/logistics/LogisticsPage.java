package com.salts_inventory_update.compat.logistics;

import com.salts_inventory_update.api.client.desktop.DesktopNativeModal;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;

/** The detail and NBT editors can replace the entire grid and resize beyond
 * the initial container image. Keep the original panel and hide its old wells. */
public interface LogisticsPage extends DesktopNativeModal, DesktopNativeSlotGeometry {
    String ID = "logistics/detail";

    @Override default List<DesktopNativeView.Widget> prepareDesktopPanels() {
        var page = desktopNativeModalBounds();
        return page == null ? List.of() : List.of(new DesktopNativeView.Widget(ID, "editor", Component.empty(),
                page, true, true));
    }

    @Override default DesktopWindowBounds desktopSlotBounds(int id, DesktopWindowBounds original) {
        return desktopNativeModalBounds() == null ? original : null;
    }

    @Override default int desktopSlotAt(double x, double y) {
        if (desktopNativeModalBounds() != null) return -1;
        var menu = ((AbstractContainerScreen<?>) this).getMenu();
        for (int i = 0; i < menu.slots.size() - 36; i++) {
            var cell = menu.getSlot(i);
            if (cell.isActive() && x >= cell.x - 1 && x < cell.x + 17 && y >= cell.y - 1 && y < cell.y + 17) return i;
        }
        return -1;
    }
}
