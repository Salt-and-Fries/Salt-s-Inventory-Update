package com.salts_inventory_update.compat.ironslib.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** The picker keeps its edit box outside the parent screen's widget list. */
@Pseudo
@Mixin(targets = "io.redspace.ironslib.transmog.block.transmog_table.ColorPickerScreen", remap = false)
abstract class IronPickerMixin implements DesktopNativeTextInput {
    @Shadow(remap = false) EditBox hexTextInput;

    @Override public boolean desktopNativeTextInputFocused() {
        return hexTextInput != null && hexTextInput.isFocused() && hexTextInput.isVisible();
    }
}
