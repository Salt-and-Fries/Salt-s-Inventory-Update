package com.salts_inventory_update.compat.logistics.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import com.salts_inventory_update.compat.logistics.LogisticsPage;
import me.almana.logisticsnetworks.client.screen.FilterScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "me.almana.logisticsnetworks.client.screen.FilterScreen", remap = false)
abstract class LogisticsFilterMixin implements LogisticsPage {
    @Unique private boolean siu$detailSnapshot;

    @Override public List<DesktopNativeView.Widget> prepareDesktopPanels() {
        // getExtraAreas() allocates a list. Measure it once before the 81 slot queries.
        var page = desktopNativeModalBounds();
        siu$detailSnapshot = page != null;
        return LogisticsPage.panels(page);
    }

    @Override public DesktopWindowBounds desktopSlotBounds(int id, DesktopWindowBounds original) {
        return siu$detailSnapshot ? null : original;
    }

    @Override public DesktopWindowBounds desktopNativeModalBounds() {
        var screen = (FilterScreen) (Object) this;
        var areas = screen.getExtraAreas();
        if (areas.isEmpty()) return null;
        var panel = areas.get(0);
        return new DesktopWindowBounds(panel.getX() - screen.getGuiLeft(), panel.getY() - screen.getGuiTop(),
                panel.getWidth(), panel.getHeight());
    }
}
