package com.salts_inventory_update.compat.drawers.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.hrznstudio.titanium.client.screen.container.BasicAddonScreen", remap = false)
abstract class DrawerPriorityTextMixin implements DesktopNativeTextInput {
    @Override public boolean desktopNativeTextInputFocused() {
        // This Titanium screen also hosts unrelated mods. Its focus is the
        // owning add-on, not the EditBox inside it.
        var focused = ((Screen) (Object) this).getFocused();
        return focused != null && focused.getClass().getName()
                .equals("com.buuz135.functionalstorage.client.gui.DrawerPriorityGuiAddon") && focused.isFocused();
    }
}
