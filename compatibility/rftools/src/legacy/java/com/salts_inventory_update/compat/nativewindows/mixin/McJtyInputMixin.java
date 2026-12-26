package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.compat.nativewindows.McJtyWindows;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** McJtyLib's pre-input events see only the outer screen. Re-enter the
 * publisher's handlers once, while the desktop owns this focused field. */
@Pseudo
@Mixin(targets = "mcjty.lib.gui.GenericGuiContainer", remap = false)
abstract class McJtyInputMixin extends AbstractContainerScreen<AbstractContainerMenu> implements DesktopNativeTextInput {
    protected McJtyInputMixin(AbstractContainerMenu menu, Inventory player, Component title) {
        super(menu, player, title);
    }

    @Shadow public abstract void charTypedFromEvent(char ch);
    @Shadow public abstract void keyTypedFromEvent(int key, int scan);

    @Override public boolean desktopNativeTextInputFocused() {
        return McJtyWindows.textFocused(this, menu);
    }

    @Override public boolean charTyped(char ch, int modifiers) {
        if (!desktopNativeTextInputFocused()) return super.charTyped(ch, modifiers);
        charTypedFromEvent(ch);
        return true;
    }

    @Inject(method = {"keyPressed", "m_7933_"}, at = @At("HEAD"), cancellable = true)
    private void siu$focusedKey(int key, int scan, int modifiers, CallbackInfoReturnable<Boolean> result) {
        if (!desktopNativeTextInputFocused()) return;
        keyTypedFromEvent(key, scan);
        result.setReturnValue(true);
    }
}
