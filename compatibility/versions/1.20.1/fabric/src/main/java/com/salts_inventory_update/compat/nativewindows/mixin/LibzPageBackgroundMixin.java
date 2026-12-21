package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.libz.LibzCharacterTabs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Flatten only the outer frame of a native page hosted inside Character. */
@Mixin(GuiGraphics.class)
public abstract class LibzPageBackgroundMixin {
    @Inject(method="blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V",at=@At("HEAD"),cancellable=true)
    private void salts$framelessDefault(ResourceLocation texture,int x,int y,int u,int v,int w,int h,CallbackInfo ci) {
        if (LibzCharacterTabs.framelessBackground((GuiGraphics)(Object)this,texture,x,y,u,v,w,h,256,256)) ci.cancel();
    }
    @Inject(method="blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V",at=@At("HEAD"),cancellable=true)
    private void salts$framelessSized(ResourceLocation texture,int x,int y,float u,float v,int w,int h,int tw,int th,CallbackInfo ci) {
        if (LibzCharacterTabs.framelessBackground((GuiGraphics)(Object)this,texture,x,y,u,v,w,h,tw,th)) ci.cancel();
    }
}
