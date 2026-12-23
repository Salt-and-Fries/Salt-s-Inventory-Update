package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.compat.nativewindows.PenEditor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import wile.redstonepen.blocks.ControlBox.ControlBoxUiContainer;
import wile.redstonepen.libmc.GuiTextEditing.MultiLineTextBox;

@Pseudo
@Mixin(targets = "wile.redstonepen.blocks.ControlBox$ControlBoxGui", remap = false)
abstract class ControlBoxEditorMixin implements DesktopNativeTextInput {
    @Override public boolean desktopNativeTextInputFocused() {
        var screen = (AbstractContainerScreen<?>) (Object) this;
        return screen.getFocused() instanceof MultiLineTextBox editor && editor.isFocused();
    }

    @WrapWithCondition(method = {"push_code", "lambda$init$1"}, at = @At(value = "INVOKE",
            desc = @Desc(owner = ControlBoxUiContainer.class, value = "onGuiAction", args = {String.class, CompoundTag.class})))
    private boolean siu$edit(ControlBoxUiContainer menu, String action, CompoundTag data) {
        var screen = (AbstractContainerScreen<?>) (Object) this;
        System.out.println("SIU_PEN action=" + action + " menu=" + (screen.getMenu() == menu));
        return screen.getMenu() == menu && PenEditor.useOriginalTransport(screen, action, data);
    }
}
