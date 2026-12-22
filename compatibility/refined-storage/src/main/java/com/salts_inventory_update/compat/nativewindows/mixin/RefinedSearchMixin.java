package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** The grid forwards keyboard input to its own nested search box. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.grid.screen.AbstractGridScreen", remap = false)
abstract class RefinedSearchMixin implements DesktopNativeTextInput {
    @Override public boolean desktopNativeTextInputFocused() {
        for (var child : ((AbstractContainerScreen<?>) (Object) this).children())
            if (child instanceof EditBox edit && edit.visible && edit.isFocused()) return true;
        return false;
    }
}
