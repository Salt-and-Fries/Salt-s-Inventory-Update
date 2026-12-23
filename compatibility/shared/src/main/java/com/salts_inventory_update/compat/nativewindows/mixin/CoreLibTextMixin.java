package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.compat.nativewindows.ChiselWindow;
import java.util.function.BooleanSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** Core Lib routes keyboard events through its own widget tree. Its text
 * fields never appear in Minecraft's Screen.getFocused() chain. */
@Pseudo
@Mixin(targets = "com.supermartijn642.core.gui.WidgetContainerScreen", remap = false)
abstract class CoreLibTextMixin implements DesktopNativeTextInput {
    @Unique private BooleanSupplier siu$chiselFocus;

    @Override public boolean desktopNativeTextInputFocused() {
        if (siu$chiselFocus == null) siu$chiselFocus = ChiselWindow.searchFocus(this);
        return siu$chiselFocus.getAsBoolean();
    }
}
