package com.salts_inventory_update.compat.sophisticated.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen;
import net.p3pp3rf1y.sophisticatedcore.client.gui.SettingsScreen;
import net.p3pp3rf1y.sophisticatedstorage.client.gui.DecorationTableScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** 26.3 Storage 1.5.147, Core 1.5.53 and Backpacks 3.26.30 still compare Escape to the GLFW code. */
@Mixin(value = {DecorationTableScreen.class, SettingsScreen.class, BackpackScreen.class}, remap = false)
public abstract class SophisticatedEscapeMixin {
    // BackpackScreen checks Escape in three branches. Versions using SDL already have no such constant.
    @ModifyConstant(method = "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z",
            constant = @Constant(intValue = 256), require = 0, allow = 3)
    private int salts_inventory_update$escape(int glfwEscape) {
        return InputConstants.KEY_ESCAPE;
    }
}
