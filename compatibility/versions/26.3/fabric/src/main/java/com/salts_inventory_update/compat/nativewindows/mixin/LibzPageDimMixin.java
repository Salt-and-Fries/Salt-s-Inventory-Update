package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.libz.LibzCharacterTabs;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class LibzPageDimMixin {
    @Inject(method="extractTransparentBackground",at=@At("HEAD"),cancellable=true)
    private void salts$skipHostedDim(CallbackInfo ci) {
        if (LibzCharacterTabs.hosted(this)) ci.cancel();
    }
}
