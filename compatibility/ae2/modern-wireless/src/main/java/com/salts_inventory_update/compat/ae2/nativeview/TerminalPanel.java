package com.salts_inventory_update.compat.ae2.nativeview;

import static com.salts_inventory_update.compat.ae2.nativeview.AddonFields.field;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.ICompositeWidget;
import com.salts_inventory_update.api.client.desktop.DesktopHitRole;
import com.salts_inventory_update.api.client.desktop.DesktopWindowRegion;
import java.util.List;
import java.util.Map;

/** WTLib 26 supplies absolute panel bounds. Include its native three-pixel backing. */
final class TerminalPanel {
    private TerminalPanel() {}

    static ICompositeWidget find(AEBaseScreen<?> screen) {
        if (!(screen.getMenu().getTarget() instanceof appeng.api.implementations.menuobjects.ItemMenuHost)) return null;
        var composites = (Map<?, ?>) field(field(screen, "widgets"), "compositeWidgets");
        return composites.get("terminalSelection") instanceof ICompositeWidget panel ? panel : null;
    }

    static void addSurface(List<DesktopWindowRegion> regions, ICompositeWidget panel, AEBaseScreen<?> screen) {
        if (panel == null) return;
        var box = panel.getBounds();
        if (box.getWidth() > 0 && box.getHeight() > 0) {
            regions.add(DesktopWindowRegion.visualAndInteractive(box.getX() - screen.getGuiLeft() - 3,
                    box.getY() - screen.getGuiTop() - 3, box.getWidth() + 6, box.getHeight() + 6)
                    .withRole(DesktopHitRole.CONTROL));
        }
    }
}
