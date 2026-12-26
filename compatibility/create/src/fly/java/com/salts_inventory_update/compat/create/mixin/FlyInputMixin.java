package com.salts_inventory_update.compat.create.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.compat.create.CreateNativeAccess;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.zurrtum.create.client.foundation.gui.menu.AbstractSimiContainerScreen", remap = false)
abstract class FlyInputMixin implements DesktopNativeTextInput {
    @Override public boolean desktopNativeTextInputFocused() {
        return CreateNativeAccess.textFocused((Screen) (Object) this);
    }
}
