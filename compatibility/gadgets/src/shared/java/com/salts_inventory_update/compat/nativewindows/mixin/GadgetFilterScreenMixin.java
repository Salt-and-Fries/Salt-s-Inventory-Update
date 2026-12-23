package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.compat.ResourceIds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.direwolf20.mininggadgets.client.screens.FilterScreen", remap = false)
abstract class GadgetFilterScreenMixin implements DesktopNativeWidgetInput {
    // The original screen copies its local cursor. A desktop ghost press instead
    // names just one sample, leaving the actual cursor and item with the server.
    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null || point.x() < 7 || point.x() >= 169 || point.y() < 17 || point.y() >= 71) return false;
        if (button == 0 || button == 1) {
            int cell = (int) (point.x() - 7) / 18 + (int) (point.y() - 17) / 18 * 9;
            ((DesktopInputContext<?, ?>) context).sendPayload(ResourceIds.of("salts_inventory_compat", "mininggadgets/sample"),
                    new byte[]{(byte) cell});
        }
        return true;
    }
}
