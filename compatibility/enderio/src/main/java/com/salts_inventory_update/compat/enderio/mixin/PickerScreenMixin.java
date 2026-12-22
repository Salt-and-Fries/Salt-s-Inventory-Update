package com.salts_inventory_update.compat.enderio.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetPress;
import com.salts_inventory_update.compat.enderio.PickerPopup;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = {"com.enderio.core.client.gui.screen.EnderContainerScreen",
        "com.enderio.core.client.gui.screen.EIOScreen"}, remap = false)
abstract class PickerScreenMixin implements DesktopNativeWidgetPress {
    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        return context.state() instanceof PickerPopup popup
                && popup.press((AbstractContainerScreen<?>) (Object) this, context, x, y, button);
    }
}
