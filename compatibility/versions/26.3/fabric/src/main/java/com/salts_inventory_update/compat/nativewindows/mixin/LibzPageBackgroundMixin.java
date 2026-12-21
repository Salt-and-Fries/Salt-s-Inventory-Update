package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.libz.LibzCharacterTabs;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Flatten only the outer frame of a native page hosted inside Character. */
@Mixin(GuiGraphicsExtractor.class)
public abstract class LibzPageBackgroundMixin {
    @Inject(method="blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V",at=@At("HEAD"),cancellable=true)
    private void salts$frameless(com.mojang.renderpearl.api.pipeline.RenderPipeline pipeline, Identifier texture,
            int x, int y, float u, float v, int w, int h, int tw, int th, CallbackInfo ci) {
        if (LibzCharacterTabs.framelessBackground((GuiGraphicsExtractor)(Object)this,texture,x,y,u,v,w,h,tw,th)) ci.cancel();
    }
}
