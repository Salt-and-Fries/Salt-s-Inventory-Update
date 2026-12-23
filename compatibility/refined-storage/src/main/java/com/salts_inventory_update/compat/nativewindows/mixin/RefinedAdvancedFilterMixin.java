package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import com.ultramega.cabletiers.common.support.AbstractAdvancedFilterScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** The reply creates this local, untyped editor using Minecraft.screen.
 * While hosted, that is the desktop. Use the exact requesting parent so
 * confirmation, cancellation and Shift-clear stay in the same session. */
@Pseudo
@Mixin(targets = "com.ultramega.cabletiers.common.advancedfilter.AdvancedFilterScreen", remap = false)
abstract class RefinedAdvancedFilterMixin implements DesktopNativeDialog {
    @Shadow(remap = false) @Mutable @Final private Screen parent;

    @Override public Screen desktopNativeParent(Screen inputOwner) {
        if (inputOwner instanceof AbstractAdvancedFilterScreen<?> && parent == Minecraft.getInstance().screen)
            parent = inputOwner;
        return parent;
    }
}
