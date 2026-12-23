package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.ultramega.refinedwirelessupgrades.common.menu.UpgradePlayerSlot;
import com.ultramega.refinedwirelessupgrades.common.screen.CuriosSlotPanel;
import com.ultramega.refinedwirelessupgrades.common.screen.UpgradeScreen;
import java.util.List;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** The marked player cells select automation targets. They are not another
 * inventory to pick up from. Leave click, release and drag to UpgradeScreen. */
@Pseudo
@Mixin(targets = "com.ultramega.refinedwirelessupgrades.common.screen.UpgradeScreen", remap = false)
abstract class RefinedUpgradeMixin implements DesktopNativeSlotGeometry {
    @Shadow(remap = false) @Final private CuriosSlotPanel curiosPanel;

    @Override public DesktopWindowBounds desktopSlotBounds(int index, DesktopWindowBounds original) {
        return original;
    }

    @Override public int desktopSlotAt(double x, double y) {
        for (var slot : ((UpgradeScreen) (Object) this).getMenu().slots) {
            if (slot instanceof UpgradePlayerSlot || !slot.isActive()) continue;
            if (x >= slot.x - 1 && x < slot.x + 17 && y >= slot.y - 1 && y < slot.y + 17) return slot.index;
        }
        return -1;
    }

    @Override public List<DesktopNativeView.Widget> prepareDesktopPanels() {
        if (curiosPanel == null) return List.of();
        var screen = (UpgradeScreen) (Object) this;
        var areas = curiosPanel.getExclusionZones().stream().map(area ->
                new DesktopWindowBounds(area.getX() - screen.getLeftPos(), area.getY() - screen.getTopPos(),
                        area.getWidth(), area.getHeight())).toList();
        return DesktopNativeView.union(areas).map(bounds -> List.of(new DesktopNativeView.Widget(
                "wireless-curios", "curios", null, bounds, true, true))).orElse(List.of());
    }
}
