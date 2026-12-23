package com.salts_inventory_update.compat.refined.mixin;

import com.refinedmods.refinedstorage.screen.widget.TabListWidget;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = {"com.refinedmods.refinedstorage.screen.grid.GridScreen",
        "com.refinedmods.refinedstorage.screen.CraftingMonitorScreen"}, remap = false)
abstract class ClassicTabsMixin implements DesktopNativeSlotGeometry {
    @Shadow(remap = false) @Final private TabListWidget<?> tabs;

    @Override public List<DesktopNativeView.Widget> prepareDesktopPanels() {
        int height = tabs.getHeight();
        if (height == 0) return List.of();
        int width = ((AbstractContainerScreen<?>) (Object) this).getMenu()
                instanceof com.refinedmods.refinedstorage.container.GridContainerMenu ? 195 : 254;
        return List.of(new DesktopNativeView.Widget("rs-tabs", "tabs", null,
                new DesktopWindowBounds(0, -height, width, height), true, true));
    }

    @Override public DesktopWindowBounds desktopSlotBounds(int index, DesktopWindowBounds original) {
        return original;
    }

    @Override public int desktopSlotAt(double x, double y) {
        for (var slot : ((AbstractContainerScreen<?>) (Object) this).getMenu().slots) {
            if (!slot.isActive()) continue;
            if (x >= slot.x - 1 && x < slot.x + 17 && y >= slot.y - 1 && y < slot.y + 17) return slot.index;
        }
        return -1;
    }
}
