package com.salts_inventory_update.compat.nativewindows.mixin;
import com.salts_inventory_update.compat.libz.LibzCharacterTabs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo
@Mixin(targets="net.libz.util.DrawTabHelper",remap=false)
public abstract class LibzHostedTabsMixin {
    @Inject(method="drawTab",at=@At("HEAD"),cancellable=true)
    private static void salts$hostedTabs(CallbackInfo ci) { if(LibzCharacterTabs.renderingPage())ci.cancel(); }
}
