package com.salts_inventory_update.mixin.client;
import java.util.List;
import com.salts_inventory_update.client.automatic.AutomaticNativeScope;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.*;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(GuiGraphicsExtractor.class)
public abstract class AutomaticGuiGraphicsMixin {
    @Inject(method="innerBlit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIFFFFI)V",at=@At("HEAD"))
    private void salts_inventory_update$observe(com.mojang.renderpearl.api.pipeline.RenderPipeline pipeline,Identifier texture,int x1,int x2,int y1,int y2,float u0,float u1,float v0,float v1,int color,CallbackInfo ci) {
        AutomaticNativeScope.recordDraw((GuiGraphicsExtractor)(Object)this,x1,x2,y1,y2);
        AutomaticNativeScope.beginTextureClip((GuiGraphicsExtractor)(Object)this,x1,x2,y1,y2);
    }
    @Inject(method="innerBlit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIFFFFI)V",at=@At("TAIL"))
    private void salts_inventory_update$restoreClip(CallbackInfo ci){AutomaticNativeScope.finishTextureClip(AutomaticNativeScope.current(),(GuiGraphicsExtractor)(Object)this);}
    // Retain the original components outside the captured texture. Queued
    // tooltips are intercepted before the deferred draw can be scheduled.
    @Inject(method = "setTooltipForNextFrameInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;ZZ)V", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$queueTooltip(Font font, List<ClientTooltipComponent> lines, int x, int y,
            ClientTooltipPositioner positioner, Identifier texture, boolean replace, boolean separateTitle, CallbackInfo ci) {
        salts_inventory_update$saveTooltip(font, lines, texture, replace, separateTitle, ci);
    }

    @Inject(method = "tooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;Z)V", at = @At("HEAD"), cancellable = true)
    private void salts_inventory_update$immediateTooltip(Font font, List<ClientTooltipComponent> lines, int x, int y,
            ClientTooltipPositioner positioner, Identifier texture, boolean separateTitle, CallbackInfo ci) {
        salts_inventory_update$saveTooltip(font, lines, texture, true, separateTitle, ci);
    }

    @org.spongepowered.asm.mixin.Unique
    private static void salts_inventory_update$saveTooltip(Font font, List<ClientTooltipComponent> lines,
            Identifier texture, boolean replace, boolean separateTitle, CallbackInfo ci) {
        var frame = AutomaticNativeScope.current();
        if (frame == null || frame.rendering() == null) return;
        var owner = frame.owner();
        if (!lines.isEmpty() && (replace || owner.tooltip == null)) {
            owner.tooltipFont = font;
            owner.tooltip = List.copyOf(lines);
            owner.tooltipTexture = texture;
            owner.tooltipSeparateTitle = separateTitle;
        }
        ci.cancel();
    }

}
