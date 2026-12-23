package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Both screens forward keys directly to their nested edit box. Step Crafter
 * initially leaves the hidden edit button as the screen's focused listener. */
@Pseudo
@Mixin(targets = {"com.refinedmods.refinedstorage.common.grid.screen.AbstractGridScreen",
        "com.ultramega.stepcrafter.common.support.AbstractEditableNameScreen"}, remap = false)
abstract class RefinedSearchMixin implements DesktopNativeTextInput {
    @Override public boolean desktopNativeTextInputFocused() {
        for (var child : ((AbstractContainerScreen<?>) (Object) this).children())
            if (child instanceof EditBox edit && edit.visible && edit.isFocused()) return true;
        return false;
    }
}
