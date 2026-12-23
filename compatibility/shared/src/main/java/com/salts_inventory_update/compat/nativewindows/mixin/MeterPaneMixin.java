package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.*;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** The meter centers two variable-size panes without updating imageWidth or imageHeight. */
@Pseudo
@Mixin(targets = "com.almostreliable.energymeter.client.screen.MeterScreen", remap = false)
abstract class MeterPaneMixin implements DesktopNativeSlotGeometry {
    @Shadow private int leftPaneWidth;
    @Shadow private int rightPaneWidth;
    @Shadow private int paneHeight;

    @Override public DesktopWindowBounds desktopSlotBounds(int slot, DesktopWindowBounds original) {
        return original;
    }

    // The publisher's meter has controls only, with no item slots.
    @Override public int desktopSlotAt(double x, double y) { return -1; }

    @Override public List<DesktopNativeView.Widget> prepareDesktopPanels() {
        var panes = new DesktopWindowBounds(0, -18, leftPaneWidth + 4 + rightPaneWidth, paneHeight + 18);
        return List.of(new DesktopNativeView.Widget("meter/panes", getClass().getName(),
                Component.empty(), panes, true, true));
    }
}
