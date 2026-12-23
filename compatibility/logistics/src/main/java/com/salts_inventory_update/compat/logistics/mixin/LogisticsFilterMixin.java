package com.salts_inventory_update.compat.logistics.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.logistics.LogisticsPage;
import me.almana.logisticsnetworks.client.screen.FilterScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "me.almana.logisticsnetworks.client.screen.FilterScreen", remap = false)
abstract class LogisticsFilterMixin implements LogisticsPage {
    @Override public DesktopWindowBounds desktopNativeModalBounds() {
        var screen = (FilterScreen) (Object) this;
        var areas = screen.getExtraAreas();
        if (areas.isEmpty()) return null;
        var panel = areas.get(0);
        return new DesktopWindowBounds(panel.getX() - screen.getGuiLeft(), panel.getY() - screen.getGuiTop(),
                panel.getWidth(), panel.getHeight());
    }
}
