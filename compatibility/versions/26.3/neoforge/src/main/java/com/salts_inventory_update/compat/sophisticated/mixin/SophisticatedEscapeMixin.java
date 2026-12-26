package com.salts_inventory_update.compat.sophisticated.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.p3pp3rf1y.sophisticatedcore.client.gui.SettingsScreen;
import net.p3pp3rf1y.sophisticatedstorage.client.gui.DecorationTableScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** 26.3 Storage 1.5.147 and Core 1.5.53 still check the GLFW code for the picker and settings. */
@Mixin(value = {DecorationTableScreen.class, SettingsScreen.class}, remap = false)
public abstract class SophisticatedEscapeMixin {
    // A release using SDL's Escape scancode already has no such constant.
    @ModifyConstant(method = "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z",
            constant = @Constant(intValue = 256), require = 0, allow = 1)
    private int salts_inventory_update$escape(int glfwEscape) {
        return InputConstants.KEY_ESCAPE;
    }
}
