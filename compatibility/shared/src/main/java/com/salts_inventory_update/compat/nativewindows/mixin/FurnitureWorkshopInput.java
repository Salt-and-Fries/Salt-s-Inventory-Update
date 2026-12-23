package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.compat.nativewindows.WorkshopWindow;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = {
    "com.mrcrayfish.furniture.refurbished.client.gui.screen.WorkbenchScreen",
    "com.mrcrayfish.furniture.refurbished.client.gui.screen.PostBoxScreen"
}, remap = false)
abstract class FurnitureWorkshopInput implements DesktopNativeWidgetInput, DesktopNativeTextInput {
    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        return context.state() instanceof WorkshopWindow.Controls controls && controls.press(this, context, x, y, button);
    }

    @Override public boolean desktopNativeTextInputFocused() {
        return WorkshopWindow.editing(this, ((Screen) (Object) this).getFocused());
    }
}
