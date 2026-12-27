package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** These screens own their text routing. Step Crafter can leave its hidden button
 * focused, and the autocrafters handle Enter and Escape outside the edit box. */
@Pseudo
@Mixin(targets = {"com.refinedmods.refinedstorage.common.grid.screen.AbstractGridScreen",
        "com.refinedmods.refinedstorage.common.autocrafting.autocraftermanager.AutocrafterManagerScreen",
        "com.refinedmods.refinedstorage.common.autocrafting.autocrafter.AutocrafterScreen",
        "com.ultramega.cabletiers.common.autocrafting.autocrafter.TieredAutocrafterScreen",
        "edivad.extrastorage.autocrafting.advancedautocrafter.AdvancedAutocrafterScreen",
        "com.ultramega.stepcrafter.common.support.AbstractEditableNameScreen"}, remap = false)
abstract class RefinedSearchMixin implements DesktopNativeTextInput {
    @Override public boolean desktopNativeTextInputFocused() {
        for (var child : ((AbstractContainerScreen<?>) (Object) this).children())
            if (child instanceof EditBox edit && edit.visible && edit.isFocused()) return true;
        return false;
    }
}
