package com.salts_inventory_update.compat.dire.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "com.direwolf20.justdirethings.client.screens.ToolSettingScreen", remap = false)
abstract class DireToolMixin implements DesktopNativeTextInput {
    @Shadow protected boolean bindingEnabled;

    @Override public boolean desktopNativeTextInputFocused() { return bindingEnabled; }
}
