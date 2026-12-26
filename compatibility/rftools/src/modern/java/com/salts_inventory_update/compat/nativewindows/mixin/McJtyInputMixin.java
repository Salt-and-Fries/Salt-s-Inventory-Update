package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.compat.nativewindows.McJtyWindows;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** McJtyLib's pre-input events see only the outer screen. Re-enter the
 * publisher's handlers once, while the desktop owns this focused field. */
@Pseudo
@Mixin(targets = "mcjty.lib.gui.GenericGuiContainer", remap = false)
abstract class McJtyInputMixin extends AbstractContainerScreen<AbstractContainerMenu> implements DesktopNativeTextInput {
    protected McJtyInputMixin(AbstractContainerMenu menu, Inventory player, Component title) {
        super(menu, player, title);
    }

    @Shadow public abstract void charTypedFromEvent(char ch);

    @Override public boolean desktopNativeTextInputFocused() {
        return McJtyWindows.textFocused(this, menu);
    }

    @Override public boolean charTyped(CharacterEvent event) {
        if (!desktopNativeTextInputFocused()) return super.charTyped(event);
        charTypedFromEvent((char) event.codepoint());
        return true;
    }
    // The native keyPressed already forwards the target version's scan
    // code to WindowManager whenever the desktop exposes this focus.
}
