package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.nativewindows.EnergizedPowerWindows.Controls;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class EnergizedPowerWindowsTest {
    private DesktopNativeView view(int width, int height, boolean inventory) {
        var cell = new DesktopWindowBounds(7, 16, 18, 18);
        var player = new DesktopWindowBounds(7 + (width - 176) / 2, height - 83, 18, 18);
        return new DesktopNativeView("PoweredFurnaceScreen", new DesktopWindowBounds(0, 0, width, height),
                cell, List.of(new DesktopNativeView.Slot(0, player, true, inventory),
                              new DesktopNativeView.Slot(36, cell, false, true)), List.of());
    }

    private interface IConfigurableMenu {}
    private static class UpgradableEnergyStorageMenu {}
    private static class ConfigurableIOUpgradableEnergyStorageMenu extends UpgradableEnergyStorageMenu {}
    private static class LegacyFurnace extends UpgradableEnergyStorageMenu implements IConfigurableMenu {}
    private static class Furnace extends ConfigurableIOUpgradableEnergyStorageMenu implements IConfigurableMenu {}

    @Test void distinguishesTheTwoPublisherFamilies() {
        assertEquals(Controls.UPGRADE, EnergizedPowerWindows.controls(UpgradableEnergyStorageMenu.class));
        assertEquals(Controls.CONFIGURABLE, EnergizedPowerWindows.controls(LegacyFurnace.class));
        assertEquals(Controls.IO, EnergizedPowerWindows.controls(Furnace.class));
    }

    @Test void onlyDrawsRealControlsAndPreservesTheirHitTargets() {
        var view = view(176, 166, true);
        for (var controls : Controls.values()) {
            var layout = EnergizedPowerWindows.layout(view, controls);
            assertEquals(1, layout.placements(view.slots().get(1).bounds()).size());
            assertTrue(layout.placements(view.slots().get(0).bounds()).isEmpty());
            for (int i = 0; i < 4; i++) {
                int y = 2 + 24 * i;
                var source = layout.exteriorSourceAt(-12, y + 10);
                assertEquals(i < controls.buttons.length, source.isPresent());
                if (source.isPresent()) {
                    assertEquals(-12, source.get().x());
                    assertEquals(y + 10, source.get().y());
                }
                assertTrue(layout.exteriorSourceAt(-12, y + 21).isEmpty());
            }
        }
    }

    @Test void configurationReplacesTheInventoryWithoutRepositioningTheMachine() {
        for (int width : new int[] {176, 230}) for (int height : new int[] {166, 206, 224, 242}) {
            var before = EnergizedPowerWindows.layout(view(width, height, true), Controls.IO);
            var open = EnergizedPowerWindows.layout(view(width, height, false), Controls.IO);
            assertEquals(before.regions().get(0), open.regions().get(0));
            assertEquals(before.width(), open.width());
            var button = new DesktopWindowBounds(6 + (width - 176) / 2, height - 83, 20, 20);
            assertTrue(before.placements(button).isEmpty());
            var dest = open.placements(button).get(0).bounds();
            var source = open.sourceAt(dest.x() + 10, dest.y() + 10).orElseThrow();
            assertEquals(button.x() + 10, source.x());
            assertEquals(button.y() + 10, source.y());
        }
    }
}
