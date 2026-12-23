package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import jagm.classicpipes.client.screen.RequestScreen;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "jagm.classicpipes.client.screen.RequestAmountScreen", remap = false)
abstract class ClassicPipeAmountMixin implements DesktopNativeDialog {
    @Shadow @Final private RequestScreen previousScreen;

    @Override public @Nullable Screen desktopNativeParent(@Nullable Screen owner) {
        return previousScreen == owner ? previousScreen : null;
    }
}
