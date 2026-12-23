package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

/** The Cooking and Farming catalogs refresh their listings in the owning
 * screen's key and character handlers after the search field accepts input. */
public interface CatalogInput extends DesktopNativeWidgetInput, DesktopNativeTextInput {
    @Override default boolean desktopNativeTextInputFocused() {
        return ((Screen) this).getFocused() instanceof EditBox search && search.isFocused();
    }
}
